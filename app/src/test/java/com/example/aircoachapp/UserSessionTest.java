package com.example.aircoachapp;

import com.example.aircoachapp.model.ErrorResponse;
import com.example.aircoachapp.network.RetrofitClient;
import com.example.aircoachapp.network.TmCoordinateConverter;
import com.example.aircoachapp.ui.StationCoordinates;
import com.example.aircoachapp.ui.UserSessionManager;
import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 이메일 단일 입력 로그인 유틸(형식 검증, 기본 닉네임 생성, 중복 이메일 에러 판별) 단위 테스트.
 */
public class UserSessionTest {

    private final Gson gson = new Gson();

    @Test
    public void emailNormalizationAndValidationWork() {
        assertEquals("sehyun.runner@aircoach.kr", UserSessionManager.normalizeEmail("  SeHyun.Runner@AirCoach.KR "));
        assertTrue(UserSessionManager.isValidEmail("sehyun.runner@aircoach.kr"));
        assertTrue(UserSessionManager.isValidEmail("user+test@example.co.kr"));

        assertFalse(UserSessionManager.isValidEmail(""));
        assertFalse(UserSessionManager.isValidEmail("   "));
        assertFalse(UserSessionManager.isValidEmail("invalid-email"));
        assertFalse(UserSessionManager.isValidEmail("user@"));
        assertFalse(UserSessionManager.isValidEmail("@example.com"));
        assertFalse(UserSessionManager.isValidEmail("user@domain"));
    }

    @Test
    public void defaultNicknameAndValidationWork() {
        assertEquals("sehyun.runner", UserSessionManager.deriveDefaultNickname("SeHyun.Runner@aircoach.kr"));
        assertEquals("aircoach", UserSessionManager.deriveDefaultNickname("aircoach@example.com"));
        assertEquals("에어코치유저", UserSessionManager.deriveDefaultNickname(""));

        assertTrue(UserSessionManager.isValidNickname("세현러너"));
        assertTrue(UserSessionManager.isValidNickname("  에어코치  "));
        assertFalse(UserSessionManager.isValidNickname(null));
        assertFalse(UserSessionManager.isValidNickname(""));
        assertFalse(UserSessionManager.isValidNickname("   "));

        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < 51; i++) {
            tooLong.append('a');
        }
        assertFalse(UserSessionManager.isValidNickname(tooLong.toString()));
    }

    @Test
    public void duplicateEmailErrorDetectionDistinguishesValidationError() {
        ErrorResponse duplicateErr = gson.fromJson(
                "{\"status\":400,\"code\":\"INVALID_ARGUMENT\",\"message\":\"이미 등록된 이메일입니다.\"}",
                ErrorResponse.class
        );
        assertTrue(UserSessionManager.isDuplicateEmailError(400, duplicateErr));
        assertEquals("이미 등록된 이메일입니다.", RetrofitClient.extractErrorMessage(duplicateErr, 400));

        ErrorResponse validationErr = gson.fromJson(
                "{\"status\":400,\"code\":\"VALIDATION_ERROR\",\"message\":\"요청 값 검증에 실패했습니다.\",\"fieldErrors\":[{\"field\":\"email\",\"message\":\"올바른 이메일 형식이 아닙니다.\"}]}",
                ErrorResponse.class
        );
        assertFalse(UserSessionManager.isDuplicateEmailError(400, validationErr));
        assertEquals("올바른 이메일 형식이 아닙니다.", RetrofitClient.extractErrorMessage(validationErr, 400));

        assertFalse(UserSessionManager.isDuplicateEmailError(500, duplicateErr));
    }

    @Test
    public void koreaBoundsAndTmConversionRejectOverseasEmulatorDefaults() {
        // 대한민국 주요 좌표는 정상 허용
        assertTrue(TmCoordinateConverter.isWithinKorea(37.5665, 126.9780)); // 서울 시청
        assertTrue(TmCoordinateConverter.isWithinKorea(35.1796, 129.0756)); // 부산
        assertTrue(TmCoordinateConverter.isWithinKorea(33.4996, 126.5312)); // 제주

        // 안드로이드 에뮬레이터 기본값(미국 마운틴뷰) 등 해외 좌표 차단
        assertFalse(TmCoordinateConverter.isWithinKorea(37.4220, -122.0840));
        assertFalse(TmCoordinateConverter.isWithinKorea(0.0, 0.0));
        assertFalse(TmCoordinateConverter.isWithinKorea(Double.NaN, 127.0));

        // 서울 시청 TM 중부원점 좌표 검증 (약 198,056 / 451,885)
        double[] seoulTm = TmCoordinateConverter.wgs84ToTm(37.5665, 126.9780);
        assertEquals(198056.4, seoulTm[0], 50.0);
        assertEquals(451885.0, seoulTm[1], 50.0);
    }

    @Test
    public void stationCoordinatesAndVoronoiCellPartitioningWork() {
        StationCoordinates.StationPoint seoulNearest =
                StationCoordinates.findNearestStation(37.5665, 126.9780);
        assertTrue(seoulNearest != null && ("중구".equals(seoulNearest.stationName) || "종로구".equals(seoulNearest.stationName)));

        List<StationCoordinates.StationPoint> gangnamNeighbors =
                StationCoordinates.findNearestStations(37.5175, 127.0475, 5);
        assertEquals(5, gangnamNeighbors.size());
        assertEquals("강남구", gangnamNeighbors.get(0).stationName);

        // 지도 구역 분할용 대표 관측소 조회 시 도로변 중복 관측소(도산대로 등)는 기본 제외
        List<StationCoordinates.StationPoint> zoneStations =
                StationCoordinates.findNearestZoneStations(37.5420, 127.0497, 5, "성동구");
        assertEquals(5, zoneStations.size());
        assertEquals("성동구", zoneStations.get(0).stationName);
        for (StationCoordinates.StationPoint p : zoneStations) {
            assertTrue("Expected primary zone station: " + p.stationName, p.primaryZone);
        }

        // 보로노이 분할 검증: (25, 50)과 (75, 50) 두 시드가 [0..100]x[0..100] 영역을 x=50 기준으로 정확히 양분
        List<StationCoordinates.Point2D> seeds = Arrays.asList(
                new StationCoordinates.Point2D(25f, 50f),
                new StationCoordinates.Point2D(75f, 50f)
        );
        List<StationCoordinates.Point2D> leftCell =
                StationCoordinates.computeVoronoiCell(seeds, 0, 0f, 0f, 100f, 100f);
        assertEquals(4, leftCell.size());
        for (StationCoordinates.Point2D pt : leftCell) {
            assertTrue("Expected x <= 50.01 but was " + pt.x, pt.x <= 50.01f);
        }
        List<StationCoordinates.Point2D> rightCell =
                StationCoordinates.computeVoronoiCell(seeds, 1, 0f, 0f, 100f, 100f);
        assertEquals(4, rightCell.size());
        for (StationCoordinates.Point2D pt : rightCell) {
            assertTrue("Expected x >= 49.99 but was " + pt.x, pt.x >= 49.99f);
        }
    }
}

package com.example.aircoachapp;

import com.example.aircoachapp.model.ActivityLogResponse;
import com.example.aircoachapp.model.AirQualityResponse;
import com.example.aircoachapp.model.CoachingRequest;
import com.example.aircoachapp.model.CoachingResponse;
import com.example.aircoachapp.model.ErrorResponse;
import com.example.aircoachapp.model.FavoriteLocationResponse;
import com.example.aircoachapp.model.NearbyStationResponse;
import com.example.aircoachapp.model.UserResponse;
import com.example.aircoachapp.network.AirCoachApiService;
import com.example.aircoachapp.network.RetrofitClient;
import com.google.gson.Gson;

import org.junit.Test;

import okhttp3.Request;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * GEMINI/BACKEND_SPEC.md 기준 13개 REST API 엔드포인트 경로·파라미터 및 DTO 파싱 검증 테스트.
 */
public class ApiSpecContractTest {

    private final Gson gson = new Gson();
    private final AirCoachApiService api = RetrofitClient.getApiService();

    @Test
    public void verifyAll13EndpointRequestsMatchSpec() {
        // 5.2 사용자 API
        Request createUser = api.createUser(
                new UserResponse.CreateRequest("runner@example.com", "에어러너", "ATHLETE", true)
        ).request();
        assertEquals("POST", createUser.method());
        assertEquals("/api/users", createUser.url().encodedPath());

        Request getUser = api.getUser(1L).request();
        assertEquals("GET", getUser.method());
        assertEquals("/api/users/1", getUser.url().encodedPath());

        Request updateUser = api.updateUser(
                1L, new UserResponse.UpdateRequest("에어러너", "SENSITIVE", false)
        ).request();
        assertEquals("PUT", updateUser.method());
        assertEquals("/api/users/1", updateUser.url().encodedPath());

        Request deleteUser = api.deleteUser(1L).request();
        assertEquals("DELETE", deleteUser.method());
        assertEquals("/api/users/1", deleteUser.url().encodedPath());

        // 5.3 즐겨찾기 측정소 API
        Request createFavorite = api.createFavorite(
                new FavoriteLocationResponse.CreateRequest(1L, "회사", "종로구")
        ).request();
        assertEquals("POST", createFavorite.method());
        assertEquals("/api/favorites", createFavorite.url().encodedPath());

        Request getFavorites = api.getFavorites(1L).request();
        assertEquals("GET", getFavorites.method());
        assertEquals("/api/favorites/1", getFavorites.url().encodedPath());

        Request deleteFavorite = api.deleteFavorite(10L, 1L).request();
        assertEquals("DELETE", deleteFavorite.method());
        assertEquals("/api/favorites/10", deleteFavorite.url().encodedPath());
        assertEquals("1", deleteFavorite.url().queryParameter("userId"));

        // 5.4 활동 로그 API
        Request createLog = api.createActivityLog(
                new ActivityLogResponse.CreateRequest(1L, "러닝", "PM10 31", "RECOMMENDED", "좋음", 4.5)
        ).request();
        assertEquals("POST", createLog.method());
        assertEquals("/api/activity-logs", createLog.url().encodedPath());

        Request getLogs = api.getActivityLogs(1L).request();
        assertEquals("GET", getLogs.method());
        assertEquals("/api/activity-logs/1", getLogs.url().encodedPath());

        Request patchRating = api.updateActivityLogRating(
                100L, 1L, new ActivityLogResponse.RatingRequest(4.5)
        ).request();
        assertEquals("PATCH", patchRating.method());
        assertEquals("/api/activity-logs/100/rating", patchRating.url().encodedPath());
        assertEquals("1", patchRating.url().queryParameter("userId"));

        // 5.5 대기질 API
        Request realtime = api.getRealtimeAirQuality("종로구").request();
        assertEquals("GET", realtime.method());
        assertEquals("/api/air-quality/realtime", realtime.url().encodedPath());
        assertEquals("종로구", realtime.url().queryParameter("stationName"));

        Request nearby = api.getNearbyStations(198000.5, 451000.2).request();
        assertEquals("GET", nearby.method());
        assertEquals("/api/air-quality/nearby", nearby.url().encodedPath());
        assertEquals("198000.5", nearby.url().queryParameter("tmX"));
        assertEquals("451000.2", nearby.url().queryParameter("tmY"));

        // 5.6 AI 코칭 API
        Request diagnose = api.requestAiCoaching(
                new CoachingRequest(1L, "종로구", "러닝", "GENERAL")
        ).request();
        assertEquals("POST", diagnose.method());
        assertEquals("/api/coaching/diagnose", diagnose.url().encodedPath());
    }

    @Test
    public void parseCoachingResponseWrapperFromSpec() {
        String json = "{\n"
                + "  \"message\": \"AI 야외 활동 코칭 진단이 완료되었습니다.\",\n"
                + "  \"coaching\": {\n"
                + "    \"stationName\": \"종로구\",\n"
                + "    \"activityType\": \"러닝\",\n"
                + "    \"sensitivityGroup\": \"GENERAL\",\n"
                + "    \"recommendation\": \"RECOMMENDED\",\n"
                + "    \"feedback\": \"현재 종로구 대기질이 양호하여 러닝을 즐기기에 적합합니다.\",\n"
                + "    \"airQualitySummary\": \"PM10 31㎍/㎥, PM2.5 10㎍/㎥, O3 0.007ppm, 통합지수 68(등급 2)\",\n"
                + "    \"airQuality\": {\n"
                + "      \"stationName\": \"종로구\",\n"
                + "      \"dataTime\": \"2026-11-30 13:00\",\n"
                + "      \"pm10Value\": 31,\n"
                + "      \"pm25Value\": 10,\n"
                + "      \"o3Value\": 0.007,\n"
                + "      \"khaiValue\": 68,\n"
                + "      \"khaiGrade\": \"2\"\n"
                + "    }\n"
                + "  }\n"
                + "}";

        CoachingResponse res = gson.fromJson(json, CoachingResponse.class);
        assertNotNull(res);
        assertEquals("AI 야외 활동 코칭 진단이 완료되었습니다.", res.message);
        assertNotNull(res.coaching);
        assertEquals("종로구", res.coaching.stationName);
        assertEquals("RECOMMENDED", res.coaching.recommendation);
        assertNotNull(res.coaching.airQuality);
        assertEquals(Integer.valueOf(31), res.coaching.airQuality.pm10Value);
        assertEquals("2", res.coaching.airQuality.khaiGrade);
    }

    @Test
    public void parseErrorAndCollectionAndDeleteResponsesFromSpec() {
        String errorJson = "{\n"
                + "  \"timestamp\": \"2026-11-30T13:11:08.914\",\n"
                + "  \"status\": 400,\n"
                + "  \"error\": \"Bad Request\",\n"
                + "  \"code\": \"VALIDATION_ERROR\",\n"
                + "  \"message\": \"요청 값 검증에 실패했습니다.\",\n"
                + "  \"path\": \"/api/users\",\n"
                + "  \"fieldErrors\": [{\"field\": \"email\", \"message\": \"올바른 이메일 형식이 아닙니다.\"}]\n"
                + "}";
        ErrorResponse err = gson.fromJson(errorJson, ErrorResponse.class);
        assertEquals("VALIDATION_ERROR", err.code);
        assertEquals("올바른 이메일 형식이 아닙니다.", err.fieldErrors.get(0).message);

        String deleteUserJson = "{\"message\":\"에어코치 회원 삭제 완료\",\"userId\":1}";
        UserResponse deletedUser = gson.fromJson(deleteUserJson, UserResponse.class);
        assertEquals(Long.valueOf(1L), deletedUser.userId);

        String favListJson = "{\"message\":\"즐겨찾기 측정소 조회 성공\",\"favorites\":[{\"locationId\":10,\"userId\":1,\"placeName\":\"회사\",\"stationName\":\"종로구\",\"createdAt\":\"2026-11-30T13:05:00\"}],\"count\":1}";
        FavoriteLocationResponse favList = gson.fromJson(favListJson, FavoriteLocationResponse.class);
        assertEquals(Integer.valueOf(1), favList.count);
        assertEquals(Long.valueOf(10L), favList.favorites.get(0).locationId);

        String deleteFavJson = "{\"message\":\"즐겨찾기 측정소가 삭제되었습니다.\",\"locationId\":10}";
        FavoriteLocationResponse deletedFav = gson.fromJson(deleteFavJson, FavoriteLocationResponse.class);
        assertEquals(Long.valueOf(10L), deletedFav.locationId);

        String logsJson = "{\"message\":\"야외 활동 로그 조회 성공\",\"activityLogs\":[],\"count\":0}";
        ActivityLogResponse logs = gson.fromJson(logsJson, ActivityLogResponse.class);
        assertEquals(Integer.valueOf(0), logs.count);
        assertTrue(logs.activityLogs.isEmpty());

        String nearbyJson = "{\"message\":\"근접 측정소 목록 조회 성공\",\"stations\":[{\"stationName\":\"중구\",\"addr\":\"서울 중구\",\"tmDistance\":0.5}],\"count\":1}";
        NearbyStationResponse nearby = gson.fromJson(nearbyJson, NearbyStationResponse.class);
        assertEquals(Integer.valueOf(1), nearby.count);
        assertEquals("중구", nearby.stations.get(0).stationName);

        String realtimeJson = "{\"message\":\"실시간 대기질 조회 성공\",\"airQuality\":{\"stationName\":\"종로구\",\"dataTime\":\"2026-11-30 13:00\",\"pm10Value\":31,\"pm25Value\":10,\"o3Value\":0.007,\"khaiValue\":68,\"khaiGrade\":\"2\"}}";
        AirQualityResponse aq = gson.fromJson(realtimeJson, AirQualityResponse.class);
        assertEquals(Integer.valueOf(68), aq.airQuality.khaiValue);
    }
}

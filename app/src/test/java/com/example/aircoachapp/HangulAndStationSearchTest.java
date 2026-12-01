package com.example.aircoachapp;

import com.example.aircoachapp.ui.AirKoreaStations;
import com.example.aircoachapp.ui.HangulComposer;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 한글 자모 자동 조합(집 -> ㅈㅣㅂ 오류 해결) 및 측정소 추천 검색/유효성 차단 단위 테스트.
 */
public class HangulAndStationSearchTest {

    @Test
    public void composeFixesSeparatedHangulJamo() {
        assertEquals("집", HangulComposer.compose("ㅈㅣㅂ"));
        assertEquals("우리집", HangulComposer.compose("ㅇㅜㄹㅣㅈㅣㅂ"));
        assertEquals("회사", HangulComposer.compose("ㅎㅗㅣㅅㅏ"));
        assertEquals("종로구", HangulComposer.compose("ㅈㅗㅇㄹㅗㄱㅜ"));
        assertEquals("강남구", HangulComposer.compose("ㄱㅏㅇㄴㅏㅁㄱㅜ"));
        assertEquals("광진구", HangulComposer.compose("ㄱㅗㅏㅇㅈㅣㄴㄱㅜ"));
        assertEquals("관악구", HangulComposer.compose("ㄱㅗㅏㄴㅇㅏㄱㄱㅜ"));
        assertEquals("역삼동", HangulComposer.compose("ㅇㅕㄱㅅㅏㅁㄷㅗㅇ"));
        assertEquals("서울숲", HangulComposer.compose("ㅅㅓㅇㅜㄹㅅㅜㅍ"));
        assertEquals("한강공원", HangulComposer.compose("ㅎㅏㄴㄱㅏㅇㄱㅗㅇㅇㅜㅓㄴ"));
        assertEquals("영등포구", HangulComposer.compose("ㅇㅕㅇㄷㅡㅇㅍㅗㄱㅜ"));
    }

    @Test
    public void composeWorksIncrementallyPerKeystroke() {
        String state = "";
        char[] keys = {'ㅈ', 'ㅣ', 'ㅂ'};
        String[] expected = {"ㅈ", "지", "집"};
        for (int i = 0; i < keys.length; i++) {
            state = HangulComposer.compose(state + keys[i]);
            assertEquals(expected[i], state);
        }

        String stationState = "";
        char[] stationKeys = {'ㅈ', 'ㅗ', 'ㅇ', 'ㄹ', 'ㅗ', 'ㄱ', 'ㅜ'};
        for (char key : stationKeys) {
            stationState = HangulComposer.compose(stationState + key);
        }
        assertEquals("종로구", stationState);
    }

    @Test
    public void validStationsAndSearchRecommendationsWork() {
        assertTrue(AirKoreaStations.isValidStation("종로구"));
        assertTrue(AirKoreaStations.isValidStation("강남구"));
        assertTrue(AirKoreaStations.isValidStation("영등포구"));
        assertTrue(AirKoreaStations.isValidStation("이도동"));

        List<AirKoreaStations.StationEntry> jongnoResults = AirKoreaStations.search("종로", 10);
        assertTrue(jongnoResults.size() >= 2);
        assertEquals("종로", jongnoResults.get(0).stationName);
        assertEquals("종로구", jongnoResults.get(1).stationName);

        List<AirKoreaStations.StationEntry> gangnamResults = AirKoreaStations.search("강남", 10);
        assertFalse(gangnamResults.isEmpty());
        assertEquals("강남구", gangnamResults.get(0).stationName);

        // 초성 검색 지원
        List<AirKoreaStations.StationEntry> chosungResults = AirKoreaStations.search("ㅈㄹㄱ", 10);
        assertFalse(chosungResults.isEmpty());
        assertTrue(chosungResults.stream().anyMatch(e -> "종로구".equals(e.stationName)));

        // 지역명 검색 지원
        List<AirKoreaStations.StationEntry> busanResults = AirKoreaStations.search("부산", 10);
        assertFalse(busanResults.isEmpty());
    }

    @Test
    public void invalidStationsAndOtherLanguagesAreBlocked() {
        // 측정소가 없는 지역명 차단
        assertFalse(AirKoreaStations.isValidStation("없는지역"));
        assertFalse(AirKoreaStations.isValidStation("우주정거장"));
        assertFalse(AirKoreaStations.isValidStation("집"));
        assertTrue(AirKoreaStations.search("없는지역", 10).isEmpty());

        // 완성되지 않은 자모 차단
        assertFalse(AirKoreaStations.isValidStation("ㅈㅗㅇ"));
        assertFalse(AirKoreaStations.isValidStation("ㅁㄴㅇㄹ"));

        // 영어·일본어·중국어·숫자·특수문자 차단
        String[] disallowedInputs = {"Seoul", "gangnam", "abc", "東京", "北京", "1234", "종로구!", "강남@"};
        for (String input : disallowedInputs) {
            assertTrue("Expected disallowed: " + input, AirKoreaStations.containsDisallowedCharacters(input));
            assertFalse("Expected invalid station: " + input, AirKoreaStations.isValidStation(input));
            assertTrue("Expected empty suggestions: " + input, AirKoreaStations.search(input, 10).isEmpty());
        }
    }
}

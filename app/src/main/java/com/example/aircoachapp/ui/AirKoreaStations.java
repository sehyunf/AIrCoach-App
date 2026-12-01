package com.example.aircoachapp.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 한국환경공단 에어코리아 공식 측정소 카탈로그 및 검색·유효성 검증 유틸.
 * - 검색창 추천 목록 필터링(측정소명, 지역명, 한글 초성 검색 지원)
 * - 비한글(영어·타국어·숫자·특수문자) 및 미등록 측정소 차단 검증
 * - GPS 근접 측정소 응답으로 받은 측정소도 런타임에 동적 등록 지원
 */
public final class AirKoreaStations {

    public static final class StationEntry {
        public final String stationName;
        public final String region;
        final String chosungName;
        final String chosungRegion;

        public StationEntry(String stationName, String region) {
            this.stationName = stationName;
            this.region = region;
            this.chosungName = HangulComposer.extractChosung(stationName);
            this.chosungRegion = HangulComposer.extractChosung(region);
        }
    }

    private static final Map<String, StationEntry> STATION_MAP = new LinkedHashMap<>();

    static {
        // 서울특별시 25개 자치구 전체 (도시대기)
        add("종로구", "서울특별시");
        add("중구", "서울특별시");
        add("용산구", "서울특별시");
        add("성동구", "서울특별시");
        add("광진구", "서울특별시");
        add("동대문구", "서울특별시");
        add("중랑구", "서울특별시");
        add("성북구", "서울특별시");
        add("강북구", "서울특별시");
        add("도봉구", "서울특별시");
        add("노원구", "서울특별시");
        add("은평구", "서울특별시");
        add("서대문구", "서울특별시");
        add("마포구", "서울특별시");
        add("양천구", "서울특별시");
        add("강서구", "서울특별시");
        add("구로구", "서울특별시");
        add("금천구", "서울특별시");
        add("영등포구", "서울특별시");
        add("동작구", "서울특별시");
        add("관악구", "서울특별시");
        add("서초구", "서울특별시");
        add("강남구", "서울특별시");
        add("송파구", "서울특별시");
        add("강동구", "서울특별시");

        // 서울특별시 주요 도로변·특수 측정소
        add("강남대로", "서울특별시 서초·강남");
        add("강변북로", "서울특별시 성동구");
        add("공항대로", "서울특별시 강서구");
        add("도산대로", "서울특별시 강남구");
        add("신촌로", "서울특별시 마포구");
        add("영등포로", "서울특별시 영등포구");
        add("정릉로", "서울특별시 성북구");
        add("종로", "서울특별시 종로구");
        add("천호대로", "서울특별시 강동구");
        add("청계천로", "서울특별시 중구");
        add("한강대로", "서울특별시 용산구");
        add("홍릉로", "서울특별시 동대문구");
        add("화랑로", "서울특별시 노원구");
        add("시흥대로", "서울특별시 금천구");
        add("남산", "서울특별시 중구");
        add("북한산", "서울특별시 은평구");
        add("관악산", "서울특별시 관악구");
        add("행주", "서울특별시 강서구");
        add("세곡", "서울특별시 강남구");

        // 인천광역시
        add("구월동", "인천광역시 남동구");
        add("부평", "인천광역시 부평구");
        add("부평역", "인천광역시 부평구");
        add("송도", "인천광역시 연수구");
        add("동춘", "인천광역시 연수구");
        add("청라", "인천광역시 서구");
        add("검단", "인천광역시 서구");
        add("연희", "인천광역시 서구");
        add("석남", "인천광역시 서구");
        add("계양", "인천광역시 계양구");
        add("신흥", "인천광역시 중구");
        add("영종", "인천광역시 중구");
        add("운서", "인천광역시 중구");
        add("숭의", "인천광역시 미추홀구");
        add("주안", "인천광역시 미추홀구");
        add("논현", "인천광역시 남동구");
        add("강화", "인천광역시 강화군");
        add("백령도", "인천광역시 옹진군");

        // 경기도
        add("인계동", "경기도 수원시");
        add("영통동", "경기도 수원시");
        add("광교동", "경기도 수원시");
        add("고색동", "경기도 수원시");
        add("호매실동", "경기도 수원시");
        add("정자동", "경기도 성남시");
        add("수내동", "경기도 성남시");
        add("단대동", "경기도 성남시");
        add("상대원동", "경기도 성남시");
        add("운중동", "경기도 성남시");
        add("호계동", "경기도 안양시");
        add("부림동", "경기도 안양시");
        add("비산동", "경기도 안양시");
        add("내동", "경기도 부천시");
        add("소사본동", "경기도 부천시");
        add("오정동", "경기도 부천시");
        add("송내대로", "경기도 부천시");
        add("철산동", "경기도 광명시");
        add("소하동", "경기도 광명시");
        add("비전동", "경기도 평택시");
        add("안중", "경기도 평택시");
        add("평택항", "경기도 평택시");
        add("고잔동", "경기도 안산시");
        add("원곡동", "경기도 안산시");
        add("본오동", "경기도 안산시");
        add("호수동", "경기도 안산시");
        add("행신동", "경기도 고양시");
        add("식사동", "경기도 고양시");
        add("주엽동", "경기도 고양시");
        add("신원동", "경기도 고양시");
        add("별양동", "경기도 과천시");
        add("교문동", "경기도 구리시");
        add("금곡동", "경기도 남양주시");
        add("별내동", "경기도 남양주시");
        add("다산동", "경기도 남양주시");
        add("오남읍", "경기도 남양주시");
        add("김량장동", "경기도 용인시");
        add("수지", "경기도 용인시");
        add("기흥", "경기도 용인시");
        add("금촌동", "경기도 파주시");
        add("운정", "경기도 파주시");
        add("의정부동", "경기도 의정부시");
        add("가능동", "경기도 의정부시");
        add("사우동", "경기도 김포시");
        add("고촌읍", "경기도 김포시");
        add("동탄", "경기도 화성시");
        add("향남읍", "경기도 화성시");
        add("남양읍", "경기도 화성시");
        add("정왕동", "경기도 시흥시");
        add("대야동", "경기도 시흥시");
        add("배곧동", "경기도 시흥시");
        add("산본동", "경기도 군포시");
        add("당동", "경기도 군포시");
        add("신장동", "경기도 하남시");
        add("미사", "경기도 하남시");
        add("고천동", "경기도 의왕시");
        add("창전동", "경기도 이천시");
        add("경안동", "경기도 광주시");
        add("오산동", "경기도 오산시");
        add("보산동", "경기도 동두천시");
        add("선단동", "경기도 포천시");
        add("가평", "경기도 가평군");
        add("양평", "경기도 양평군");

        // 부산광역시
        add("광복동", "부산광역시 중구");
        add("초량동", "부산광역시 동구");
        add("태종대", "부산광역시 영도구");
        add("전포동", "부산광역시 부산진구");
        add("온천동", "부산광역시 동래구");
        add("명장동", "부산광역시 동래구");
        add("대연동", "부산광역시 남구");
        add("광안동", "부산광역시 수영구");
        add("좌동", "부산광역시 해운대구");
        add("재송동", "부산광역시 해운대구");
        add("연산동", "부산광역시 연제구");
        add("덕천동", "부산광역시 북구");
        add("학장동", "부산광역시 사상구");
        add("장림동", "부산광역시 사하구");
        add("명지동", "부산광역시 강서구");
        add("대저동", "부산광역시 강서구");
        add("기장읍", "부산광역시 기장군");

        // 대구광역시
        add("수창동", "대구광역시 중구");
        add("지산동", "대구광역시 수성구");
        add("만촌동", "대구광역시 수성구");
        add("시지동", "대구광역시 수성구");
        add("신암동", "대구광역시 동구");
        add("서호동", "대구광역시 동구");
        add("이현동", "대구광역시 서구");
        add("대명동", "대구광역시 남구");
        add("침산동", "대구광역시 북구");
        add("태전동", "대구광역시 북구");
        add("호림동", "대구광역시 달서구");
        add("진천동", "대구광역시 달서구");
        add("다사읍", "대구광역시 달성군");

        // 대전광역시
        add("둔산동", "대전광역시 서구");
        add("월평동", "대전광역시 서구");
        add("정림동", "대전광역시 서구");
        add("구성동", "대전광역시 유성구");
        add("노은동", "대전광역시 유성구");
        add("관평동", "대전광역시 유성구");
        add("상대동", "대전광역시 유성구");
        add("대흥동", "대전광역시 중구");
        add("문창동", "대전광역시 중구");
        add("성남동", "대전광역시 동구");
        add("읍내동", "대전광역시 대덕구");

        // 광주광역시
        add("농성동", "광주광역시 서구");
        add("치평동", "광주광역시 서구");
        add("서석동", "광주광역시 동구");
        add("주월동", "광주광역시 남구");
        add("노대동", "광주광역시 남구");
        add("운암동", "광주광역시 북구");
        add("두암동", "광주광역시 북구");
        add("일곡동", "광주광역시 북구");
        add("오선동", "광주광역시 광산구");
        add("우산동", "광주광역시 광산구");

        // 울산광역시
        add("신정동", "울산광역시 남구");
        add("삼산동", "울산광역시 남구");
        add("무거동", "울산광역시 남구");
        add("야음동", "울산광역시 남구");
        add("약사동", "울산광역시 중구");
        add("대송동", "울산광역시 동구");
        add("효문동", "울산광역시 북구");
        add("범서읍", "울산광역시 울주군");

        // 세종특별자치시
        add("아름동", "세종특별자치시");
        add("한솔동", "세종특별자치시");
        add("보람동", "세종특별자치시");
        add("조치원읍", "세종특별자치시");

        // 강원·충청·전라·경상·제주 주요 도시
        add("석사동", "강원특별자치도 춘천시");
        add("신사우동", "강원특별자치도 춘천시");
        add("명륜동", "강원특별자치도 원주시");
        add("옥천동", "강원특별자치도 강릉시");
        add("주문진읍", "강원특별자치도 강릉시");
        add("금호동", "강원특별자치도 속초시");

        add("용담동", "충청북도 청주시");
        add("복대동", "충청북도 청주시");
        add("오창읍", "충청북도 청주시");
        add("오송읍", "충청북도 청주시");
        add("칠금동", "충청북도 충주시");
        add("성황동", "충청남도 천안시");
        add("백석동", "충청남도 천안시");
        add("모종동", "충청남도 아산시");
        add("배방읍", "충청남도 아산시");
        add("내포", "충청남도 홍성군");

        add("삼천동", "전북특별자치도 전주시");
        add("효자동", "전북특별자치도 전주시");
        add("혁신동", "전북특별자치도 전주시");
        add("소룡동", "전북특별자치도 군산시");
        add("모현동", "전북특별자치도 익산시");
        add("용당동", "전라남도 목포시");
        add("문수동", "전라남도 여수시");
        add("연향동", "전라남도 순천시");
        add("빛가람동", "전라남도 나주시");

        add("죽도동", "경상북도 포항시");
        add("장량동", "경상북도 포항시");
        add("성건동", "경상북도 경주시");
        add("원평동", "경상북도 구미시");
        add("형곡동", "경상북도 구미시");
        add("용지동", "경상남도 창원시");
        add("사파동", "경상남도 창원시");
        add("장유동", "경상남도 김해시");
        add("아주동", "경상남도 거제시");
        add("북부동", "경상남도 양산시");

        add("이도동", "제주특별자치도 제주시");
        add("연동", "제주특별자치도 제주시");
        add("화북동", "제주특별자치도 제주시");
        add("애월읍", "제주특별자치도 제주시");
        add("동홍동", "제주특별자치도 서귀포시");
        add("성산읍", "제주특별자치도 서귀포시");
    }

    private AirKoreaStations() {
    }

    private static void add(String stationName, String region) {
        if (!STATION_MAP.containsKey(stationName)) {
            STATION_MAP.put(stationName, new StationEntry(stationName, region));
        }
    }

    /**
     * GPS 근접 측정소 조회로 서버에서 확인된 측정소를 런타임 카탈로그에 등록합니다.
     */
    public static void registerDynamicStation(String stationName, String address) {
        if (stationName == null) {
            return;
        }
        String trimmed = stationName.trim();
        if (trimmed.isEmpty() || containsDisallowedCharacters(trimmed)) {
            return;
        }
        if (!STATION_MAP.containsKey(trimmed)) {
            String region = (address != null && !address.trim().isEmpty()) ? address.trim() : "근접 측정소";
            STATION_MAP.put(trimmed, new StationEntry(trimmed, region));
        }
    }

    /**
     * 정확히 등록된 공식 측정소명인지 검증합니다.
     * - 비한글 문자, 완성되지 않은 자모(예: "ㅈㅗㅇ", "ㅁㄴㅇㄹ"), 미등록 지역은 false 반환
     */
    public static boolean isValidStation(String stationName) {
        if (stationName == null) {
            return false;
        }
        String trimmed = stationName.trim();
        if (trimmed.isEmpty() || containsDisallowedCharacters(trimmed) || containsIncompleteJamo(trimmed)) {
            return false;
        }
        return STATION_MAP.containsKey(trimmed);
    }

    public static StationEntry findExact(String stationName) {
        if (stationName == null) {
            return null;
        }
        return STATION_MAP.get(stationName.trim());
    }

    /**
     * 한글(완성형·자모)과 공백 외 다른 언어(영어·일본어·중국어 등), 숫자, 특수문자가 포함되어 있는지 확인합니다.
     */
    public static boolean containsDisallowedCharacters(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            boolean allowed = HangulComposer.isHangulSyllable(ch)
                    || HangulComposer.isCompatibilityJamo(ch)
                    || ch == ' ';
            if (!allowed) {
                return true;
            }
        }
        return false;
    }

    /**
     * 완성되지 않은 단독 자모(ㄱ-ㅎ, ㅏ-ㅣ)가 포함되어 있는지 확인합니다.
     */
    public static boolean containsIncompleteJamo(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (HangulComposer.isCompatibilityJamo(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 검색어에 따라 추천 측정소 목록을 반환합니다.
     * - 영어·타국어·숫자·특수문자 등 허용되지 않은 문자가 포함되면 빈 목록 반환
     * - 빈 검색어일 때는 주요 추천 측정소 상위 목록 반환
     */
    public static List<StationEntry> search(String rawQuery, int maxResults) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (containsDisallowedCharacters(query)) {
            return Collections.emptyList();
        }

        List<StationEntry> all = new ArrayList<>(STATION_MAP.values());
        if (query.isEmpty()) {
            return all.subList(0, Math.min(maxResults, all.size()));
        }

        String normalized = query.replace(" ", "");
        boolean isChosungOnly = isAllConsonants(normalized);

        List<StationEntry> exactMatches = new ArrayList<>();
        List<StationEntry> prefixMatches = new ArrayList<>();
        List<StationEntry> containsMatches = new ArrayList<>();
        List<StationEntry> regionMatches = new ArrayList<>();

        for (StationEntry entry : all) {
            String compactName = entry.stationName.replace(" ", "");
            String compactRegion = entry.region.replace(" ", "");

            if (compactName.equals(normalized)) {
                exactMatches.add(entry);
            } else if (compactName.startsWith(normalized)) {
                prefixMatches.add(entry);
            } else if (compactName.contains(normalized)) {
                containsMatches.add(entry);
            } else if (isChosungOnly && entry.chosungName.replace(" ", "").contains(normalized)) {
                containsMatches.add(entry);
            } else if (compactRegion.contains(normalized)
                    || (isChosungOnly && entry.chosungRegion.replace(" ", "").contains(normalized))) {
                regionMatches.add(entry);
            }
        }

        List<StationEntry> merged = new ArrayList<>();
        appendUpTo(merged, exactMatches, maxResults);
        appendUpTo(merged, prefixMatches, maxResults);
        appendUpTo(merged, containsMatches, maxResults);
        appendUpTo(merged, regionMatches, maxResults);
        return merged;
    }

    private static boolean isAllConsonants(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!HangulComposer.isConsonant(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static void appendUpTo(List<StationEntry> target, List<StationEntry> source, int limit) {
        for (StationEntry item : source) {
            if (target.size() >= limit) {
                return;
            }
            target.add(item);
        }
    }
}

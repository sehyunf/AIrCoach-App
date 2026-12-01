package com.example.aircoachapp.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 에어코리아 주요 관측소 WGS84 위도/경도 좌표 카탈로그 및
 * 관측소별 영역 분할(보로노이 반평면 클리핑) 계산 유틸.
 */
public final class StationCoordinates {

    public static final class StationPoint {
        public final String stationName;
        public final double lat;
        public final double lon;
        public final boolean primaryZone;

        public StationPoint(String stationName, double lat, double lon) {
            this(stationName, lat, lon, true);
        }

        public StationPoint(String stationName, double lat, double lon, boolean primaryZone) {
            this.stationName = stationName;
            this.lat = lat;
            this.lon = lon;
            this.primaryZone = primaryZone;
        }
    }

    public static final class Point2D {
        public final float x;
        public final float y;

        public Point2D(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private static final Map<String, StationPoint> POINTS = new LinkedHashMap<>();

    static {
        // 서울특별시 25개 자치구 전체 (도시대기 관측소 위치 기준)
        add("종로구", 37.5720, 127.0050);
        add("중구", 37.5646, 126.9759);
        add("용산구", 37.5400, 127.0048);
        add("성동구", 37.5420, 127.0497);
        add("광진구", 37.5446, 127.0957);
        add("동대문구", 37.5757, 127.0289);
        add("중랑구", 37.5849, 127.0940);
        add("성북구", 37.6067, 127.0273);
        add("강북구", 37.6479, 127.0119);
        add("도봉구", 37.6542, 127.0290);
        add("노원구", 37.6574, 127.0679);
        add("은평구", 37.6098, 126.9348);
        add("서대문구", 37.5937, 126.9497);
        add("마포구", 37.5556, 126.9056);
        add("양천구", 37.5259, 126.8566);
        add("강서구", 37.5447, 126.8351);
        add("구로구", 37.4985, 126.8897);
        add("금천구", 37.4524, 126.9083);
        add("영등포구", 37.5250, 126.8974);
        add("동작구", 37.4809, 126.9715);
        add("관악구", 37.4874, 126.9271);
        add("서초구", 37.5045, 126.9945);
        add("강남구", 37.5175, 127.0475);
        add("송파구", 37.5027, 127.0925);
        add("강동구", 37.5450, 127.1368);

        // 서울 주요 도로변·특수 관측소 (기본 구역 분할에서는 제외, 직접 선택 시에만 포함)
        addSecondary("종로", 37.5700, 126.9920);
        addSecondary("강남대로", 37.4810, 127.0360);
        addSecondary("도산대로", 37.5220, 127.0370);
        addSecondary("신촌로", 37.5550, 126.9370);
        addSecondary("영등포로", 37.5200, 126.9050);
        addSecondary("청계천로", 37.5690, 127.0010);
        addSecondary("한강대로", 37.5340, 126.9730);
        addSecondary("천호대로", 37.5480, 127.1270);
        addSecondary("공항대로", 37.5590, 126.8360);
        addSecondary("세곡", 37.4645, 127.1055);
        addSecondary("남산", 37.5512, 126.9882);

        // 인천광역시
        add("구월동", 37.4508, 126.7059);
        add("부평", 37.4926, 126.7239);
        add("송도", 37.3860, 126.6480);
        add("청라", 37.5356, 126.6525);
        add("검단", 37.5960, 126.6780);
        add("계양", 37.5375, 126.7376);
        add("영종", 37.4930, 126.5310);
        add("숭의", 37.4608, 126.6512);
        add("논현", 37.4020, 126.7220);
        add("강화", 37.7460, 126.4880);

        // 경기도
        add("인계동", 37.2657, 127.0324);
        add("영통동", 37.2512, 127.0715);
        add("광교동", 37.2940, 127.0500);
        add("정자동", 37.3672, 127.1086);
        add("수내동", 37.3785, 127.1145);
        add("단대동", 37.4480, 127.1550);
        add("호계동", 37.3712, 126.9532);
        add("부림동", 37.3924, 126.9592);
        add("내동", 37.5170, 126.7830);
        add("소사본동", 37.4795, 126.7955);
        add("철산동", 37.4765, 126.8665);
        add("소하동", 37.4455, 126.8855);
        add("비전동", 37.0010, 127.1080);
        add("고잔동", 37.3195, 126.8305);
        add("행신동", 37.6215, 126.8350);
        add("주엽동", 37.6705, 126.7615);
        add("별양동", 37.4292, 126.9896);
        add("교문동", 37.5943, 127.1396);
        add("다산동", 37.6195, 127.1570);
        add("별내동", 37.6480, 127.1270);
        add("수지", 37.3220, 127.0970);
        add("기흥", 37.2750, 127.1150);
        add("김량장동", 37.2345, 127.2030);
        add("금촌동", 37.7600, 126.7745);
        add("운정", 37.7210, 126.7570);
        add("의정부동", 37.7381, 127.0470);
        add("사우동", 37.6198, 126.7156);
        add("고촌읍", 37.6010, 126.7705);
        add("동탄", 37.2005, 127.0740);
        add("정왕동", 37.3455, 126.7420);
        add("산본동", 37.3617, 126.9352);
        add("신장동", 37.5415, 127.2060);
        add("미사", 37.5635, 127.1915);
        add("고천동", 37.3449, 126.9683);
        add("경안동", 37.4100, 127.2550);
        add("오산동", 37.1498, 127.0772);
        add("전곡", 38.0242, 127.0680);

        // 부산광역시
        add("광복동", 35.0994, 129.0322);
        add("전포동", 35.1542, 129.0642);
        add("광안동", 35.1587, 129.1135);
        add("좌동", 35.1705, 129.1765);
        add("연산동", 35.1862, 129.0815);
        add("덕천동", 35.2110, 129.0075);
        add("명지동", 35.0940, 128.9185);
        add("기장읍", 35.2446, 129.2223);

        // 대구광역시
        add("수창동", 35.8758, 128.5835);
        add("지산동", 35.8256, 128.6365);
        add("신암동", 35.8815, 128.6225);
        add("침산동", 35.8915, 128.5905);
        add("진천동", 35.8135, 128.5245);

        // 대전광역시
        add("둔산동", 36.3510, 127.3790);
        add("구성동", 36.3690, 127.3620);
        add("대흥동", 36.3260, 127.4240);
        add("읍내동", 36.3735, 127.4275);

        // 광주광역시
        add("농성동", 35.1520, 126.8895);
        add("서석동", 35.1460, 126.9235);
        add("운암동", 35.1765, 126.8805);
        add("오선동", 35.2070, 126.8095);

        // 울산광역시
        add("삼산동", 35.5390, 129.3385);
        add("약사동", 35.5680, 129.3350);
        add("효문동", 35.5735, 129.3665);

        // 세종특별자치시
        add("아름동", 36.5120, 127.2485);
        add("보람동", 36.4790, 127.2890);

        // 강원·충청·전라·경상·제주 주요 도시
        add("석사동", 37.8555, 127.7435);
        add("명륜동", 37.3390, 127.9495);
        add("옥천동", 37.7565, 128.8980);
        add("금호동", 38.2070, 128.5918);
        add("용담동", 36.6435, 127.5150);
        add("복대동", 36.6345, 127.4320);
        add("성황동", 36.8150, 127.1470);
        add("모종동", 36.7845, 127.0150);
        add("삼천동", 35.7990, 127.1220);
        add("효자동", 35.8150, 127.1100);
        add("용당동", 34.8118, 126.4020);
        add("문수동", 34.7604, 127.6622);
        add("죽도동", 36.0265, 129.3650);
        add("원평동", 36.1285, 128.3310);
        add("용지동", 35.2280, 128.6810);
        add("이도동", 33.4996, 126.5312);
        add("연동", 33.4890, 126.4983);
        add("동홍동", 33.2541, 126.5601);
    }

    private StationCoordinates() {
    }

    private static void add(String stationName, double lat, double lon) {
        POINTS.put(stationName, new StationPoint(stationName, lat, lon, true));
    }

    private static void addSecondary(String stationName, double lat, double lon) {
        POINTS.put(stationName, new StationPoint(stationName, lat, lon, false));
    }

    public static synchronized void registerDynamic(String stationName, double lat, double lon) {
        if (stationName == null || stationName.trim().isEmpty()) {
            return;
        }
        String key = stationName.trim();
        if (!POINTS.containsKey(key)) {
            POINTS.put(key, new StationPoint(key, lat, lon, true));
        }
    }

    public static synchronized StationPoint findByName(String stationName) {
        if (stationName == null) {
            return null;
        }
        return POINTS.get(stationName.trim());
    }

    public static synchronized List<StationPoint> getAll() {
        return new ArrayList<>(POINTS.values());
    }

    /**
     * 지도 구역 분할용 대표 관측소(도시대기 구/동 거점 + 현재 선택 관측소)를 거리순으로 반환합니다.
     */
    public static List<StationPoint> findNearestZoneStations(
            double lat,
            double lon,
            int maxCount,
            String includeStationName
    ) {
        List<StationPoint> candidates = new ArrayList<>();
        String trimmedInclude = includeStationName != null ? includeStationName.trim() : null;
        for (StationPoint p : getAll()) {
            if (p.primaryZone || (trimmedInclude != null && trimmedInclude.equals(p.stationName))) {
                candidates.add(p);
            }
        }
        candidates.sort(Comparator.comparingDouble(p -> distanceSqKm(lat, lon, p.lat, p.lon)));
        if (maxCount <= 0 || candidates.size() <= maxCount) {
            return candidates;
        }
        List<StationPoint> result = new ArrayList<>(candidates.subList(0, maxCount));
        if (trimmedInclude != null) {
            boolean alreadyIncluded = false;
            for (StationPoint p : result) {
                if (trimmedInclude.equals(p.stationName)) {
                    alreadyIncluded = true;
                    break;
                }
            }
            if (!alreadyIncluded) {
                StationPoint selected = findByName(trimmedInclude);
                if (selected != null && !result.isEmpty()) {
                    result.set(result.size() - 1, selected);
                }
            }
        }
        return result;
    }

    /**
     * 주어진 위도/경도에서 가장 가까운 관측소 목록을 거리순으로 반환합니다.
     */
    public static List<StationPoint> findNearestStations(double lat, double lon, int maxCount) {
        List<StationPoint> all = getAll();
        all.sort(Comparator.comparingDouble(p -> distanceSqKm(lat, lon, p.lat, p.lon)));
        if (maxCount <= 0 || all.size() <= maxCount) {
            return all;
        }
        return new ArrayList<>(all.subList(0, maxCount));
    }

    public static StationPoint findNearestStation(double lat, double lon) {
        List<StationPoint> list = findNearestStations(lat, lon, 1);
        return list.isEmpty() ? null : list.get(0);
    }

    public static double distanceSqKm(double lat1, double lon1, double lat2, double lon2) {
        double dLatKm = (lat1 - lat2) * 111.0;
        double cosLat = Math.cos(Math.toRadians((lat1 + lat2) * 0.5));
        double dLonKm = (lon1 - lon2) * 111.0 * cosLat;
        return dLatKm * dLatKm + dLonKm * dLonKm;
    }

    /**
     * 화면 좌표계에서 특정 관측소(seedIndex)의 보로노이 분할 다각형을 계산합니다.
     * - 경계 사각형(left, top, right, bottom)에서 시작해 다른 모든 관측소와의 수직이등분선 반평면으로 클리핑합니다.
     */
    public static List<Point2D> computeVoronoiCell(
            List<Point2D> seeds,
            int seedIndex,
            float left,
            float top,
            float right,
            float bottom
    ) {
        List<Point2D> poly = new ArrayList<>(4);
        poly.add(new Point2D(left, top));
        poly.add(new Point2D(right, top));
        poly.add(new Point2D(right, bottom));
        poly.add(new Point2D(left, bottom));

        Point2D self = seeds.get(seedIndex);
        for (int j = 0; j < seeds.size(); j++) {
            if (j == seedIndex) {
                continue;
            }
            Point2D other = seeds.get(j);
            float dx = self.x - other.x;
            float dy = self.y - other.y;
            if (dx * dx + dy * dy < 0.01f) {
                continue;
            }
            float mx = (self.x + other.x) * 0.5f;
            float my = (self.y + other.y) * 0.5f;
            poly = clipPolygonByHalfPlane(poly, mx, my, dx, dy);
            if (poly.size() < 3) {
                break;
            }
        }
        return poly;
    }

    /**
     * Sutherland-Hodgman 반평면 클리핑: (p.x - mx)*nx + (p.y - my)*ny >= 0 영역을 유지합니다.
     */
    public static List<Point2D> clipPolygonByHalfPlane(
            List<Point2D> input,
            float mx,
            float my,
            float nx,
            float ny
    ) {
        List<Point2D> output = new ArrayList<>();
        int count = input.size();
        if (count == 0) {
            return output;
        }
        Point2D prev = input.get(count - 1);
        float prevDot = (prev.x - mx) * nx + (prev.y - my) * ny;
        boolean prevInside = prevDot >= 0f;

        for (int i = 0; i < count; i++) {
            Point2D curr = input.get(i);
            float currDot = (curr.x - mx) * nx + (curr.y - my) * ny;
            boolean currInside = currDot >= 0f;

            if (currInside) {
                if (!prevInside) {
                    output.add(intersect(prev, curr, prevDot, currDot));
                }
                output.add(curr);
            } else if (prevInside) {
                output.add(intersect(prev, curr, prevDot, currDot));
            }
            prev = curr;
            prevDot = currDot;
            prevInside = currInside;
        }
        return output;
    }

    private static Point2D intersect(Point2D a, Point2D b, float dotA, float dotB) {
        float denom = dotA - dotB;
        if (Math.abs(denom) < 1e-6f) {
            return new Point2D((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f);
        }
        float t = dotA / denom;
        return new Point2D(a.x + t * (b.x - a.x), a.y + t * (b.y - a.y));
    }
}

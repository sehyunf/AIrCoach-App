package com.example.aircoachapp.network;

/**
 * GPS 위도/경도(WGS84)를 에어코리아 근접 측정소 조회용 중부원점 TM 좌표(tmX, tmY)로 변환하는 유틸.
 * 외부 API 호출 없이 순수 수학 공식(GRS80 중부원점 기준)으로 계산합니다.
 */
public final class TmCoordinateConverter {

    private static final double SEMI_MAJOR = 6378137.0;         // GRS80 a
    private static final double FLATTENING = 1.0 / 298.257222101;
    private static final double SCALE_FACTOR = 1.0;
    private static final double ORIGIN_LAT_RAD = Math.toRadians(38.0);
    private static final double ORIGIN_LON_RAD = Math.toRadians(127.0);
    private static final double FALSE_EASTING = 200000.0;
    private static final double FALSE_NORTHING = 500000.0;

    private static final double KOREA_MIN_LAT = 33.0;
    private static final double KOREA_MAX_LAT = 39.0;
    private static final double KOREA_MIN_LON = 124.0;
    private static final double KOREA_MAX_LON = 132.0;

    private TmCoordinateConverter() {
    }

    /**
     * 위도/경도가 대한민국(에어코리아 측정소 관할) 범위 내인지 확인합니다.
     * 에뮬레이터 기본 좌표(미국 마운틴뷰 37.422, -122.084) 등 해외 좌표의 TM 급수 발산을 방지합니다.
     */
    public static boolean isWithinKorea(double latDeg, double lonDeg) {
        return !Double.isNaN(latDeg)
                && !Double.isNaN(lonDeg)
                && latDeg >= KOREA_MIN_LAT
                && latDeg <= KOREA_MAX_LAT
                && lonDeg >= KOREA_MIN_LON
                && lonDeg <= KOREA_MAX_LON;
    }

    public static double[] wgs84ToTm(double latDeg, double lonDeg) {
        double lat = Math.toRadians(latDeg);
        double lon = Math.toRadians(lonDeg);

        double e2 = 2.0 * FLATTENING - FLATTENING * FLATTENING;
        double ep2 = e2 / (1.0 - e2);

        double sinLat = Math.sin(lat);
        double cosLat = Math.cos(lat);
        double tanLat = Math.tan(lat);

        double n = SEMI_MAJOR / Math.sqrt(1.0 - e2 * sinLat * sinLat);
        double t = tanLat * tanLat;
        double c = ep2 * cosLat * cosLat;
        double a = cosLat * (lon - ORIGIN_LON_RAD);

        double m = meridionalArc(lat, e2);
        double m0 = meridionalArc(ORIGIN_LAT_RAD, e2);

        double x = FALSE_EASTING + SCALE_FACTOR * n * (
                a
                        + (1.0 - t + c) * Math.pow(a, 3) / 6.0
                        + (5.0 - 18.0 * t + t * t + 72.0 * c - 58.0 * ep2) * Math.pow(a, 5) / 120.0
        );

        double y = FALSE_NORTHING + SCALE_FACTOR * (
                (m - m0) + n * tanLat * (
                        a * a / 2.0
                                + (5.0 - t + 9.0 * c + 4.0 * c * c) * Math.pow(a, 4) / 24.0
                                + (61.0 - 58.0 * t + t * t + 600.0 * c - 330.0 * ep2) * Math.pow(a, 6) / 720.0
                )
        );

        return new double[]{x, y};
    }

    private static double meridionalArc(double latRad, double e2) {
        double e4 = e2 * e2;
        double e6 = e4 * e2;
        return SEMI_MAJOR * (
                (1.0 - e2 / 4.0 - 3.0 * e4 / 64.0 - 5.0 * e6 / 256.0) * latRad
                        - (3.0 * e2 / 8.0 + 3.0 * e4 / 32.0 + 45.0 * e6 / 1024.0) * Math.sin(2.0 * latRad)
                        + (15.0 * e4 / 256.0 + 45.0 * e6 / 1024.0) * Math.sin(4.0 * latRad)
                        - (35.0 * e6 / 3072.0) * Math.sin(6.0 * latRad)
        );
    }
}

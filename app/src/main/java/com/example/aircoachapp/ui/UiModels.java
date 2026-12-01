package com.example.aircoachapp.ui;

/**
 * 화면단 UI 바인딩용 경량 상태 모델.
 * 추후 Retrofit 응답 DTO(AirQualityResponse, CoachingResponse, FavoriteLocationResponse 등)와
 * 1:1 매핑하여 그대로 재사용할 수 있도록 설계했습니다.
 */
public final class UiModels {

    private UiModels() {
    }

    public static class StationAirState {
        public final String stationName;
        public final Integer pm10Value;
        public final Integer pm25Value;
        public final Double o3Value;
        public final String fourthValue;
        public final Integer khaiValue;
        public final String khaiGrade;
        public final String heroComment;

        public StationAirState(
                String stationName,
                Integer pm10Value,
                Integer pm25Value,
                Double o3Value,
                String fourthValue,
                Integer khaiValue,
                String khaiGrade,
                String heroComment
        ) {
            this.stationName = stationName;
            this.pm10Value = pm10Value;
            this.pm25Value = pm25Value;
            this.o3Value = o3Value;
            this.fourthValue = fourthValue;
            this.khaiValue = khaiValue;
            this.khaiGrade = khaiGrade;
            this.heroComment = heroComment;
        }
    }

    public static class FavoriteItem {
        public final long locationId;
        public final String placeName;
        public final String stationName;
        public final Integer pm25Value;
        public final Integer khaiValue;
        public final String khaiGrade;
        public final StationAirState stationAirState;

        public FavoriteItem(
                long locationId,
                String placeName,
                String stationName,
                Integer pm25Value,
                Integer khaiValue,
                String khaiGrade,
                StationAirState stationAirState
        ) {
            this.locationId = locationId;
            this.placeName = placeName;
            this.stationName = stationName;
            this.pm25Value = pm25Value;
            this.khaiValue = khaiValue;
            this.khaiGrade = khaiGrade;
            this.stationAirState = stationAirState;
        }
    }

    public static class DiagnosisReport {
        public final String stationName;
        public final String activityType;
        public final boolean isSensitive;
        public final boolean isHighIntensity;
        public final String recommendation; // RECOMMENDED | CAUTION | NOT_RECOMMENDED
        public final String headline;
        public final String subInfo;
        public final String feedback;

        public DiagnosisReport(
                String stationName,
                String activityType,
                boolean isSensitive,
                boolean isHighIntensity,
                String recommendation,
                String headline,
                String subInfo,
                String feedback
        ) {
            this.stationName = stationName;
            this.activityType = activityType;
            this.isSensitive = isSensitive;
            this.isHighIntensity = isHighIntensity;
            this.recommendation = recommendation;
            this.headline = headline;
            this.subInfo = subInfo;
            this.feedback = feedback;
        }
    }
}

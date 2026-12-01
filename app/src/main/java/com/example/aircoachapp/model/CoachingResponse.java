package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * POST /api/coaching/diagnose 응답 DTO.
 * {
 *   "message": "AI 야외 활동 코칭 진단이 완료되었습니다.",
 *   "coaching": { ... }
 * }
 */
public class CoachingResponse {

    @SerializedName("message")
    public String message;

    @SerializedName("coaching")
    public CoachingData coaching;

    public static class CoachingData {
        @SerializedName("stationName")
        public String stationName;

        @SerializedName("activityType")
        public String activityType;

        @SerializedName("sensitivityGroup")
        public String sensitivityGroup;

        @SerializedName("recommendation")
        public String recommendation; // RECOMMENDED | CAUTION | NOT_RECOMMENDED

        @SerializedName("feedback")
        public String feedback;

        @SerializedName("airQualitySummary")
        public String airQualitySummary;

        @SerializedName("airQuality")
        public AirQualityResponse.AirQualityData airQuality;
    }
}

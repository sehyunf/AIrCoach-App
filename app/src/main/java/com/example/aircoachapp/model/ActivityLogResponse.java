package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * /api/activity-logs 요청/응답 DTO 모음.
 */
public class ActivityLogResponse {

    @SerializedName("message")
    public String message;

    @SerializedName("activityLog")
    public ActivityLogData activityLog;

    @SerializedName("activityLogs")
    public List<ActivityLogData> activityLogs;

    @SerializedName("count")
    public Integer count;

    public static class ActivityLogData {
        @SerializedName("logId")
        public Long logId;

        @SerializedName("userId")
        public Long userId;

        @SerializedName("activityType")
        public String activityType;

        @SerializedName("airQualitySummary")
        public String airQualitySummary;

        @SerializedName("aiRecommendation")
        public String aiRecommendation;

        @SerializedName("aiFeedback")
        public String aiFeedback;

        @SerializedName("ratingScore")
        public Double ratingScore;

        @SerializedName("createdAt")
        public String createdAt;
    }

    public static class CreateRequest {
        @SerializedName("userId")
        public Long userId;

        @SerializedName("activityType")
        public String activityType;

        @SerializedName("airQualitySummary")
        public String airQualitySummary;

        @SerializedName("aiRecommendation")
        public String aiRecommendation;

        @SerializedName("aiFeedback")
        public String aiFeedback;

        @SerializedName("ratingScore")
        public Double ratingScore;

        public CreateRequest(
                Long userId,
                String activityType,
                String airQualitySummary,
                String aiRecommendation,
                String aiFeedback,
                Double ratingScore
        ) {
            this.userId = userId;
            this.activityType = activityType;
            this.airQualitySummary = airQualitySummary;
            this.aiRecommendation = aiRecommendation;
            this.aiFeedback = aiFeedback;
            this.ratingScore = ratingScore;
        }
    }

    public static class RatingRequest {
        @SerializedName("ratingScore")
        public double ratingScore;

        public RatingRequest(double ratingScore) {
            this.ratingScore = ratingScore;
        }
    }
}

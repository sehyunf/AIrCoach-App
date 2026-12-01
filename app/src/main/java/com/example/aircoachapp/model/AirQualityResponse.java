package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * GET /api/air-quality/realtime 응답 DTO.
 */
public class AirQualityResponse {

    @SerializedName("message")
    public String message;

    @SerializedName("airQuality")
    public AirQualityData airQuality;

    public static class AirQualityData {
        @SerializedName("stationName")
        public String stationName;

        @SerializedName("dataTime")
        public String dataTime;

        @SerializedName("pm10Value")
        public Integer pm10Value;

        @SerializedName("pm25Value")
        public Integer pm25Value;

        @SerializedName("o3Value")
        public Double o3Value;

        @SerializedName("khaiValue")
        public Integer khaiValue;

        @SerializedName("khaiGrade")
        public String khaiGrade;
    }
}

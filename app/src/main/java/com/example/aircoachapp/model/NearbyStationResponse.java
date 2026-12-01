package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * GET /api/air-quality/nearby 응답 DTO.
 */
public class NearbyStationResponse {

    @SerializedName("message")
    public String message;

    @SerializedName("stations")
    public List<StationItem> stations;

    @SerializedName("count")
    public Integer count;

    public static class StationItem {
        @SerializedName("stationName")
        public String stationName;

        @SerializedName("addr")
        public String addr;

        @SerializedName("tmDistance")
        public Double tmDistance;
    }
}

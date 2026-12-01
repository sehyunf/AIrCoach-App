package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * /api/favorites 요청/응답 DTO 모음.
 */
public class FavoriteLocationResponse {

    @SerializedName("message")
    public String message;

    @SerializedName("favorite")
    public FavoriteData favorite;

    @SerializedName("favorites")
    public List<FavoriteData> favorites;

    @SerializedName("count")
    public Integer count;

    @SerializedName("locationId")
    public Long locationId;

    public static class FavoriteData {
        @SerializedName("locationId")
        public Long locationId;

        @SerializedName("userId")
        public Long userId;

        @SerializedName("placeName")
        public String placeName;

        @SerializedName("stationName")
        public String stationName;

        @SerializedName("createdAt")
        public String createdAt;
    }

    public static class CreateRequest {
        @SerializedName("userId")
        public Long userId;

        @SerializedName("placeName")
        public String placeName;

        @SerializedName("stationName")
        public String stationName;

        public CreateRequest(Long userId, String placeName, String stationName) {
            this.userId = userId;
            this.placeName = placeName;
            this.stationName = stationName;
        }
    }
}

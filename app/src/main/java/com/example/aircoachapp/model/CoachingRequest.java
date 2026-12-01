package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * POST /api/coaching/diagnose 요청 DTO.
 */
public class CoachingRequest {

    @SerializedName("userId")
    public Long userId;

    @SerializedName("stationName")
    public String stationName;

    @SerializedName("activityType")
    public String activityType;

    @SerializedName("sensitivityGroup")
    public String sensitivityGroup;

    public CoachingRequest(Long userId, String stationName, String activityType, String sensitivityGroup) {
        this.userId = userId;
        this.stationName = stationName;
        this.activityType = activityType;
        this.sensitivityGroup = sensitivityGroup;
    }
}

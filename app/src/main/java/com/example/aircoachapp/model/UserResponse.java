package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * /api/users 요청/응답 DTO 모음.
 */
public class UserResponse {

    @SerializedName("message")
    public String message;

    @SerializedName("user")
    public UserData user;

    @SerializedName("userId")
    public Long userId;

    public static class UserData {
        @SerializedName("userId")
        public Long userId;

        @SerializedName("email")
        public String email;

        @SerializedName("nickname")
        public String nickname;

        @SerializedName("sensitivityGroup")
        public String sensitivityGroup;

        @SerializedName("alertEnabled")
        public Boolean alertEnabled;

        @SerializedName("createdAt")
        public String createdAt;
    }

    public static class CreateRequest {
        @SerializedName("email")
        public String email;

        @SerializedName("nickname")
        public String nickname;

        @SerializedName("sensitivityGroup")
        public String sensitivityGroup;

        @SerializedName("alertEnabled")
        public Boolean alertEnabled;

        public CreateRequest(String email, String nickname, String sensitivityGroup, Boolean alertEnabled) {
            this.email = email;
            this.nickname = nickname;
            this.sensitivityGroup = sensitivityGroup;
            this.alertEnabled = alertEnabled;
        }
    }

    public static class UpdateRequest {
        @SerializedName("nickname")
        public String nickname;

        @SerializedName("sensitivityGroup")
        public String sensitivityGroup;

        @SerializedName("alertEnabled")
        public boolean alertEnabled;

        public UpdateRequest(String nickname, String sensitivityGroup, boolean alertEnabled) {
            this.nickname = nickname;
            this.sensitivityGroup = sensitivityGroup;
            this.alertEnabled = alertEnabled;
        }
    }
}

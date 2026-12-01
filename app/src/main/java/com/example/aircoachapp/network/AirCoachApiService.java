package com.example.aircoachapp.network;

import com.example.aircoachapp.model.ActivityLogResponse;
import com.example.aircoachapp.model.AirQualityResponse;
import com.example.aircoachapp.model.CoachingRequest;
import com.example.aircoachapp.model.CoachingResponse;
import com.example.aircoachapp.model.FavoriteLocationResponse;
import com.example.aircoachapp.model.NearbyStationResponse;
import com.example.aircoachapp.model.UserResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * AIrCoach Spring Boot REST API 인터페이스 (GEMINI/BACKEND_SPEC.md 기준, 총 13개 엔드포인트).
 */
public interface AirCoachApiService {

    // 5.2 사용자 API (/api/users)
    @POST("api/users")
    Call<UserResponse> createUser(@Body UserResponse.CreateRequest request);

    @GET("api/users/{userId}")
    Call<UserResponse> getUser(@Path("userId") long userId);

    @PUT("api/users/{userId}")
    Call<UserResponse> updateUser(
            @Path("userId") long userId,
            @Body UserResponse.UpdateRequest request
    );

    @DELETE("api/users/{userId}")
    Call<UserResponse> deleteUser(@Path("userId") long userId);

    // 5.3 즐겨찾기 측정소 API (/api/favorites)
    @POST("api/favorites")
    Call<FavoriteLocationResponse> createFavorite(@Body FavoriteLocationResponse.CreateRequest request);

    @GET("api/favorites/{userId}")
    Call<FavoriteLocationResponse> getFavorites(@Path("userId") long userId);

    @DELETE("api/favorites/{locationId}")
    Call<FavoriteLocationResponse> deleteFavorite(
            @Path("locationId") long locationId,
            @Query("userId") long userId
    );

    // 5.4 활동 로그 API (/api/activity-logs)
    @POST("api/activity-logs")
    Call<ActivityLogResponse> createActivityLog(@Body ActivityLogResponse.CreateRequest request);

    @GET("api/activity-logs/{userId}")
    Call<ActivityLogResponse> getActivityLogs(@Path("userId") long userId);

    @PATCH("api/activity-logs/{logId}/rating")
    Call<ActivityLogResponse> updateActivityLogRating(
            @Path("logId") long logId,
            @Query("userId") long userId,
            @Body ActivityLogResponse.RatingRequest request
    );

    // 5.5 대기질 API (/api/air-quality)
    @GET("api/air-quality/realtime")
    Call<AirQualityResponse> getRealtimeAirQuality(@Query("stationName") String stationName);

    @GET("api/air-quality/nearby")
    Call<NearbyStationResponse> getNearbyStations(
            @Query("tmX") double tmX,
            @Query("tmY") double tmY
    );

    // 5.6 AI 코칭 API (/api/coaching)
    @POST("api/coaching/diagnose")
    Call<CoachingResponse> requestAiCoaching(@Body CoachingRequest request);
}

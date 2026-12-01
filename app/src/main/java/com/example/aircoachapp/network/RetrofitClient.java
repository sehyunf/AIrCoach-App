package com.example.aircoachapp.network;

import com.example.aircoachapp.model.ErrorResponse;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit2 + OkHttp3 싱글톤 클라이언트.
 * - 에뮬레이터 로컬 서버 연동 기본 주소: http://10.0.2.2:8080/
 * - 실기기 테스트 시 PC 로컬 IP(예: http://192.168.0.10:8080/)로 BASE_URL 변경
 * - AI 코칭 외부 Gemini 호출 지연을 고려해 readTimeout 35초 설정
 */
public final class RetrofitClient {

    public static final String BASE_URL = "http://10.0.2.2:8080/";

    private static volatile AirCoachApiService apiService;
    private static final Gson GSON = new Gson();

    private RetrofitClient() {
    }

    public static AirCoachApiService getApiService() {
        if (apiService == null) {
            synchronized (RetrofitClient.class) {
                if (apiService == null) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(HttpLoggingInterceptor.Level.BODY);

                    OkHttpClient okHttpClient = new OkHttpClient.Builder()
                            .connectTimeout(10, TimeUnit.SECONDS)
                            .readTimeout(35, TimeUnit.SECONDS)
                            .writeTimeout(15, TimeUnit.SECONDS)
                            .addInterceptor(logging)
                            .build();

                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(okHttpClient)
                            .addConverterFactory(GsonConverterFactory.create(GSON))
                            .build();

                    apiService = retrofit.create(AirCoachApiService.class);
                }
            }
        }
        return apiService;
    }

    /**
     * 백엔드 표준 ErrorResponse JSON을 파싱해 반환합니다. (errorBody는 1회만 소비 가능)
     */
    public static ErrorResponse parseErrorResponse(Response<?> response) {
        if (response == null) {
            return null;
        }
        try {
            ResponseBody errorBody = response.errorBody();
            if (errorBody != null) {
                String raw = errorBody.string();
                if (!raw.trim().isEmpty()) {
                    return GSON.fromJson(raw, ErrorResponse.class);
                }
            }
        } catch (Exception ignored) {
            // Fall through to null
        }
        return null;
    }

    /**
     * 이미 파싱된 ErrorResponse에서 사용자에게 표시할 에러 메시지를 추출합니다.
     */
    public static String extractErrorMessage(ErrorResponse err, int httpCode) {
        if (err != null) {
            if (err.fieldErrors != null && !err.fieldErrors.isEmpty()
                    && err.fieldErrors.get(0).message != null) {
                return err.fieldErrors.get(0).message;
            }
            if (err.message != null && !err.message.trim().isEmpty()) {
                return err.message;
            }
        }
        return "요청 처리에 실패했습니다. (HTTP " + httpCode + ")";
    }

    /**
     * 백엔드 표준 ErrorResponse JSON을 파싱해 사용자에게 보여줄 에러 메시지를 반환합니다.
     */
    public static String parseErrorMessage(Response<?> response) {
        if (response == null) {
            return "서버 응답이 없습니다.";
        }
        return extractErrorMessage(parseErrorResponse(response), response.code());
    }
}

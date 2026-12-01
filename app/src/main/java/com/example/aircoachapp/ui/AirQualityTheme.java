package com.example.aircoachapp.ui;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.example.aircoachapp.R;

/**
 * 서울시 버스 모티브 컬러 기반 대기질 등급(khaiGrade) 및 AI 판정(recommendation) 테마 매핑 유틸.
 */
public final class AirQualityTheme {

    public final String gradeCode;
    public final String gradeLabel;
    public final String defaultComment;
    @ColorRes
    public final int primaryColorRes;
    @ColorRes
    public final int backgroundColorRes;
    @ColorRes
    public final int subTextColorRes;

    private AirQualityTheme(
            String gradeCode,
            String gradeLabel,
            String defaultComment,
            @ColorRes int primaryColorRes,
            @ColorRes int backgroundColorRes,
            @ColorRes int subTextColorRes
    ) {
        this.gradeCode = gradeCode;
        this.gradeLabel = gradeLabel;
        this.defaultComment = defaultComment;
        this.primaryColorRes = primaryColorRes;
        this.backgroundColorRes = backgroundColorRes;
        this.subTextColorRes = subTextColorRes;
    }

    public static AirQualityTheme fromGrade(String khaiGrade) {
        if ("2".equals(khaiGrade)) {
            return new AirQualityTheme(
                    "2", "보통", "무난한 야외 활동 가능",
                    R.color.grade_moderate, R.color.grade_moderate_bg, R.color.grade_moderate_sub
            );
        } else if ("3".equals(khaiGrade)) {
            return new AirQualityTheme(
                    "3", "나쁨", "장시간 야외 활동 주의",
                    R.color.grade_bad, R.color.grade_bad_bg, R.color.grade_bad_sub
            );
        } else if ("4".equals(khaiGrade)) {
            return new AirQualityTheme(
                    "4", "매우나쁨", "실외 운동 자제",
                    R.color.grade_critical, R.color.grade_critical_bg, R.color.grade_critical_sub
            );
        }
        return new AirQualityTheme(
                "1", "좋음", "야외 러닝 최적 환경",
                R.color.grade_good, R.color.grade_good_bg, R.color.grade_good_sub
        );
    }

    @ColorInt
    public int getPrimaryColor(Context context) {
        return ContextCompat.getColor(context, primaryColorRes);
    }

    @ColorInt
    public int getBackgroundColor(Context context) {
        return ContextCompat.getColor(context, backgroundColorRes);
    }

    @ColorInt
    public int getSubTextColor(Context context) {
        return ContextCompat.getColor(context, subTextColorRes);
    }

    @ColorInt
    public static int getRecommendationColor(Context context, String recommendation) {
        if ("CAUTION".equals(recommendation)) {
            return ContextCompat.getColor(context, R.color.grade_bad);
        } else if ("NOT_RECOMMENDED".equals(recommendation)) {
            return ContextCompat.getColor(context, R.color.grade_critical);
        }
        return ContextCompat.getColor(context, R.color.grade_moderate);
    }

    public static String getRecommendationLabel(String recommendation) {
        if ("CAUTION".equals(recommendation)) {
            return "주의";
        } else if ("NOT_RECOMMENDED".equals(recommendation)) {
            return "비추천";
        }
        return "추천";
    }
}

package com.example.aircoachapp.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import org.osmdroid.views.MapView;

/**
 * 사용자의 터치 드래그·확대/축소·탭 이동을 차단한 고정형 지도 뷰.
 * - 터치 이벤트를 소비하지 않고 반환(false)하여 상위 ScrollView의 세로 스크롤은 자연스럽게 동작합니다.
 */
public class LockedMapView extends MapView {

    public LockedMapView(Context context) {
        super(context);
    }

    public LockedMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }
}

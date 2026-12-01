package com.example.aircoachapp.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.RectF;
import android.view.MotionEvent;

import androidx.core.content.ContextCompat;

import com.example.aircoachapp.R;
import com.example.aircoachapp.ui.StationCoordinates.Point2D;
import com.example.aircoachapp.ui.StationCoordinates.StationPoint;
import com.example.aircoachapp.ui.UiModels.StationAirState;

import org.osmdroid.api.IGeoPoint;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.Projection;
import org.osmdroid.views.overlay.Overlay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 관측소별 위치를 보로노이 영역으로 분할해 대기질 등급별 반투명 색상 필터를 씌우고,
 * 내 위치를 보고 있을 때만 내 위치 핀을 표시하는 커스텀 osmdroid 오버레이.
 */
public class StationZoneMapOverlay extends Overlay {

    public interface OnStationZoneTapListener {
        void onStationZoneTapped(StationPoint station);
    }

    private static final int MAX_VORONOI_SEEDS = 7;

    private final Context context;
    private final float density;
    private final OnStationZoneTapListener tapListener;

    private final Map<String, StationAirState> stationAirMap = new HashMap<>();
    private String selectedStationName;
    private GeoPoint myLocationPoint;
    private boolean showMyLocationPin = false;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint labelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint pinHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinBodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinLabelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinLabelTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path reusablePath = new Path();
    private final Point reusablePixel = new Point();

    public StationZoneMapOverlay(Context context, OnStationZoneTapListener tapListener) {
        this.context = context;
        this.density = context.getResources().getDisplayMetrics().density;
        this.tapListener = tapListener;

        fillPaint.setStyle(Paint.Style.FILL);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.5f * density);
        borderPaint.setColor(Color.argb(170, 255, 255, 255));

        selectedBorderPaint.setStyle(Paint.Style.STROKE);
        selectedBorderPaint.setStrokeWidth(2.6f * density);
        selectedBorderPaint.setColor(ContextCompat.getColor(context, R.color.navy_primary));

        labelBgPaint.setStyle(Paint.Style.FILL);
        labelBorderPaint.setStyle(Paint.Style.STROKE);
        labelBorderPaint.setStrokeWidth(1f * density);
        labelBorderPaint.setColor(Color.argb(60, 11, 22, 53));

        labelTextPaint.setTextSize(10.5f * density);
        labelTextPaint.setFakeBoldText(true);
        labelTextPaint.setTextAlign(Paint.Align.LEFT);

        dotPaint.setStyle(Paint.Style.FILL);

        int goodBlue = ContextCompat.getColor(context, R.color.grade_good);
        int navy = ContextCompat.getColor(context, R.color.navy_primary);

        pinHaloPaint.setStyle(Paint.Style.FILL);
        pinHaloPaint.setColor(Color.argb(56, Color.red(goodBlue), Color.green(goodBlue), Color.blue(goodBlue)));

        pinShadowPaint.setStyle(Paint.Style.FILL);
        pinShadowPaint.setColor(Color.argb(65, 11, 22, 53));

        pinBodyPaint.setStyle(Paint.Style.FILL);
        pinBodyPaint.setColor(navy);

        pinRingPaint.setStyle(Paint.Style.FILL);
        pinRingPaint.setColor(Color.WHITE);

        pinCorePaint.setStyle(Paint.Style.FILL);
        pinCorePaint.setColor(goodBlue);

        pinLabelBgPaint.setStyle(Paint.Style.FILL);
        pinLabelBgPaint.setColor(navy);

        pinLabelTextPaint.setColor(Color.WHITE);
        pinLabelTextPaint.setTextSize(10.5f * density);
        pinLabelTextPaint.setFakeBoldText(true);
        pinLabelTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setStationAirState(String stationName, StationAirState state) {
        if (stationName != null && state != null) {
            stationAirMap.put(stationName, state);
        }
    }

    public void setSelectedStationName(String stationName) {
        this.selectedStationName = stationName;
    }

    public void setMyLocation(Double lat, Double lon, boolean showPin) {
        if (lat != null && lon != null) {
            this.myLocationPoint = new GeoPoint(lat, lon);
            this.showMyLocationPin = showPin;
        } else {
            this.myLocationPoint = null;
            this.showMyLocationPin = false;
        }
    }

    public void setShowMyLocationPin(boolean showPin) {
        this.showMyLocationPin = showPin && this.myLocationPoint != null;
    }

    @Override
    public void draw(Canvas canvas, MapView mapView, boolean shadow) {
        if (shadow || mapView == null || mapView.getWidth() <= 0 || mapView.getHeight() <= 0) {
            return;
        }

        Projection projection = mapView.getProjection();
        IGeoPoint center = mapView.getMapCenter();
        List<StationPoint> nearbyStations = StationCoordinates.findNearestZoneStations(
                center.getLatitude(),
                center.getLongitude(),
                MAX_VORONOI_SEEDS,
                selectedStationName
        );
        if (nearbyStations.isEmpty()) {
            return;
        }

        float width = mapView.getWidth();
        float height = mapView.getHeight();
        float margin = 24f * density;

        List<Point2D> screenSeeds = new ArrayList<>(nearbyStations.size());
        for (StationPoint st : nearbyStations) {
            projection.toPixels(new GeoPoint(st.lat, st.lon), reusablePixel);
            screenSeeds.add(new Point2D(reusablePixel.x, reusablePixel.y));
        }

        int selectedIndex = -1;
        List<Point2D> selectedPoly = null;

        // 1. 관측소별 보로노이 분할 영역에 등급 색상 필터 및 경계선 렌더링
        for (int i = 0; i < nearbyStations.size(); i++) {
            StationPoint st = nearbyStations.get(i);
            List<Point2D> cell = StationCoordinates.computeVoronoiCell(
                    screenSeeds, i, -margin, -margin, width + margin, height + margin
            );
            if (cell.size() < 3) {
                continue;
            }

            boolean isSelected = st.stationName.equals(selectedStationName);
            if (isSelected) {
                selectedIndex = i;
                selectedPoly = cell;
            }

            buildPath(reusablePath, cell);
            fillPaint.setColor(resolveZoneFillColor(st.stationName, isSelected));
            canvas.drawPath(reusablePath, fillPaint);
            canvas.drawPath(reusablePath, borderPaint);
        }

        // 선택된 관측소 경계선을 최상단에 한 번 더 선명하게 강조
        if (selectedIndex >= 0 && selectedPoly != null) {
            buildPath(reusablePath, selectedPoly);
            canvas.drawPath(reusablePath, selectedBorderPaint);
        }

        // 2. 내 위치 핀이 표시될 영역을 먼저 예약해 관측소 라벨이 핀을 가리지 않도록 방지
        List<RectF> placedLabelRects = new ArrayList<>();
        Float pinScreenX = null;
        Float pinScreenY = null;
        if (showMyLocationPin && myLocationPoint != null) {
            projection.toPixels(myLocationPoint, reusablePixel);
            pinScreenX = (float) reusablePixel.x;
            pinScreenY = (float) reusablePixel.y;
            placedLabelRects.add(new RectF(
                    pinScreenX - 30f * density,
                    pinScreenY - 56f * density,
                    pinScreenX + 30f * density,
                    pinScreenY + 10f * density
            ));
        }

        // 3. 화면 내에 위치한 관측소 라벨(이름 + CAI 수치) 표시 (겹침 방지)
        if (selectedIndex >= 0) {
            Point2D selectedPos = screenSeeds.get(selectedIndex);
            // 내 위치 핀과 선택된 관측소 라벨이 겹칠 경우 라벨을 핀 아래로 살짝 내려 둘 다 선명하게 표시
            if (pinScreenX != null && pinScreenY != null
                    && Math.abs(selectedPos.x - pinScreenX) < 42f * density
                    && Math.abs(selectedPos.y - pinScreenY) < 42f * density) {
                selectedPos = new Point2D(pinScreenX, pinScreenY + 24f * density);
            }
            drawStationLabelIfVisible(
                    canvas,
                    nearbyStations.get(selectedIndex),
                    selectedPos,
                    true,
                    width,
                    height,
                    placedLabelRects
            );
        }
        for (int i = 0; i < nearbyStations.size(); i++) {
            if (i == selectedIndex) {
                continue;
            }
            drawStationLabelIfVisible(
                    canvas,
                    nearbyStations.get(i),
                    screenSeeds.get(i),
                    false,
                    width,
                    height,
                    placedLabelRects
            );
        }

        // 4. 내 위치를 보고 있는 경우에만 내 위치 핀 표시 (다른 위치 선택 시 미표시)
        if (pinScreenX != null && pinScreenY != null) {
            drawMyLocationPin(canvas, pinScreenX, pinScreenY);
        }
    }

    @Override
    public boolean onSingleTapConfirmed(MotionEvent e, MapView mapView) {
        return false;
    }

    private void buildPath(Path path, List<Point2D> points) {
        path.reset();
        Point2D first = points.get(0);
        path.moveTo(first.x, first.y);
        for (int i = 1; i < points.size(); i++) {
            Point2D p = points.get(i);
            path.lineTo(p.x, p.y);
        }
        path.close();
    }

    private int resolveZoneFillColor(String stationName, boolean isSelected) {
        StationAirState state = stationAirMap.get(stationName);
        if (state == null || state.khaiGrade == null) {
            return isSelected ? Color.argb(66, 0, 104, 183) : Color.argb(34, 100, 116, 139);
        }
        AirQualityTheme theme = AirQualityTheme.fromGrade(state.khaiGrade);
        int baseColor = theme.getPrimaryColor(context);
        int alpha;
        if ("3".equals(state.khaiGrade)) {
            alpha = isSelected ? 84 : 58;
        } else if ("4".equals(state.khaiGrade)) {
            alpha = isSelected ? 80 : 54;
        } else {
            alpha = isSelected ? 76 : 50;
        }
        return Color.argb(alpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor));
    }

    private int resolveGradeDotColor(String stationName) {
        StationAirState state = stationAirMap.get(stationName);
        if (state == null || state.khaiGrade == null) {
            return ContextCompat.getColor(context, R.color.text_secondary);
        }
        return AirQualityTheme.fromGrade(state.khaiGrade).getPrimaryColor(context);
    }

    private void drawStationLabelIfVisible(
            Canvas canvas,
            StationPoint station,
            Point2D screenPos,
            boolean isSelected,
            float width,
            float height,
            List<RectF> placedRects
    ) {
        float padEdge = 16f * density;
        if (screenPos.x < padEdge || screenPos.x > width - padEdge
                || screenPos.y < padEdge || screenPos.y > height - padEdge) {
            return;
        }

        StationAirState state = stationAirMap.get(station.stationName);
        String label = (state != null && state.khaiValue != null)
                ? station.stationName + " " + state.khaiValue
                : station.stationName;

        float dotRadius = 3.2f * density;
        float padH = 7f * density;
        float padV = 4f * density;
        float gap = 5f * density;
        float textWidth = labelTextPaint.measureText(label);
        Paint.FontMetrics fm = labelTextPaint.getFontMetrics();
        float textHeight = fm.descent - fm.ascent;

        float pillW = padH + dotRadius * 2f + gap + textWidth + padH;
        float pillH = textHeight + padV * 2f;

        RectF rect = new RectF(
                screenPos.x - pillW * 0.5f,
                screenPos.y - pillH * 0.5f,
                screenPos.x + pillW * 0.5f,
                screenPos.y + pillH * 0.5f
        );

        float collisionMargin = 4f * density;
        for (RectF existing : placedRects) {
            if (rect.left - collisionMargin < existing.right
                    && rect.right + collisionMargin > existing.left
                    && rect.top - collisionMargin < existing.bottom
                    && rect.bottom + collisionMargin > existing.top) {
                return;
            }
        }
        placedRects.add(rect);

        float corner = pillH * 0.5f;
        if (isSelected) {
            labelBgPaint.setColor(ContextCompat.getColor(context, R.color.navy_primary));
            labelTextPaint.setColor(Color.WHITE);
        } else {
            labelBgPaint.setColor(Color.argb(232, 255, 255, 255));
            labelTextPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        }

        canvas.drawRoundRect(rect, corner, corner, labelBgPaint);
        if (!isSelected) {
            canvas.drawRoundRect(rect, corner, corner, labelBorderPaint);
        }

        dotPaint.setColor(resolveGradeDotColor(station.stationName));
        float dotCx = rect.left + padH + dotRadius;
        float dotCy = rect.centerY();
        canvas.drawCircle(dotCx, dotCy, dotRadius, dotPaint);

        float textX = dotCx + dotRadius + gap;
        float textY = rect.centerY() - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, textX, textY, labelTextPaint);
    }

    private void drawMyLocationPin(Canvas canvas, float tipX, float tipY) {
        // 반투명 위치 반경 원
        canvas.drawCircle(tipX, tipY, 18f * density, pinHaloPaint);

        // 바닥 그림자 타원
        canvas.drawOval(
                new RectF(
                        tipX - 7f * density,
                        tipY - 2.5f * density,
                        tipX + 7f * density,
                        tipY + 2.5f * density
                ),
                pinShadowPaint
        );

        // 물방울 핀 본체 (하단 끝점이 정확히 tipX, tipY에 닿도록)
        float headRadius = 10.5f * density;
        float headCy = tipY - 20f * density;

        Path pinPath = new Path();
        pinPath.moveTo(tipX, tipY);
        pinPath.cubicTo(
                tipX - 3f * density, tipY - 7f * density,
                tipX - headRadius, headCy + 5f * density,
                tipX - headRadius, headCy
        );
        pinPath.arcTo(
                new RectF(tipX - headRadius, headCy - headRadius, tipX + headRadius, headCy + headRadius),
                180f,
                180f,
                false
        );
        pinPath.cubicTo(
                tipX + headRadius, headCy + 5f * density,
                tipX + 3f * density, tipY - 7f * density,
                tipX, tipY
        );
        pinPath.close();

        canvas.drawPath(pinPath, pinBodyPaint);
        canvas.drawCircle(tipX, headCy, 5.2f * density, pinRingPaint);
        canvas.drawCircle(tipX, headCy, 3.0f * density, pinCorePaint);

        // 핀 상단 "내 위치" 배지
        String tag = "내 위치";
        float textW = pinLabelTextPaint.measureText(tag);
        Paint.FontMetrics fm = pinLabelTextPaint.getFontMetrics();
        float textH = fm.descent - fm.ascent;
        float tagW = textW + 14f * density;
        float tagH = textH + 6f * density;
        float tagBottom = headCy - headRadius - 4f * density;
        RectF tagRect = new RectF(
                tipX - tagW * 0.5f,
                tagBottom - tagH,
                tipX + tagW * 0.5f,
                tagBottom
        );
        canvas.drawRoundRect(tagRect, tagH * 0.5f, tagH * 0.5f, pinLabelBgPaint);
        float baseline = tagRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(tag, tipX, baseline, pinLabelTextPaint);
    }
}

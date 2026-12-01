package com.example.aircoachapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.aircoachapp.model.ActivityLogResponse;
import com.example.aircoachapp.model.AirQualityResponse;
import com.example.aircoachapp.model.CoachingRequest;
import com.example.aircoachapp.model.CoachingResponse;
import com.example.aircoachapp.model.ErrorResponse;
import com.example.aircoachapp.model.FavoriteLocationResponse;
import com.example.aircoachapp.model.NearbyStationResponse;
import com.example.aircoachapp.model.UserResponse;
import com.example.aircoachapp.network.AirCoachApiService;
import com.example.aircoachapp.network.RetrofitClient;
import com.example.aircoachapp.network.TmCoordinateConverter;
import com.example.aircoachapp.ui.AirKoreaStations;
import com.example.aircoachapp.ui.AirQualityTheme;
import com.example.aircoachapp.ui.HangulComposer;
import com.example.aircoachapp.ui.StationCoordinates;
import com.example.aircoachapp.ui.StationZoneMapOverlay;
import com.example.aircoachapp.ui.UiModels.DiagnosisReport;
import com.example.aircoachapp.ui.UiModels.FavoriteItem;
import com.example.aircoachapp.ui.UiModels.StationAirState;
import com.example.aircoachapp.ui.UserSessionManager;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * AIrCoach 메인 화면 컨트롤러 (UI + Spring Boot REST API 연동).
 * - 이메일 단일 입력 로그인/로그아웃 및 유저별 마지막 선택 측정소 우선순위 관리
 * - 백엔드 미연결/부분 미구현 시에도 화면이 멈추지 않도록 기본 상태 유지 및 에러 안내(Toast) 처리
 */
public class MainActivity extends AppCompatActivity {

    private static final String DEFAULT_STATION = "종로구";
    private static final long MAX_USER_SCAN_ID = 100L;
    private static final int MAX_CONSECUTIVE_SCAN_MISSES = 5;
    private static final int MAX_DEEP_SCAN_CONSECUTIVE_MISSES = 20;
    private static final long GPS_CURRENT_LOCATION_TIMEOUT_MS = 5000L;
    private static final long SPLASH_DISPLAY_DURATION_MS = 1500L;
    private static final long SPLASH_FADE_OUT_DURATION_MS = 350L;
    private static final long MAP_STATION_CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final int MAP_PREFETCH_STATION_COUNT = 5;
    private static final double DEFAULT_MAP_ZOOM = 13.7;

    private static final int TAB_DASHBOARD = 0;
    private static final int TAB_DIAGNOSIS = 1;
    private static final int TAB_RECORDS = 2;

    // Network & Session
    private AirCoachApiService apiService;
    private UserSessionManager sessionManager;

    // Root & Screen Containers
    private LinearLayout rootLayout;
    private View viewSplashOverlay;
    private View splashBrandContainer;
    private View splashFooterContainer;
    private View viewDashboard;
    private View viewDiagnosisInput;
    private View viewDiagnosisReport;
    private View viewFavorites;
    private View viewFeedbackSettings;

    // Bottom Navigation Tabs
    private TextView tabAirQuality;
    private TextView tabAiDiagnosis;
    private TextView tabRecords;

    // Screen 1: Dashboard Views
    private View btnDashboardProfile;
    private ImageView ivDashboardProfileIcon;
    private TextView tvDashboardUserName;
    private TextView tvDashboardStation;
    private ImageButton btnRefreshAirQuality;
    private LinearLayout cardHeroCai;
    private TextView tvHeroCaiLabel;
    private TextView tvHeroCaiValue;
    private TextView tvHeroCaiComment;
    private TextView tvPm10Value;
    private TextView tvPm25Value;
    private TextView tvO3Value;
    private TextView tvFourthCardLabel;
    private TextView tvFourthCardValue;
    private TextView btnMapMyLocation;
    private MapView mapAirQuality;
    private StationZoneMapOverlay stationZoneMapOverlay;

    // Screen 2-A: AI Diagnosis Input Views
    private TextView btnActivityRunning;
    private TextView btnActivityWalking;
    private TextView btnActivityCycling;
    private TextView btnActivityHiking;
    private TextView pillSensitiveToggle;
    private ImageView ivHighIntensityCheck;
    private TextView btnRunAiDiagnosis;

    // Screen 2-B: AI Diagnosis Report Views
    private LinearLayout cardDecisionBanner;
    private TextView tvReportVerdictHeadline;
    private TextView tvReportVerdictSub;
    private TextView tvActionGuideTitle;
    private TextView tvActionGuideBody;

    // Screen 3-A: Favorites Views
    private TextView tvFavoritesEmpty;
    private TextView tvFavoritesDeleteHint;
    private LinearLayout llFavoritesContainer;

    // Screen 3-B: My Records Views
    private LinearLayout sectionPendingFeedback;
    private TextView tvFeedbackActivitySummary;
    private RatingBar ratingBarFeeling;
    private TextView tvRatingScore;
    private TextView tvActivityLogCount;
    private TextView tvActivityLogsEmpty;
    private LinearLayout llActivityLogsContainer;

    // Account & Settings Dialog active toggle refs (cleared on dismiss)
    private TextView activeDialogAlertWorseToggle;
    private TextView activeDialogGpsAutoToggle;
    private TextView activeDialogDefaultStationView;

    // UI & Domain State
    private int currentTab = TAB_DASHBOARD;
    private boolean showingDiagnosisReport = false;
    private boolean showingFeedbackSubTab = false;

    private StationAirState currentAirState;
    private int demoGradeIndex = 0;

    private Long currentUserId = null;
    private String currentUserEmail = null;
    private String currentUserNickname = null;
    private String selectedActivityType = "러닝";
    private boolean isSensitiveGroup = false;
    private boolean isHighIntensity = true;

    private boolean isAlertWorseEnabled = true;
    private boolean isGpsAutoEnabled = true;
    private boolean hasRequestedStartupLocationPermission = false;
    private boolean pendingLocationFeedbackToast = false;
    private boolean splashOverlayVisible = false;
    private boolean deferredLocationPermissionAfterSplash = false;
    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private Runnable splashDismissRunnable;

    private CoachingResponse.CoachingData latestCoachingData;
    private Long latestSavedLogId = null;
    private boolean hasPendingFeedbackInput = false;
    private boolean diagnosisLogSavedForCurrentReport = false;

    private final List<FavoriteItem> favoriteItems = new ArrayList<>();
    private final List<ActivityLogResponse.ActivityLogData> activityLogs = new ArrayList<>();
    private String selectedStationName = DEFAULT_STATION;

    private final Map<String, StationAirState> stationAirCache = new HashMap<>();
    private final Map<String, Long> stationAirFetchedAt = new HashMap<>();
    private final Set<String> inFlightMapStationRequests = new HashSet<>();
    private final Queue<String> mapStationFetchQueue = new ArrayDeque<>();
    private boolean isFetchingMapStationQueue = false;
    private Double myLocationLat = null;
    private Double myLocationLon = null;
    private boolean isShowingMyLocation = false;

    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureOsmdroid();
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        apiService = RetrofitClient.getApiService();
        sessionManager = new UserSessionManager(this);
        registerLocationPermissionLauncher();

        rootLayout = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupSplashOverlay(savedInstanceState == null);
        restoreSessionState();
        initInitialState();
        setupDashboardMap();
        setupBottomNavigation();
        setupDashboardListeners();
        setupDiagnosisListeners();
        setupRecordsListeners();

        // 초기 화면 즉시 렌더링 후 백엔드 데이터 비동기 동기화
        updateDashboardUserUi();
        renderDashboard(currentAirState, false);
        focusMapOnStation(selectedStationName, false);
        updateActivitySelectionUi();
        updatePillToggleUi(pillSensitiveToggle, isSensitiveGroup, R.color.grade_moderate);
        updateHighIntensityUi();
        renderFavoriteList();
        updatePendingFeedbackVisibility();
        renderActivityLogList();
        showTab(TAB_DASHBOARD);

        loadInitialBackendData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapAirQuality != null) {
            mapAirQuality.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapAirQuality != null) {
            mapAirQuality.onPause();
        }
    }

    private void configureOsmdroid() {
        IConfigurationProvider osmConfig = Configuration.getInstance();
        // OpenStreetMap 정책 준수: com.example.* 대신 고유 앱 식별 User-Agent 지정
        osmConfig.setUserAgentValue("AIrCoachMobile/1.0 (+https://aircoach.kr)");
        File osmBase = new File(getCacheDir(), "osmdroid");
        osmConfig.setOsmdroidBasePath(osmBase);
        osmConfig.setOsmdroidTileCache(new File(osmBase, "tiles"));
    }

    private void setupDashboardMap() {
        if (mapAirQuality == null) {
            return;
        }
        // API 키 불필요 · 한국어 도로/지명이 선명한 OpenStreetMap 표준 타일 (새 캐시명으로 기존 차단/에러 타일 배제)
        XYTileSource osmKoreanSource = new XYTileSource(
                "AirCoachOsmMap",
                0,
                19,
                256,
                ".png",
                new String[]{"https://tile.openstreetmap.org/"},
                "© OpenStreetMap contributors"
        );
        mapAirQuality.setTileSource(osmKoreanSource);
        mapAirQuality.setMultiTouchControls(false);
        mapAirQuality.setHorizontalMapRepetitionEnabled(false);
        mapAirQuality.setVerticalMapRepetitionEnabled(false);
        mapAirQuality.setClickable(false);
        mapAirQuality.setFocusable(false);
        mapAirQuality.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        mapAirQuality.setMinZoomLevel(13.0);
        mapAirQuality.setMaxZoomLevel(15.5);
        mapAirQuality.getController().setZoom(DEFAULT_MAP_ZOOM);

        stationZoneMapOverlay = new StationZoneMapOverlay(this, null);
        mapAirQuality.getOverlays().add(stationZoneMapOverlay);
    }

    private void updateMapFocus(double lat, double lon, boolean showMyPin, boolean animate) {
        if (mapAirQuality == null || stationZoneMapOverlay == null) {
            return;
        }
        stationZoneMapOverlay.setSelectedStationName(selectedStationName);
        if (showMyPin) {
            stationZoneMapOverlay.setMyLocation(lat, lon, true);
        } else {
            stationZoneMapOverlay.setShowMyLocationPin(false);
        }

        GeoPoint target = new GeoPoint(lat, lon);
        if (animate) {
            mapAirQuality.getController().animateTo(target, DEFAULT_MAP_ZOOM, 450L);
        } else {
            mapAirQuality.getController().setZoom(DEFAULT_MAP_ZOOM);
            mapAirQuality.getController().setCenter(target);
        }
        mapAirQuality.invalidate();
        prefetchNearbyStationsForMap(lat, lon);
    }

    private void focusMapOnStation(String stationName, boolean animate) {
        StationCoordinates.StationPoint point = StationCoordinates.findByName(stationName);
        if (point == null) {
            point = StationCoordinates.findByName(DEFAULT_STATION);
        }
        if (point != null) {
            updateMapFocus(point.lat, point.lon, false, animate);
        }
    }

    private void cacheAndPaintStationOnMap(StationAirState state) {
        if (state == null || TextUtils.isEmpty(state.stationName)) {
            return;
        }
        stationAirCache.put(state.stationName, state);
        stationAirFetchedAt.put(state.stationName, System.currentTimeMillis());
        if (stationZoneMapOverlay != null) {
            stationZoneMapOverlay.setStationAirState(state.stationName, state);
            stationZoneMapOverlay.setSelectedStationName(selectedStationName);
        }
        if (mapAirQuality != null) {
            mapAirQuality.invalidate();
        }
    }

    private void prefetchNearbyStationsForMap(double centerLat, double centerLon) {
        List<StationCoordinates.StationPoint> neighbors = StationCoordinates.findNearestZoneStations(
                centerLat, centerLon, MAP_PREFETCH_STATION_COUNT, selectedStationName
        );
        mapStationFetchQueue.clear();
        long now = System.currentTimeMillis();
        for (StationCoordinates.StationPoint neighbor : neighbors) {
            String name = neighbor.stationName;
            if (TextUtils.isEmpty(name)) {
                continue;
            }
            Long fetchedAt = stationAirFetchedAt.get(name);
            boolean fresh = fetchedAt != null && (now - fetchedAt) < MAP_STATION_CACHE_TTL_MS;
            if (fresh || inFlightMapStationRequests.contains(name) || mapStationFetchQueue.contains(name)) {
                continue;
            }
            mapStationFetchQueue.offer(name);
        }
        fetchNextQueuedMapStation();
    }

    /**
     * 주변 관측소 대기질을 한 번에 몰아 부르지 않고 1개씩 순차 로딩합니다.
     */
    private void fetchNextQueuedMapStation() {
        if (isFetchingMapStationQueue) {
            return;
        }
        String nextStation = mapStationFetchQueue.poll();
        while (nextStation != null) {
            Long fetchedAt = stationAirFetchedAt.get(nextStation);
            boolean fresh = fetchedAt != null
                    && (System.currentTimeMillis() - fetchedAt) < MAP_STATION_CACHE_TTL_MS;
            if (!fresh && !inFlightMapStationRequests.contains(nextStation)) {
                break;
            }
            nextStation = mapStationFetchQueue.poll();
        }
        if (nextStation == null) {
            return;
        }

        final String targetStation = nextStation;
        isFetchingMapStationQueue = true;
        inFlightMapStationRequests.add(targetStation);
        apiService.getRealtimeAirQuality(targetStation).enqueue(new Callback<AirQualityResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<AirQualityResponse> call,
                    @NonNull Response<AirQualityResponse> response
            ) {
                inFlightMapStationRequests.remove(targetStation);
                isFetchingMapStationQueue = false;
                if (response.isSuccessful() && response.body() != null && response.body().airQuality != null) {
                    StationAirState state = mapAirQualityData(response.body().airQuality);
                    cacheAndPaintStationOnMap(state);
                    syncFavoriteItemAirQuality(state);
                }
                fetchNextQueuedMapStation();
            }

            @Override
            public void onFailure(@NonNull Call<AirQualityResponse> call, @NonNull Throwable t) {
                inFlightMapStationRequests.remove(targetStation);
                isFetchingMapStationQueue = false;
                fetchNextQueuedMapStation();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (splashDismissRunnable != null) {
            splashHandler.removeCallbacks(splashDismissRunnable);
            splashDismissRunnable = null;
        }
    }

    private void setupSplashOverlay(boolean showSplash) {
        if (viewSplashOverlay == null) {
            return;
        }
        if (!showSplash) {
            splashOverlayVisible = false;
            viewSplashOverlay.setVisibility(View.GONE);
            setLightStatusBarIcons(true);
            return;
        }

        splashOverlayVisible = true;
        viewSplashOverlay.setVisibility(View.VISIBLE);
        viewSplashOverlay.setAlpha(1f);
        setLightStatusBarIcons(false);

        if (splashFooterContainer != null) {
            final int baseBottomPadding = splashFooterContainer.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(viewSplashOverlay, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                splashFooterContainer.setPadding(
                        splashFooterContainer.getPaddingLeft(),
                        splashFooterContainer.getPaddingTop(),
                        splashFooterContainer.getPaddingRight(),
                        baseBottomPadding + systemBars.bottom
                );
                return insets;
            });
        }

        if (splashBrandContainer != null) {
            splashBrandContainer.setAlpha(0f);
            splashBrandContainer.setTranslationY(24f);
            splashBrandContainer.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(420L)
                    .start();
        }

        splashDismissRunnable = this::dismissSplashOverlay;
        splashHandler.postDelayed(splashDismissRunnable, SPLASH_DISPLAY_DURATION_MS);
    }

    private void dismissSplashOverlay() {
        if (!splashOverlayVisible || viewSplashOverlay == null) {
            return;
        }
        splashOverlayVisible = false;
        setLightStatusBarIcons(true);
        viewSplashOverlay.animate()
                .alpha(0f)
                .setDuration(SPLASH_FADE_OUT_DURATION_MS)
                .withEndAction(() -> {
                    viewSplashOverlay.setVisibility(View.GONE);
                    if (deferredLocationPermissionAfterSplash) {
                        deferredLocationPermissionAfterSplash = false;
                        loadDefaultLocationAirQuality(false, true);
                    }
                })
                .start();
    }

    private void setLightStatusBarIcons(boolean darkIconsOnLightBg) {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(darkIconsOnLightBg);
        }
    }

    private void registerLocationPermissionLauncher() {
        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    boolean showToast = pendingLocationFeedbackToast;
                    pendingLocationFeedbackToast = false;
                    Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                    Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                    if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                        isGpsAutoEnabled = true;
                        sessionManager.updateGpsAutoEnabled(true);
                        if (activeDialogGpsAutoToggle != null) {
                            updatePillToggleUi(activeDialogGpsAutoToggle, true, R.color.grade_good);
                        }
                        updateActiveDialogDefaultStationText();
                        fetchNearbyStationAndAirQuality(showToast);
                    } else {
                        isGpsAutoEnabled = false;
                        sessionManager.updateGpsAutoEnabled(false);
                        if (activeDialogGpsAutoToggle != null) {
                            updatePillToggleUi(activeDialogGpsAutoToggle, false, R.color.grade_good);
                        }
                        updateActiveDialogDefaultStationText();
                        Toast.makeText(this, "위치 권한이 없어 기본 측정소(" + selectedStationName + ")로 조회합니다.", Toast.LENGTH_SHORT).show();
                        fetchRealtimeAirQuality(selectedStationName, false);
                    }
                }
        );
    }

    private void bindViews() {
        viewSplashOverlay = findViewById(R.id.viewSplashOverlay);
        splashBrandContainer = findViewById(R.id.splashBrandContainer);
        splashFooterContainer = findViewById(R.id.splashFooterContainer);

        viewDashboard = findViewById(R.id.viewDashboard);
        viewDiagnosisInput = findViewById(R.id.viewDiagnosisInput);
        viewDiagnosisReport = findViewById(R.id.viewDiagnosisReport);
        viewFavorites = findViewById(R.id.viewFavorites);
        viewFeedbackSettings = findViewById(R.id.viewFeedbackSettings);

        tabAirQuality = findViewById(R.id.tabAirQuality);
        tabAiDiagnosis = findViewById(R.id.tabAiDiagnosis);
        tabRecords = findViewById(R.id.tabRecords);

        // Screen 1
        btnDashboardProfile = findViewById(R.id.btnDashboardProfile);
        ivDashboardProfileIcon = findViewById(R.id.ivDashboardProfileIcon);
        tvDashboardUserName = findViewById(R.id.tvDashboardUserName);
        tvDashboardStation = findViewById(R.id.tvDashboardStation);
        btnRefreshAirQuality = findViewById(R.id.btnRefreshAirQuality);
        cardHeroCai = findViewById(R.id.cardHeroCai);
        tvHeroCaiLabel = findViewById(R.id.tvHeroCaiLabel);
        tvHeroCaiValue = findViewById(R.id.tvHeroCaiValue);
        tvHeroCaiComment = findViewById(R.id.tvHeroCaiComment);
        tvPm10Value = findViewById(R.id.tvPm10Value);
        tvPm25Value = findViewById(R.id.tvPm25Value);
        tvO3Value = findViewById(R.id.tvO3Value);
        tvFourthCardLabel = findViewById(R.id.tvFourthCardLabel);
        tvFourthCardValue = findViewById(R.id.tvFourthCardValue);
        btnMapMyLocation = findViewById(R.id.btnMapMyLocation);
        mapAirQuality = findViewById(R.id.mapAirQuality);

        // Screen 2-A
        btnActivityRunning = findViewById(R.id.btnActivityRunning);
        btnActivityWalking = findViewById(R.id.btnActivityWalking);
        btnActivityCycling = findViewById(R.id.btnActivityCycling);
        btnActivityHiking = findViewById(R.id.btnActivityHiking);
        pillSensitiveToggle = findViewById(R.id.pillSensitiveToggle);
        ivHighIntensityCheck = findViewById(R.id.ivHighIntensityCheck);
        btnRunAiDiagnosis = findViewById(R.id.btnRunAiDiagnosis);

        // Screen 2-B
        cardDecisionBanner = findViewById(R.id.cardDecisionBanner);
        tvReportVerdictHeadline = findViewById(R.id.tvReportVerdictHeadline);
        tvReportVerdictSub = findViewById(R.id.tvReportVerdictSub);
        tvActionGuideTitle = findViewById(R.id.tvActionGuideTitle);
        tvActionGuideBody = findViewById(R.id.tvActionGuideBody);

        // Screen 3-A
        tvFavoritesEmpty = findViewById(R.id.tvFavoritesEmpty);
        tvFavoritesDeleteHint = findViewById(R.id.tvFavoritesDeleteHint);
        llFavoritesContainer = findViewById(R.id.llFavoritesContainer);

        // Screen 3-B
        sectionPendingFeedback = findViewById(R.id.sectionPendingFeedback);
        tvFeedbackActivitySummary = findViewById(R.id.tvFeedbackActivitySummary);
        ratingBarFeeling = findViewById(R.id.ratingBarFeeling);
        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvActivityLogCount = findViewById(R.id.tvActivityLogCount);
        tvActivityLogsEmpty = findViewById(R.id.tvActivityLogsEmpty);
        llActivityLogsContainer = findViewById(R.id.llActivityLogsContainer);
    }

    private boolean isLoggedIn() {
        return currentUserId != null && currentUserId > 0L && !TextUtils.isEmpty(currentUserEmail);
    }

    private void restoreSessionState() {
        if (sessionManager.isLoggedIn()) {
            currentUserId = sessionManager.getUserId();
            currentUserEmail = sessionManager.getEmail();
            currentUserNickname = sessionManager.getNickname();
            applySensitivityGroupState(sessionManager.getSensitivityGroup());
            isAlertWorseEnabled = sessionManager.isAlertEnabled();
            isGpsAutoEnabled = sessionManager.isGpsAutoEnabled();
            String savedStation = sessionManager.getUserPreferredStation(currentUserEmail, currentUserId);
            selectedStationName = !TextUtils.isEmpty(savedStation) ? savedStation : DEFAULT_STATION;
        } else {
            currentUserId = null;
            currentUserEmail = null;
            currentUserNickname = null;
            isSensitiveGroup = false;
            isHighIntensity = true;
            isAlertWorseEnabled = sessionManager.isAlertEnabled();
            isGpsAutoEnabled = sessionManager.isGpsAutoEnabled();
            selectedStationName = DEFAULT_STATION;
        }
    }

    private void initInitialState() {
        favoriteItems.clear();
        activityLogs.clear();
        currentAirState = createDefaultAirState(selectedStationName);
        tvFeedbackActivitySummary.setText(selectedActivityType + " 60분 · " + selectedStationName);
    }

    private StationAirState createDefaultAirState(String stationName) {
        String station = !TextUtils.isEmpty(stationName) ? stationName : DEFAULT_STATION;
        return new StationAirState(
                station, 18, 7, 0.024, "-", 47, "1", "야외 러닝 최적 환경"
        );
    }

    private void updateDashboardUserUi() {
        if (tvDashboardUserName == null) {
            return;
        }
        if (isLoggedIn()) {
            String displayName = !TextUtils.isEmpty(currentUserNickname)
                    ? currentUserNickname
                    : UserSessionManager.deriveDefaultNickname(currentUserEmail);
            tvDashboardUserName.setText(displayName);
        } else {
            tvDashboardUserName.setText(R.string.label_login);
        }
    }

    private void loadInitialBackendData() {
        if (isLoggedIn()) {
            fetchUserProfile();
            fetchFavorites();
            fetchActivityLogs();
        }
        loadDefaultLocationAirQuality(false, true);
    }

    /**
     * 기본 위치 정책에 따라 대기질을 조회합니다.
     * - GPS 자동 갱신 ON(기본값/신규/비로그인): 현재 위치 근접 측정소 우선 조회 (권한 미허용 시 최초 1회 권한 요청)
     * - GPS 자동 갱신 OFF(유저가 즐겨찾기 측정소를 직접 선택한 경우 등): 유저별 마지막 선택 측정소 조회
     */
    private void loadDefaultLocationAirQuality(boolean showFeedbackToast, boolean allowPermissionPrompt) {
        if (isGpsAutoEnabled) {
            if (hasLocationPermission()) {
                fetchNearbyStationAndAirQuality(showFeedbackToast);
                return;
            }
            if (allowPermissionPrompt && !hasRequestedStartupLocationPermission) {
                if (splashOverlayVisible) {
                    deferredLocationPermissionAfterSplash = true;
                    fetchRealtimeAirQuality(selectedStationName, false);
                    return;
                }
                hasRequestedStartupLocationPermission = true;
                pendingLocationFeedbackToast = showFeedbackToast;
                locationPermissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
                return;
            }
        }
        isShowingMyLocation = false;
        focusMapOnStation(selectedStationName, false);
        fetchRealtimeAirQuality(selectedStationName, showFeedbackToast);
    }

    // ==================== Listeners ====================

    private void setupBottomNavigation() {
        tabAirQuality.setOnClickListener(v -> showTab(TAB_DASHBOARD));
        tabAiDiagnosis.setOnClickListener(v -> showTab(TAB_DIAGNOSIS));
        tabRecords.setOnClickListener(v -> {
            showTab(TAB_RECORDS);
            if (isLoggedIn()) {
                if (showingFeedbackSubTab) {
                    fetchActivityLogs();
                } else {
                    fetchFavorites();
                }
            }
        });
    }

    private void setupDashboardListeners() {
        btnDashboardProfile.setOnClickListener(v -> showUserAccountDialog());

        // 새로고침 버튼: 실서버 실시간 대기질 조회 (GPS 자동 갱신 ON이면 근접 측정소 먼저 조회)
        btnRefreshAirQuality.setOnClickListener(v -> {
            if (isGpsAutoEnabled && hasLocationPermission()) {
                fetchNearbyStationAndAirQuality(true);
            } else {
                fetchRealtimeAirQuality(selectedStationName, true);
            }
        });

        // Hero 카드 길게 누르기: 오프라인에서도 4단계 다이내믹 테마 미리보기 가능
        cardHeroCai.setOnLongClickListener(v -> {
            demoGradeIndex = (demoGradeIndex + 1) % 4;
            currentAirState = createDemoStateForGrade(selectedStationName, demoGradeIndex);
            cacheAndPaintStationOnMap(currentAirState);
            renderDashboard(currentAirState, false);
            AirQualityTheme theme = AirQualityTheme.fromGrade(currentAirState.khaiGrade);
            Toast.makeText(this, theme.gradeLabel + " 테마 미리보기", Toast.LENGTH_SHORT).show();
            return true;
        });

        if (btnMapMyLocation != null) {
            btnMapMyLocation.setOnClickListener(v -> {
                if (hasLocationPermission()) {
                    isGpsAutoEnabled = true;
                    sessionManager.updateGpsAutoEnabled(true);
                    fetchNearbyStationAndAirQuality(true);
                } else {
                    pendingLocationFeedbackToast = true;
                    locationPermissionLauncher.launch(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    });
                }
            });
        }
    }

    private void setupDiagnosisListeners() {
        btnActivityRunning.setOnClickListener(v -> {
            selectedActivityType = "러닝";
            updateActivitySelectionUi();
        });
        btnActivityWalking.setOnClickListener(v -> {
            selectedActivityType = "산책";
            updateActivitySelectionUi();
        });
        btnActivityCycling.setOnClickListener(v -> {
            selectedActivityType = "자전거";
            updateActivitySelectionUi();
        });
        btnActivityHiking.setOnClickListener(v -> {
            selectedActivityType = "등산";
            updateActivitySelectionUi();
        });

        findViewById(R.id.rowSensitiveGroup).setOnClickListener(v -> {
            isSensitiveGroup = !isSensitiveGroup;
            updatePillToggleUi(pillSensitiveToggle, isSensitiveGroup, R.color.grade_moderate);
        });

        findViewById(R.id.rowHighIntensity).setOnClickListener(v -> {
            isHighIntensity = !isHighIntensity;
            updateHighIntensityUi();
        });

        btnRunAiDiagnosis.setOnClickListener(v -> requestAiCoachingFromServer());

        findViewById(R.id.btnBackToDiagnosisInput).setOnClickListener(v -> {
            showingDiagnosisReport = false;
            showTab(TAB_DIAGNOSIS);
        });

        findViewById(R.id.btnSaveDiagnosisLog).setOnClickListener(v -> saveCoachingLogAndOpenFeedback());
    }

    private void setupRecordsListeners() {
        findViewById(R.id.subTabFeedbackFromFav).setOnClickListener(v -> {
            showingFeedbackSubTab = true;
            showTab(TAB_RECORDS);
            if (isLoggedIn()) {
                fetchActivityLogs();
            }
        });
        findViewById(R.id.subTabFavoritesFromFeedback).setOnClickListener(v -> {
            showingFeedbackSubTab = false;
            showTab(TAB_RECORDS);
            if (isLoggedIn()) {
                fetchFavorites();
            }
        });

        findViewById(R.id.btnAddFavorite).setOnClickListener(v -> {
            if (!isLoggedIn()) {
                Toast.makeText(this, "로그인 후 즐겨찾기 지역을 추가할 수 있습니다.", Toast.LENGTH_SHORT).show();
                showUserAccountDialog();
                return;
            }
            showAddFavoriteDialog();
        });

        ratingBarFeeling.setOnRatingBarChangeListener((bar, rating, fromUser) ->
                tvRatingScore.setText(String.format(Locale.US, "%.1f", rating))
        );

        findViewById(R.id.btnSaveFeedback).setOnClickListener(v -> saveOrUpdateFeedbackRating());
    }

    // ==================== User Account, Email Login/Logout & Settings Dialog ====================

    private interface EmailLookupCallback {
        void onExistingUserFound(UserResponse.UserData user);

        void onNewEmailNeedsSignup(String normalizedEmail);

        void onError(String message);
    }

    private void showUserAccountDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_user_account, null);

        LinearLayout layoutLoggedOut = dialogView.findViewById(R.id.layoutAccountLoggedOut);
        EditText etLoginEmail = dialogView.findViewById(R.id.etLoginEmail);
        TextView tvLoginStatus = dialogView.findViewById(R.id.tvLoginStatus);
        TextView btnAccountLogin = dialogView.findViewById(R.id.btnAccountLogin);

        LinearLayout layoutLoggedIn = dialogView.findViewById(R.id.layoutAccountLoggedIn);
        TextView tvAccountNickname = dialogView.findViewById(R.id.tvAccountNickname);
        TextView tvAccountEmail = dialogView.findViewById(R.id.tvAccountEmail);
        TextView tvAccountDefaultStation = dialogView.findViewById(R.id.tvAccountDefaultStation);
        TextView btnAccountLogout = dialogView.findViewById(R.id.btnAccountLogout);

        View rowDialogAlertWorse = dialogView.findViewById(R.id.rowDialogAlertWorse);
        TextView pillDialogAlertWorseToggle = dialogView.findViewById(R.id.pillDialogAlertWorseToggle);
        View rowDialogGpsAuto = dialogView.findViewById(R.id.rowDialogGpsAuto);
        TextView pillDialogGpsAutoToggle = dialogView.findViewById(R.id.pillDialogGpsAutoToggle);

        activeDialogAlertWorseToggle = pillDialogAlertWorseToggle;
        activeDialogGpsAutoToggle = pillDialogGpsAutoToggle;
        activeDialogDefaultStationView = tvAccountDefaultStation;

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_account_title)
                .setView(dialogView)
                .setNegativeButton("닫기", null)
                .create();

        dialog.setOnDismissListener(d -> {
            activeDialogAlertWorseToggle = null;
            activeDialogGpsAutoToggle = null;
            activeDialogDefaultStationView = null;
        });

        Runnable refreshDialogUi = () -> {
            if (isLoggedIn()) {
                layoutLoggedOut.setVisibility(View.GONE);
                layoutLoggedIn.setVisibility(View.VISIBLE);
                String displayName = !TextUtils.isEmpty(currentUserNickname)
                        ? currentUserNickname
                        : UserSessionManager.deriveDefaultNickname(currentUserEmail);
                tvAccountNickname.setText(displayName);
                tvAccountEmail.setText(currentUserEmail);
                updateActiveDialogDefaultStationText();
            } else {
                layoutLoggedOut.setVisibility(View.VISIBLE);
                layoutLoggedIn.setVisibility(View.GONE);
                tvLoginStatus.setVisibility(View.GONE);
                btnAccountLogin.setEnabled(true);
                btnAccountLogin.setText(R.string.btn_login);
            }
            updatePillToggleUi(pillDialogAlertWorseToggle, isAlertWorseEnabled, R.color.grade_critical);
            updatePillToggleUi(pillDialogGpsAutoToggle, isGpsAutoEnabled, R.color.grade_good);
        };

        Runnable submitLogin = () -> {
            String rawEmail = etLoginEmail.getText() != null ? etLoginEmail.getText().toString() : "";
            String email = UserSessionManager.normalizeEmail(rawEmail);
            if (!UserSessionManager.isValidEmail(email)) {
                tvLoginStatus.setText(R.string.msg_invalid_email);
                tvLoginStatus.setVisibility(View.VISIBLE);
                return;
            }

            tvLoginStatus.setVisibility(View.GONE);
            btnAccountLogin.setEnabled(false);
            btnAccountLogin.setText(R.string.btn_logging_in);

            lookupEmailForLogin(email, new EmailLookupCallback() {
                @Override
                public void onExistingUserFound(UserResponse.UserData user) {
                    onUserLoggedIn(user, false);
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }

                @Override
                public void onNewEmailNeedsSignup(String normalizedEmail) {
                    if (!dialog.isShowing()) {
                        return;
                    }
                    btnAccountLogin.setEnabled(true);
                    btnAccountLogin.setText(R.string.btn_login);
                    showSignUpNicknameDialog(normalizedEmail, dialog);
                }

                @Override
                public void onError(String message) {
                    if (!dialog.isShowing()) {
                        return;
                    }
                    btnAccountLogin.setEnabled(true);
                    btnAccountLogin.setText(R.string.btn_login);
                    tvLoginStatus.setText(message);
                    tvLoginStatus.setVisibility(View.VISIBLE);
                }
            });
        };

        btnAccountLogin.setOnClickListener(v -> submitLogin.run());
        etLoginEmail.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitLogin.run();
                return true;
            }
            return false;
        });

        btnAccountLogout.setOnClickListener(v -> {
            performLogout();
            etLoginEmail.setText("");
            refreshDialogUi.run();
        });

        rowDialogAlertWorse.setOnClickListener(v -> {
            isAlertWorseEnabled = !isAlertWorseEnabled;
            sessionManager.updateAlertEnabled(isAlertWorseEnabled);
            updatePillToggleUi(pillDialogAlertWorseToggle, isAlertWorseEnabled, R.color.grade_critical);
            if (isLoggedIn()) {
                updateUserAlertSettingOnServer();
            } else {
                Toast.makeText(
                        this,
                        isAlertWorseEnabled ? "악화 경고 알림이 켜졌습니다." : "악화 경고 알림이 꺼졌습니다.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        rowDialogGpsAuto.setOnClickListener(v -> {
            if (!isGpsAutoEnabled) {
                if (hasLocationPermission()) {
                    isGpsAutoEnabled = true;
                    sessionManager.updateGpsAutoEnabled(true);
                    updatePillToggleUi(pillDialogGpsAutoToggle, true, R.color.grade_good);
                    updateActiveDialogDefaultStationText();
                    fetchNearbyStationAndAirQuality(true);
                } else {
                    pendingLocationFeedbackToast = true;
                    locationPermissionLauncher.launch(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    });
                }
            } else {
                isGpsAutoEnabled = false;
                sessionManager.updateGpsAutoEnabled(false);
                updatePillToggleUi(pillDialogGpsAutoToggle, false, R.color.grade_good);
                updateActiveDialogDefaultStationText();
                Toast.makeText(this, "GPS 자동 갱신이 꺼졌습니다.", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            refreshDialogUi.run();
        });

        dialog.show();
    }

    private void showSignUpNicknameDialog(String normalizedEmail, AlertDialog parentAccountDialog) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_signup_nickname, null);

        TextView tvEmailBadge = dialogView.findViewById(R.id.tvSignupEmailBadge);
        EditText etNickname = dialogView.findViewById(R.id.etSignupNickname);
        TextView tvStatus = dialogView.findViewById(R.id.tvSignupStatus);

        tvEmailBadge.setText(normalizedEmail);
        HangulComposer.attach(etNickname);

        AlertDialog signupDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_signup_nickname_title)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_signup_submit, null)
                .setNegativeButton("취소", null)
                .create();

        Runnable submitSignup = () -> {
            String rawNickname = etNickname.getText() != null ? etNickname.getText().toString() : "";
            String nickname = HangulComposer.compose(rawNickname).trim();
            if (!UserSessionManager.isValidNickname(nickname)) {
                tvStatus.setText(R.string.msg_invalid_nickname);
                tvStatus.setVisibility(View.VISIBLE);
                return;
            }

            tvStatus.setVisibility(View.GONE);
            Button btnSubmit = signupDialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (btnSubmit != null) {
                btnSubmit.setEnabled(false);
            }

            UserResponse.CreateRequest createRequest = new UserResponse.CreateRequest(
                    normalizedEmail,
                    nickname,
                    "GENERAL",
                    isAlertWorseEnabled
            );
            apiService.createUser(createRequest).enqueue(new Callback<UserResponse>() {
                @Override
                public void onResponse(
                        @NonNull Call<UserResponse> call,
                        @NonNull Response<UserResponse> response
                ) {
                    if (response.isSuccessful() && response.body() != null && response.body().user != null) {
                        onUserLoggedIn(response.body().user, true);
                        if (signupDialog.isShowing()) {
                            signupDialog.dismiss();
                        }
                        if (parentAccountDialog != null && parentAccountDialog.isShowing()) {
                            parentAccountDialog.dismiss();
                        }
                        return;
                    }

                    ErrorResponse error = RetrofitClient.parseErrorResponse(response);
                    if (UserSessionManager.isDuplicateEmailError(response.code(), error)) {
                        // 기존 스캔 범위를 벗어난 ID에 이미 가입된 계정이 있는 경우 심층 조회로 복구
                        scanExistingUserByEmail(
                                normalizedEmail,
                                1L,
                                0,
                                null,
                                MAX_DEEP_SCAN_CONSECUTIVE_MISSES,
                                true,
                                new EmailLookupCallback() {
                                    @Override
                                    public void onExistingUserFound(UserResponse.UserData user) {
                                        onUserLoggedIn(user, false);
                                        if (signupDialog.isShowing()) {
                                            signupDialog.dismiss();
                                        }
                                        if (parentAccountDialog != null && parentAccountDialog.isShowing()) {
                                            parentAccountDialog.dismiss();
                                        }
                                    }

                                    @Override
                                    public void onNewEmailNeedsSignup(String email) {
                                        showSignupError(signupDialog, tvStatus, RetrofitClient.extractErrorMessage(error, response.code()));
                                    }

                                    @Override
                                    public void onError(String message) {
                                        showSignupError(signupDialog, tvStatus, message);
                                    }
                                }
                        );
                    } else {
                        showSignupError(signupDialog, tvStatus, RetrofitClient.extractErrorMessage(error, response.code()));
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                    showSignupError(signupDialog, tvStatus, "서버에 연결할 수 없습니다: " + safeErrorText(t));
                }
            });
        };

        etNickname.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitSignup.run();
                return true;
            }
            return false;
        });

        signupDialog.setOnShowListener(d -> {
            if (signupDialog.getWindow() != null) {
                signupDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            Button btnSubmit = signupDialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (btnSubmit != null) {
                btnSubmit.setOnClickListener(v -> submitSignup.run());
            }
        });

        signupDialog.show();
    }

    private void showSignupError(AlertDialog signupDialog, TextView tvStatus, String message) {
        if (!signupDialog.isShowing()) {
            return;
        }
        Button btnSubmit = signupDialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (btnSubmit != null) {
            btnSubmit.setEnabled(true);
        }
        tvStatus.setText(message);
        tvStatus.setVisibility(View.VISIBLE);
    }

    private void updateActiveDialogDefaultStationText() {
        if (activeDialogDefaultStationView == null || !isLoggedIn()) {
            return;
        }
        if (isGpsAutoEnabled) {
            String stationLabel = !TextUtils.isEmpty(selectedStationName) ? selectedStationName : DEFAULT_STATION;
            activeDialogDefaultStationView.setText("기본 위치 · 현재 위치 (" + stationLabel + ")");
        } else {
            activeDialogDefaultStationView.setText("기본 측정소 · " + getEffectiveUserDefaultStation());
        }
    }

    private String getEffectiveUserDefaultStation() {
        if (isLoggedIn()) {
            String saved = sessionManager.getUserPreferredStation(currentUserEmail, currentUserId);
            if (!TextUtils.isEmpty(saved)) {
                return saved;
            }
        }
        return !TextUtils.isEmpty(selectedStationName) ? selectedStationName : DEFAULT_STATION;
    }

    private void lookupEmailForLogin(String normalizedEmail, EmailLookupCallback callback) {
        Long cachedId = sessionManager.getCachedUserId(normalizedEmail);
        if (cachedId != null) {
            apiService.getUser(cachedId).enqueue(new Callback<UserResponse>() {
                @Override
                public void onResponse(
                        @NonNull Call<UserResponse> call,
                        @NonNull Response<UserResponse> response
                ) {
                    if (response.isSuccessful() && response.body() != null && response.body().user != null) {
                        UserResponse.UserData user = response.body().user;
                        if (normalizedEmail.equals(UserSessionManager.normalizeEmail(user.email))) {
                            callback.onExistingUserFound(user);
                            return;
                        }
                    } else if (response.code() >= 500) {
                        callback.onError(RetrofitClient.parseErrorMessage(response));
                        return;
                    }
                    scanExistingUserByEmail(
                            normalizedEmail, 1L, 0, cachedId, MAX_CONSECUTIVE_SCAN_MISSES, false, callback
                    );
                }

                @Override
                public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                    callback.onError("서버에 연결할 수 없습니다: " + safeErrorText(t));
                }
            });
            return;
        }
        scanExistingUserByEmail(
                normalizedEmail, 1L, 0, null, MAX_CONSECUTIVE_SCAN_MISSES, false, callback
        );
    }

    private void scanExistingUserByEmail(
            String normalizedEmail,
            long nextUserId,
            int consecutiveMisses,
            Long skipUserId,
            int maxConsecutiveMisses,
            boolean expectExisting,
            EmailLookupCallback callback
    ) {
        if (nextUserId > MAX_USER_SCAN_ID || consecutiveMisses >= maxConsecutiveMisses) {
            if (expectExisting) {
                callback.onError("이미 등록된 이메일이지만 회원 정보를 찾지 못했습니다.");
            } else {
                callback.onNewEmailNeedsSignup(normalizedEmail);
            }
            return;
        }
        if (skipUserId != null && skipUserId == nextUserId) {
            scanExistingUserByEmail(
                    normalizedEmail, nextUserId + 1, consecutiveMisses, skipUserId,
                    maxConsecutiveMisses, expectExisting, callback
            );
            return;
        }

        apiService.getUser(nextUserId).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<UserResponse> call,
                    @NonNull Response<UserResponse> response
            ) {
                if (response.isSuccessful() && response.body() != null && response.body().user != null) {
                    UserResponse.UserData user = response.body().user;
                    if (user.userId != null && !TextUtils.isEmpty(user.email)) {
                        sessionManager.cacheEmailUserId(user.email, user.userId);
                    }
                    if (normalizedEmail.equals(UserSessionManager.normalizeEmail(user.email))) {
                        callback.onExistingUserFound(user);
                    } else {
                        scanExistingUserByEmail(
                                normalizedEmail, nextUserId + 1, 0, skipUserId,
                                maxConsecutiveMisses, expectExisting, callback
                        );
                    }
                } else if (response.code() >= 500) {
                    callback.onError(RetrofitClient.parseErrorMessage(response));
                } else {
                    scanExistingUserByEmail(
                            normalizedEmail, nextUserId + 1, consecutiveMisses + 1, skipUserId,
                            maxConsecutiveMisses, expectExisting, callback
                    );
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                callback.onError("서버에 연결할 수 없습니다: " + safeErrorText(t));
            }
        });
    }

    private void onUserLoggedIn(UserResponse.UserData user, boolean newlyRegistered) {
        sessionManager.saveLoggedInUser(user);
        currentUserId = sessionManager.getUserId();
        currentUserEmail = sessionManager.getEmail();
        currentUserNickname = sessionManager.getNickname();

        applySensitivityGroupState(sessionManager.getSensitivityGroup());
        updatePillToggleUi(pillSensitiveToggle, isSensitiveGroup, R.color.grade_moderate);
        updateHighIntensityUi();

        isAlertWorseEnabled = sessionManager.isAlertEnabled();
        isGpsAutoEnabled = sessionManager.isGpsAutoEnabled();

        latestCoachingData = null;
        latestSavedLogId = null;
        hasPendingFeedbackInput = false;
        diagnosisLogSavedForCurrentReport = false;
        showingDiagnosisReport = false;

        favoriteItems.clear();
        activityLogs.clear();

        // 유저별 마지막 선택 측정소가 있으면 반영, 없거나 GPS 자동 갱신 ON이면 현재 위치 우선 조회
        String preferredStation = sessionManager.getUserPreferredStation(currentUserEmail, currentUserId);
        selectedStationName = !TextUtils.isEmpty(preferredStation) ? preferredStation : DEFAULT_STATION;
        currentAirState = createDefaultAirState(selectedStationName);
        tvFeedbackActivitySummary.setText(selectedActivityType + " 60분 · " + selectedStationName);

        updateDashboardUserUi();
        renderDashboard(currentAirState, false);
        renderFavoriteList();
        renderActivityLogList();
        updatePendingFeedbackVisibility();

        fetchFavorites();
        fetchActivityLogs();
        loadDefaultLocationAirQuality(false, true);

        String greeting = newlyRegistered
                ? currentUserNickname + "님, 회원가입을 환영합니다!"
                : currentUserNickname + "님으로 로그인되었습니다.";
        Toast.makeText(this, greeting, Toast.LENGTH_SHORT).show();
    }

    private void performLogout() {
        sessionManager.logout();
        currentUserId = null;
        currentUserEmail = null;
        currentUserNickname = null;

        isAlertWorseEnabled = sessionManager.isAlertEnabled();
        isGpsAutoEnabled = sessionManager.isGpsAutoEnabled();
        isSensitiveGroup = false;
        isHighIntensity = true;
        updatePillToggleUi(pillSensitiveToggle, isSensitiveGroup, R.color.grade_moderate);
        updateHighIntensityUi();

        latestCoachingData = null;
        latestSavedLogId = null;
        hasPendingFeedbackInput = false;
        diagnosisLogSavedForCurrentReport = false;
        showingDiagnosisReport = false;

        favoriteItems.clear();
        activityLogs.clear();
        selectedStationName = DEFAULT_STATION;
        currentAirState = createDefaultAirState(DEFAULT_STATION);
        tvFeedbackActivitySummary.setText(selectedActivityType + " 60분 · " + selectedStationName);

        updateDashboardUserUi();
        renderDashboard(currentAirState, false);
        renderFavoriteList();
        renderActivityLogList();
        updatePendingFeedbackVisibility();

        loadDefaultLocationAirQuality(false, false);
        Toast.makeText(this, "로그아웃되었습니다.", Toast.LENGTH_SHORT).show();
    }

    private void applySensitivityGroupState(String sensitivityGroup) {
        if ("SENSITIVE".equals(sensitivityGroup) || "CHILD_ELDERLY".equals(sensitivityGroup)) {
            isSensitiveGroup = true;
        } else if ("ATHLETE".equals(sensitivityGroup)) {
            isSensitiveGroup = false;
            isHighIntensity = true;
        } else if ("GENERAL".equals(sensitivityGroup)) {
            isSensitiveGroup = false;
            isHighIntensity = false;
        }
    }

    // ==================== 4.1 Air Quality & Nearby APIs ====================

    private void fetchRealtimeAirQuality(String stationName, boolean showFeedbackToast) {
        final String requestedStation = stationName;
        apiService.getRealtimeAirQuality(stationName).enqueue(new Callback<AirQualityResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<AirQualityResponse> call,
                    @NonNull Response<AirQualityResponse> response
            ) {
                if (response.isSuccessful() && response.body() != null && response.body().airQuality != null) {
                    StationAirState state = mapAirQualityData(response.body().airQuality);
                    cacheAndPaintStationOnMap(state);
                    if (requestedStation.equals(selectedStationName)) {
                        selectedStationName = state.stationName;
                        currentAirState = state;
                        renderDashboard(state, true);
                        updateActiveDialogDefaultStationText();
                    }
                    syncFavoriteItemAirQuality(state);
                    if (showFeedbackToast) {
                        Toast.makeText(MainActivity.this, state.stationName + " 실시간 대기질을 갱신했습니다.", Toast.LENGTH_SHORT).show();
                    }
                } else if (showFeedbackToast) {
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AirQualityResponse> call, @NonNull Throwable t) {
                if (showFeedbackToast) {
                    Toast.makeText(MainActivity.this, "대기질 서버 연결 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private interface LocationResultCallback {
        void onLocation(Location location);
    }

    @SuppressLint("MissingPermission")
    private void fetchNearbyStationAndAirQuality(boolean showFeedbackToast) {
        requestFreshOrLastLocation(location -> {
            if (location == null) {
                isShowingMyLocation = false;
                focusMapOnStation(selectedStationName, false);
                if (showFeedbackToast) {
                    Toast.makeText(this, "현재 위치 GPS 좌표를 가져올 수 없어 " + selectedStationName + " 기준으로 조회합니다.", Toast.LENGTH_SHORT).show();
                }
                fetchRealtimeAirQuality(selectedStationName, showFeedbackToast);
                return;
            }

            double lat = location.getLatitude();
            double lon = location.getLongitude();
            if (!TmCoordinateConverter.isWithinKorea(lat, lon)) {
                Log.w("AirCoachLocation", "GPS coordinate outside Korea: lat=" + lat + ", lon=" + lon);
                isShowingMyLocation = false;
                String fallback = !TextUtils.isEmpty(selectedStationName) ? selectedStationName : DEFAULT_STATION;
                focusMapOnStation(fallback, false);
                if (showFeedbackToast) {
                    Toast.makeText(
                            this,
                            "현재 GPS 좌표가 국내 범위를 벗어나 기본 측정소(" + fallback + ")로 조회합니다.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
                fetchRealtimeAirQuality(fallback, showFeedbackToast);
                return;
            }

            myLocationLat = lat;
            myLocationLon = lon;
            isShowingMyLocation = true;

            double[] tm = TmCoordinateConverter.wgs84ToTm(lat, lon);
            Log.d("AirCoachLocation", "Resolved GPS lat=" + lat + ", lon=" + lon + " -> tmX=" + tm[0] + ", tmY=" + tm[1]);
            apiService.getNearbyStations(tm[0], tm[1]).enqueue(new Callback<NearbyStationResponse>() {
                @Override
                public void onResponse(
                        @NonNull Call<NearbyStationResponse> call,
                        @NonNull Response<NearbyStationResponse> response
                ) {
                    if (response.isSuccessful()
                            && response.body() != null
                            && response.body().stations != null
                            && !response.body().stations.isEmpty()) {
                        for (NearbyStationResponse.StationItem stationItem : response.body().stations) {
                            if (stationItem != null) {
                                AirKoreaStations.registerDynamicStation(stationItem.stationName, stationItem.addr);
                            }
                        }
                        String nearestStation = response.body().stations.get(0).stationName;
                        if (!TextUtils.isEmpty(nearestStation)) {
                            selectedStationName = nearestStation;
                            StationCoordinates.registerDynamic(nearestStation, lat, lon);
                            updateMapFocus(lat, lon, true, true);
                            updateActiveDialogDefaultStationText();
                            renderFavoriteList();
                            fetchRealtimeAirQuality(nearestStation, showFeedbackToast);
                            return;
                        }
                    }
                    updateMapFocus(lat, lon, true, true);
                    if (showFeedbackToast) {
                        Toast.makeText(MainActivity.this, "근접 측정소 조회 실패, 기존 측정소로 갱신합니다.", Toast.LENGTH_SHORT).show();
                    }
                    fetchRealtimeAirQuality(selectedStationName, showFeedbackToast);
                }

                @Override
                public void onFailure(@NonNull Call<NearbyStationResponse> call, @NonNull Throwable t) {
                    updateMapFocus(lat, lon, true, true);
                    if (showFeedbackToast) {
                        Toast.makeText(MainActivity.this, "근접 측정소 서버 연결 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
                    }
                    fetchRealtimeAirQuality(selectedStationName, false);
                }
            });
        });
    }

    // ==================== 4.2 AI Coaching API ====================

    private void requestAiCoachingFromServer() {
        String sensitivityGroup = resolveSensitivityGroup();
        CoachingRequest request = new CoachingRequest(
                currentUserId,
                selectedStationName,
                selectedActivityType,
                sensitivityGroup
        );

        btnRunAiDiagnosis.setEnabled(false);
        btnRunAiDiagnosis.setText("AI 진단 중...");

        apiService.requestAiCoaching(request).enqueue(new Callback<CoachingResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<CoachingResponse> call,
                    @NonNull Response<CoachingResponse> response
            ) {
                btnRunAiDiagnosis.setEnabled(true);
                btnRunAiDiagnosis.setText(R.string.btn_run_diagnosis);

                if (response.isSuccessful() && response.body() != null && response.body().coaching != null) {
                    CoachingResponse.CoachingData coaching = response.body().coaching;
                    latestCoachingData = coaching;
                    latestSavedLogId = null;
                    diagnosisLogSavedForCurrentReport = false;
                    hasPendingFeedbackInput = true;

                    if (coaching.airQuality != null) {
                        currentAirState = mapAirQualityData(coaching.airQuality);
                        selectedStationName = currentAirState.stationName;
                        renderDashboard(currentAirState, true);
                    }

                    String durationText = isHighIntensity ? " 60분" : " 30분";
                    String act = !TextUtils.isEmpty(coaching.activityType) ? coaching.activityType : selectedActivityType;
                    String station = !TextUtils.isEmpty(coaching.stationName) ? coaching.stationName : selectedStationName;
                    tvFeedbackActivitySummary.setText(act + durationText + " · " + station);
                    ratingBarFeeling.setRating(4.5f);
                    tvRatingScore.setText("4.5");
                    updatePendingFeedbackVisibility();

                    renderDiagnosisReport(mapCoachingToUiReport(coaching));
                    showingDiagnosisReport = true;
                    showTab(TAB_DIAGNOSIS);
                } else {
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CoachingResponse> call, @NonNull Throwable t) {
                btnRunAiDiagnosis.setEnabled(true);
                btnRunAiDiagnosis.setText(R.string.btn_run_diagnosis);
                Toast.makeText(MainActivity.this, "AI 진단 서버 연결 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== 4.3 User Profile & Alert API ====================

    private void fetchUserProfile() {
        if (!isLoggedIn()) {
            return;
        }
        final Long requestUserId = currentUserId;
        apiService.getUser(requestUserId).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<UserResponse> call,
                    @NonNull Response<UserResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().user != null) {
                    UserResponse.UserData user = response.body().user;
                    sessionManager.saveLoggedInUser(user);
                    currentUserNickname = sessionManager.getNickname();
                    currentUserEmail = sessionManager.getEmail();
                    updateDashboardUserUi();

                    if (user.alertEnabled != null) {
                        isAlertWorseEnabled = user.alertEnabled;
                        if (activeDialogAlertWorseToggle != null) {
                            updatePillToggleUi(activeDialogAlertWorseToggle, isAlertWorseEnabled, R.color.grade_critical);
                        }
                    }
                    applySensitivityGroupState(user.sensitivityGroup);
                    updatePillToggleUi(pillSensitiveToggle, isSensitiveGroup, R.color.grade_moderate);
                    updateHighIntensityUi();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                // 서버 미연결 시 로컬 세션 프로필 상태 유지
            }
        });
    }

    private void updateUserAlertSettingOnServer() {
        if (!isLoggedIn()) {
            return;
        }
        String nickname = !TextUtils.isEmpty(currentUserNickname)
                ? currentUserNickname
                : UserSessionManager.deriveDefaultNickname(currentUserEmail);
        UserResponse.UpdateRequest request = new UserResponse.UpdateRequest(
                nickname,
                resolveSensitivityGroup(),
                isAlertWorseEnabled
        );
        final Long requestUserId = currentUserId;
        apiService.updateUser(requestUserId, request).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<UserResponse> call,
                    @NonNull Response<UserResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful()) {
                    if (response.body() != null && response.body().user != null) {
                        sessionManager.saveLoggedInUser(response.body().user);
                    }
                    Toast.makeText(
                            MainActivity.this,
                            isAlertWorseEnabled ? "악화 경고 알림 설정이 저장되었습니다." : "악화 경고 알림이 해제되었습니다.",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "알림 설정 서버 동기화 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== 5.3 Favorites API ====================

    private void fetchFavorites() {
        if (!isLoggedIn()) {
            favoriteItems.clear();
            renderFavoriteList();
            return;
        }
        final Long requestUserId = currentUserId;
        apiService.getFavorites(requestUserId).enqueue(new Callback<FavoriteLocationResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<FavoriteLocationResponse> call,
                    @NonNull Response<FavoriteLocationResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().favorites != null) {
                    applyServerFavorites(response.body().favorites);
                }
            }

            @Override
            public void onFailure(@NonNull Call<FavoriteLocationResponse> call, @NonNull Throwable t) {
                // 서버 미연결 시 현재 목록 유지
            }
        });
    }

    private void applyServerFavorites(List<FavoriteLocationResponse.FavoriteData> list) {
        favoriteItems.clear();
        for (FavoriteLocationResponse.FavoriteData data : list) {
            long id = data.locationId != null ? data.locationId : 0L;
            String place = !TextUtils.isEmpty(data.placeName) ? data.placeName : "즐겨찾기";
            String station = !TextUtils.isEmpty(data.stationName) ? data.stationName : DEFAULT_STATION;
            StationAirState placeholder = new StationAirState(
                    station, null, null, null, "-", null, "1", ""
            );
            favoriteItems.add(new FavoriteItem(id, place, station, null, null, "1", placeholder));
            refreshSingleFavoriteStation(station);
        }

        // 아직 유저별 마지막 선택 측정소가 없는 경우, 유저의 첫 번째 즐겨찾기를 메인 기본값으로 적용
        if (isLoggedIn() && !favoriteItems.isEmpty() && !isGpsAutoEnabled) {
            String savedPreferred = sessionManager.getUserPreferredStation(currentUserEmail, currentUserId);
            if (TextUtils.isEmpty(savedPreferred)) {
                String fallbackFirstStation = favoriteItems.get(0).stationName;
                if (!TextUtils.isEmpty(fallbackFirstStation) && !fallbackFirstStation.equals(selectedStationName)) {
                    isShowingMyLocation = false;
                    selectedStationName = fallbackFirstStation;
                    currentAirState = createDefaultAirState(fallbackFirstStation);
                    renderDashboard(currentAirState, false);
                    focusMapOnStation(fallbackFirstStation, false);
                    fetchRealtimeAirQuality(fallbackFirstStation, false);
                }
            }
        }

        renderFavoriteList();
    }

    private void refreshSingleFavoriteStation(String stationName) {
        apiService.getRealtimeAirQuality(stationName).enqueue(new Callback<AirQualityResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<AirQualityResponse> call,
                    @NonNull Response<AirQualityResponse> response
            ) {
                if (response.isSuccessful() && response.body() != null && response.body().airQuality != null) {
                    StationAirState state = mapAirQualityData(response.body().airQuality);
                    cacheAndPaintStationOnMap(state);
                    syncFavoriteItemAirQuality(state);
                }
            }

            @Override
            public void onFailure(@NonNull Call<AirQualityResponse> call, @NonNull Throwable t) {
                // 개별 항목 갱신 실패는 조용히 무시
            }
        });
    }

    private void createFavoriteOnServer(String placeName, String stationName) {
        if (!isLoggedIn()) {
            Toast.makeText(this, "로그인 후 즐겨찾기 지역을 등록할 수 있습니다.", Toast.LENGTH_SHORT).show();
            showUserAccountDialog();
            return;
        }
        final Long requestUserId = currentUserId;
        FavoriteLocationResponse.CreateRequest request =
                new FavoriteLocationResponse.CreateRequest(requestUserId, placeName, stationName);
        apiService.createFavorite(request).enqueue(new Callback<FavoriteLocationResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<FavoriteLocationResponse> call,
                    @NonNull Response<FavoriteLocationResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().favorite != null) {
                    FavoriteLocationResponse.FavoriteData saved = response.body().favorite;
                    long id = saved.locationId != null ? saved.locationId : System.currentTimeMillis();
                    StationAirState placeholder = new StationAirState(
                            saved.stationName, null, null, null, "-", null, "1", ""
                    );
                    favoriteItems.add(0, new FavoriteItem(
                            id, saved.placeName, saved.stationName, null, null, "1", placeholder
                    ));
                    renderFavoriteList();
                    refreshSingleFavoriteStation(saved.stationName);
                    Toast.makeText(MainActivity.this, saved.placeName + " · " + saved.stationName + " 즐겨찾기 등록 완료", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<FavoriteLocationResponse> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "즐겨찾기 등록 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteFavoriteOnServer(FavoriteItem item) {
        if (!isLoggedIn()) {
            return;
        }
        final Long requestUserId = currentUserId;
        apiService.deleteFavorite(item.locationId, requestUserId).enqueue(new Callback<FavoriteLocationResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<FavoriteLocationResponse> call,
                    @NonNull Response<FavoriteLocationResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful()) {
                    favoriteItems.remove(item);
                    renderFavoriteList();
                    Toast.makeText(MainActivity.this, "즐겨찾기가 삭제되었습니다.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<FavoriteLocationResponse> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "즐겨찾기 삭제 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== 5.4 Activity Logs & Rating API ====================

    private void fetchActivityLogs() {
        if (!isLoggedIn()) {
            activityLogs.clear();
            renderActivityLogList();
            return;
        }
        final Long requestUserId = currentUserId;
        apiService.getActivityLogs(requestUserId).enqueue(new Callback<ActivityLogResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<ActivityLogResponse> call,
                    @NonNull Response<ActivityLogResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().activityLogs != null) {
                    activityLogs.clear();
                    activityLogs.addAll(response.body().activityLogs);
                    renderActivityLogList();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ActivityLogResponse> call, @NonNull Throwable t) {
                // 서버 미연결 시 현재 메모리에 있는 기록 목록 유지
            }
        });
    }

    private void saveCoachingLogAndOpenFeedback() {
        if (!isLoggedIn()) {
            Toast.makeText(this, "로그인 후 활동 진단 이력을 저장할 수 있습니다.", Toast.LENGTH_SHORT).show();
            showUserAccountDialog();
            return;
        }
        if (diagnosisLogSavedForCurrentReport) {
            showingFeedbackSubTab = true;
            showTab(TAB_RECORDS);
            fetchActivityLogs();
            if (!hasPendingFeedbackInput) {
                Toast.makeText(this, "이미 기록된 진단입니다. 내 기록에서 별점을 수정할 수 있습니다.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        String durationText = isHighIntensity ? " 60분" : " 30분";
        tvFeedbackActivitySummary.setText(selectedActivityType + durationText + " · " + selectedStationName);

        final Long requestUserId = currentUserId;
        ActivityLogResponse.CreateRequest request = buildActivityLogCreateRequest(null);
        apiService.createActivityLog(request).enqueue(new Callback<ActivityLogResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<ActivityLogResponse> call,
                    @NonNull Response<ActivityLogResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().activityLog != null) {
                    ActivityLogResponse.ActivityLogData saved = response.body().activityLog;
                    latestSavedLogId = saved.logId;
                    diagnosisLogSavedForCurrentReport = true;
                    hasPendingFeedbackInput = true;
                    upsertActivityLog(saved);
                    updatePendingFeedbackVisibility();
                    Toast.makeText(MainActivity.this, "활동 진단 이력이 저장되었습니다. 체감 별점을 남겨주세요.", Toast.LENGTH_SHORT).show();
                } else {
                    hasPendingFeedbackInput = true;
                    updatePendingFeedbackVisibility();
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
                showingFeedbackSubTab = true;
                showTab(TAB_RECORDS);
            }

            @Override
            public void onFailure(@NonNull Call<ActivityLogResponse> call, @NonNull Throwable t) {
                hasPendingFeedbackInput = true;
                updatePendingFeedbackVisibility();
                Toast.makeText(MainActivity.this, "이력 저장 서버 연결 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
                showingFeedbackSubTab = true;
                showTab(TAB_RECORDS);
            }
        });
    }

    private void saveOrUpdateFeedbackRating() {
        if (!isLoggedIn()) {
            Toast.makeText(this, "로그인 후 체감 기록을 저장할 수 있습니다.", Toast.LENGTH_SHORT).show();
            showUserAccountDialog();
            return;
        }
        double rating = ratingBarFeeling.getRating();
        String scoreText = String.format(Locale.US, "%.1f", rating);
        final Long requestUserId = currentUserId;

        if (latestSavedLogId != null) {
            apiService.updateActivityLogRating(
                    latestSavedLogId,
                    requestUserId,
                    new ActivityLogResponse.RatingRequest(rating)
            ).enqueue(new Callback<ActivityLogResponse>() {
                @Override
                public void onResponse(
                        @NonNull Call<ActivityLogResponse> call,
                        @NonNull Response<ActivityLogResponse> response
                ) {
                    if (!requestUserId.equals(currentUserId)) {
                        return;
                    }
                    if (response.isSuccessful()) {
                        if (response.body() != null && response.body().activityLog != null) {
                            upsertActivityLog(response.body().activityLog);
                        } else {
                            updateLocalLogRating(latestSavedLogId, rating);
                        }
                        hasPendingFeedbackInput = false;
                        updatePendingFeedbackVisibility();
                        Toast.makeText(MainActivity.this, "체감 만족도 " + scoreText + "점이 반영되었습니다.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ActivityLogResponse> call, @NonNull Throwable t) {
                    Toast.makeText(MainActivity.this, "별점 저장 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            apiService.createActivityLog(buildActivityLogCreateRequest(rating)).enqueue(new Callback<ActivityLogResponse>() {
                @Override
                public void onResponse(
                        @NonNull Call<ActivityLogResponse> call,
                        @NonNull Response<ActivityLogResponse> response
                ) {
                    if (!requestUserId.equals(currentUserId)) {
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null && response.body().activityLog != null) {
                        ActivityLogResponse.ActivityLogData saved = response.body().activityLog;
                        latestSavedLogId = saved.logId;
                        diagnosisLogSavedForCurrentReport = true;
                        upsertActivityLog(saved);
                        hasPendingFeedbackInput = false;
                        updatePendingFeedbackVisibility();
                        Toast.makeText(MainActivity.this, "체감 기록(" + scoreText + "점)이 저장되었습니다.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ActivityLogResponse> call, @NonNull Throwable t) {
                    Toast.makeText(MainActivity.this, "체감 기록 저장 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateActivityLogRatingOnServer(ActivityLogResponse.ActivityLogData log, double newRating) {
        if (!isLoggedIn()) {
            Toast.makeText(this, "로그인 후 별점을 수정할 수 있습니다.", Toast.LENGTH_SHORT).show();
            showUserAccountDialog();
            return;
        }
        String scoreText = String.format(Locale.US, "%.1f", newRating);
        if (log.logId == null) {
            log.ratingScore = newRating;
            renderActivityLogList();
            Toast.makeText(this, "활동 기록 별점이 " + scoreText + "점으로 수정되었습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        final Long requestUserId = currentUserId;
        apiService.updateActivityLogRating(
                log.logId,
                requestUserId,
                new ActivityLogResponse.RatingRequest(newRating)
        ).enqueue(new Callback<ActivityLogResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<ActivityLogResponse> call,
                    @NonNull Response<ActivityLogResponse> response
            ) {
                if (!requestUserId.equals(currentUserId)) {
                    return;
                }
                if (response.isSuccessful()) {
                    if (response.body() != null && response.body().activityLog != null) {
                        upsertActivityLog(response.body().activityLog);
                    } else {
                        log.ratingScore = newRating;
                        renderActivityLogList();
                    }
                    if (log.logId.equals(latestSavedLogId) && hasPendingFeedbackInput) {
                        hasPendingFeedbackInput = false;
                        updatePendingFeedbackVisibility();
                    }
                    Toast.makeText(MainActivity.this, "활동 기록 별점이 " + scoreText + "점으로 수정되었습니다.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, RetrofitClient.parseErrorMessage(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ActivityLogResponse> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "별점 수정 실패: " + safeErrorText(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void upsertActivityLog(ActivityLogResponse.ActivityLogData updated) {
        if (updated == null) {
            return;
        }
        if (updated.logId != null) {
            for (int i = 0; i < activityLogs.size(); i++) {
                ActivityLogResponse.ActivityLogData existing = activityLogs.get(i);
                if (updated.logId.equals(existing.logId)) {
                    activityLogs.set(i, updated);
                    renderActivityLogList();
                    return;
                }
            }
        }
        activityLogs.add(0, updated);
        renderActivityLogList();
    }

    private void updateLocalLogRating(Long logId, double rating) {
        if (logId == null) {
            return;
        }
        for (ActivityLogResponse.ActivityLogData item : activityLogs) {
            if (logId.equals(item.logId)) {
                item.ratingScore = rating;
                break;
            }
        }
        renderActivityLogList();
    }

    private ActivityLogResponse.CreateRequest buildActivityLogCreateRequest(Double ratingScore) {
        if (latestCoachingData != null) {
            return new ActivityLogResponse.CreateRequest(
                    currentUserId,
                    !TextUtils.isEmpty(latestCoachingData.activityType)
                            ? latestCoachingData.activityType : selectedActivityType,
                    !TextUtils.isEmpty(latestCoachingData.airQualitySummary)
                            ? latestCoachingData.airQualitySummary : buildCurrentAirSummary(),
                    !TextUtils.isEmpty(latestCoachingData.recommendation)
                            ? latestCoachingData.recommendation : "RECOMMENDED",
                    !TextUtils.isEmpty(latestCoachingData.feedback)
                            ? latestCoachingData.feedback : "야외 활동 기록",
                    ratingScore
            );
        }
        return new ActivityLogResponse.CreateRequest(
                currentUserId,
                selectedActivityType,
                buildCurrentAirSummary(),
                "RECOMMENDED",
                "사용자 직접 체감 기록",
                ratingScore
        );
    }

    // ==================== UI Rendering & Helpers ====================

    private void showTab(int tabIndex) {
        currentTab = tabIndex;

        viewDashboard.setVisibility(tabIndex == TAB_DASHBOARD ? View.VISIBLE : View.GONE);
        viewDiagnosisInput.setVisibility(
                tabIndex == TAB_DIAGNOSIS && !showingDiagnosisReport ? View.VISIBLE : View.GONE
        );
        viewDiagnosisReport.setVisibility(
                tabIndex == TAB_DIAGNOSIS && showingDiagnosisReport ? View.VISIBLE : View.GONE
        );
        viewFavorites.setVisibility(
                tabIndex == TAB_RECORDS && !showingFeedbackSubTab ? View.VISIBLE : View.GONE
        );
        viewFeedbackSettings.setVisibility(
                tabIndex == TAB_RECORDS && showingFeedbackSubTab ? View.VISIBLE : View.GONE
        );

        if (tabIndex == TAB_RECORDS && showingFeedbackSubTab) {
            updatePendingFeedbackVisibility();
            renderActivityLogList();
        }

        updateBottomTabColors();
    }

    private void updatePendingFeedbackVisibility() {
        if (sectionPendingFeedback != null) {
            sectionPendingFeedback.setVisibility(hasPendingFeedbackInput ? View.VISIBLE : View.GONE);
        }
    }

    private void renderActivityLogList() {
        if (llActivityLogsContainer == null || tvActivityLogsEmpty == null || tvActivityLogCount == null) {
            return;
        }
        tvActivityLogCount.setText(activityLogs.size() + "건");
        llActivityLogsContainer.removeAllViews();

        if (activityLogs.isEmpty()) {
            tvActivityLogsEmpty.setVisibility(View.VISIBLE);
            return;
        }
        tvActivityLogsEmpty.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (ActivityLogResponse.ActivityLogData log : activityLogs) {
            View row = inflater.inflate(R.layout.item_activity_log, llActivityLogsContainer, false);
            LinearLayout cardRoot = row.findViewById(R.id.cardActivityLogRoot);
            TextView tvActivity = row.findViewById(R.id.tvLogActivityType);
            TextView tvBadge = row.findViewById(R.id.tvLogRecommendationBadge);
            TextView tvDate = row.findViewById(R.id.tvLogDate);
            TextView tvAirSummary = row.findViewById(R.id.tvLogAirSummary);
            TextView tvFeedback = row.findViewById(R.id.tvLogFeedback);
            TextView tvRating = row.findViewById(R.id.tvLogRating);
            TextView btnEdit = row.findViewById(R.id.btnEditLogRating);

            String activityType = !TextUtils.isEmpty(log.activityType) ? log.activityType : "야외 활동";
            String rec = !TextUtils.isEmpty(log.aiRecommendation) ? log.aiRecommendation : "RECOMMENDED";

            tvActivity.setText(activityType);
            tvBadge.setText(AirQualityTheme.getRecommendationLabel(rec));
            tvBadge.setBackgroundTintList(
                    ColorStateList.valueOf(AirQualityTheme.getRecommendationColor(this, rec))
            );
            tvDate.setText(formatLogDateTime(log.createdAt));
            tvAirSummary.setText(!TextUtils.isEmpty(log.airQualitySummary) ? log.airQualitySummary : "-");
            tvFeedback.setText(!TextUtils.isEmpty(log.aiFeedback) ? log.aiFeedback : "-");

            if (log.ratingScore != null) {
                tvRating.setText(String.format(Locale.US, "★ %.1f / 5.0", log.ratingScore));
                tvRating.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            } else {
                tvRating.setText("★ 별점 미등록");
                tvRating.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }

            View.OnClickListener openEdit = v -> showEditActivityLogDialog(log);
            cardRoot.setOnClickListener(openEdit);
            btnEdit.setOnClickListener(openEdit);

            llActivityLogsContainer.addView(row);
        }
    }

    private void showEditActivityLogDialog(ActivityLogResponse.ActivityLogData log) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_activity_rating, null);
        TextView tvTitle = dialogView.findViewById(R.id.tvEditLogTitle);
        TextView tvDate = dialogView.findViewById(R.id.tvEditLogDate);
        TextView tvAirSummary = dialogView.findViewById(R.id.tvEditLogAirSummary);
        TextView tvFeedback = dialogView.findViewById(R.id.tvEditLogFeedback);
        RatingBar ratingBar = dialogView.findViewById(R.id.ratingBarEditLog);
        TextView tvScore = dialogView.findViewById(R.id.tvEditRatingScore);

        String activityType = !TextUtils.isEmpty(log.activityType) ? log.activityType : "야외 활동";
        String recLabel = AirQualityTheme.getRecommendationLabel(log.aiRecommendation);
        tvTitle.setText(activityType + " · " + recLabel);
        tvDate.setText(formatLogDateTime(log.createdAt));
        tvAirSummary.setText(!TextUtils.isEmpty(log.airQualitySummary) ? log.airQualitySummary : "-");
        tvFeedback.setText(!TextUtils.isEmpty(log.aiFeedback) ? log.aiFeedback : "-");

        float initialRating = log.ratingScore != null ? log.ratingScore.floatValue() : 4.0f;
        ratingBar.setRating(initialRating);
        tvScore.setText(String.format(Locale.US, "%.1f", initialRating));

        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) ->
                tvScore.setText(String.format(Locale.US, "%.1f", rating))
        );

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_edit_rating_title)
                .setView(dialogView)
                .setPositiveButton("수정 저장", (dialog, which) ->
                        updateActivityLogRatingOnServer(log, (double) ratingBar.getRating())
                )
                .setNegativeButton("취소", null)
                .show();
    }

    private String formatLogDateTime(String createdAt) {
        if (TextUtils.isEmpty(createdAt)) {
            return "방금 전";
        }
        String normalized = createdAt.trim().replace('T', ' ');
        int dotIdx = normalized.indexOf('.');
        if (dotIdx > 0) {
            normalized = normalized.substring(0, dotIdx);
        }
        if (normalized.length() >= 16) {
            normalized = normalized.substring(0, 16);
        }
        return normalized.replace('-', '.');
    }

    private void updateBottomTabColors() {
        AirQualityTheme theme = AirQualityTheme.fromGrade(currentAirState.khaiGrade);
        int activeColor = theme.getPrimaryColor(this);
        int inactiveColor = ContextCompat.getColor(this, R.color.text_secondary);

        applyTabStyle(tabAirQuality, currentTab == TAB_DASHBOARD, activeColor, inactiveColor);
        applyTabStyle(tabAiDiagnosis, currentTab == TAB_DIAGNOSIS, activeColor, inactiveColor);
        applyTabStyle(tabRecords, currentTab == TAB_RECORDS, activeColor, inactiveColor);
    }

    private void applyTabStyle(TextView tab, boolean active, int activeColor, int inactiveColor) {
        tab.setTextColor(active ? activeColor : inactiveColor);
        tab.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void renderDashboard(StationAirState state, boolean fromLiveApi) {
        AirQualityTheme theme = AirQualityTheme.fromGrade(state.khaiGrade);
        int primaryColor = theme.getPrimaryColor(this);
        int bgColor = theme.getBackgroundColor(this);
        int subTextColor = theme.getSubTextColor(this);
        int defaultTextColor = ContextCompat.getColor(this, R.color.text_primary);
        int criticalColor = ContextCompat.getColor(this, R.color.grade_critical);

        rootLayout.setBackgroundColor(bgColor);
        cardHeroCai.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
        tvHeroCaiLabel.setTextColor(subTextColor);
        ivDashboardProfileIcon.setImageTintList(ColorStateList.valueOf(primaryColor));
        btnRefreshAirQuality.setImageTintList(ColorStateList.valueOf(primaryColor));

        tvDashboardStation.setText(state.stationName);
        String caiText = (state.khaiValue != null ? state.khaiValue : "-") + " " + theme.gradeLabel;
        tvHeroCaiValue.setText(caiText);
        tvHeroCaiComment.setText(
                TextUtils.isEmpty(state.heroComment) ? theme.defaultComment : state.heroComment
        );

        tvPm10Value.setText(state.pm10Value != null ? state.pm10Value + " ㎍/㎥" : "-");
        tvPm25Value.setText(state.pm25Value != null ? state.pm25Value + " ㎍/㎥" : "-");
        tvO3Value.setText(state.o3Value != null ? String.format(Locale.US, "%.3f", state.o3Value) : "-");
        tvFourthCardLabel.setText(fromLiveApi ? "측정 시각" : getString(R.string.label_temp_humidity));
        tvFourthCardValue.setText(!TextUtils.isEmpty(state.fourthValue) ? state.fourthValue : "-");

        boolean pm10Severe = state.pm10Value != null && state.pm10Value >= 151;
        boolean pm25Severe = state.pm25Value != null && state.pm25Value >= 76;
        tvPm10Value.setTextColor(pm10Severe ? criticalColor : defaultTextColor);
        tvPm25Value.setTextColor(pm25Severe ? criticalColor : defaultTextColor);

        updateBottomTabColors();
    }

    private void renderDiagnosisReport(DiagnosisReport report) {
        int bannerColor = AirQualityTheme.getRecommendationColor(this, report.recommendation);
        cardDecisionBanner.setBackgroundTintList(ColorStateList.valueOf(bannerColor));
        tvReportVerdictHeadline.setText(report.headline);
        tvReportVerdictSub.setText(report.subInfo);
        tvActionGuideTitle.setTextColor(ContextCompat.getColor(this, R.color.grade_good));
        tvActionGuideBody.setText(report.feedback);
    }

    private void renderFavoriteList() {
        llFavoritesContainer.removeAllViews();
        if (tvFavoritesEmpty != null) {
            if (favoriteItems.isEmpty()) {
                tvFavoritesEmpty.setText(isLoggedIn()
                        ? R.string.label_empty_favorites
                        : R.string.label_empty_favorites_guest);
                tvFavoritesEmpty.setVisibility(View.VISIBLE);
                if (tvFavoritesDeleteHint != null) {
                    tvFavoritesDeleteHint.setVisibility(View.GONE);
                }
                return;
            }
            tvFavoritesEmpty.setVisibility(View.GONE);
        }
        if (tvFavoritesDeleteHint != null) {
            tvFavoritesDeleteHint.setVisibility(View.VISIBLE);
        }

        LayoutInflater inflater = LayoutInflater.from(this);

        for (FavoriteItem item : favoriteItems) {
            View row = inflater.inflate(R.layout.item_favorite_location, llFavoritesContainer, false);
            LinearLayout cardRoot = row.findViewById(R.id.cardFavoriteRoot);
            TextView tvTitle = row.findViewById(R.id.tvFavTitle);
            TextView tvSubtitle = row.findViewById(R.id.tvFavSubtitle);
            TextView tvBadge = row.findViewById(R.id.tvFavGradeBadge);

            boolean isSelected = item.stationName.equals(selectedStationName);
            AirQualityTheme itemTheme = AirQualityTheme.fromGrade(item.khaiGrade);

            tvTitle.setText(item.placeName + " · " + item.stationName);
            if (isSelected) {
                cardRoot.setBackgroundResource(R.drawable.bg_card_dark);
                tvTitle.setTextColor(ContextCompat.getColor(this, R.color.white));
                tvSubtitle.setText(R.string.label_currently_selected);
                tvSubtitle.setTextColor(ContextCompat.getColor(this, R.color.text_selected_sub));
            } else {
                cardRoot.setBackgroundResource(R.drawable.bg_card_white);
                tvTitle.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                tvSubtitle.setText("PM2.5 " + (item.pm25Value != null ? item.pm25Value : "-"));
                tvSubtitle.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }

            String badgeText = (item.khaiValue != null ? item.khaiValue : "-") + " " + itemTheme.gradeLabel;
            tvBadge.setText(badgeText);
            tvBadge.setBackgroundTintList(ColorStateList.valueOf(itemTheme.getPrimaryColor(this)));

            cardRoot.setOnClickListener(v -> {
                isShowingMyLocation = false;
                selectedStationName = item.stationName;
                if (isLoggedIn()) {
                    sessionManager.saveUserPreferredStation(currentUserEmail, currentUserId, selectedStationName);
                    isGpsAutoEnabled = false;
                    sessionManager.updateGpsAutoEnabled(false);
                }
                currentAirState = item.stationAirState;
                renderDashboard(currentAirState, true);
                focusMapOnStation(item.stationName, false);
                renderFavoriteList();
                showTab(TAB_DASHBOARD);
                fetchRealtimeAirQuality(item.stationName, true);
            });

            cardRoot.setOnLongClickListener(v -> {
                showDeleteFavoriteDialog(item);
                return true;
            });

            llFavoritesContainer.addView(row);
        }
    }

    private void syncFavoriteItemAirQuality(StationAirState updated) {
        boolean changed = false;
        for (int i = 0; i < favoriteItems.size(); i++) {
            FavoriteItem old = favoriteItems.get(i);
            if (old.stationName.equals(updated.stationName)) {
                favoriteItems.set(i, new FavoriteItem(
                        old.locationId,
                        old.placeName,
                        old.stationName,
                        updated.pm25Value,
                        updated.khaiValue,
                        updated.khaiGrade,
                        updated
                ));
                changed = true;
            }
        }
        if (changed) {
            renderFavoriteList();
        }
    }

    private void showAddFavoriteDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_add_favorite, null);
        EditText etPlaceName = dialogView.findViewById(R.id.etPlaceName);
        EditText etStationName = dialogView.findViewById(R.id.etStationName);
        TextView tvValidationMsg = dialogView.findViewById(R.id.tvStationValidationMsg);
        ScrollView scrollSuggestions = dialogView.findViewById(R.id.scrollStationSuggestions);
        LinearLayout llSuggestions = dialogView.findViewById(R.id.llStationSuggestions);

        // 물리 키보드/에뮬레이터 한글 자모 분리(예: "ㅈㅣㅂ") 자동 조합
        HangulComposer.attach(etPlaceName);
        HangulComposer.attach(etStationName);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_favorite_title)
                .setView(dialogView)
                .setPositiveButton("추가", null)
                .setNegativeButton("취소", null)
                .create();

        final boolean[] selectedFromList = {false};

        Runnable updateDialogState = () -> {
            String place = HangulComposer.compose(etPlaceName.getText().toString()).trim();
            String rawStation = etStationName.getText().toString();
            String station = rawStation.trim();

            boolean hasDisallowed = AirKoreaStations.containsDisallowedCharacters(station);
            AirKoreaStations.StationEntry exactStation = AirKoreaStations.findExact(station);
            boolean validStation = exactStation != null && AirKoreaStations.isValidStation(station);

            llSuggestions.removeAllViews();

            if (hasDisallowed) {
                scrollSuggestions.setVisibility(View.GONE);
                tvValidationMsg.setText(R.string.msg_station_korean_only);
                tvValidationMsg.setTextColor(ContextCompat.getColor(this, R.color.grade_critical));
            } else if (validStation) {
                tvValidationMsg.setText("선택된 측정소: " + exactStation.stationName + " (" + exactStation.region + ")");
                tvValidationMsg.setTextColor(ContextCompat.getColor(this, R.color.grade_moderate));
                if (selectedFromList[0]) {
                    scrollSuggestions.setVisibility(View.GONE);
                } else {
                    List<AirKoreaStations.StationEntry> matches = AirKoreaStations.search(station, 15);
                    renderStationSuggestions(
                            inflater, llSuggestions, scrollSuggestions, matches,
                            entry -> {
                                selectedFromList[0] = true;
                                etStationName.setText(entry.stationName);
                                etStationName.setSelection(entry.stationName.length());
                            }
                    );
                }
            } else {
                List<AirKoreaStations.StationEntry> matches = AirKoreaStations.search(station, 20);
                if (matches.isEmpty()) {
                    scrollSuggestions.setVisibility(View.GONE);
                    tvValidationMsg.setText(R.string.msg_station_not_found);
                    tvValidationMsg.setTextColor(ContextCompat.getColor(this, R.color.grade_critical));
                } else {
                    tvValidationMsg.setText(station.isEmpty()
                            ? R.string.msg_station_search_guide
                            : R.string.msg_station_select_from_list);
                    tvValidationMsg.setTextColor(ContextCompat.getColor(
                            this, station.isEmpty() ? R.color.text_secondary : R.color.grade_good
                    ));
                    renderStationSuggestions(
                            inflater, llSuggestions, scrollSuggestions, matches,
                            entry -> {
                                selectedFromList[0] = true;
                                etStationName.setText(entry.stationName);
                                etStationName.setSelection(entry.stationName.length());
                            }
                    );
                }
            }

            Button btnAdd = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (btnAdd != null) {
                boolean canSubmit = !TextUtils.isEmpty(place) && validStation;
                btnAdd.setEnabled(canSubmit);
                btnAdd.setAlpha(canSubmit ? 1.0f : 0.4f);
            }
        };

        TextWatcher placeWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateDialogState.run();
            }
        };

        TextWatcher stationWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (selectedFromList[0]) {
                    String current = s != null ? s.toString().trim() : "";
                    if (!AirKoreaStations.isValidStation(current)) {
                        selectedFromList[0] = false;
                    }
                }
                updateDialogState.run();
            }
        };

        etPlaceName.addTextChangedListener(placeWatcher);
        etStationName.addTextChangedListener(stationWatcher);
        etStationName.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && !AirKoreaStations.isValidStation(etStationName.getText().toString())) {
                selectedFromList[0] = false;
                updateDialogState.run();
            }
        });

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            updateDialogState.run();

            Button btnAdd = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnAdd.setOnClickListener(v -> {
                String place = HangulComposer.compose(etPlaceName.getText().toString()).trim();
                String station = HangulComposer.compose(etStationName.getText().toString()).trim();

                if (TextUtils.isEmpty(place)) {
                    Toast.makeText(this, "별칭을 입력해 주세요.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (AirKoreaStations.containsDisallowedCharacters(station)) {
                    Toast.makeText(this, R.string.msg_station_korean_only, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!AirKoreaStations.isValidStation(station)) {
                    Toast.makeText(this, R.string.msg_station_not_found, Toast.LENGTH_SHORT).show();
                    return;
                }
                createFavoriteOnServer(place, station);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private interface OnStationSelectedListener {
        void onSelected(AirKoreaStations.StationEntry entry);
    }

    private void renderStationSuggestions(
            LayoutInflater inflater,
            LinearLayout container,
            ScrollView scrollContainer,
            List<AirKoreaStations.StationEntry> entries,
            OnStationSelectedListener listener
    ) {
        container.removeAllViews();
        if (entries == null || entries.isEmpty()) {
            scrollContainer.setVisibility(View.GONE);
            return;
        }
        scrollContainer.setVisibility(View.VISIBLE);
        for (AirKoreaStations.StationEntry entry : entries) {
            View row = inflater.inflate(R.layout.item_station_suggestion, container, false);
            TextView tvStation = row.findViewById(R.id.tvSuggestionStation);
            TextView tvRegion = row.findViewById(R.id.tvSuggestionRegion);
            tvStation.setText(entry.stationName);
            tvRegion.setText(entry.region);
            row.setOnClickListener(v -> listener.onSelected(entry));
            container.addView(row);
        }
    }

    private void showDeleteFavoriteDialog(FavoriteItem item) {
        new AlertDialog.Builder(this)
                .setTitle("즐겨찾기 삭제")
                .setMessage(item.placeName + " · " + item.stationName + " 항목을 삭제할까요?")
                .setPositiveButton("삭제", (dialog, which) -> deleteFavoriteOnServer(item))
                .setNegativeButton("취소", null)
                .show();
    }

    private void updateActivitySelectionUi() {
        applyActivityBtnStyle(btnActivityRunning, "러닝".equals(selectedActivityType));
        applyActivityBtnStyle(btnActivityWalking, "산책".equals(selectedActivityType));
        applyActivityBtnStyle(btnActivityCycling, "자전거".equals(selectedActivityType));
        applyActivityBtnStyle(btnActivityHiking, "등산".equals(selectedActivityType));
    }

    private void applyActivityBtnStyle(TextView button, boolean selected) {
        button.setBackgroundResource(
                selected ? R.drawable.bg_activity_selected : R.drawable.bg_activity_unselected
        );
        button.setTextColor(ContextCompat.getColor(
                this, selected ? R.color.white : R.color.text_primary
        ));
    }

    private void updateHighIntensityUi() {
        ivHighIntensityCheck.setImageResource(
                isHighIntensity ? R.drawable.ic_checkbox_checked : R.drawable.ic_checkbox_unchecked
        );
    }

    private void updatePillToggleUi(TextView pill, boolean isOn, @ColorRes int onColorRes) {
        int bgColor = ContextCompat.getColor(this, isOn ? onColorRes : R.color.switch_off_bg);
        pill.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        pill.setText(isOn ? R.string.state_on : R.string.state_off);
    }

    private String resolveSensitivityGroup() {
        if (isSensitiveGroup) {
            return "SENSITIVE";
        }
        return isHighIntensity ? "ATHLETE" : "GENERAL";
    }

    private StationAirState mapAirQualityData(AirQualityResponse.AirQualityData data) {
        String station = !TextUtils.isEmpty(data.stationName) ? data.stationName : selectedStationName;
        String grade = !TextUtils.isEmpty(data.khaiGrade) ? data.khaiGrade : "1";
        AirQualityTheme theme = AirQualityTheme.fromGrade(grade);
        String displayTime = formatDataTime(data.dataTime);

        return new StationAirState(
                station,
                data.pm10Value,
                data.pm25Value,
                data.o3Value,
                displayTime,
                data.khaiValue,
                grade,
                theme.defaultComment
        );
    }

    private DiagnosisReport mapCoachingToUiReport(CoachingResponse.CoachingData body) {
        String rec = !TextUtils.isEmpty(body.recommendation) ? body.recommendation : "RECOMMENDED";
        String act = !TextUtils.isEmpty(body.activityType) ? body.activityType : selectedActivityType;
        String label = AirQualityTheme.getRecommendationLabel(rec);

        String headline;
        if ("NOT_RECOMMENDED".equals(rec)) {
            headline = label + " · 실내 대체 권장";
        } else if ("CAUTION".equals(rec)) {
            headline = label + " · 강도 조절 필요";
        } else {
            headline = label + " · " + act + " 가능";
        }

        String subInfo = !TextUtils.isEmpty(body.airQualitySummary)
                ? body.airQualitySummary
                : buildCurrentAirSummary();

        String feedback = !TextUtils.isEmpty(body.feedback)
                ? body.feedback
                : "대기질 정보를 바탕으로 야외 활동 강도를 조절해 주세요.";

        return new DiagnosisReport(
                !TextUtils.isEmpty(body.stationName) ? body.stationName : selectedStationName,
                act,
                isSensitiveGroup,
                isHighIntensity,
                rec,
                headline,
                subInfo,
                feedback
        );
    }

    private String formatDataTime(String dataTime) {
        if (TextUtils.isEmpty(dataTime)) {
            return "-";
        }
        String trimmed = dataTime.trim();
        int spaceIdx = trimmed.indexOf(' ');
        if (spaceIdx >= 0 && spaceIdx + 1 < trimmed.length()) {
            return trimmed.substring(spaceIdx + 1);
        }
        return trimmed;
    }

    private String buildCurrentAirSummary() {
        AirQualityTheme theme = AirQualityTheme.fromGrade(currentAirState.khaiGrade);
        String cai = currentAirState.khaiValue != null ? String.valueOf(currentAirState.khaiValue) : "-";
        String pm25 = currentAirState.pm25Value != null ? currentAirState.pm25Value + "㎍/㎥" : "-";
        String pm10 = currentAirState.pm10Value != null ? currentAirState.pm10Value + "㎍/㎥" : "-";
        return "CAI " + cai + " (" + theme.gradeLabel + "), PM2.5 " + pm25 + ", PM10 " + pm10
                + " (" + currentAirState.stationName + ")";
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    private void requestFreshOrLastLocation(LocationResultCallback callback) {
        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) {
            callback.onLocation(null);
            return;
        }

        // 에뮬레이터 Extended Controls(Set Location) 및 실기기 이동 시 최신 좌표를 즉시 받기 위해
        // 캐시된 lastKnown보다 실시간 단일 위치 요청(GPS 우선)을 먼저 수행하고, 실패/타임아웃 시 캐시 폴백.
        String provider = selectPreferredLocationProvider(lm);
        if (provider == null) {
            callback.onLocation(getLastKnownLocation());
            return;
        }

        Handler handler = new Handler(Looper.getMainLooper());
        final boolean[] delivered = {false};

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            CancellationSignal cancellationSignal = new CancellationSignal();
            Runnable timeoutTask = () -> {
                if (!delivered[0]) {
                    delivered[0] = true;
                    cancellationSignal.cancel();
                    callback.onLocation(getLastKnownLocation());
                }
            };
            handler.postDelayed(timeoutTask, GPS_CURRENT_LOCATION_TIMEOUT_MS);
            try {
                lm.getCurrentLocation(
                        provider,
                        cancellationSignal,
                        ContextCompat.getMainExecutor(this),
                        location -> {
                            if (!delivered[0]) {
                                delivered[0] = true;
                                handler.removeCallbacks(timeoutTask);
                                callback.onLocation(location != null ? location : getLastKnownLocation());
                            }
                        }
                );
                return;
            } catch (Exception ignored) {
                handler.removeCallbacks(timeoutTask);
            }
        } else {
            final LocationListener[] listenerHolder = new LocationListener[1];
            Runnable timeoutTask = () -> {
                if (!delivered[0]) {
                    delivered[0] = true;
                    if (listenerHolder[0] != null) {
                        lm.removeUpdates(listenerHolder[0]);
                    }
                    callback.onLocation(getLastKnownLocation());
                }
            };
            LocationListener singleShotListener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    if (!delivered[0]) {
                        delivered[0] = true;
                        handler.removeCallbacks(timeoutTask);
                        lm.removeUpdates(this);
                        callback.onLocation(location);
                    }
                }
            };
            listenerHolder[0] = singleShotListener;
            handler.postDelayed(timeoutTask, GPS_CURRENT_LOCATION_TIMEOUT_MS);
            try {
                lm.requestLocationUpdates(provider, 0L, 0f, singleShotListener, Looper.getMainLooper());
                return;
            } catch (Exception ignored) {
                handler.removeCallbacks(timeoutTask);
            }
        }

        callback.onLocation(getLastKnownLocation());
    }

    private String selectPreferredLocationProvider(LocationManager lm) {
        if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            return LocationManager.GPS_PROVIDER;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)) {
            return LocationManager.FUSED_PROVIDER;
        }
        if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            return LocationManager.NETWORK_PROVIDER;
        }
        List<String> enabledProviders = lm.getProviders(true);
        return enabledProviders.isEmpty() ? null : enabledProviders.get(0);
    }

    @SuppressLint("MissingPermission")
    private Location getLastKnownLocation() {
        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) {
            return null;
        }
        Location best = null;
        for (String provider : lm.getProviders(true)) {
            Location l = lm.getLastKnownLocation(provider);
            if (l == null) {
                continue;
            }
            if (best == null) {
                best = l;
            } else {
                long timeDelta = l.getTime() - best.getTime();
                if (timeDelta > 30_000L) {
                    best = l;
                } else if (timeDelta >= -30_000L && l.getAccuracy() < best.getAccuracy()) {
                    best = l;
                }
            }
        }
        return best;
    }

    private String safeErrorText(Throwable t) {
        return (t != null && !TextUtils.isEmpty(t.getMessage())) ? t.getMessage() : "네트워크 오류";
    }

    private StationAirState createDemoStateForGrade(String station, int index) {
        switch (index) {
            case 1:
                return new StationAirState(
                        station, 52, 24, 0.045, "21° · 54%", 68, "2", "무난한 야외 활동 가능"
                );
            case 2:
                return new StationAirState(
                        station, 96, 48, 0.072, "25° · 58%", 138, "3", "장시간 야외 활동 주의"
                );
            case 3:
                return new StationAirState(
                        station, 182, 96, 0.031, "34° · 65%", 264, "4", "실외 운동 자제"
                );
            case 0:
            default:
                return new StationAirState(
                        station, 24, 12, 0.031, "19° · 48%", 32, "1", "야외 러닝 최적 환경"
                );
        }
    }
}

package com.vtvgotv.kitkat.ui;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import android.text.InputType;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.model.GlideUrl;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.data.EpgRepository;
import com.vtvgotv.kitkat.data.PlaylistRepository;
import com.vtvgotv.kitkat.data.SampleCatalog;
import com.vtvgotv.kitkat.model.Channel;
import com.vtvgotv.kitkat.network.NetworkClient;
import com.vtvgotv.kitkat.player.PlayerActivity;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import okhttp3.Call;

public class MainActivity extends AppCompatActivity {

    private View loadingOverlay;
    private View drawerOverlay;
    private View epgOverlay;
    private View settingsOverlay;
    private View aboutOverlay;
    private View exitOverlay;
    private boolean autoSlideEnabled = true;
    private boolean reduceMotionEnabled = false;
    private RecyclerView rvDrawerMenu;
    private RecyclerView rvEpgGrid;
    private RecyclerView rvHeroCarousel;
    private LinearLayoutManager heroLayoutManager;
    private View[] dots;
    private int currentBannerPos = 0;
    private final Handler autoSlideHandler = new Handler(Looper.getMainLooper());

    private ChannelAdapter vtvAdapter;
    private ChannelAdapter essentialAdapter;
    private ChannelAdapter localAdapter;
    private ChannelAdapter intlAdapter;
    private ChannelAdapter cabAdapter;
    private ChannelAdapter sctvAdapter;
    private ChannelAdapter entertainmentAdapter;
    private EpgAdapter epgAdapter;

    private ArrayList<Channel> vtvChannels = new ArrayList<>();
    private ArrayList<Channel> essentialChannels = new ArrayList<>();
    private ArrayList<Channel> localChannels = new ArrayList<>();
    private ArrayList<Channel> intlChannels = new ArrayList<>();
    private ArrayList<Channel> cabChannels = new ArrayList<>();
    private ArrayList<Channel> sctvChannels = new ArrayList<>();
    private ArrayList<Channel> entertainmentItems = new ArrayList<>();
    private ArrayList<Channel> epgChannels = new ArrayList<>();

    private final Runnable autoSlideRunnable = new Runnable() {
        @Override
        public void run() {
            if (autoSlideEnabled && rvHeroCarousel != null && !rvHeroCarousel.hasFocus()) {
                currentBannerPos = (currentBannerPos + 1) % 3;
                if (reduceMotionEnabled) {
                    rvHeroCarousel.scrollToPosition(currentBannerPos);
                } else {
                    rvHeroCarousel.smoothScrollToPosition(currentBannerPos);
                }
                updateDots(currentBannerPos);
            }
            autoSlideHandler.postDelayed(this, 10000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Glide.get(this).getRegistry().replace(
                GlideUrl.class,
                InputStream.class,
                new OkHttpUrlLoader.Factory((Call.Factory) NetworkClient.getInstance().getClient())
        );

        loadingOverlay = findViewById(R.id.loadingOverlay);
        drawerOverlay = findViewById(R.id.drawerOverlay);
        epgOverlay = findViewById(R.id.epgOverlay);
        settingsOverlay = findViewById(R.id.settingsOverlay);
        aboutOverlay = findViewById(R.id.aboutOverlay);
        exitOverlay = findViewById(R.id.exitOverlay);
        SharedPreferences prefs = getSharedPreferences("vtvgo_lite_prefs", MODE_PRIVATE);
        autoSlideEnabled = prefs.getBoolean("auto_slide", true);
        reduceMotionEnabled = prefs.getBoolean("reduce_motion", false);

        setupHeroCarousel();
        setupDrawerAndOverlays();

        RecyclerView rvTopPills = findViewById(R.id.rvTopPills);
        rvTopPills.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        List<String> pills = Arrays.asList("Trang chủ", "Truyền hình", "Thiết yếu", "Địa phương", "Quốc tế", "VTVcab", "SCTV", "Giải trí", "Cài đặt");
        rvTopPills.setAdapter(new TopPillAdapter(pills, (pos, title) -> {
            if (pos == 1) findViewById(R.id.rvChannels).requestFocus();
            else if (pos == 2) findViewById(R.id.rvEssentialChannels).requestFocus();
            else if (pos == 3) findViewById(R.id.rvLocalChannels).requestFocus();
            else if (pos == 4) findViewById(R.id.rvIntlChannels).requestFocus();
            else if (pos == 5) findViewById(R.id.rvVtvCab).requestFocus();
            else if (pos == 6) findViewById(R.id.rvSctv).requestFocus();
            else if (pos == 7) findViewById(R.id.rvEntertainment).requestFocus();
            else if (pos == 8) openSettings();
        }));

        vtvAdapter = createChannelAdapter(() -> vtvChannels);
        essentialAdapter = createChannelAdapter(() -> essentialChannels);
        localAdapter = createChannelAdapter(() -> localChannels);
        intlAdapter = createChannelAdapter(() -> intlChannels);
        cabAdapter = createChannelAdapter(() -> cabChannels);
        sctvAdapter = createChannelAdapter(() -> sctvChannels);
        entertainmentAdapter = createChannelAdapter(() -> entertainmentItems);

        setupHorizontalRow(R.id.rvChannels, vtvAdapter);
        setupHorizontalRow(R.id.rvEssentialChannels, essentialAdapter);
        setupHorizontalRow(R.id.rvLocalChannels, localAdapter);
        setupHorizontalRow(R.id.rvIntlChannels, intlAdapter);
        setupHorizontalRow(R.id.rvVtvCab, cabAdapter);
        setupHorizontalRow(R.id.rvSctv, sctvAdapter);
        setupHorizontalRow(R.id.rvEntertainment, entertainmentAdapter);

        vtvChannels = new ArrayList<>(SampleCatalog.getVtvChannels());
        essentialChannels = new ArrayList<>(SampleCatalog.getEssentialChannels());
        localChannels = new ArrayList<>(SampleCatalog.getLocalChannels());
        intlChannels = new ArrayList<>(SampleCatalog.getInternationalChannels());
        cabChannels = new ArrayList<>(SampleCatalog.getVtvCabChannels());
        sctvChannels = new ArrayList<>(SampleCatalog.getSctvChannels());
        entertainmentItems = new ArrayList<>(SampleCatalog.getEntertainmentItems());
        refreshAdapters();

        autoSlideHandler.postDelayed(this::hideLoading, 1500);
        autoSlideHandler.postDelayed(autoSlideRunnable, 10000);

        PlaylistRepository.loadChannelsAsync(this, (allChannels, fromNetwork) -> {
            applyLoadedChannels(allChannels, fromNetwork);
            hideLoading();
        });
    }

    private void setupDrawerAndOverlays() {
        findViewById(R.id.btnOpenDrawer).setOnClickListener(v -> openDrawer());

        rvDrawerMenu = findViewById(R.id.rvDrawerMenu);
        rvDrawerMenu.setLayoutManager(new LinearLayoutManager(this));
        List<String> drawerItems = Arrays.asList(
                "Trang chủ", "Truyền hình", "Lịch phát sóng", "Kênh thiết yếu", "Địa phương", "Quốc tế", "VTVcab", "SCTV", "Giải trí", "Cài đặt"
        );
        rvDrawerMenu.setAdapter(new DrawerAdapter(drawerItems, (pos, title) -> {
            drawerOverlay.setVisibility(View.GONE);
            if (pos == 1) findViewById(R.id.rvChannels).requestFocus();
            else if (pos == 2) openEpg();
            else if (pos == 3) findViewById(R.id.rvEssentialChannels).requestFocus();
            else if (pos == 4) findViewById(R.id.rvLocalChannels).requestFocus();
            else if (pos == 5) findViewById(R.id.rvIntlChannels).requestFocus();
            else if (pos == 6) findViewById(R.id.rvVtvCab).requestFocus();
            else if (pos == 7) findViewById(R.id.rvSctv).requestFocus();
            else if (pos == 8) findViewById(R.id.rvEntertainment).requestFocus();
            else if (pos == 9) openSettings();
        }));

        rvEpgGrid = findViewById(R.id.rvEpgGrid);
        rvEpgGrid.setLayoutManager(new GridLayoutManager(this, 3));
        epgAdapter = new EpgAdapter((ch, pos) -> openPlayer(epgChannels.isEmpty() ? vtvChannels : epgChannels, pos));
        rvEpgGrid.setAdapter(epgAdapter);
        findViewById(R.id.btnCloseEpg).setOnClickListener(v -> epgOverlay.setVisibility(View.GONE));

        drawerOverlay.setOnClickListener(v -> drawerOverlay.setVisibility(View.GONE));

        TextView btnSettingAutoSlide = findViewById(R.id.btnSettingAutoSlide);
        btnSettingAutoSlide.setText("Tự động chuyển banner (10 giây): " + (autoSlideEnabled ? "Bật" : "Tắt"));
        btnSettingAutoSlide.setOnClickListener(v -> {
            autoSlideEnabled = !autoSlideEnabled;
            getSharedPreferences("vtvgo_lite_prefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("auto_slide", autoSlideEnabled)
                    .apply();
            btnSettingAutoSlide.setText("Tự động chuyển banner (10 giây): " + (autoSlideEnabled ? "Bật" : "Tắt"));
        });

        TextView btnSettingReduceMotion = findViewById(R.id.btnSettingReduceMotion);
        btnSettingReduceMotion.setText("Chế độ giảm chuyển động: " + (reduceMotionEnabled ? "Bật" : "Tắt"));
        btnSettingReduceMotion.setOnClickListener(v -> {
            reduceMotionEnabled = !reduceMotionEnabled;
            getSharedPreferences("vtvgo_lite_prefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("reduce_motion", reduceMotionEnabled)
                    .apply();
            btnSettingReduceMotion.setText("Chế độ giảm chuyển động: " + (reduceMotionEnabled ? "Bật" : "Tắt"));
        });
        findViewById(R.id.btnSettingCustomIptv).setOnClickListener(v -> showCustomIptvDialog());
        findViewById(R.id.btnSettingReloadM3u).setOnClickListener(v -> {
            Toast.makeText(this, "Đang tải lại danh sách kênh M3U...", Toast.LENGTH_SHORT).show();
            PlaylistRepository.loadChannelsAsync(this, this::applyLoadedChannels);
        });
        findViewById(R.id.btnSettingClearCache).setOnClickListener(v -> {
            Glide.get(this).clearMemory();
            new Thread(() -> Glide.get(getApplicationContext()).clearDiskCache()).start();
            Toast.makeText(this, "Đã xóa bộ nhớ đệm", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnSettingAbout).setOnClickListener(v -> {
            aboutOverlay.setVisibility(View.VISIBLE);
            aboutOverlay.bringToFront();
            findViewById(R.id.btnCloseAbout).requestFocus();
        });
        findViewById(R.id.btnCloseAbout).setOnClickListener(v -> {
            aboutOverlay.setVisibility(View.GONE);
            findViewById(R.id.btnSettingAbout).requestFocus();
        });
        findViewById(R.id.btnCloseSettings).setOnClickListener(v -> settingsOverlay.setVisibility(View.GONE));

        findViewById(R.id.btnExitConfirm).setOnClickListener(v -> finish());
        findViewById(R.id.btnExitCancel).setOnClickListener(v -> exitOverlay.setVisibility(View.GONE));
    }

    private void openDrawer() {
        drawerOverlay.setVisibility(View.VISIBLE);
        drawerOverlay.bringToFront();
        rvDrawerMenu.requestFocus();
    }

    private void openEpg() {
        epgChannels = new ArrayList<>();
        epgChannels.addAll(vtvChannels);
        epgChannels.addAll(cabChannels);
        epgAdapter.setChannels(epgChannels);
        epgOverlay.setVisibility(View.VISIBLE);
        epgOverlay.bringToFront();
        rvEpgGrid.requestFocus();
        EpgRepository.loadTodayEpgAsync((schedules, fromNetwork) -> {
            epgAdapter.setSchedules(schedules);
            TextView tvHeader = findViewById(R.id.tvEpgHeader);
            if (tvHeader != null) {
                tvHeader.setText(fromNetwork
                        ? "Lịch phát sóng hôm nay • vtv.vn / vtvgo.vn / vtvcab.vn"
                        : "Lịch phát sóng hôm nay (ngoại tuyến)");
            }
        });
    }

    private void openSettings() {
        settingsOverlay.setVisibility(View.VISIBLE);
        settingsOverlay.bringToFront();
        findViewById(R.id.btnSettingAutoSlide).requestFocus();
    }

    private void handleBackAction() {
        if (aboutOverlay.getVisibility() == View.VISIBLE) {
            aboutOverlay.setVisibility(View.GONE);
            findViewById(R.id.btnSettingAbout).requestFocus();
            return;
        }
        if (settingsOverlay.getVisibility() == View.VISIBLE) {
            settingsOverlay.setVisibility(View.GONE);
            return;
        }
        if (epgOverlay.getVisibility() == View.VISIBLE) {
            epgOverlay.setVisibility(View.GONE);
            return;
        }
        if (exitOverlay.getVisibility() == View.VISIBLE) {
            exitOverlay.setVisibility(View.GONE);
            return;
        }
        if (drawerOverlay.getVisibility() == View.VISIBLE) {
            drawerOverlay.setVisibility(View.GONE);
            exitOverlay.setVisibility(View.VISIBLE);
            exitOverlay.bringToFront();
            findViewById(R.id.btnExitCancel).requestFocus();
            return;
        }
        openDrawer();
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        handleBackAction();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            openDrawer();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void setupHeroCarousel() {
        rvHeroCarousel = findViewById(R.id.rvHeroCarousel);
        dots = new View[]{findViewById(R.id.dot0), findViewById(R.id.dot1), findViewById(R.id.dot2)};
        heroLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvHeroCarousel.setLayoutManager(heroLayoutManager);
        new PagerSnapHelper().attachToRecyclerView(rvHeroCarousel);

        List<Integer> banners = Arrays.asList(
                R.drawable.hero_banner_1,
                R.drawable.hero_banner_2,
                R.drawable.hero_banner_3
        );
        rvHeroCarousel.setAdapter(new HeroBannerAdapter(banners, pos -> {
            if (pos == 2 && !cabChannels.isEmpty()) {
                openPlayer(cabChannels, 0);
            } else if (!vtvChannels.isEmpty()) {
                openPlayer(vtvChannels, 0);
            }
        }));

        rvHeroCarousel.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    int pos = heroLayoutManager.findFirstCompletelyVisibleItemPosition();
                    if (pos == RecyclerView.NO_POSITION) {
                        pos = heroLayoutManager.findFirstVisibleItemPosition();
                    }
                    if (pos >= 0 && pos < 3) {
                        currentBannerPos = pos;
                        updateDots(pos);
                    }
                }
            }
        });
    }

    private void updateDots(int active) {
        if (dots == null) return;
        float density = getResources().getDisplayMetrics().density;
        int activeW = Math.round(24 * density);
        int inactiveW = Math.round(8 * density);
        for (int i = 0; i < dots.length; i++) {
            final View dot = dots[i];
            final boolean isActive = (i == active);
            int targetW = isActive ? activeW : inactiveW;
            int startW = dot.getLayoutParams().width;
            dot.setBackgroundColor(isActive ? 0xFFFFFFFF : 0x55FFFFFF);
            if (reduceMotionEnabled) {
                dot.setAlpha(isActive ? 1f : 0.45f);
                if (startW != targetW) {
                    ViewGroup.LayoutParams lp = dot.getLayoutParams();
                    lp.width = targetW;
                    dot.setLayoutParams(lp);
                }
            } else {
                dot.animate().alpha(isActive ? 1f : 0.45f).setDuration(280).start();
                if (startW != targetW) {
                    ValueAnimator anim = ValueAnimator.ofInt(startW, targetW);
                    anim.setDuration(280);
                    anim.setInterpolator(new DecelerateInterpolator());
                    anim.addUpdateListener(animation -> {
                        ViewGroup.LayoutParams lp = dot.getLayoutParams();
                        lp.width = (int) animation.getAnimatedValue();
                        dot.setLayoutParams(lp);
                    });
                    anim.start();
                }
            }
        }
    }

    private void hideLoading() {
        if (loadingOverlay != null && loadingOverlay.getVisibility() == View.VISIBLE) {
            if (reduceMotionEnabled) {
                loadingOverlay.setVisibility(View.GONE);
                findViewById(R.id.rvChannels).requestFocus();
            } else {
                loadingOverlay.animate().alpha(0f).setDuration(220).withEndAction(() -> {
                    loadingOverlay.setVisibility(View.GONE);
                    findViewById(R.id.rvChannels).requestFocus();
                }).start();
            }
        }
    }

    @Override
    protected void onDestroy() {
        autoSlideHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private interface ListProvider {
        ArrayList<Channel> get();
    }

    private ChannelAdapter createChannelAdapter(ListProvider provider) {
        return new ChannelAdapter(new ChannelAdapter.OnChannelActionListener() {
            @Override
            public void onChannelClicked(Channel channel, int position) {
                openPlayer(provider.get(), position);
            }

            @Override
            public void onChannelFocused(Channel channel) {
            }
        });
    }

    private void setupHorizontalRow(int viewId, ChannelAdapter adapter) {
        RecyclerView rv = findViewById(viewId);
        rv.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayoutManager lm = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        lm.setReverseLayout(false);
        rv.setLayoutManager(lm);
        rv.setAdapter(adapter);
    }

    private void applyLoadedChannels(List<Channel> allChannels, boolean fromNetwork) {
        if (!fromNetwork) {
            Toast.makeText(this, "Không tải được danh sách M3U từ mạng, đang dùng danh sách mẫu", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Đã tải " + allChannels.size() + " kênh từ M3U", Toast.LENGTH_SHORT).show();
        }
        ArrayList<Channel> vtv = new ArrayList<>();
        ArrayList<Channel> essential = new ArrayList<>();
        ArrayList<Channel> local = new ArrayList<>();
        ArrayList<Channel> intl = new ArrayList<>();
        ArrayList<Channel> cab = new ArrayList<>();
        ArrayList<Channel> sctv = new ArrayList<>();
        for (Channel c : allChannels) {
            String lowerName = c.name == null ? "" : c.name.toLowerCase(java.util.Locale.ROOT).trim();
            boolean isEssential = lowerName.equals("vtv1")
                    || lowerName.startsWith("vtv1 ")
                    || lowerName.contains("antv")
                    || lowerName.contains("qpvn");
            if (isEssential) {
                essential.add(c);
            }
            if ("Kênh VTV".equals(c.category)) {
                vtv.add(c);
            } else if ("Quốc tế".equals(c.category)) {
                intl.add(c);
            } else if ("VTVcab".equals(c.category)) {
                cab.add(c);
            } else if ("SCTV".equals(c.category) || lowerName.contains("sctv")) {
                sctv.add(c);
            } else if (!lowerName.contains("antv") && !lowerName.contains("qpvn")) {
                local.add(c);
            }
        }
        if (!vtv.isEmpty()) vtvChannels = vtv;
        if (!essential.isEmpty()) essentialChannels = essential;
        if (!local.isEmpty()) localChannels = local;
        if (!intl.isEmpty()) intlChannels = intl;
        if (!cab.isEmpty()) cabChannels = cab;
        if (!sctv.isEmpty()) sctvChannels = sctv;
        refreshAdapters();
    }

    private void showCustomIptvDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint("https://example.com/list.m3u");
        input.setText(PlaylistRepository.getActiveUrl(this));
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Tùy chỉnh link IPTV (M3U)")
                .setMessage("Nhập đường dẫn danh sách M3U/M3U8 của bạn:")
                .setView(input)
                .setPositiveButton("Lưu & Tải lại", (dialog, which) -> {
                    String newUrl = input.getText().toString().trim();
                    if (newUrl.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập link hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    getSharedPreferences("vtvgo_lite_prefs", MODE_PRIVATE)
                            .edit()
                            .putString(PlaylistRepository.PREF_CUSTOM_M3U_URL, newUrl)
                            .apply();
                    Toast.makeText(this, "Đã lưu link IPTV, đang tải kênh...", Toast.LENGTH_SHORT).show();
                    PlaylistRepository.loadChannelsAsync(newUrl, this::applyLoadedChannels);
                })
                .setNeutralButton("Mặc định", (dialog, which) -> {
                    getSharedPreferences("vtvgo_lite_prefs", MODE_PRIVATE)
                            .edit()
                            .remove(PlaylistRepository.PREF_CUSTOM_M3U_URL)
                            .apply();
                    Toast.makeText(this, "Đã khôi phục link mặc định", Toast.LENGTH_SHORT).show();
                    PlaylistRepository.loadChannelsAsync(this, this::applyLoadedChannels);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void refreshAdapters() {
        vtvAdapter.setChannels(vtvChannels);
        essentialAdapter.setChannels(essentialChannels);
        localAdapter.setChannels(localChannels);
        intlAdapter.setChannels(intlChannels);
        cabAdapter.setChannels(cabChannels);
        sctvAdapter.setChannels(sctvChannels);
        entertainmentAdapter.setChannels(entertainmentItems);
        if (epgAdapter != null) epgAdapter.setChannels(vtvChannels);
    }

    private void openPlayer(ArrayList<Channel> list, int position) {
        Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_CHANNELS, list);
        intent.putExtra(PlayerActivity.EXTRA_INDEX, position);
        startActivity(intent);
    }
}

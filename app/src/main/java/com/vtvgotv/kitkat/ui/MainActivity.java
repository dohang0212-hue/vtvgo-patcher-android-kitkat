package com.vtvgotv.kitkat.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.model.GlideUrl;
import com.vtvgotv.kitkat.R;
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
    private View exitOverlay;
    private RecyclerView rvDrawerMenu;
    private RecyclerView rvEpgGrid;
    private RecyclerView rvHeroCarousel;
    private LinearLayoutManager heroLayoutManager;
    private View[] dots;
    private int currentBannerPos = 0;
    private final Handler autoSlideHandler = new Handler(Looper.getMainLooper());

    private ChannelAdapter vtvAdapter;
    private ChannelAdapter localAdapter;
    private ChannelAdapter intlAdapter;
    private ChannelAdapter primeAdapter;
    private ChannelAdapter cabAdapter;
    private ChannelAdapter vodMoviesAdapter;
    private ChannelAdapter vodDramaAdapter;
    private ChannelAdapter vodAnimeAdapter;
    private ChannelAdapter entertainmentAdapter;
    private EpgAdapter epgAdapter;

    private ArrayList<Channel> vtvChannels = new ArrayList<>();
    private ArrayList<Channel> localChannels = new ArrayList<>();
    private ArrayList<Channel> intlChannels = new ArrayList<>();
    private ArrayList<Channel> primeChannels = new ArrayList<>();
    private ArrayList<Channel> cabChannels = new ArrayList<>();
    private ArrayList<Channel> vodMovies = new ArrayList<>();
    private ArrayList<Channel> vodDrama = new ArrayList<>();
    private ArrayList<Channel> vodAnime = new ArrayList<>();
    private ArrayList<Channel> entertainmentItems = new ArrayList<>();

    private final Runnable autoSlideRunnable = new Runnable() {
        @Override
        public void run() {
            if (rvHeroCarousel != null && !rvHeroCarousel.hasFocus()) {
                currentBannerPos = (currentBannerPos + 1) % 3;
                rvHeroCarousel.smoothScrollToPosition(currentBannerPos);
                updateDots(currentBannerPos);
            }
            autoSlideHandler.postDelayed(this, 4500);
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
        exitOverlay = findViewById(R.id.exitOverlay);

        setupHeroCarousel();
        setupDrawerAndOverlays();

        RecyclerView rvTopPills = findViewById(R.id.rvTopPills);
        rvTopPills.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        List<String> pills = Arrays.asList("Trang chủ", "Truyền hình", "VTV Prime", "VTVcab", "VOD", "Giải trí");
        rvTopPills.setAdapter(new TopPillAdapter(pills, (pos, title) -> {
            if (pos == 1) findViewById(R.id.rvChannels).requestFocus();
            else if (pos == 2) findViewById(R.id.rvVtvPrime).requestFocus();
            else if (pos == 3) findViewById(R.id.rvVtvCab).requestFocus();
            else if (pos == 4) findViewById(R.id.rvVodMovies).requestFocus();
            else if (pos == 5) findViewById(R.id.rvEntertainment).requestFocus();
        }));

        vtvAdapter = createChannelAdapter(() -> vtvChannels);
        localAdapter = createChannelAdapter(() -> localChannels);
        intlAdapter = createChannelAdapter(() -> intlChannels);
        primeAdapter = createChannelAdapter(() -> primeChannels);
        cabAdapter = createChannelAdapter(() -> cabChannels);
        vodMoviesAdapter = createChannelAdapter(() -> vodMovies);
        vodDramaAdapter = createChannelAdapter(() -> vodDrama);
        vodAnimeAdapter = createChannelAdapter(() -> vodAnime);
        entertainmentAdapter = createChannelAdapter(() -> entertainmentItems);

        setupHorizontalRow(R.id.rvChannels, vtvAdapter);
        setupHorizontalRow(R.id.rvLocalChannels, localAdapter);
        setupHorizontalRow(R.id.rvIntlChannels, intlAdapter);
        setupHorizontalRow(R.id.rvVtvPrime, primeAdapter);
        setupHorizontalRow(R.id.rvVtvCab, cabAdapter);
        setupHorizontalRow(R.id.rvVodMovies, vodMoviesAdapter);
        setupHorizontalRow(R.id.rvVodDrama, vodDramaAdapter);
        setupHorizontalRow(R.id.rvVodAnime, vodAnimeAdapter);
        setupHorizontalRow(R.id.rvEntertainment, entertainmentAdapter);

        vtvChannels = new ArrayList<>(SampleCatalog.getVtvChannels());
        localChannels = new ArrayList<>(SampleCatalog.getLocalChannels());
        intlChannels = new ArrayList<>(SampleCatalog.getInternationalChannels());
        primeChannels = new ArrayList<>(SampleCatalog.getVtvPrimeChannels());
        cabChannels = new ArrayList<>(SampleCatalog.getVtvCabChannels());
        vodMovies = new ArrayList<>(SampleCatalog.getVodMovies());
        vodDrama = new ArrayList<>(SampleCatalog.getVodDrama());
        vodAnime = new ArrayList<>(SampleCatalog.getVodAnime());
        entertainmentItems = new ArrayList<>(SampleCatalog.getEntertainmentItems());
        refreshAdapters();

        autoSlideHandler.postDelayed(this::hideLoading, 1500);
        autoSlideHandler.postDelayed(autoSlideRunnable, 4500);

        PlaylistRepository.loadChannelsAsync((allChannels, fromNetwork) -> {
            if (!fromNetwork) {
                Toast.makeText(this, "Không tải được danh sách M3U từ mạng, đang dùng danh sách mẫu", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Đã tải " + allChannels.size() + " kênh từ M3U", Toast.LENGTH_SHORT).show();
            }
            ArrayList<Channel> vtv = new ArrayList<>();
            ArrayList<Channel> local = new ArrayList<>();
            ArrayList<Channel> intl = new ArrayList<>();
            ArrayList<Channel> prime = new ArrayList<>();
            ArrayList<Channel> cab = new ArrayList<>();
            for (Channel c : allChannels) {
                if ("Kênh VTV".equals(c.category)) vtv.add(c);
                else if ("Quốc tế".equals(c.category)) intl.add(c);
                else if ("VTV Prime".equals(c.category)) prime.add(c);
                else if ("VTVcab".equals(c.category)) cab.add(c);
                else local.add(c);
            }
            if (!vtv.isEmpty()) vtvChannels = vtv;
            if (!local.isEmpty()) localChannels = local;
            if (!intl.isEmpty()) intlChannels = intl;
            if (!prime.isEmpty()) primeChannels = prime;
            if (!cab.isEmpty()) cabChannels = cab;
            refreshAdapters();
            hideLoading();
        });
    }

    private void setupDrawerAndOverlays() {
        findViewById(R.id.btnOpenDrawer).setOnClickListener(v -> openDrawer());

        rvDrawerMenu = findViewById(R.id.rvDrawerMenu);
        rvDrawerMenu.setLayoutManager(new LinearLayoutManager(this));
        List<String> drawerItems = Arrays.asList(
                "Trang chủ", "Truyền hình", "Lịch phát sóng", "VTV Prime", "VTVcab", "VOD", "Giải trí"
        );
        rvDrawerMenu.setAdapter(new DrawerAdapter(drawerItems, (pos, title) -> {
            drawerOverlay.setVisibility(View.GONE);
            if (pos == 1) findViewById(R.id.rvChannels).requestFocus();
            else if (pos == 2) openEpg();
            else if (pos == 3) findViewById(R.id.rvVtvPrime).requestFocus();
            else if (pos == 4) findViewById(R.id.rvVtvCab).requestFocus();
            else if (pos == 5) findViewById(R.id.rvVodMovies).requestFocus();
            else if (pos == 6) findViewById(R.id.rvEntertainment).requestFocus();
        }));

        rvEpgGrid = findViewById(R.id.rvEpgGrid);
        rvEpgGrid.setLayoutManager(new GridLayoutManager(this, 3));
        epgAdapter = new EpgAdapter((ch, pos) -> openPlayer(vtvChannels, pos));
        rvEpgGrid.setAdapter(epgAdapter);
        findViewById(R.id.btnCloseEpg).setOnClickListener(v -> epgOverlay.setVisibility(View.GONE));

        findViewById(R.id.btnExitConfirm).setOnClickListener(v -> finish());
        findViewById(R.id.btnExitCancel).setOnClickListener(v -> exitOverlay.setVisibility(View.GONE));
    }

    private void openDrawer() {
        drawerOverlay.setVisibility(View.VISIBLE);
        drawerOverlay.bringToFront();
        rvDrawerMenu.requestFocus();
    }

    private void openEpg() {
        epgAdapter.setChannels(vtvChannels);
        epgOverlay.setVisibility(View.VISIBLE);
        epgOverlay.bringToFront();
        rvEpgGrid.requestFocus();
    }

    private void handleBackAction() {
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
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            handleBackAction();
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
        for (int i = 0; i < dots.length; i++) {
            dots[i].setBackgroundColor(i == active ? 0xFFFFFFFF : 0x55FFFFFF);
        }
    }

    private void hideLoading() {
        if (loadingOverlay != null && loadingOverlay.getVisibility() == View.VISIBLE) {
            loadingOverlay.animate().alpha(0f).setDuration(220).withEndAction(() -> {
                loadingOverlay.setVisibility(View.GONE);
                findViewById(R.id.rvChannels).requestFocus();
            }).start();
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
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(adapter);
    }

    private void refreshAdapters() {
        vtvAdapter.setChannels(vtvChannels);
        localAdapter.setChannels(localChannels);
        intlAdapter.setChannels(intlChannels);
        primeAdapter.setChannels(primeChannels);
        cabAdapter.setChannels(cabChannels);
        vodMoviesAdapter.setChannels(vodMovies);
        vodDramaAdapter.setChannels(vodDrama);
        vodAnimeAdapter.setChannels(vodAnime);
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

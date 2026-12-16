package com.vtvgotv.kitkat.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.data.PlaylistRepository;
import com.vtvgotv.kitkat.data.SampleCatalog;
import com.vtvgotv.kitkat.model.Channel;
import com.vtvgotv.kitkat.player.PlayerActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private View loadingOverlay;
    private TextView tvHeroTitle;
    private TextView tvHeroSubtitle;

    private ChannelAdapter vtvAdapter;
    private ChannelAdapter localAdapter;
    private ChannelAdapter intlAdapter;
    private ChannelAdapter primeAdapter;
    private ChannelAdapter cabAdapter;
    private ChannelAdapter vodMoviesAdapter;
    private ChannelAdapter vodDramaAdapter;
    private ChannelAdapter vodAnimeAdapter;
    private ChannelAdapter entertainmentAdapter;

    private ArrayList<Channel> vtvChannels = new ArrayList<>();
    private ArrayList<Channel> localChannels = new ArrayList<>();
    private ArrayList<Channel> intlChannels = new ArrayList<>();
    private ArrayList<Channel> primeChannels = new ArrayList<>();
    private ArrayList<Channel> cabChannels = new ArrayList<>();
    private ArrayList<Channel> vodMovies = new ArrayList<>();
    private ArrayList<Channel> vodDrama = new ArrayList<>();
    private ArrayList<Channel> vodAnime = new ArrayList<>();
    private ArrayList<Channel> entertainmentItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loadingOverlay = findViewById(R.id.loadingOverlay);
        tvHeroTitle = findViewById(R.id.tvHeroTitle);
        tvHeroSubtitle = findViewById(R.id.tvHeroSubtitle);
        View heroCard = findViewById(R.id.heroCard);

        RecyclerView rvTopPills = findViewById(R.id.rvTopPills);
        rvTopPills.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        List<String> pills = Arrays.asList("Trang chủ", "Truyền hình", "VTV Prime", "VTVcab", "VOD", "Giải trí");
        rvTopPills.setAdapter(new TopPillAdapter(pills, (pos, title) -> {
            tvHeroTitle.setText(title);
            tvHeroSubtitle.setText("Nội dung chọn lọc • Không quảng cáo");
            if (pos == 2) findViewById(R.id.rvVtvPrime).requestFocus();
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

        heroCard.setOnClickListener(v -> {
            if (!vtvChannels.isEmpty()) {
                openPlayer(vtvChannels, 0);
            }
        });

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

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this::hideLoading, 1500);

        PlaylistRepository.loadChannelsAsync(allChannels -> {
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
                tvHeroTitle.setText(channel.name);
                tvHeroSubtitle.setText(channel.category + " • Nhấn OK để phát");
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
    }

    private void hideLoading() {
        if (loadingOverlay != null && loadingOverlay.getVisibility() == View.VISIBLE) {
            loadingOverlay.animate().alpha(0f).setDuration(220).withEndAction(() -> {
                loadingOverlay.setVisibility(View.GONE);
                findViewById(R.id.rvChannels).requestFocus();
            }).start();
        }
    }

    private void openPlayer(ArrayList<Channel> list, int position) {
        Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_CHANNELS, list);
        intent.putExtra(PlayerActivity.EXTRA_INDEX, position);
        startActivity(intent);
    }
}

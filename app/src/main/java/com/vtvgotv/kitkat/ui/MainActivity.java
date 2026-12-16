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

    private TextView tvHeroTitle;
    private TextView tvHeroSubtitle;
    private ChannelAdapter vtvAdapter;
    private ChannelAdapter localAdapter;
    private ChannelAdapter intlAdapter;
    private ChannelAdapter entertainmentAdapter;
    private VodAdapter vodAdapter;

    private ArrayList<Channel> vtvChannels = new ArrayList<>();
    private ArrayList<Channel> localChannels = new ArrayList<>();
    private ArrayList<Channel> intlChannels = new ArrayList<>();
    private ArrayList<Channel> entertainmentItems = new ArrayList<>();
    private ArrayList<Channel> vodSeries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvHeroTitle = findViewById(R.id.tvHeroTitle);
        tvHeroSubtitle = findViewById(R.id.tvHeroSubtitle);
        View heroCard = findViewById(R.id.heroCard);

        RecyclerView rvTopPills = findViewById(R.id.rvTopPills);
        rvTopPills.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        List<String> pills = Arrays.asList("Tổng hợp", "VTV", "Địa phương", "Quốc tế", "Giải trí");
        rvTopPills.setAdapter(new TopPillAdapter(pills, (pos, title) -> {
            tvHeroTitle.setText(title);
            tvHeroSubtitle.setText("Nội dung chọn lọc • Không quảng cáo");
            if (pos == 4) {
                findViewById(R.id.rvEntertainment).requestFocus();
            }
        }));

        vtvAdapter = createChannelAdapter(() -> vtvChannels);
        localAdapter = createChannelAdapter(() -> localChannels);
        intlAdapter = createChannelAdapter(() -> intlChannels);
        entertainmentAdapter = createChannelAdapter(() -> entertainmentItems);

        setupHorizontalRow(R.id.rvChannels, vtvAdapter);
        setupHorizontalRow(R.id.rvLocalChannels, localAdapter);
        setupHorizontalRow(R.id.rvIntlChannels, intlAdapter);
        setupHorizontalRow(R.id.rvEntertainment, entertainmentAdapter);

        RecyclerView rvVod = findViewById(R.id.rvVod);
        rvVod.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        vodAdapter = new VodAdapter((item, position) -> openPlayer(vodSeries, position));
        rvVod.setAdapter(vodAdapter);

        heroCard.setOnClickListener(v -> {
            if (!vtvChannels.isEmpty()) {
                openPlayer(vtvChannels, 0);
            }
        });

        vtvChannels = new ArrayList<>(SampleCatalog.getVtvChannels());
        localChannels = new ArrayList<>(SampleCatalog.getLocalChannels());
        intlChannels = new ArrayList<>(SampleCatalog.getInternationalChannels());
        entertainmentItems = new ArrayList<>(SampleCatalog.getEntertainmentItems());
        vodSeries = new ArrayList<>(SampleCatalog.getVodSeries());
        refreshAdapters();

        findViewById(R.id.rvChannels).requestFocus();

        PlaylistRepository.loadChannelsAsync(allChannels -> {
            ArrayList<Channel> vtv = new ArrayList<>();
            ArrayList<Channel> local = new ArrayList<>();
            ArrayList<Channel> intl = new ArrayList<>();
            for (Channel c : allChannels) {
                if ("Kênh VTV".equals(c.category)) {
                    vtv.add(c);
                } else if ("Quốc tế".equals(c.category)) {
                    intl.add(c);
                } else {
                    local.add(c);
                }
            }
            if (!vtv.isEmpty()) vtvChannels = vtv;
            if (!local.isEmpty()) localChannels = local;
            if (!intl.isEmpty()) intlChannels = intl;
            refreshAdapters();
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
        entertainmentAdapter.setChannels(entertainmentItems);
        vodAdapter.setItems(vodSeries);
    }

    private void openPlayer(ArrayList<Channel> list, int position) {
        Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_CHANNELS, list);
        intent.putExtra(PlayerActivity.EXTRA_INDEX, position);
        startActivity(intent);
    }
}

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
    private ChannelAdapter channelAdapter;
    private VodAdapter vodAdapter;
    private ArrayList<Channel> liveChannels = new ArrayList<>();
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
        List<String> pills = Arrays.asList("Tổng hợp", "Tin tức", "Giải trí", "Thể thao", "Giáo dục");
        rvTopPills.setAdapter(new TopPillAdapter(pills, (pos, title) -> {
            tvHeroTitle.setText(title);
            tvHeroSubtitle.setText("Nội dung chọn lọc • Không quảng cáo");
        }));

        RecyclerView rvChannels = findViewById(R.id.rvChannels);
        rvChannels.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        channelAdapter = new ChannelAdapter(new ChannelAdapter.OnChannelActionListener() {
            @Override
            public void onChannelClicked(Channel channel, int position) {
                openPlayer(liveChannels, position);
            }

            @Override
            public void onChannelFocused(Channel channel) {
                tvHeroTitle.setText(channel.name);
                tvHeroSubtitle.setText("Trực tiếp • Nhấn OK để phát");
            }
        });
        rvChannels.setAdapter(channelAdapter);

        RecyclerView rvVod = findViewById(R.id.rvVod);
        rvVod.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        vodAdapter = new VodAdapter((item, position) -> openPlayer(vodSeries, position));
        rvVod.setAdapter(vodAdapter);

        heroCard.setOnClickListener(v -> {
            if (!liveChannels.isEmpty()) {
                openPlayer(liveChannels, 0);
            }
        });

        liveChannels = new ArrayList<>(SampleCatalog.getChannels());
        vodSeries = new ArrayList<>(SampleCatalog.getVodSeries());
        channelAdapter.setChannels(liveChannels);
        vodAdapter.setItems(vodSeries);
        rvChannels.requestFocus();

        PlaylistRepository.loadChannelsAsync(channels -> {
            liveChannels = new ArrayList<>(channels);
            channelAdapter.setChannels(liveChannels);
        });
    }

    private void openPlayer(ArrayList<Channel> list, int position) {
        Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_CHANNELS, list);
        intent.putExtra(PlayerActivity.EXTRA_INDEX, position);
        startActivity(intent);
    }
}

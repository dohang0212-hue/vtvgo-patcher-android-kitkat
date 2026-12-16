package com.vtvgotv.kitkat.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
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

    private TextView tvSectionTitle;
    private TextView tvHeroTitle;
    private TextView tvHeroSubtitle;
    private ChannelAdapter channelAdapter;
    private ArrayList<Channel> liveChannels = new ArrayList<>();
    private ArrayList<Channel> currentList = new ArrayList<>();
    private int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        tvHeroTitle = findViewById(R.id.tvHeroTitle);
        tvHeroSubtitle = findViewById(R.id.tvHeroSubtitle);

        RecyclerView rvSidebar = findViewById(R.id.rvSidebar);
        rvSidebar.setLayoutManager(new LinearLayoutManager(this));

        List<String> menuItems = Arrays.asList("Trang chủ", "Truyền hình", "Kho Video", "Tìm kiếm", "Cài đặt");
        SidebarAdapter sidebarAdapter = new SidebarAdapter(menuItems, (pos, title) -> loadSection(pos, title));
        rvSidebar.setAdapter(sidebarAdapter);

        RecyclerView rvContent = findViewById(R.id.rvContent);
        rvContent.setLayoutManager(new GridLayoutManager(this, 4));
        channelAdapter = new ChannelAdapter(new ChannelAdapter.OnChannelActionListener() {
            @Override
            public void onChannelClicked(Channel channel, int position) {
                Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
                intent.putExtra(PlayerActivity.EXTRA_CHANNELS, currentList);
                intent.putExtra(PlayerActivity.EXTRA_INDEX, position);
                startActivity(intent);
            }

            @Override
            public void onChannelFocused(Channel channel) {
                tvHeroTitle.setText(channel.name);
                tvHeroSubtitle.setText(channel.category);
            }
        });
        rvContent.setAdapter(channelAdapter);

        liveChannels = new ArrayList<>(SampleCatalog.getChannels());
        loadSection(0, "Trang chủ");
        rvContent.requestFocus();

        PlaylistRepository.loadChannelsAsync(channels -> {
            liveChannels = new ArrayList<>(channels);
            if (currentTab == 0 || currentTab == 1) {
                currentList = new ArrayList<>(liveChannels);
                channelAdapter.setChannels(currentList);
            }
        });
    }

    private void loadSection(int position, String title) {
        currentTab = position;
        tvSectionTitle.setText(title);
        if (position == 0 || position == 1) {
            currentList = new ArrayList<>(liveChannels);
        } else if (position == 2) {
            currentList = new ArrayList<>(SampleCatalog.getVodItems());
        } else if (position == 3) {
            ArrayList<Channel> combined = new ArrayList<>(liveChannels);
            combined.addAll(SampleCatalog.getVodItems());
            currentList = combined;
            tvHeroTitle.setText("Tìm kiếm");
            tvHeroSubtitle.setText("Nhập từ khóa để lọc kênh hoặc chương trình");
        } else {
            currentList = new ArrayList<>();
            tvHeroTitle.setText("Cài đặt VTVgo TV (Android 4.4)");
            tvHeroSubtitle.setText("TLS 1.2: Đã bật | Nguồn: M3U tự động");
        }
        channelAdapter.setChannels(currentList);
    }
}

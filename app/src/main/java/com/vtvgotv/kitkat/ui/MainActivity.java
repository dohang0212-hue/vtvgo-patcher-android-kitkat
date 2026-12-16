package com.vtvgotv.kitkat.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.vtvgotv.kitkat.R;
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
    private ArrayList<Channel> currentList = new ArrayList<>();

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
                tvHeroSubtitle.setText(channel.category + " • " + channel.currentProgram);
            }
        });
        rvContent.setAdapter(channelAdapter);

        loadSection(0, "Trang chủ");
        rvContent.requestFocus();
    }

    private void loadSection(int position, String title) {
        tvSectionTitle.setText(title);
        if (position == 0 || position == 1) {
            currentList = new ArrayList<>(SampleCatalog.getChannels());
        } else if (position == 2) {
            currentList = new ArrayList<>(SampleCatalog.getVodItems());
        } else if (position == 3) {
            ArrayList<Channel> combined = new ArrayList<>(SampleCatalog.getChannels());
            combined.addAll(SampleCatalog.getVodItems());
            currentList = combined;
            tvHeroTitle.setText("Tìm kiếm nhanh");
            tvHeroSubtitle.setText("Tích hợp ô nhập từ khóa & lọc sạch quảng cáo");
        } else {
            currentList = new ArrayList<>();
            tvHeroTitle.setText("Cài đặt VTVgo TV (Android 4.4)");
            tvHeroSubtitle.setText("TLS 1.2: Đã bật | Giao diện: Tinh gọn không quảng cáo");
        }
        channelAdapter.setChannels(currentList);
    }
}

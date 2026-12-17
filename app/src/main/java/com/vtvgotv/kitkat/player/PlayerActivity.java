package com.vtvgotv.kitkat.player;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import java.util.HashMap;
import java.util.Map;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.data.SampleCatalog;
import com.vtvgotv.kitkat.model.Channel;
import com.vtvgotv.kitkat.network.NetworkClient;
import com.vtvgotv.kitkat.ui.ChannelAdapter;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_CHANNELS = "extra_channels";
    public static final String EXTRA_INDEX = "extra_index";

    private ExoPlayer player;
    private StyledPlayerView playerView;
    private View osdOverlay;
    private View channelPickerOverlay;
    private TextView tvTopChannel;
    private TextView tvOsdChannel;
    private TextView tvClock;
    private TextView tvPickerChannelName;
    private RecyclerView rvPickerChannels;

    private ArrayList<Channel> channels = new ArrayList<>();
    private int currentIndex = 0;
    private String currentRawUrl = "";
    private String currentUa = "";
    private String currentRef = "";
    private boolean triedProxy = false;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        playerView = findViewById(R.id.playerView);
        osdOverlay = findViewById(R.id.osdOverlay);
        channelPickerOverlay = findViewById(R.id.channelPickerOverlay);
        tvTopChannel = findViewById(R.id.tvTopChannel);
        tvOsdChannel = findViewById(R.id.tvOsdChannel);
        tvClock = findViewById(R.id.tvClock);
        tvPickerChannelName = findViewById(R.id.tvPickerChannelName);
        rvPickerChannels = findViewById(R.id.rvPickerChannels);

        ArrayList<Channel> passed = (ArrayList<Channel>) getIntent().getSerializableExtra(EXTRA_CHANNELS);
        if (passed != null) {
            channels = passed;
        }
        currentIndex = getIntent().getIntExtra(EXTRA_INDEX, 0);

        setupPicker();
        setupOsdButtons();
        initPlayer();
        playCurrentChannel();
    }

    private void setupPicker() {
        rvPickerChannels.setLayoutManager(new GridLayoutManager(this, 3));
        ChannelAdapter pickerChannelAdapter = new ChannelAdapter(new ChannelAdapter.OnChannelActionListener() {
            @Override
            public void onChannelClicked(Channel channel, int position) {
                currentIndex = position;
                channelPickerOverlay.setVisibility(View.GONE);
                playCurrentChannel();
            }

            @Override
            public void onChannelFocused(Channel channel) {
                tvPickerChannelName.setText(channel.name);
            }
        });
        pickerChannelAdapter.setChannels(channels);
        rvPickerChannels.setAdapter(pickerChannelAdapter);

        RecyclerView rvPickerVod = findViewById(R.id.rvPickerVod);
        rvPickerVod.setLayoutManager(new GridLayoutManager(this, 2));
        ChannelAdapter pickerVodAdapter = new ChannelAdapter(new ChannelAdapter.OnChannelActionListener() {
            @Override
            public void onChannelClicked(Channel channel, int position) {
                channelPickerOverlay.setVisibility(View.GONE);
                playUrl(channel.name, channel.streamUrl, channel.userAgent, channel.referrer, false);
            }

            @Override
            public void onChannelFocused(Channel channel) {
                tvPickerChannelName.setText("VTVgo • " + channel.name);
            }
        });
        pickerVodAdapter.setChannels(SampleCatalog.getVodSeries());
        rvPickerVod.setAdapter(pickerVodAdapter);

        RecyclerView rvPickerLocalIntl = findViewById(R.id.rvPickerLocalIntl);
        rvPickerLocalIntl.setLayoutManager(new GridLayoutManager(this, 2));
        ArrayList<Channel> localAndIntl = new ArrayList<>();
        localAndIntl.addAll(SampleCatalog.getLocalChannels());
        localAndIntl.addAll(SampleCatalog.getInternationalChannels());
        ChannelAdapter pickerLocalIntlAdapter = new ChannelAdapter(new ChannelAdapter.OnChannelActionListener() {
            @Override
            public void onChannelClicked(Channel channel, int position) {
                channelPickerOverlay.setVisibility(View.GONE);
                playUrl(channel.name, channel.streamUrl, channel.userAgent, channel.referrer, false);
            }

            @Override
            public void onChannelFocused(Channel channel) {
                tvPickerChannelName.setText(channel.category + " • " + channel.name);
            }
        });
        pickerLocalIntlAdapter.setChannels(localAndIntl);
        rvPickerLocalIntl.setAdapter(pickerLocalIntlAdapter);
    }

    private void setupOsdButtons() {
        findViewById(R.id.btnPickChannel).setOnClickListener(v -> openChannelPicker());
        findViewById(R.id.btnReplay).setOnClickListener(v -> showOsdTemporarily());
        findViewById(R.id.btnSettings).setOnClickListener(v -> showOsdTemporarily());
    }

    private void openChannelPicker() {
        osdOverlay.setVisibility(View.GONE);
        channelPickerOverlay.setVisibility(View.VISIBLE);
        rvPickerChannels.requestFocus();
    }

    private void initPlayer() {
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        playerView.setUseController(false);
        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(@NonNull PlaybackException error) {
                if (!triedProxy && currentRawUrl != null && !currentRawUrl.contains("example.com")) {
                    triedProxy = true;
                    try {
                        String proxied = SampleCatalog.PROXY_PREFIX + URLEncoder.encode(currentRawUrl, "UTF-8");
                        playUrl(tvOsdChannel.getText().toString(), proxied, currentUa, currentRef, true);
                        return;
                    } catch (Exception ignored) {
                    }
                }
                Toast.makeText(PlayerActivity.this,
                        "Không phát được kênh (" + error.getErrorCodeName() + "): " + currentRawUrl,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void playCurrentChannel() {
        if (channels.isEmpty()) return;
        if (currentIndex < 0) currentIndex = channels.size() - 1;
        if (currentIndex >= channels.size()) currentIndex = 0;

        Channel ch = channels.get(currentIndex);
        tvPickerChannelName.setText((currentIndex + 1) + "   " + ch.name);
        playUrl(ch.name, ch.streamUrl, ch.userAgent, ch.referrer, false);
    }

    private void playUrl(String title, String url, String userAgent, String referrer, boolean isProxyRetry) {
        if (!isProxyRetry) {
            currentRawUrl = url;
            currentUa = userAgent != null ? userAgent : "";
            currentRef = referrer != null ? referrer : "";
            triedProxy = false;
        }
        tvTopChannel.setText(title);
        tvOsdChannel.setText(title);
        tvClock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        showOsdTemporarily();

        if (url == null || url.trim().isEmpty() || url.contains("example.com")) {
            Toast.makeText(this, "Chưa có link phát cho kênh " + title + " (kiểm tra link IPTV)", Toast.LENGTH_LONG).show();
            return;
        }

        NetworkClient.getInstance();
        String ua = (currentUa != null && !currentUa.isEmpty())
                ? currentUa
                : "Mozilla/5.0 (Linux; Android 4.4.2; TV) AppleWebKit/537.36";

        DefaultHttpDataSource.Factory dataSourceFactory =
                new DefaultHttpDataSource.Factory()
                        .setUserAgent(ua)
                        .setConnectTimeoutMs(15000)
                        .setReadTimeoutMs(20000)
                        .setAllowCrossProtocolRedirects(true);

        if (currentRef != null && !currentRef.isEmpty()) {
            Map<String, String> headers = new HashMap<>();
            headers.put("Referer", currentRef);
            dataSourceFactory.setDefaultRequestProperties(headers);
        }

        String lowerUrl = url.toLowerCase(Locale.ROOT);
        MediaSource mediaSource;
        if (lowerUrl.contains(".m3u8")) {
            mediaSource = new HlsMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(url));
        } else {
            mediaSource = new DefaultMediaSourceFactory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(url));
        }

        player.setMediaSource(mediaSource);
        player.prepare();
        player.setPlayWhenReady(true);
    }

    private void showOsdTemporarily() {
        tvClock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        osdOverlay.setVisibility(View.VISIBLE);
        osdOverlay.removeCallbacks(hideOsdRunnable);
        osdOverlay.postDelayed(hideOsdRunnable, 5000);
    }

    private final Runnable hideOsdRunnable = () -> osdOverlay.setVisibility(View.GONE);

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (channelPickerOverlay.getVisibility() == View.VISIBLE) {
                channelPickerOverlay.setVisibility(View.GONE);
                return true;
            }
            if (osdOverlay.getVisibility() == View.VISIBLE) {
                osdOverlay.setVisibility(View.GONE);
                return true;
            }
        }
        if (channelPickerOverlay.getVisibility() != View.VISIBLE) {
            if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP) {
                currentIndex++;
                playCurrentChannel();
                return true;
            } else if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN) {
                currentIndex--;
                playCurrentChannel();
                return true;
            } else if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                openChannelPicker();
                return true;
            } else if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
                if (osdOverlay.getVisibility() == View.VISIBLE) {
                    osdOverlay.setVisibility(View.GONE);
                } else {
                    showOsdTemporarily();
                }
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}

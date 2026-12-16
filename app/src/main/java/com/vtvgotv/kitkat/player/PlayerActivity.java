package com.vtvgotv.kitkat.player;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.vtvgotv.kitkat.network.NetworkClient;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.vtvgotv.kitkat.R;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_CHANNELS = "extra_channels";
    public static final String EXTRA_INDEX = "extra_index";

    private ExoPlayer player;
    private StyledPlayerView playerView;
    private View osdOverlay;
    private TextView tvOsdChannel;
    private TextView tvOsdProgram;

    private ArrayList<Channel> channels = new ArrayList<>();
    private int currentIndex = 0;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        playerView = findViewById(R.id.playerView);
        osdOverlay = findViewById(R.id.osdOverlay);
        tvOsdChannel = findViewById(R.id.tvOsdChannel);
        tvOsdProgram = findViewById(R.id.tvOsdProgram);

        ArrayList<Channel> passed = (ArrayList<Channel>) getIntent().getSerializableExtra(EXTRA_CHANNELS);
        if (passed != null) {
            channels = passed;
        }
        currentIndex = getIntent().getIntExtra(EXTRA_INDEX, 0);

        initPlayer();
        playCurrentChannel();
    }

    private void initPlayer() {
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        playerView.setUseController(false);
    }

    private void playCurrentChannel() {
        if (channels.isEmpty()) return;
        if (currentIndex < 0) currentIndex = channels.size() - 1;
        if (currentIndex >= channels.size()) currentIndex = 0;

        Channel ch = channels.get(currentIndex);
        tvOsdChannel.setText(ch.name);
        tvOsdProgram.setText(ch.currentProgram + " (Nhấn Lên/Xuống để đổi kênh)");
        showOsdTemporarily();

        NetworkClient.getInstance();
        DefaultHttpDataSource.Factory dataSourceFactory =
                new DefaultHttpDataSource.Factory()
                        .setAllowCrossProtocolRedirects(true);

        HlsMediaSource hlsMediaSource = new HlsMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(ch.streamUrl));

        player.setMediaSource(hlsMediaSource);
        player.prepare();
        player.setPlayWhenReady(true);
    }
    }

    private void showOsdTemporarily() {
        osdOverlay.setVisibility(View.VISIBLE);
        osdOverlay.removeCallbacks(hideOsdRunnable);
        osdOverlay.postDelayed(hideOsdRunnable, 4000);
    }

    private final Runnable hideOsdRunnable = () -> osdOverlay.setVisibility(View.GONE);

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_CHANNEL_UP) {
            currentIndex++;
            playCurrentChannel();
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN) {
            currentIndex--;
            playCurrentChannel();
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            if (osdOverlay.getVisibility() == View.VISIBLE) {
                osdOverlay.setVisibility(View.GONE);
            } else {
                showOsdTemporarily();
            }
            return true;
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

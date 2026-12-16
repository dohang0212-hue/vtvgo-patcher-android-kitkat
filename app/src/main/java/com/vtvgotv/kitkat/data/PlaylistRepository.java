package com.vtvgotv.kitkat.data;

import android.os.Handler;
import android.os.Looper;
import com.vtvgotv.kitkat.model.Channel;
import com.vtvgotv.kitkat.network.NetworkClient;
import java.net.URLEncoder;
import java.util.List;
import okhttp3.Request;
import okhttp3.Response;

public final class PlaylistRepository {

    public interface Callback {
        void onLoaded(List<Channel> channels);
    }

    private PlaylistRepository() {}

    public static void loadChannelsAsync(Callback callback) {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            List<Channel> parsed = fetchFromUrl(SampleCatalog.DEFAULT_M3U_URL);
            if (parsed == null || parsed.isEmpty()) {
                try {
                    String encoded = URLEncoder.encode(SampleCatalog.DEFAULT_M3U_URL, "UTF-8");
                    parsed = fetchFromUrl(SampleCatalog.PROXY_PREFIX + encoded);
                } catch (Exception ignored) {
                }
            }
            final List<Channel> result = (parsed != null && !parsed.isEmpty())
                    ? parsed
                    : SampleCatalog.getAllFallbackChannels();
            mainHandler.post(() -> callback.onLoaded(result));
        }).start();
    }

    private static List<Channel> fetchFromUrl(String url) {
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .header("User-Agent", "VTVgoTV-KitKat/1.0")
                    .build();
            try (Response response = NetworkClient.getInstance().getClient().newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String body = response.body().string();
                    return M3uParser.parseAllCleanChannels(body);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}

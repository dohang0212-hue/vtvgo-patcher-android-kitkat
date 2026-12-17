package com.vtvgotv.kitkat.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.vtvgotv.kitkat.model.Channel;
import com.vtvgotv.kitkat.network.NetworkClient;
import java.net.URLEncoder;
import java.util.List;
import okhttp3.Request;
import okhttp3.Response;

public final class PlaylistRepository {

    public static final String PREF_CUSTOM_M3U_URL = "custom_m3u_url";

    public interface Callback {
        void onLoaded(List<Channel> channels, boolean fromNetwork);
    }

    private PlaylistRepository() {}

    public static String getActiveUrl(Context context) {
        String custom = context.getSharedPreferences("vtvgo_lite_prefs", Context.MODE_PRIVATE)
                .getString(PREF_CUSTOM_M3U_URL, "");
        if (custom != null && !custom.trim().isEmpty()) {
            return custom.trim();
        }
        return SampleCatalog.DEFAULT_M3U_URL;
    }

    public static void loadChannelsAsync(Callback callback) {
        loadChannelsAsync(SampleCatalog.DEFAULT_M3U_URL, callback);
    }

    public static void loadChannelsAsync(Context context, Callback callback) {
        loadChannelsAsync(getActiveUrl(context), callback);
    }

    public static void loadChannelsAsync(String url, Callback callback) {
        final String targetUrl = (url != null && !url.trim().isEmpty())
                ? url.trim()
                : SampleCatalog.DEFAULT_M3U_URL;
        Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            List<Channel> parsed = fetchFromUrl(targetUrl);
            if (parsed == null || parsed.isEmpty()) {
                try {
                    String encoded = URLEncoder.encode(targetUrl, "UTF-8");
                    parsed = fetchFromUrl(SampleCatalog.PROXY_PREFIX + encoded);
                } catch (Exception ignored) {
                }
            }
            final boolean fromNetwork = (parsed != null && !parsed.isEmpty());
            final List<Channel> result = fromNetwork
                    ? parsed
                    : SampleCatalog.getAllFallbackChannels();
            mainHandler.post(() -> callback.onLoaded(result, fromNetwork));
        }).start();
    }

    private static List<Channel> fetchFromUrl(String url) {
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 4.4.2; TV) AppleWebKit/537.36")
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

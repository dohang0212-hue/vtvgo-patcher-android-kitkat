package com.vtvgotv.kitkat.data;

import android.os.Handler;
import android.os.Looper;
import com.vtvgotv.kitkat.network.NetworkClient;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class EpgRepository {

    public static class EpgSlot {
        public final String nowProgram;
        public final String nextProgram;

        public EpgSlot(String nowProgram, String nextProgram) {
            this.nowProgram = nowProgram;
            this.nextProgram = nextProgram;
        }
    }

    public interface Callback {
        void onEpgLoaded(Map<String, EpgSlot> schedules, boolean fromNetwork);
    }

    private static final String PROXY_PREFIX = "https://lite-m3u-proxy.nguyentuanhihihi.workers.dev/fetch?url=";
    private static final String[] EPG_SOURCES = new String[]{
            "https://vtv.vn/lich-phat-song.htm",
            "https://vtvgo.vn/lich-phat-song.html",
            "https://www.vtvcab.vn/lich-phat-song"
    };

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Pattern TIME_TITLE_PATTERN = Pattern.compile(
            "(\\b(?:[01]?\\d|2[0-3]):[0-5]\\d\\b)[^<\\n]{0,20}(?:<[^>]+>\\s*)*([A-Za-zÀ-ỹ0-9][^<\\n]{3,70})"
    );

    private EpgRepository() {}

    public static void loadTodayEpgAsync(Callback callback) {
        EXECUTOR.execute(() -> {
            Map<String, EpgSlot> map = new HashMap<>(buildTimeAwareFallback());
            boolean fetchedAny = false;

            for (String url : EPG_SOURCES) {
                String html = fetchWithFallback(url);
                if (html != null && html.length() > 200) {
                    fetchedAny = true;
                    parseKnownChannels(html, map);
                }
            }

            final boolean success = fetchedAny;
            MAIN.post(() -> callback.onEpgLoaded(map, success));
        });
    }

    private static void parseKnownChannels(String html, Map<String, EpgSlot> out) {
        String lower = html.toLowerCase(Locale.ROOT);
        String[] channelKeys = new String[]{
                "vtv1", "vtv2", "vtv3", "vtv4", "vtv5", "vtv7", "vtv8", "vtv9",
                "vtv cần thơ", "on sports", "on football", "on cine", "on movies", "on kids"
        };
        Calendar cal = Calendar.getInstance();
        int nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);

        for (String key : channelKeys) {
            int idx = lower.indexOf(key);
            if (idx < 0) continue;
            int end = Math.min(html.length(), idx + 4500);
            String chunk = html.substring(idx, end);
            Matcher m = TIME_TITLE_PATTERN.matcher(chunk);
            List<String> times = new ArrayList<>();
            List<String> titles = new ArrayList<>();
            while (m.find() && times.size() < 24) {
                String t = m.group(1);
                String title = cleanText(m.group(2));
                if (!title.isEmpty()) {
                    times.add(t);
                    titles.add(title);
                }
            }
            if (!times.isEmpty()) {
                int currentIdx = 0;
                for (int i = 0; i < times.size(); i++) {
                    int mins = toMinutes(times.get(i));
                    if (mins <= nowMinutes) {
                        currentIdx = i;
                    }
                }
                String nowStr = times.get(currentIdx) + " • " + titles.get(currentIdx);
                String nextStr = (currentIdx + 1 < times.size())
                        ? "Tiếp theo " + times.get(currentIdx + 1) + " • " + titles.get(currentIdx + 1)
                        : "Nhấn OK để xem kênh này";
                out.put(key, new EpgSlot(nowStr, nextStr));
            }
        }
    }

    private static int toMinutes(String hhmm) {
        try {
            String[] p = hhmm.split(":");
            return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    private static String cleanText(String raw) {
        if (raw == null) return "";
        return raw.replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replaceAll("<[^>]*>", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static Map<String, EpgSlot> buildTimeAwareFallback() {
        Map<String, EpgSlot> map = new HashMap<>();
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 19 && hour < 20) {
            map.put("vtv1", new EpgSlot("19:00 • Thời sự", "Tiếp theo 19:45 • Thể thao 24/7"));
        } else if (hour >= 12 && hour < 13) {
            map.put("vtv1", new EpgSlot("12:00 • Thời sự trưa", "Tiếp theo 12:45 • Tài chính kinh doanh"));
        } else {
            map.put("vtv1", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Bản tin Thời sự VTV1", hour),
                    String.format(Locale.ROOT, "Tiếp theo %02d:00 • Chương trình chính luận", (hour + 1) % 24)));
        }
        map.put("vtv2", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Khoa học & Giáo dục", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Khám phá thế giới", (hour + 1) % 24)));
        map.put("vtv3", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Giải trí VTV3", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Phim truyện đặc sắc", (hour + 1) % 24)));
        map.put("vtv4", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Nhịp cầu VTV4", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Vietnam Today", (hour + 1) % 24)));
        map.put("vtv5", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Truyền hình tiếng dân tộc", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Văn hóa các dân tộc", (hour + 1) % 24)));
        map.put("vtv7", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Học cùng VTV7", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Kiến thức cuộc sống", (hour + 1) % 24)));
        map.put("vtv8", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Miền Trung - Tây Nguyên", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Phim truyện VTV8", (hour + 1) % 24)));
        map.put("vtv9", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Nhịp sống Phương Nam", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Giải trí cuối ngày", (hour + 1) % 24)));
        map.put("vtv cần thơ", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Miền Tây hôm nay", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Đờn ca tài tử", (hour + 1) % 24)));
        map.put("on sports", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Tạp chí Thể thao VTVcab", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Trực tiếp thể thao", (hour + 1) % 24)));
        map.put("on football", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Bóng đá Quốc tế", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Bình luận trận đấu", (hour + 1) % 24)));
        map.put("on cine", new EpgSlot(String.format(Locale.ROOT, "%02d:00 • Phim điện ảnh đặc sắc", hour),
                String.format(Locale.ROOT, "Tiếp theo %02d:00 • Phim chiếu rạp", (hour + 1) % 24)));
        return map;
    }

    private static String fetchWithFallback(String url) {
        String body = fetchUrl(url);
        if (body != null) return body;
        try {
            String proxied = PROXY_PREFIX + URLEncoder.encode(url, "UTF-8");
            return fetchUrl(proxied);
        } catch (Exception e) {
            return null;
        }
    }

    private static String fetchUrl(String url) {
        OkHttpClient client = NetworkClient.getInstance().getClient();
        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) return null;
            ResponseBody body = response.body();
            return body != null ? body.string() : null;
        } catch (IOException e) {
            return null;
        }
    }
}

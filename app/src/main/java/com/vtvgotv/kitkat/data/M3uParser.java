package com.vtvgotv.kitkat.data;

import com.vtvgotv.kitkat.filter.ContentFilter;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class M3uParser {
    private static final Pattern LOGO_PATTERN = Pattern.compile("tvg-logo=\"([^\"]*)\"");

    private M3uParser() {}

    public static List<Channel> parseVtvAndVietnamToday(String m3uContent) {
        List<Channel> list = new ArrayList<>();
        if (m3uContent == null || m3uContent.isEmpty()) return list;

        String[] lines = m3uContent.split("\\r?\\n");
        String currentName = null;
        String currentLogo = "";

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("#EXTINF")) {
                int commaIdx = line.lastIndexOf(',');
                currentName = (commaIdx >= 0 && commaIdx + 1 < line.length())
                        ? line.substring(commaIdx + 1).trim()
                        : "Kênh VTV";
                currentName = cleanChannelName(currentName);

                Matcher m = LOGO_PATTERN.matcher(line);
                currentLogo = m.find() ? m.group(1) : "";
            } else if (!line.startsWith("#") && (line.startsWith("http://") || line.startsWith("https://"))) {
                if (currentName != null && isWantedChannel(currentName) && ContentFilter.isAllowed(currentName)) {
                    String id = currentName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
                    list.add(new Channel(id, currentName, "Truyền hình", "", line, currentLogo));
                }
                currentName = null;
                currentLogo = "";
            }
        }
        return list;
    }

    private static String cleanChannelName(String name) {
        return name.replaceAll("(?i)\\bHD\\b", "")
                   .replaceAll("\\s{2,}", " ")
                   .trim();
    }

    private static boolean isWantedChannel(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains("vtv") || lower.contains("vietnam today");
    }
}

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
    private static final Pattern GROUP_PATTERN = Pattern.compile("group-title=\"([^\"]*)\"");

    private M3uParser() {}

    public static List<Channel> parseAllCleanChannels(String m3uContent) {
        List<Channel> list = new ArrayList<>();
        if (m3uContent == null || m3uContent.isEmpty()) return list;

        String[] lines = m3uContent.split("\\r?\\n");
        String currentName = null;
        String currentLogo = "";
        String currentGroup = "";

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("#EXTINF")) {
                int commaIdx = line.lastIndexOf(',');
                currentName = (commaIdx >= 0 && commaIdx + 1 < line.length())
                        ? line.substring(commaIdx + 1).trim()
                        : "Kênh TV";
                currentName = cleanChannelName(currentName);

                Matcher mLogo = LOGO_PATTERN.matcher(line);
                currentLogo = mLogo.find() ? mLogo.group(1) : "";

                Matcher mGroup = GROUP_PATTERN.matcher(line);
                currentGroup = mGroup.find() ? mGroup.group(1) : "";
            } else if (!line.startsWith("#") && (line.startsWith("http://") || line.startsWith("https://"))) {
                if (currentName != null
                        && ContentFilter.isAllowed(currentName)
                        && ContentFilter.isAllowed(currentGroup)) {
                    String cat = detectCategory(currentName, currentGroup);
                    String id = currentName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
                    list.add(new Channel(id, currentName, cat, "", line, currentLogo));
                }
                currentName = null;
                currentLogo = "";
                currentGroup = "";
            }
        }
        return list;
    }

    private static String cleanChannelName(String name) {
        return name.replaceAll("(?i)\\bHD\\b", "")
                   .replaceAll("\\s{2,}", " ")
                   .trim();
    }

    private static String detectCategory(String name, String group) {
        String combined = (name + " " + group).toLowerCase(Locale.ROOT);
        if (combined.contains("vtvcab") || combined.contains("on sports")
                || combined.contains("on football") || combined.contains("on cine")
                || combined.contains("on movies") || combined.contains("on kids")
                || combined.contains("bi bi") || combined.contains("bibi")) {
            return "VTVcab";
        }
        if (combined.contains("vtv prime") || combined.contains("prime")) {
            return "VTV Prime";
        }
        if (combined.contains("vtv") || combined.contains("vietnam today")) {
            return "Kênh VTV";
        }
        if (combined.contains("quoc te") || combined.contains("international")
                || combined.contains("cnn") || combined.contains("bbc")
                || combined.contains("nhk") || combined.contains("dw")
                || combined.contains("france") || combined.contains("kbs")
                || combined.contains("arirang") || combined.contains("bloomberg")
                || combined.contains("cnbc") || combined.contains("discovery")
                || combined.contains("nat geo") || combined.contains("cartoon")
                || combined.contains("hbo") || combined.contains("cinemax")) {
            return "Quốc tế";
        }
        return "Địa phương & Thiết yếu";
    }
}

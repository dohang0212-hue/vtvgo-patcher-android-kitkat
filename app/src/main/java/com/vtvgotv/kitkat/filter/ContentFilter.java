package com.vtvgotv.kitkat.filter;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Strips ads, shopping, premium/packages, ONE VTVgo Max, Finance, Shorts, and Health sections.
 */
public final class ContentFilter {
    private static final List<String> BLOCKED_KEYWORDS = Arrays.asList(
            "quang cao", "quang-cao", "ads", "advert",
            "mua sam", "mua-sam", "shopping",
            "mua goi", "mua-goi", "premium", "vip", "goi cuoc",
            "one vtv", "one-vtv", "vtvgo max", "one vtvgo max",
            "finance", "tai chinh",
            "shorts", "short video",
            "y te", "suc khoe", "cong y te"
    );

    private ContentFilter() {}

    public static boolean isAllowed(String titleOrSlug) {
        if (titleOrSlug == null) return true;
        String normalized = normalize(titleOrSlug);
        for (String blocked : BLOCKED_KEYWORDS) {
            if (normalized.contains(blocked)) {
                return false;
            }
        }
        return true;
    }

    public static <T extends FilterableItem> List<T> filterList(List<T> items) {
        List<T> result = new ArrayList<>();
        if (items == null) return result;
        for (T item : items) {
            if (item != null && isAllowed(item.getFilterText())) {
                result.add(item);
            }
        }
        return result;
    }

    private static String normalize(String input) {
        String temp = Normalizer.normalize(input, Normalizer.Form.NFD);
        temp = temp.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return temp.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT).trim();
    }

    public interface FilterableItem {
        String getFilterText();
    }
}

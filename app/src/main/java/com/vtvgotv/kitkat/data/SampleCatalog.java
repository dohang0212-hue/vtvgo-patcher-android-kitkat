package com.vtvgotv.kitkat.data;

import com.vtvgotv.kitkat.filter.ContentFilter;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.List;

public final class SampleCatalog {
    public static final String DEFAULT_M3U_URL = "https://tinyurl.com/vmt47";
    public static final String PROXY_PREFIX = "https://lite-m3u-proxy.nguyentuanhihihi.workers.dev/fetch?url=";

    private SampleCatalog() {}

    public static List<Channel> getChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vtv1", "VTV1", "Truyền hình", "", "https://example.com/vtv1.m3u8", ""));
        raw.add(new Channel("vtv2", "VTV2", "Truyền hình", "", "https://example.com/vtv2.m3u8", ""));
        raw.add(new Channel("vtv3", "VTV3", "Truyền hình", "", "https://example.com/vtv3.m3u8", ""));
        raw.add(new Channel("vtv4", "VTV4", "Truyền hình", "", "https://example.com/vtv4.m3u8", ""));
        raw.add(new Channel("vietnam_today", "VIETNAM TODAY", "Truyền hình", "", "https://example.com/vietnamtoday.m3u8", ""));
        raw.add(new Channel("vtv5", "VTV5", "Truyền hình", "", "https://example.com/vtv5.m3u8", ""));
        raw.add(new Channel("vtv5_tnb", "VTV5 TNB", "Truyền hình", "", "https://example.com/vtv5tnb.m3u8", ""));
        raw.add(new Channel("vtv5_tn", "VTV5 TN", "Truyền hình", "", "https://example.com/vtv5tn.m3u8", ""));
        raw.add(new Channel("vtv7", "VTV7", "Truyền hình", "", "https://example.com/vtv7.m3u8", ""));
        raw.add(new Channel("vtv8", "VTV8", "Truyền hình", "", "https://example.com/vtv8.m3u8", ""));
        raw.add(new Channel("vtv9", "VTV9", "Truyền hình", "", "https://example.com/vtv9.m3u8", ""));
        raw.add(new Channel("vtv10", "VTV10", "Truyền hình", "", "https://example.com/vtv10.m3u8", ""));
        raw.add(new Channel("vtv_can_tho", "VTV Cần Thơ", "Truyền hình", "", "https://example.com/vtvcantho.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVodSeries() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vuive", "VUI VẺ", "Chuỗi nội dung", "", "https://example.com/vuive.m3u8", ""));
        raw.add(new Channel("dulich", "DU LỊCH", "Chuỗi nội dung", "", "https://example.com/dulich.m3u8", ""));
        raw.add(new Channel("phimvfc", "PHIM VFC", "Chuỗi nội dung", "", "https://example.com/phimvfc.m3u8", ""));
        raw.add(new Channel("tailieu", "PHIM TÀI LIỆU", "Chuỗi nội dung", "", "https://example.com/tailieu.m3u8", ""));
        raw.add(new Channel("thieunhi", "THIẾU NHI", "Chuỗi nội dung", "", "https://example.com/thieunhi.m3u8", ""));
        raw.add(new Channel("canhac", "CA NHẠC", "Chuỗi nội dung", "", "https://example.com/canhac.m3u8", ""));
        raw.add(new Channel("gameshow", "GAMESHOW", "Chuỗi nội dung", "", "https://example.com/gameshow.m3u8", ""));
        return ContentFilter.filterList(raw);
    }
}

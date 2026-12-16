package com.vtvgotv.kitkat.data;

import com.vtvgotv.kitkat.filter.ContentFilter;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.List;

/**
 * Sample catalog matching clean vtvgo.vn categories.
 * Replace streamUrl values with your valid .m3u8 URLs or load dynamically via NetworkClient.
 */
public final class SampleCatalog {
    private SampleCatalog() {}

    public static List<Channel> getChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vtv1", "VTV1 HD", "Truyền hình", "Thời sự - Chính luận", "https://example.com/vtv1.m3u8", ""));
        raw.add(new Channel("vtv2", "VTV2 HD", "Truyền hình", "Khoa học & Giáo dục", "https://example.com/vtv2.m3u8", ""));
        raw.add(new Channel("vtv3", "VTV3 HD", "Truyền hình", "Giải trí & Phim truyện", "https://example.com/vtv3.m3u8", ""));
        raw.add(new Channel("vtv4", "VTV4 HD", "Truyền hình", "Đối ngoại", "https://example.com/vtv4.m3u8", ""));
        raw.add(new Channel("vtv5", "VTV5 HD", "Truyền hình", "Tiếng dân tộc", "https://example.com/vtv5.m3u8", ""));
        raw.add(new Channel("vtv6", "VTV6 / Cần Thơ", "Truyền hình", "Thể thao & Thanh thiếu niên", "https://example.com/vtv6.m3u8", ""));
        raw.add(new Channel("vtv7", "VTV7 HD", "Thiếu nhi", "Giáo dục quốc gia", "https://example.com/vtv7.m3u8", ""));
        raw.add(new Channel("vtv8", "VTV8 HD", "Truyền hình", "Miền Trung - Tây Nguyên", "https://example.com/vtv8.m3u8", ""));
        raw.add(new Channel("vtv9", "VTV9 HD", "Truyền hình", "Nam Bộ", "https://example.com/vtv9.m3u8", ""));
        raw.add(new Channel("vtv10", "VTV10", "Truyền hình", "Phim truyện & Văn hóa", "https://example.com/vtv10.m3u8", ""));

        // Example blocked entries to demonstrate ContentFilter stripping bloat automatically
        raw.add(new Channel("max", "ONE VTVgo Max", "Premium", "Gói trả phí", "https://example.com/blocked.m3u8", ""));
        raw.add(new Channel("shorts", "VTVgo Shorts", "Shorts", "Video ngắn", "https://example.com/blocked.m3u8", ""));
        raw.add(new Channel("finance", "VTVgo Finance", "Finance", "Tài chính", "https://example.com/blocked.m3u8", ""));
        raw.add(new Channel("health", "Cổng Y tế Sức khỏe", "Y tế", "Sức khỏe", "https://example.com/blocked.m3u8", ""));

        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVodItems() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vod1", "Thời sự 19h", "Thời sự", "Bản tin tổng hợp mới nhất", "https://example.com/vod1.m3u8", ""));
        raw.add(new Channel("vod2", "Phim truyện VTV", "Phim truyện", "Tuyển tập phim Việt giờ vàng", "https://example.com/vod2.m3u8", ""));
        raw.add(new Channel("vod3", "Thể thao 24/7", "Thể thao", "Tổng hợp bóng đá & giải đấu", "https://example.com/vod3.m3u8", ""));
        raw.add(new Channel("vod4", "Góc Thiếu Nhi", "Thiếu nhi", "Hoạt hình & Khám phá", "https://example.com/vod4.m3u8", ""));
        return ContentFilter.filterList(raw);
    }
}

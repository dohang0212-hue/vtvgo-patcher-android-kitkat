package com.vtvgotv.kitkat.data;

import com.vtvgotv.kitkat.filter.ContentFilter;
import com.vtvgotv.kitkat.model.Channel;
import java.util.ArrayList;
import java.util.List;

public final class SampleCatalog {
    public static final String DEFAULT_M3U_URL = "https://tinyurl.com/SmolTeleLite";
    public static final String PROXY_PREFIX = "https://lite-m3u-proxy.nguyentuanhihihi.workers.dev/fetch?url=";

    private SampleCatalog() {}

    public static List<Channel> getVtvChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vtv1", "VTV1", "Kênh VTV", "", "https://example.com/vtv1.m3u8", ""));
        raw.add(new Channel("vtv2", "VTV2", "Kênh VTV", "", "https://example.com/vtv2.m3u8", ""));
        raw.add(new Channel("vtv3", "VTV3", "Kênh VTV", "", "https://example.com/vtv3.m3u8", ""));
        raw.add(new Channel("vtv4", "VTV4", "Kênh VTV", "", "https://example.com/vtv4.m3u8", ""));
        raw.add(new Channel("vietnam_today", "VIETNAM TODAY", "Kênh VTV", "", "https://example.com/vietnamtoday.m3u8", ""));
        raw.add(new Channel("vtv5", "VTV5", "Kênh VTV", "", "https://example.com/vtv5.m3u8", ""));
        raw.add(new Channel("vtv5_tnb", "VTV5 TNB", "Kênh VTV", "", "https://example.com/vtv5tnb.m3u8", ""));
        raw.add(new Channel("vtv5_tn", "VTV5 TN", "Kênh VTV", "", "https://example.com/vtv5tn.m3u8", ""));
        raw.add(new Channel("vtv7", "VTV7", "Kênh VTV", "", "https://example.com/vtv7.m3u8", ""));
        raw.add(new Channel("vtv8", "VTV8", "Kênh VTV", "", "https://example.com/vtv8.m3u8", ""));
        raw.add(new Channel("vtv9", "VTV9", "Kênh VTV", "", "https://example.com/vtv9.m3u8", ""));
        raw.add(new Channel("vtv10", "VTV10", "Kênh VTV", "", "https://example.com/vtv10.m3u8", ""));
        raw.add(new Channel("vtv_can_tho", "VTV Cần Thơ", "Kênh VTV", "", "https://example.com/vtvcantho.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getEssentialChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vtv1_ess", "VTV1", "Kênh thiết yếu", "", "https://example.com/vtv1.m3u8", ""));
        raw.add(new Channel("antv", "ANTV", "Kênh thiết yếu", "", "https://example.com/antv.m3u8", ""));
        raw.add(new Channel("qpvn", "QPVN", "Kênh thiết yếu", "", "https://example.com/qpvn.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getLocalChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("h1", "Hà Nội 1", "Địa phương & Thiết yếu", "", "https://example.com/h1.m3u8", ""));
        raw.add(new Channel("h2", "Hà Nội 2", "Địa phương & Thiết yếu", "", "https://example.com/h2.m3u8", ""));
        raw.add(new Channel("hy", "Hưng Yên", "Địa phương & Thiết yếu", "", "https://example.com/hy.m3u8", ""));
        raw.add(new Channel("htv7", "HTV7", "Địa phương & Thiết yếu", "", "https://example.com/htv7.m3u8", ""));
        raw.add(new Channel("htv9", "HTV9", "Địa phương & Thiết yếu", "", "https://example.com/htv9.m3u8", ""));
        raw.add(new Channel("thvl1", "THVL1", "Địa phương & Thiết yếu", "", "https://example.com/thvl1.m3u8", ""));
        raw.add(new Channel("ttv", "Thanh Hóa", "Địa phương & Thiết yếu", "", "https://example.com/ttv.m3u8", ""));
        raw.add(new Channel("ntv", "Nghệ An", "Địa phương & Thiết yếu", "", "https://example.com/ntv.m3u8", ""));
        raw.add(new Channel("ptv", "Phú Thọ", "Địa phương & Thiết yếu", "", "https://example.com/ptv.m3u8", ""));
        raw.add(new Channel("atv", "An Giang", "Địa phương & Thiết yếu", "", "https://example.com/atv.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getInternationalChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("cnn", "CNN", "Quốc tế", "", "https://example.com/cnn.m3u8", ""));
        raw.add(new Channel("bbc", "BBC News", "Quốc tế", "", "https://example.com/bbc.m3u8", ""));
        raw.add(new Channel("nhk", "NHK World", "Quốc tế", "", "https://example.com/nhk.m3u8", ""));
        raw.add(new Channel("dw", "DW", "Quốc tế", "", "https://example.com/dw.m3u8", ""));
        raw.add(new Channel("france24", "France 24", "Quốc tế", "", "https://example.com/france24.m3u8", ""));
        raw.add(new Channel("kbs", "KBS World", "Quốc tế", "", "https://example.com/kbs.m3u8", ""));
        raw.add(new Channel("arirang", "Arirang", "Quốc tế", "", "https://example.com/arirang.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVtvPrimeChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("prime_1", "VTV Prime 1", "VTV Prime", "", "https://example.com/prime1.m3u8", ""));
        raw.add(new Channel("prime_2", "VTV Prime 2", "VTV Prime", "", "https://example.com/prime2.m3u8", ""));
        raw.add(new Channel("prime_phim", "VTV Prime Phim", "VTV Prime", "", "https://example.com/primephim.m3u8", ""));
        raw.add(new Channel("prime_sport", "VTV Prime Thể thao", "VTV Prime", "", "https://example.com/primesport.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVtvCabChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("onsports", "ON Sports", "VTVcab", "", "https://example.com/onsports.m3u8", ""));
        raw.add(new Channel("onfootball", "ON Football", "VTVcab", "", "https://example.com/onfootball.m3u8", ""));
        raw.add(new Channel("oncine", "ON Cine", "VTVcab", "", "https://example.com/oncine.m3u8", ""));
        raw.add(new Channel("onmovies", "ON Movies", "VTVcab", "", "https://example.com/onmovies.m3u8", ""));
        raw.add(new Channel("onkids", "ON Kids", "VTVcab", "", "https://example.com/onkids.m3u8", ""));
        raw.add(new Channel("bibi", "BiBi", "VTVcab", "", "https://example.com/bibi.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getSctvChannels() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("sctv1", "SCTV1", "SCTV", "", "https://example.com/sctv1.m3u8", ""));
        raw.add(new Channel("sctv2", "SCTV2", "SCTV", "", "https://example.com/sctv2.m3u8", ""));
        raw.add(new Channel("sctv4", "SCTV4", "SCTV", "", "https://example.com/sctv4.m3u8", ""));
        raw.add(new Channel("sctv6", "SCTV6", "SCTV", "", "https://example.com/sctv6.m3u8", ""));
        raw.add(new Channel("sctv9", "SCTV9", "SCTV", "", "https://example.com/sctv9.m3u8", ""));
        raw.add(new Channel("sctv14", "SCTV14", "SCTV", "", "https://example.com/sctv14.m3u8", ""));
        raw.add(new Channel("sctv15", "SCTV15", "SCTV", "", "https://example.com/sctv15.m3u8", ""));
        raw.add(new Channel("sctv17", "SCTV17", "SCTV", "", "https://example.com/sctv17.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVodMovies() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vod_movie_1", "Phim Điện Ảnh Việt", "Phim điện ảnh", "", "https://example.com/movie1.m3u8", ""));
        raw.add(new Channel("vod_movie_2", "Phim Chiếu Rạp", "Phim điện ảnh", "", "https://example.com/movie2.m3u8", ""));
        raw.add(new Channel("vod_movie_3", "Phim Hành Động", "Phim điện ảnh", "", "https://example.com/movie3.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVodDrama() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vod_drama_1", "Phim VFC Giờ Vàng", "Phim truyện", "", "https://example.com/drama1.m3u8", ""));
        raw.add(new Channel("vod_drama_2", "Phim Bộ Châu Á", "Phim truyện", "", "https://example.com/drama2.m3u8", ""));
        raw.add(new Channel("vod_drama_3", "Phim Gia Đình", "Phim truyện", "", "https://example.com/drama3.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getVodAnime() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel("vod_anime_1", "Anime Hành Động", "Phim anime", "", "https://example.com/anime1.m3u8", ""));
        raw.add(new Channel("vod_anime_2", "Anime Phiêu Lưu", "Phim anime", "", "https://example.com/anime2.m3u8", ""));
        raw.add(new Channel("vod_anime_3", "Anime Thiếu Nhi", "Phim anime", "", "https://example.com/anime3.m3u8", ""));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getEntertainmentItems() {
        List<Channel> raw = new ArrayList<>();
        raw.add(new Channel(
                "v_concert_1",
                "V Concert - Phần 1",
                "Giải trí",
                "",
                "https://cdn-videos.vtv.vn/66349b6076cb4dee98746cf1/2025/08/16/h264/mp4/1608-v-concert-phan-1-04299201828474043480240.mp4/index-f1-v1-a1.m3u8",
                ""
        ));
        raw.add(new Channel(
                "v_concert_2",
                "V Concert - Phần 2",
                "Giải trí",
                "",
                "https://cdn-videos.vtv.vn/66349b6076cb4dee98746cf1/2025/08/24/h264/mp4/2308-v-concert-phan-2-07947829568601704399075.mp4/index-f1-v1-a1.m3u8",
                ""
        ));
        return ContentFilter.filterList(raw);
    }

    public static List<Channel> getAllFallbackChannels() {
        List<Channel> all = new ArrayList<>();
        all.addAll(getVtvChannels());
        all.addAll(getEssentialChannels());
        all.addAll(getLocalChannels());
        all.addAll(getInternationalChannels());
        all.addAll(getVtvCabChannels());
        all.addAll(getSctvChannels());
        return all;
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

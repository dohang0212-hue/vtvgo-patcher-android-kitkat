package com.vtvgotv.kitkat.model;

import com.vtvgotv.kitkat.filter.ContentFilter;
import java.io.Serializable;

public class Channel implements Serializable, ContentFilter.FilterableItem {
    public final String id;
    public final String name;
    public final String category;
    public final String currentProgram;
    public final String streamUrl;
    public final String logoUrl;
    public final String userAgent;
    public final String referrer;

    public Channel(String id, String name, String category, String currentProgram, String streamUrl, String logoUrl) {
        this(id, name, category, currentProgram, streamUrl, logoUrl, "", "");
    }

    public Channel(String id, String name, String category, String currentProgram,
                   String streamUrl, String logoUrl, String userAgent, String referrer) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.currentProgram = currentProgram;
        this.streamUrl = streamUrl;
        this.logoUrl = logoUrl;
        this.userAgent = userAgent != null ? userAgent : "";
        this.referrer = referrer != null ? referrer : "";
    }

    @Override
    public String getFilterText() {
        return name + " " + category;
    }
}

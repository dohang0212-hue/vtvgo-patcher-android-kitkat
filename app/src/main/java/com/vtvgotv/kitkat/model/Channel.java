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

    public Channel(String id, String name, String category, String currentProgram, String streamUrl, String logoUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.currentProgram = currentProgram;
        this.streamUrl = streamUrl;
        this.logoUrl = logoUrl;
    }

    @Override
    public String getFilterText() {
        return name + " " + category;
    }
}

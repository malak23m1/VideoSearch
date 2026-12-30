package com.example.videosearch;

import java.io.Serializable;

public class Video implements Serializable {
    private final String title;
    private final String description;
    private final String channelTitle;
    private final String publishedAt;
    private final String thumbnailUrl;

    public Video(String title, String description, String channelTitle,
                 String publishedAt, String thumbnailUrl) {
        this.title = title;
        this.description = description;
        this.channelTitle = channelTitle;
        this.publishedAt = publishedAt;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getChannelTitle() { return channelTitle; }
    public String getPublishedAt() { return publishedAt; }
    public String getThumbnailUrl() { return thumbnailUrl; }
}

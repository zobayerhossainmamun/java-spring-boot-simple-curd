package com.mamun.curd.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "posts", indexes = {
    @Index(name = "idx_posts_user", columnList = "user")
})
public class Post implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String user;

    @Column(length = 500)
    private String tags;

    @Column(length = 500)
    private String imagePath;

    @Column(length = 500)
    private String videoPath;

    public Post() {}

    public Post(String title, String content, String user) {
        this.title = title;
        this.content = content;
        this.user = user;
    }

    public Post(String title, String content, String user, List<String> tags) {
        this.title = title;
        this.content = content;
        this.user = user;
        this.tags = tags != null && !tags.isEmpty() ? String.join(",", tags) : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public void setTagsList(List<String> tagsList) {
        if (tagsList == null || tagsList.isEmpty()) {
            this.tags = null;
        } else {
            this.tags = String.join(",", tagsList);
        }
    }

    public List<String> getTagsList() {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(tags.split(","));
    }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getVideoPath() { return videoPath; }
    public void setVideoPath(String videoPath) { this.videoPath = videoPath; }
}

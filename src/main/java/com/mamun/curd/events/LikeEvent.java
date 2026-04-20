package com.mamun.curd.events;

import java.io.Serializable;

public class LikeEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long postId;
    private LikeAction action;

    public LikeEvent() {}

    public LikeEvent(Long userId, Long postId, LikeAction action) {
        this.userId = userId;
        this.postId = postId;
        this.action = action;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public LikeAction getAction() {
        return action;
    }

    public void setAction(LikeAction action) {
        this.action = action;
    }

    public enum LikeAction {
        LIKE, UNLIKE
    }
}

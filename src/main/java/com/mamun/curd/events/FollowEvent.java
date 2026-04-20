package com.mamun.curd.events;

import java.io.Serializable;

public class FollowEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long followerId;
    private Long followingId;
    private FollowAction action;

    public FollowEvent() {}

    public FollowEvent(Long followerId, Long followingId, FollowAction action) {
        this.followerId = followerId;
        this.followingId = followingId;
        this.action = action;
    }

    public Long getFollowerId() {
        return followerId;
    }

    public void setFollowerId(Long followerId) {
        this.followerId = followerId;
    }

    public Long getFollowingId() {
        return followingId;
    }

    public void setFollowingId(Long followingId) {
        this.followingId = followingId;
    }

    public FollowAction getAction() {
        return action;
    }

    public void setAction(FollowAction action) {
        this.action = action;
    }

    public enum FollowAction {
        FOLLOW, UNFOLLOW
    }
}

package com.mamun.curd.listeners;

import com.mamun.curd.events.FollowEvent;
import com.mamun.curd.services.FollowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class FollowEventListener {

    private static final Logger logger = LoggerFactory.getLogger(FollowEventListener.class);

    private final FollowService followService;

    public FollowEventListener(FollowService followService) {
        this.followService = followService;
    }

    @Async("taskExecutor")
    @EventListener
    public void handleFollowEvent(FollowEvent event) {
        logger.debug("异步处理关注事件: followerId={}, followingId={}, action={}",
                event.getFollowerId(), event.getFollowingId(), event.getAction());

        try {
            switch (event.getAction()) {
                case FOLLOW:
                    followService.follow(event.getFollowerId(), event.getFollowingId());
                    logger.info("异步关注成功: followerId={}, followingId={}",
                            event.getFollowerId(), event.getFollowingId());
                    break;
                case UNFOLLOW:
                    followService.unfollow(event.getFollowerId(), event.getFollowingId());
                    logger.info("异步取消关注成功: followerId={}, followingId={}",
                            event.getFollowerId(), event.getFollowingId());
                    break;
            }
        } catch (Exception e) {
            logger.error("异步处理关注事件失败: followerId={}, followingId={}, action={}, error={}",
                    event.getFollowerId(), event.getFollowingId(), event.getAction(), e.getMessage());
        }
    }
}

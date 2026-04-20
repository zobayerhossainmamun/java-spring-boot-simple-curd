package com.mamun.curd.listeners;

import com.mamun.curd.events.LikeEvent;
import com.mamun.curd.services.LikeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class LikeEventListener {

    private static final Logger logger = LoggerFactory.getLogger(LikeEventListener.class);

    private final LikeService likeService;

    public LikeEventListener(LikeService likeService) {
        this.likeService = likeService;
    }

    @Async("taskExecutor")
    @EventListener
    public void handleLikeEvent(LikeEvent event) {
        logger.debug("异步处理点赞事件: userId={}, postId={}, action={}",
                event.getUserId(), event.getPostId(), event.getAction());

        try {
            switch (event.getAction()) {
                case LIKE:
                    likeService.likePost(event.getUserId(), event.getPostId());
                    logger.info("异步点赞成功: userId={}, postId={}",
                            event.getUserId(), event.getPostId());
                    break;
                case UNLIKE:
                    likeService.unlikePost(event.getUserId(), event.getPostId());
                    logger.info("异步取消点赞成功: userId={}, postId={}",
                            event.getUserId(), event.getPostId());
                    break;
            }
        } catch (Exception e) {
            logger.error("异步处理点赞事件失败: userId={}, postId={}, action={}, error={}",
                    event.getUserId(), event.getPostId(), event.getAction(), e.getMessage());
        }
    }
}

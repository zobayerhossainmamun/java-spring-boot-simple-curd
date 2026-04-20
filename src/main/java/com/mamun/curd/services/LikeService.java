package com.mamun.curd.services;

import com.mamun.curd.models.Like;
import com.mamun.curd.models.Post;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.LikeRepository;
import com.mamun.curd.repositories.PostRepository;
import com.mamun.curd.repositories.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LikeService {

    private final LikeRepository likeRepository;
    private final FollowService followService;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public LikeService(LikeRepository likeRepository, FollowService followService,
                       PostRepository postRepository, UserRepository userRepository) {
        this.likeRepository = likeRepository;
        this.followService = followService;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @CacheEvict(value = {"likeCounts", "likes"}, allEntries = true)
    public void likePost(Long userId, Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isEmpty()) {
            throw new RuntimeException("博客不存在");
        }

        Post post = postOpt.get();
        Optional<User> postAuthorOpt = userRepository.findByUsername(post.getUser());

        if (postAuthorOpt.isPresent()) {
            User postAuthor = postAuthorOpt.get();
            if (!postAuthor.getId().equals(userId) && !followService.isFollowing(userId, postAuthor.getId())) {
                throw new RuntimeException("只有关注的用户才能点赞");
            }
        }

        if (likeRepository.existsByUserIdAndPostId(userId, postId)) {
            throw new RuntimeException("已经点赞过了");
        }

        Like like = new Like(userId, postId);
        likeRepository.save(like);
    }

    @Transactional
    @CacheEvict(value = {"likeCounts", "likes"}, allEntries = true)
    public void unlikePost(Long userId, Long postId) {
        if (!likeRepository.existsByUserIdAndPostId(userId, postId)) {
            throw new RuntimeException("未点赞该博客");
        }
        likeRepository.deleteByUserIdAndPostId(userId, postId);
    }

    @Cacheable(value = "likes", key = "'hasLiked:' + #userId + ':' + #postId")
    public boolean hasLiked(Long userId, Long postId) {
        return likeRepository.existsByUserIdAndPostId(userId, postId);
    }

    @Cacheable(value = "likeCounts", key = "'post:' + #postId")
    public long getLikeCount(Long postId) {
        return likeRepository.countByPostId(postId);
    }

    @Cacheable(value = "likeCounts", key = "'user:' + #userId")
    public long getUserTotalLikes(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return 0;
        }

        User user = userOpt.get();
        List<Post> posts = postRepository.findByUser(user.getUsername());

        long totalLikes = 0;
        for (Post post : posts) {
            totalLikes += likeRepository.countByPostId(post.getId());
        }
        return totalLikes;
    }
}

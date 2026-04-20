package com.mamun.curd.services;

import com.mamun.curd.models.Follow;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.FollowRepository;
import com.mamun.curd.repositories.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    public FollowService(FollowRepository followRepository, UserRepository userRepository) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
    }

    @CacheEvict(value = {"follows", "followingUsers", "recommendedUsers"}, allEntries = true)
    public void follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new RuntimeException("不能关注自己");
        }
        if (followRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            throw new RuntimeException("已经关注了该用户");
        }
        Follow follow = new Follow(followerId, followingId);
        followRepository.save(follow);
    }

    @Transactional
    @CacheEvict(value = {"follows", "followingUsers", "recommendedUsers"}, allEntries = true)
    public void unfollow(Long followerId, Long followingId) {
        if (!followRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            throw new RuntimeException("未关注该用户");
        }
        followRepository.deleteByFollowerIdAndFollowingId(followerId, followingId);
    }

    @Cacheable(value = "follows", key = "'isFollowing:' + #followerId + ':' + #followingId")
    public boolean isFollowing(Long followerId, Long followingId) {
        return followRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    @Cacheable(value = "follows", key = "'followingCount:' + #userId")
    public long getFollowingCount(Long userId) {
        return followRepository.countByFollowerId(userId);
    }

    @Cacheable(value = "follows", key = "'followersCount:' + #userId")
    public long getFollowersCount(Long userId) {
        return followRepository.countByFollowingId(userId);
    }

    @Cacheable(value = "followingUsers", key = "'following:' + #userId")
    public List<User> getFollowingUsers(Long userId) {
        List<Follow> follows = followRepository.findByFollowerId(userId);
        List<Long> followingIds = follows.stream()
                .map(Follow::getFollowingId)
                .collect(Collectors.toList());
        return userRepository.findAllById(followingIds);
    }

    @Cacheable(value = "followingUsers", key = "'followers:' + #userId")
    public List<User> getFollowers(Long userId) {
        List<Follow> follows = followRepository.findByFollowingId(userId);
        List<Long> followerIds = follows.stream()
                .map(Follow::getFollowerId)
                .collect(Collectors.toList());
        return userRepository.findAllById(followerIds);
    }

    @Cacheable(value = "recommendedUsers", key = "'recommended:' + #currentUser.id + ':' + #limit")
    public List<User> getRecommendedUsers(User currentUser, int limit) {
        List<User> allUsers = userRepository.findAll();
        List<User> followingUsers = getFollowingUsers(currentUser.getId());
        List<Long> followingIds = followingUsers.stream()
                .map(User::getId)
                .collect(Collectors.toList());

        List<String> currentUserPreferences = currentUser.getPreferencesList();

        return allUsers.stream()
                .filter(user -> !user.getId().equals(currentUser.getId()))
                .filter(user -> !followingIds.contains(user.getId()))
                .sorted((u1, u2) -> {
                    long match1 = countMatchingPreferences(u1, currentUserPreferences);
                    long match2 = countMatchingPreferences(u2, currentUserPreferences);
                    return Long.compare(match2, match1);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    private long countMatchingPreferences(User user, List<String> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            return 0;
        }
        List<String> userPreferences = user.getPreferencesList();
        if (userPreferences == null || userPreferences.isEmpty()) {
            return 0;
        }
        return userPreferences.stream()
                .filter(preferences::contains)
                .count();
    }

    @Cacheable(value = "followingUsers", key = "'followingUsernames:' + #userId")
    public List<String> getFollowingUsernames(Long userId) {
        List<User> followingUsers = getFollowingUsers(userId);
        return followingUsers.stream()
                .map(User::getUsername)
                .collect(Collectors.toList());
    }
}

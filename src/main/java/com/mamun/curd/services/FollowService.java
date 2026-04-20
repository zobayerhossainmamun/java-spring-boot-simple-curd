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
import java.util.Arrays;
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
        List<User> followingUsers = getFollowingUsers(currentUser.getId());
        List<Long> excludeIds = new ArrayList<>();
        excludeIds.add(currentUser.getId());
        excludeIds.addAll(followingUsers.stream()
                .map(User::getId)
                .collect(Collectors.toList()));

        List<String> currentUserPreferences = currentUser.getPreferencesList();
        
        List<Object[]> candidateData = userRepository.findIdAndPreferencesExcludingIds(excludeIds);
        
        List<Long> sortedIds = candidateData.stream()
                .sorted((data1, data2) -> {
                    long match1 = countMatchingPreferencesFromData(data1[1], currentUserPreferences);
                    long match2 = countMatchingPreferencesFromData(data2[1], currentUserPreferences);
                    return Long.compare(match2, match1);
                })
                .map(data -> (Long) data[0])
                .limit(limit)
                .collect(Collectors.toList());
        
        return userRepository.findAllById(sortedIds).stream()
                .sorted((u1, u2) -> {
                    int idx1 = sortedIds.indexOf(u1.getId());
                    int idx2 = sortedIds.indexOf(u2.getId());
                    return Integer.compare(idx1, idx2);
                })
                .collect(Collectors.toList());
    }
    
    private long countMatchingPreferencesFromData(Object preferencesObj, List<String> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            return 0;
        }
        if (preferencesObj == null) {
            return 0;
        }
        String userPreferences = preferencesObj.toString();
        if (userPreferences.isEmpty()) {
            return 0;
        }
        List<String> userPrefList = Arrays.asList(userPreferences.split(","));
        return userPrefList.stream()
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

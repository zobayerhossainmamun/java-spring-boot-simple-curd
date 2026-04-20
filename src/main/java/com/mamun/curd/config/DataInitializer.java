package com.mamun.curd.config;

import com.mamun.curd.constants.Tags;
import com.mamun.curd.models.Post;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.PostRepository;
import com.mamun.curd.repositories.UserRepository;
import com.mamun.curd.services.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final Random random = new Random();

    private final List<String> sampleUsers = Arrays.asList(
        "admin", "tech_guru", "music_lover", "sports_fan", 
        "foodie", "traveler", "fashionista", "student", 
        "health_nut", "developer"
    );

    private final List<List<String>> postData = Arrays.asList(
        Arrays.asList("人工智能的未来发展趋势", "人工智能正在改变我们的生活方式，从自动驾驶到智能家居，AI技术的应用越来越广泛。本文将探讨AI技术的最新发展和未来趋势。", Tags.TECHNOLOGY),
        Arrays.asList("Java 21新特性详解", "Java 21带来了许多令人兴奋的新特性，包括虚拟线程、模式匹配等。本文将深入讲解这些新特性的使用方法。", Tags.TECHNOLOGY),
        Arrays.asList("如何选择适合自己的编程语言", "选择编程语言是每个开发者都会面临的问题。本文将对比各种主流编程语言的优缺点，帮助你做出明智的选择。", Tags.TECHNOLOGY),
        Arrays.asList("Spring Boot最佳实践指南", "Spring Boot是Java开发中最流行的框架之一。本文将分享一些Spring Boot开发的最佳实践和技巧。", Tags.TECHNOLOGY),
        Arrays.asList("2024年最值得听的10张专辑", "音乐是生活的调味剂。本文为您推荐2024年最值得聆听的10张专辑，涵盖各种音乐风格。", Tags.MUSIC),
        Arrays.asList("学习吉他的入门指南", "想学习吉他但不知道从何开始？本文将为您提供一份详细的吉他入门指南，帮助您踏上音乐之旅。", Tags.MUSIC),
        Arrays.asList("古典音乐的魅力所在", "古典音乐历经数百年依然魅力不减。本文将探讨古典音乐的独特魅力以及如何欣赏古典音乐。", Tags.MUSIC),
        Arrays.asList("NBA季后赛前瞻分析", "新赛季的NBA季后赛即将开始。本文将分析各支球队的实力，预测季后赛的走势。", Tags.SPORTS),
        Arrays.asList("足球训练中的体能提升方法", "体能是足球比赛的基础。本文将介绍一些专业的足球体能训练方法，帮助您在场上有更好的表现。", Tags.SPORTS),
        Arrays.asList("如何正确进行力量训练", "力量训练是健身的重要组成部分。本文将讲解正确的力量训练姿势和方法，避免受伤。", Tags.SPORTS),
        Arrays.asList("家庭烘焙入门：从零开始学做面包", "烘焙是一种治愈的艺术。本文将带您从零开始学习如何制作美味的面包，享受烘焙的乐趣。", Tags.FOOD),
        Arrays.asList("中国八大菜系特色介绍", "中国饮食文化博大精深，八大菜系各有特色。本文将为您介绍中国八大菜系的特点和代表菜品。", Tags.FOOD),
        Arrays.asList("健康饮食的黄金法则", "健康饮食是身体健康的基础。本文将分享一些健康饮食的黄金法则，帮助您建立良好的饮食习惯。", Tags.FOOD),
        Arrays.asList("2024年最值得去的10个旅行目的地", "世界那么大，我想去看看。本文为您推荐2024年最值得去的10个旅行目的地，快来规划您的下一次旅行吧！", Tags.TRAVEL),
        Arrays.asList("旅行摄影技巧分享", "想要拍出好看的旅行照片？本文将分享一些实用的旅行摄影技巧，让您的旅行照片更加精彩。", Tags.TRAVEL),
        Arrays.asList("如何规划一次完美的自由行", "自由行需要精心规划。本文将为您提供一份完整的自由行规划指南，让您的旅行更加顺利。", Tags.TRAVEL),
        Arrays.asList("2024年春夏流行趋势解析", "时尚潮流总是在不断变化。本文将为您解析2024年春夏的流行趋势，让您走在时尚前沿。", Tags.FASHION),
        Arrays.asList("如何打造个人穿搭风格", "每个人都有独特的风格。本文将帮助您找到属于自己的穿搭风格，展现独特的个人魅力。", Tags.FASHION),
        Arrays.asList("高效学习方法分享", "学习效率决定学习成果。本文将分享一些经过验证的高效学习方法，帮助您事半功倍。", Tags.EDUCATION),
        Arrays.asList("如何保持健康的生活方式", "健康是人生最宝贵的财富。本文将分享一些保持健康生活方式的实用建议。", Tags.HEALTH)
    );

    public DataInitializer(PostRepository postRepository, UserRepository userRepository, UserService userService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        System.out.println("========== DataInitializer Starting ==========");
        
        long userCount = userRepository.count();
        long postCount = postRepository.count();
        
        System.out.println("Current user count: " + userCount);
        System.out.println("Current post count: " + postCount);
        
        if (userCount == 0) {
            System.out.println("Creating sample users...");
            createSampleUsers();
        } else {
            System.out.println("Users already exist (" + userCount + " users), skipping user creation.");
        }
        
        if (postCount < 20) {
            System.out.println("Post count is " + postCount + ", which is less than 20. Creating sample posts...");
            System.out.println("Note: If you want a clean set of 20 posts, please delete the database file (crud.db) and restart.");
            createSamplePosts();
        } else {
            System.out.println("Posts already exist (" + postCount + " posts), skipping post creation.");
        }
        
        System.out.println("After initialization:");
        System.out.println("User count: " + userRepository.count());
        System.out.println("Post count: " + postRepository.count());
        System.out.println("========== DataInitializer Completed ==========");
    }

    private void createSampleUsers() {
        for (int i = 0; i < sampleUsers.size(); i++) {
            String username = sampleUsers.get(i);
            List<String> preferences = getRandomPreferences(i);
            try {
                User user = userService.register(username, "password123", username + "@example.com", preferences);
                System.out.println("Created user: " + username + " with preferences: " + preferences);
            } catch (RuntimeException e) {
                System.out.println("User " + username + " already exists");
            }
        }
    }

    private List<String> getRandomPreferences(int index) {
        List<String> allTags = Tags.getAllTags();
        List<String> preferences = new ArrayList<>();
        int numPrefs = random.nextInt(3) + 1;
        for (int i = 0; i < numPrefs; i++) {
            int tagIndex = (index + i * 3) % allTags.size();
            String tag = allTags.get(tagIndex);
            if (!preferences.contains(tag)) {
                preferences.add(tag);
            }
        }
        return preferences;
    }

    private void createSamplePosts() {
        for (int i = 0; i < postData.size(); i++) {
            List<String> data = postData.get(i);
            String title = data.get(0);
            String content = data.get(1);
            String primaryTag = data.get(2);
            
            List<String> tags = generateTags(primaryTag);
            String user = sampleUsers.get(i % sampleUsers.size());
            
            Post post = new Post(title, content, user, tags);
            postRepository.save(post);
            System.out.println("Created post: " + title + " with tags: " + tags + " by user: " + user);
        }
    }

    private List<String> generateTags(String primaryTag) {
        List<String> tags = new ArrayList<>();
        tags.add(primaryTag);
        
        List<String> allTags = Tags.getAllTags();
        int additionalTags = random.nextInt(2);
        
        for (int i = 0; i < additionalTags; i++) {
            String randomTag = allTags.get(random.nextInt(allTags.size()));
            if (!tags.contains(randomTag)) {
                tags.add(randomTag);
            }
        }
        
        return tags;
    }
}

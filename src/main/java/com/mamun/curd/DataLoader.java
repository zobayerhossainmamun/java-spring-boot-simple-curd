package com.mamun.curd;

import com.mamun.curd.models.Post;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.PostRepository;
import com.mamun.curd.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final Random random = new Random();

    private final List<String> allTags = Arrays.asList(
        "科技", "音乐", "体育", "美食", "旅游", "教育", "娱乐", "健康"
    );

    private final List<String> userNames = Arrays.asList(
        "tech_lover", "music_fan", "sports_guru", "foodie", 
        "traveler", "student", "entertainment_lover", "health_conscious"
    );

    public DataLoader(UserRepository userRepository, PostRepository postRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (postRepository.count() > 0) {
            return;
        }

        createSampleUsers();
        createSamplePosts();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    private void createSampleUsers() {
        for (int i = 0; i < userNames.size(); i++) {
            String username = userNames.get(i);
            if (userRepository.existsByUsername(username)) {
                continue;
            }

            Set<String> preferenceTags = new HashSet<>();
            if (i == 0) {
                preferenceTags.add("科技");
                preferenceTags.add("教育");
            } else if (i == 1) {
                preferenceTags.add("音乐");
                preferenceTags.add("娱乐");
            } else if (i == 2) {
                preferenceTags.add("体育");
                preferenceTags.add("健康");
            } else if (i == 3) {
                preferenceTags.add("美食");
                preferenceTags.add("旅游");
            } else {
                for (int j = 0; j < 3; j++) {
                    preferenceTags.add(allTags.get(random.nextInt(allTags.size())));
                }
            }

            User user = new User(
                username,
                hashPassword("password123"),
                username + "@example.com",
                preferenceTags
            );
            userRepository.save(user);
        }
    }

    private void createSamplePosts() {
        List<String> titles = Arrays.asList(
            "人工智能的未来发展趋势",
            "如何学习编程：从入门到精通",
            "最新科技产品评测",
            "机器学习在日常生活中的应用",
            "2024年最值得期待的音乐专辑",
            "古典音乐与现代音乐的融合",
            "如何欣赏爵士乐",
            "音乐对心理健康的影响",
            "世界杯足球赛精彩回顾",
            "篮球战术分析：快攻与防守",
            "健身小贴士：如何保持运动热情",
            "户外运动的安全注意事项",
            "世界各地美食文化探索",
            "家常菜的烹饪技巧",
            "健康饮食指南：均衡营养的重要性",
            "美食摄影技巧分享",
            "环球旅行必备攻略",
            "小众旅游目的地推荐",
            "旅行中的文化体验",
            "如何规划一次完美的假期"
        );

        List<String> contents = Arrays.asList(
            "人工智能正在以前所未有的速度改变我们的生活。从自动驾驶汽车到智能家居，AI技术正在渗透到各个领域。本文将探讨AI的未来发展趋势，包括机器学习、深度学习、自然语言处理等关键技术的最新进展。",
            "学习编程是一项非常有价值的技能。无论你是想成为职业程序员，还是只是想提高解决问题的能力，编程都能帮助你。本文将介绍一些有效的学习方法，包括选择合适的编程语言、实践项目、利用在线资源等。",
            "科技产品更新换代速度很快，选择适合自己的产品变得越来越困难。本文将对最新的科技产品进行全面评测，包括智能手机、笔记本电脑、平板电脑等，帮助你做出明智的购买决策。",
            "机器学习已经不再是实验室中的概念，它正在我们的日常生活中发挥着重要作用。从推荐系统到欺诈检测，从语音识别到图像分类，机器学习应用无处不在。本文将通过实例介绍机器学习如何改善我们的生活。",
            "2024年将是音乐界充满期待的一年。许多知名艺术家都将发布新专辑，包括流行、摇滚、电子等各种风格。本文将盘点最值得期待的音乐专辑，并分析音乐产业的发展趋势。",
            "古典音乐和现代音乐看似截然不同，但它们之间有着千丝万缕的联系。许多现代音乐家都从古典音乐中汲取灵感，创造出独特的音乐风格。本文将探讨古典音乐与现代音乐的融合，以及这种融合对音乐发展的影响。",
            "爵士乐是一种充满 improvisation（即兴演奏）的音乐形式，欣赏爵士乐需要一定的知识和技巧。本文将介绍爵士乐的历史、特点和欣赏方法，帮助你更好地理解和享受这种独特的音乐风格。",
            "音乐不仅仅是一种娱乐形式，它还对心理健康有着积极的影响。研究表明，听音乐可以减轻压力、改善情绪、提高睡眠质量。本文将探讨音乐疗法的原理和应用，以及如何通过音乐改善心理健康。",
            "世界杯足球赛是全球最受欢迎的体育赛事之一，每四年举办一次。本文将回顾历届世界杯的精彩时刻，包括经典比赛、传奇球员和难忘瞬间，带你重温足球历史上的辉煌时刻。",
            "篮球是一项充满策略性的运动，战术的运用往往决定了比赛的胜负。本文将深入分析篮球战术，包括快攻、阵地战、防守策略等，帮助你更好地理解和欣赏篮球比赛。",
            "保持运动热情是健身成功的关键。许多人开始健身后很快就放弃了，主要原因是缺乏动力和热情。本文将分享一些实用的健身小贴士，帮助你保持运动热情，实现健身目标。",
            "户外运动是一种很好的健身方式，但也存在一定的风险。了解户外运动的安全注意事项非常重要，可以帮助你避免受伤和意外。本文将介绍徒步、骑行、登山等常见户外运动的安全指南。",
            "美食是了解一个文化的最好方式之一。世界各地有着丰富多样的美食文化，每一种都有其独特的历史和传统。本文将带你探索世界各地的美食文化，从亚洲到欧洲，从非洲到美洲。",
            "家常菜是我们日常生活中最常吃的食物，但要做好家常菜并不容易。本文将分享一些家常菜的烹饪技巧，包括如何选择食材、如何掌握火候、如何调味等，帮助你做出美味的家常菜。",
            "健康饮食是保持身体健康的基础。均衡的营养摄入可以提供身体所需的能量和营养物质，预防疾病。本文将介绍健康饮食的基本原则，包括食物金字塔、营养搭配、饮食习惯等。",
            "美食摄影是一门艺术，通过镜头捕捉食物的美感和细节。本文将分享一些美食摄影的技巧，包括光线运用、构图方法、道具选择等，帮助你拍出令人垂涎欲滴的美食照片。",
            "环球旅行是许多人的梦想，但规划一次完美的环球旅行并不容易。本文将提供一份详细的环球旅行攻略，包括行程规划、预算准备、签证办理、行李打包等方面的建议。",
            "热门旅游目的地往往人满为患，而小众旅游目的地则能提供更独特的体验。本文将推荐一些小众但值得一去的旅游目的地，包括隐藏的自然美景、历史悠久的小镇、特色文化村落等。",
            "旅行不仅仅是看风景，更是一种文化体验。通过与当地人交流、品尝当地美食、参与传统活动，我们可以更深入地了解一个地方的文化。本文将分享如何在旅行中获得丰富的文化体验。",
            "规划一次完美的假期需要考虑很多因素，包括目的地选择、时间安排、预算准备、活动规划等。本文将提供一份全面的假期规划指南，帮助你规划一次难忘的假期。"
        );

        List<Set<String>> postTagsList = Arrays.asList(
            new HashSet<>(Arrays.asList("科技", "教育")),
            new HashSet<>(Arrays.asList("教育", "科技")),
            new HashSet<>(Arrays.asList("科技")),
            new HashSet<>(Arrays.asList("科技", "教育")),
            new HashSet<>(Arrays.asList("音乐", "娱乐")),
            new HashSet<>(Arrays.asList("音乐", "教育")),
            new HashSet<>(Arrays.asList("音乐", "娱乐")),
            new HashSet<>(Arrays.asList("音乐", "健康")),
            new HashSet<>(Arrays.asList("体育", "娱乐")),
            new HashSet<>(Arrays.asList("体育")),
            new HashSet<>(Arrays.asList("体育", "健康")),
            new HashSet<>(Arrays.asList("体育", "旅游")),
            new HashSet<>(Arrays.asList("美食", "旅游")),
            new HashSet<>(Arrays.asList("美食")),
            new HashSet<>(Arrays.asList("美食", "健康")),
            new HashSet<>(Arrays.asList("美食", "娱乐")),
            new HashSet<>(Arrays.asList("旅游")),
            new HashSet<>(Arrays.asList("旅游", "娱乐")),
            new HashSet<>(Arrays.asList("旅游", "教育")),
            new HashSet<>(Arrays.asList("旅游", "美食"))
        );

        for (int i = 0; i < 20; i++) {
            Post post = new Post(
                titles.get(i),
                contents.get(i),
                userNames.get(i % userNames.size()),
                postTagsList.get(i)
            );
            postRepository.save(post);
        }
    }
}

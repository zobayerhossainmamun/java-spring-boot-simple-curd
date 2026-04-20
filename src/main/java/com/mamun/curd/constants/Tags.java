package com.mamun.curd.constants;

import java.util.Arrays;
import java.util.List;

public class Tags {
    public static final String TECHNOLOGY = "科技";
    public static final String MUSIC = "音乐";
    public static final String SPORTS = "体育";
    public static final String FOOD = "美食";
    public static final String TRAVEL = "旅游";
    public static final String FASHION = "时尚";
    public static final String EDUCATION = "教育";
    public static final String HEALTH = "健康";
    
    public static final List<String> ALL_TAGS = Arrays.asList(
        TECHNOLOGY, MUSIC, SPORTS, FOOD, TRAVEL, FASHION, EDUCATION, HEALTH
    );
    
    public static List<String> getAllTags() {
        return ALL_TAGS;
    }
}

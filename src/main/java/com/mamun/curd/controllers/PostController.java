package com.mamun.curd.controllers;

import com.mamun.curd.constants.Tags;
import com.mamun.curd.models.Post;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.PostRepository;
import com.mamun.curd.repositories.UserRepository;
import com.mamun.curd.services.FollowService;
import com.mamun.curd.services.ImageService;
import com.mamun.curd.services.LikeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FollowService followService;
    private final LikeService likeService;
    private final ImageService imageService;

    public PostController(PostRepository postRepository, UserRepository userRepository,
                          FollowService followService, LikeService likeService,
                          ImageService imageService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.followService = followService;
        this.likeService = likeService;
        this.imageService = imageService;
    }

    @GetMapping("/")
    public String home(Model model, 
                      @RequestParam(required = false) String user,
                      HttpSession session) {
        model.addAttribute("page", "home");
        model.addAttribute("selectedUser", user);
        
        User loggedInUser = (User) session.getAttribute("user");
        model.addAttribute("loggedInUser", loggedInUser);
        
        List<Post> allPosts = postRepository.findAll();
        List<String> postUsers = allPosts.stream()
                .map(Post::getUser)
                .filter(u -> u != null && !u.isEmpty())
                .distinct()
                .sorted()
                .toList();
        model.addAttribute("postUsers", postUsers);
        
        List<Post> postsToDisplay;
        Map<Long, Long> postLikeCounts = new HashMap<>();
        Map<Long, Boolean> userLikedPosts = new HashMap<>();
        
        if (loggedInUser != null) {
            List<String> followingUsernames = followService.getFollowingUsernames(loggedInUser.getId());
            model.addAttribute("followingUsernames", followingUsernames);
            
            List<User> recommendedUsers = followService.getRecommendedUsers(loggedInUser, 5);
            model.addAttribute("recommendedUsers", recommendedUsers);
            
            Map<Long, Boolean> canLikePosts = new HashMap<>();
            
            for (Post post : allPosts) {
                postLikeCounts.put(post.getId(), likeService.getLikeCount(post.getId()));
                userLikedPosts.put(post.getId(), likeService.hasLiked(loggedInUser.getId(), post.getId()));
                
                boolean canLike = false;
                Optional<User> postAuthorOpt = userRepository.findByUsername(post.getUser());
                if (postAuthorOpt.isPresent()) {
                    User postAuthor = postAuthorOpt.get();
                    if (postAuthor.getId().equals(loggedInUser.getId()) || 
                        followService.isFollowing(loggedInUser.getId(), postAuthor.getId())) {
                        canLike = true;
                    }
                }
                canLikePosts.put(post.getId(), canLike);
            }
            model.addAttribute("canLikePosts", canLikePosts);
        } else {
            for (Post post : allPosts) {
                postLikeCounts.put(post.getId(), likeService.getLikeCount(post.getId()));
            }
        }
        model.addAttribute("postLikeCounts", postLikeCounts);
        model.addAttribute("userLikedPosts", userLikedPosts);
        
        if (loggedInUser != null && loggedInUser.getPreferencesList() != null 
                && !loggedInUser.getPreferencesList().isEmpty()) {
            List<String> userPreferences = loggedInUser.getPreferencesList();
            model.addAttribute("hasPreferences", true);
            
            List<String> followingUsernames = followService.getFollowingUsernames(loggedInUser.getId());
            
            List<Post> preferencePosts = allPosts.stream()
                    .filter(post -> countMatchingTags(post, userPreferences) > 0)
                    .sorted((p1, p2) -> {
                        long p1Match = countMatchingTags(p1, userPreferences);
                        long p2Match = countMatchingTags(p2, userPreferences);
                        return Long.compare(p2Match, p1Match);
                    })
                    .toList();
            
            List<Post> followingPosts = allPosts.stream()
                    .filter(post -> followingUsernames.contains(post.getUser()))
                    .filter(post -> !preferencePosts.contains(post))
                    .toList();
            
            postsToDisplay = new ArrayList<>();
            postsToDisplay.addAll(preferencePosts);
            postsToDisplay.addAll(followingPosts);
            
            java.util.Set<Long> preferenceIds = preferencePosts.stream()
                    .map(Post::getId)
                    .collect(java.util.stream.Collectors.toSet());
            model.addAttribute("matchingPostIds", preferenceIds);
            
            model.addAttribute("hasFollowingPosts", !followingPosts.isEmpty());
        } else {
            model.addAttribute("hasPreferences", false);
            if (user != null && !user.isEmpty()) {
                postsToDisplay = postRepository.findByUser(user);
            } else {
                postsToDisplay = allPosts;
            }
            model.addAttribute("matchingPostIds", new java.util.HashSet<>());
            model.addAttribute("hasFollowingPosts", false);
        }
        
        model.addAttribute("posts", postsToDisplay);
        return "layouts/main";
    }
    
    private long countMatchingTags(Post post, List<String> preferences) {
        if (post.getTagsList() == null || post.getTagsList().isEmpty()) {
            return 0;
        }
        return post.getTagsList().stream()
                .filter(preferences::contains)
                .count();
    }

    @GetMapping("/create-post")
    public String createPostForm(Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("page", "create-post");
        model.addAttribute("post", new Post());
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("allTags", Tags.getAllTags());
        return "layouts/main";
    }

    @PostMapping("/create-post")
    public String createPost(Post post,
                           @RequestParam(required = false) List<String> tags,
                           @RequestParam(value = "image", required = false) MultipartFile image,
                           HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        post.setUser(loggedInUser.getUsername());
        if (tags != null && !tags.isEmpty()) {
            post.setTagsList(tags);
        }
        
        if (image != null && !image.isEmpty()) {
            try {
                String imagePath = imageService.saveImage(image);
                post.setImagePath(imagePath);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
        
        postRepository.save(post);
        return "redirect:/";
    }

    @GetMapping("/view-post/{id}")
    public String viewPost(@PathVariable Long id, Model model, HttpSession session) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
        }
        
        User loggedInUser = (User) session.getAttribute("user");
        model.addAttribute("loggedInUser", loggedInUser);
        
        long likeCount = likeService.getLikeCount(post.getId());
        model.addAttribute("likeCount", likeCount);
        
        if (loggedInUser != null) {
            boolean hasLiked = likeService.hasLiked(loggedInUser.getId(), post.getId());
            model.addAttribute("hasLiked", hasLiked);
            
            boolean canLike = false;
            Optional<User> postAuthorOpt = userRepository.findByUsername(post.getUser());
            if (postAuthorOpt.isPresent()) {
                User postAuthor = postAuthorOpt.get();
                if (postAuthor.getId().equals(loggedInUser.getId()) || 
                    followService.isFollowing(loggedInUser.getId(), postAuthor.getId())) {
                    canLike = true;
                }
            }
            model.addAttribute("canLike", canLike);
        } else {
            model.addAttribute("hasLiked", false);
            model.addAttribute("canLike", false);
        }
        
        model.addAttribute("page", "view-post");
        model.addAttribute("post", post);
        return "layouts/main";
    }

    @GetMapping("/edit-post/{id}")
    public String editPostForm(@PathVariable Long id, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
        }
        
        if (!post.getUser().equals(loggedInUser.getUsername())) {
            return "redirect:/view-post/" + id;
        }
        
        model.addAttribute("page", "edit-post");
        model.addAttribute("post", post);
        model.addAttribute("allTags", Tags.getAllTags());
        return "layouts/main";
    }

    @PostMapping("/edit-post/{id}")
    public String editPost(@PathVariable Long id, 
                          Post post,
                          @RequestParam(required = false) List<String> tags,
                          @RequestParam(value = "image", required = false) MultipartFile image,
                          @RequestParam(value = "deleteImage", required = false, defaultValue = "false") boolean deleteImage,
                          HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        Post existing = postRepository.findById(id).orElse(null);
        if (existing == null) {
            return "redirect:/";
        }
        
        if (!existing.getUser().equals(loggedInUser.getUsername())) {
            return "redirect:/view-post/" + id;
        }
        
        existing.setTitle(post.getTitle());
        existing.setContent(post.getContent());
        if (tags != null) {
            existing.setTagsList(tags);
        }
        
        if (deleteImage || (image != null && !image.isEmpty())) {
            if (existing.getImagePath() != null) {
                imageService.deleteImage(existing.getImagePath());
                existing.setImagePath(null);
            }
        }
        
        if (image != null && !image.isEmpty()) {
            try {
                String imagePath = imageService.saveImage(image);
                existing.setImagePath(imagePath);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
        
        postRepository.save(existing);
        return "redirect:/view-post/" + id;
    }

    @PostMapping("/delete-post/{id}")
    public String deletePost(@PathVariable Long id, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
        }
        
        if (!post.getUser().equals(loggedInUser.getUsername())) {
            return "redirect:/view-post/" + id;
        }
        
        if (post.getImagePath() != null) {
            imageService.deleteImage(post.getImagePath());
        }
        
        postRepository.deleteById(id);
        return "redirect:/";
    }

    @PostMapping("/like-post/{id}")
    public String likePost(@PathVariable Long id, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        try {
            likeService.likePost(loggedInUser.getId(), id);
        } catch (RuntimeException e) {
            // 忽略错误，继续重定向
        }
        
        return "redirect:/view-post/" + id;
    }

    @PostMapping("/unlike-post/{id}")
    public String unlikePost(@PathVariable Long id, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        try {
            likeService.unlikePost(loggedInUser.getId(), id);
        } catch (RuntimeException e) {
            // 忽略错误，继续重定向
        }
        
        return "redirect:/view-post/" + id;
    }

    @PostMapping("/toggle-like-post/{id}")
    public String toggleLikePost(@PathVariable Long id, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        
        try {
            if (likeService.hasLiked(loggedInUser.getId(), id)) {
                likeService.unlikePost(loggedInUser.getId(), id);
            } else {
                likeService.likePost(loggedInUser.getId(), id);
            }
        } catch (RuntimeException e) {
            // 忽略错误，继续重定向
        }
        
        return "redirect:/";
    }
}

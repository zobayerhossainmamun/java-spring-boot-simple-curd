package com.mamun.curd.controllers;

import com.mamun.curd.models.Post;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.PostRepository;
import com.mamun.curd.repositories.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostController(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(Model model, 
                      @RequestParam(required = false) String user,
                      HttpSession session) {
        model.addAttribute("page", "home");
        model.addAttribute("selectedUser", user);
        
        List<Post> allPosts = postRepository.findAll();
        List<String> postUsers = allPosts.stream()
                .map(Post::getUser)
                .filter(u -> u != null && !u.isEmpty())
                .distinct()
                .sorted()
                .toList();
        model.addAttribute("postUsers", postUsers);
        
        List<Post> postsToDisplay;
        if (user != null && !user.isEmpty()) {
            postsToDisplay = postRepository.findByUser(user);
        } else {
            postsToDisplay = allPosts;
        }
        
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            model.addAttribute("loggedInUsername", loggedInUser.getUsername());
            if (loggedInUser.getPreferenceTags() != null && !loggedInUser.getPreferenceTags().isEmpty()) {
                Set<String> userPreferences = loggedInUser.getPreferenceTags();
                postsToDisplay = postsToDisplay.stream()
                        .sorted((p1, p2) -> {
                            int matchCount1 = countMatchingTags(p1.getTags(), userPreferences);
                            int matchCount2 = countMatchingTags(p2.getTags(), userPreferences);
                            return Integer.compare(matchCount2, matchCount1);
                        })
                        .toList();
                model.addAttribute("isRecommended", true);
            } else {
                model.addAttribute("isRecommended", false);
            }
        } else {
            model.addAttribute("loggedInUsername", null);
            model.addAttribute("isRecommended", false);
        }
        
        model.addAttribute("posts", postsToDisplay);
        return "layouts/main";
    }
    
    private int countMatchingTags(Set<String> postTags, Set<String> userPreferences) {
        if (postTags == null || postTags.isEmpty() || userPreferences == null || userPreferences.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (String tag : postTags) {
            if (userPreferences.contains(tag)) {
                count++;
            }
        }
        return count;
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
        return "layouts/main";
    }

    @PostMapping("/create-post")
    public String createPost(Post post, 
                            @RequestParam(required = false) String[] tags,
                            HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        post.setUser(loggedInUser.getUsername());
        
        if (tags != null && tags.length > 0) {
            Set<String> tagSet = new HashSet<>(Arrays.asList(tags));
            post.setTags(tagSet);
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
        model.addAttribute("page", "view-post");
        model.addAttribute("post", post);
        
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            model.addAttribute("loggedInUsername", loggedInUser.getUsername());
        } else {
            model.addAttribute("loggedInUsername", null);
        }
        
        return "layouts/main";
    }

    @GetMapping("/edit-post/{id}")
    public String editPostForm(@PathVariable Long id, Model model, HttpSession session) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
        }
        
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null || !loggedInUser.getUsername().equals(post.getUser())) {
            return "redirect:/";
        }
        
        model.addAttribute("page", "edit-post");
        model.addAttribute("post", post);
        return "layouts/main";
    }

    @PostMapping("/edit-post/{id}")
    public String editPost(@PathVariable Long id, 
                          Post post, 
                          @RequestParam(required = false) String[] tags,
                          HttpSession session) {
        Post existing = postRepository.findById(id).orElse(null);
        if (existing == null) {
            return "redirect:/";
        }
        
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null || !loggedInUser.getUsername().equals(existing.getUser())) {
            return "redirect:/";
        }
        
        existing.setTitle(post.getTitle());
        existing.setContent(post.getContent());
        existing.setUser(post.getUser());
        
        if (tags != null && tags.length > 0) {
            Set<String> tagSet = new HashSet<>(Arrays.asList(tags));
            existing.setTags(tagSet);
        } else {
            existing.setTags(new HashSet<>());
        }
        
        postRepository.save(existing);
        return "redirect:/view-post/" + id;
    }

    @PostMapping("/delete-post/{id}")
    public String deletePost(@PathVariable Long id, HttpSession session) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
        }
        
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null || !loggedInUser.getUsername().equals(post.getUser())) {
            return "redirect:/";
        }
        
        postRepository.deleteById(id);
        return "redirect:/";
    }
}

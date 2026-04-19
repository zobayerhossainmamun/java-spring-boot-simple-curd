package com.mamun.curd.controllers;

import com.mamun.curd.constants.Tags;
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
import java.util.List;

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
        
        if (loggedInUser != null && loggedInUser.getPreferencesList() != null 
                && !loggedInUser.getPreferencesList().isEmpty()) {
            List<String> userPreferences = loggedInUser.getPreferencesList();
            model.addAttribute("hasPreferences", true);
            
            postsToDisplay = allPosts.stream()
                    .filter(post -> countMatchingTags(post, userPreferences) > 0)
                    .sorted((p1, p2) -> {
                        long p1Match = countMatchingTags(p1, userPreferences);
                        long p2Match = countMatchingTags(p2, userPreferences);
                        return Long.compare(p2Match, p1Match);
                    })
                    .toList();
            
            java.util.Set<Long> matchingIds = postsToDisplay.stream()
                    .map(Post::getId)
                    .collect(java.util.stream.Collectors.toSet());
            model.addAttribute("matchingPostIds", matchingIds);
        } else {
            model.addAttribute("hasPreferences", false);
            if (user != null && !user.isEmpty()) {
                postsToDisplay = postRepository.findByUser(user);
            } else {
                postsToDisplay = allPosts;
            }
            model.addAttribute("matchingPostIds", new java.util.HashSet<>());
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
                           HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        post.setUser(loggedInUser.getUsername());
        if (tags != null && !tags.isEmpty()) {
            post.setTagsList(tags);
        }
        postRepository.save(post);
        return "redirect:/";
    }

    @GetMapping("/view-post/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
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
        
        postRepository.deleteById(id);
        return "redirect:/";
    }
}

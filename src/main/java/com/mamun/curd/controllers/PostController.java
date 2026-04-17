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
    public String home(Model model, @RequestParam(required = false) String user) {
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
        
        if (user != null && !user.isEmpty()) {
            model.addAttribute("posts", postRepository.findByUser(user));
        } else {
            model.addAttribute("posts", allPosts);
        }
        return "layouts/main";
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
    public String createPost(Post post, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        post.setUser(loggedInUser.getUsername());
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
    public String editPostForm(@PathVariable Long id, Model model) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return "redirect:/";
        }
        model.addAttribute("page", "edit-post");
        model.addAttribute("post", post);
        return "layouts/main";
    }

    @PostMapping("/edit-post/{id}")
    public String editPost(@PathVariable Long id, Post post) {
        Post existing = postRepository.findById(id).orElse(null);
        if (existing == null) {
            return "redirect:/";
        }
        existing.setTitle(post.getTitle());
        existing.setContent(post.getContent());
        existing.setUser(post.getUser());
        postRepository.save(existing);
        return "redirect:/view-post/" + id;
    }

    @PostMapping("/delete-post/{id}")
    public String deletePost(@PathVariable Long id) {
        postRepository.deleteById(id);
        return "redirect:/";
    }
}

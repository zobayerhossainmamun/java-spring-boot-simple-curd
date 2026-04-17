package com.mamun.curd.controllers;

import com.mamun.curd.models.Post;
import com.mamun.curd.repositories.PostRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PostController {

    private final PostRepository postRepository;

    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("page", "home");
        model.addAttribute("posts", postRepository.findAll());
        return "layouts/main";
    }

    @GetMapping("/create-post")
    public String createPostForm(Model model) {
        model.addAttribute("page", "create-post");
        model.addAttribute("post", new Post());
        return "layouts/main";
    }

    @PostMapping("/create-post")
    public String createPost(Post post) {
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

package com.mamun.curd.controllers;

import com.mamun.curd.models.Post;
import com.mamun.curd.models.User;
import com.mamun.curd.repositories.PostRepository;
import com.mamun.curd.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;

@Controller
public class UserController {

    private final UserService userService;
    private final PostRepository postRepository;

    public UserController(UserService userService, PostRepository postRepository) {
        this.userService = userService;
        this.postRepository = postRepository;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model, HttpSession session) {
        if (session.getAttribute("user") != null) {
            return "redirect:/";
        }
        model.addAttribute("page", "register");
        return "layouts/main";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String email,
                          @RequestParam(required = false) String[] preferenceTags,
                          Model model,
                          HttpSession session) {
        try {
            User user = userService.register(username, password, email, preferenceTags);
            session.setAttribute("user", user);
            return "redirect:/";
        } catch (RuntimeException e) {
            model.addAttribute("page", "register");
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "layouts/main";
        }
    }

    @GetMapping("/login")
    public String showLoginForm(Model model, HttpSession session) {
        if (session.getAttribute("user") != null) {
            return "redirect:/";
        }
        model.addAttribute("page", "login");
        return "layouts/main";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                       @RequestParam String password,
                       Model model,
                       HttpSession session) {
        Optional<User> userOpt = userService.login(username, password);
        if (userOpt.isPresent()) {
            session.setAttribute("user", userOpt.get());
            return "redirect:/";
        } else {
            model.addAttribute("page", "login");
            model.addAttribute("error", "Invalid username or password");
            model.addAttribute("username", username);
            return "layouts/main";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/user/{username}")
    public String userProfile(@PathVariable String username, Model model) {
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return "redirect:/";
        }
        User profileUser = userOpt.get();
        List<Post> userPosts = postRepository.findByUser(username);
        
        model.addAttribute("page", "user-profile");
        model.addAttribute("profileUser", profileUser);
        model.addAttribute("posts", userPosts);
        return "layouts/main";
    }
}

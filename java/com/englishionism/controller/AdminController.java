package com.englishionism.controller;

import com.englishionism.entity.User;
import com.englishionism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;


    @GetMapping("/login")
    public String adminLogin() {
        return "admin/login";
    }
    
    /**
     * 管理员首页
     */
    @GetMapping("/index")
    public String adminIndex(HttpSession session, Model model) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }
        model.addAttribute("user", user);
        return "admin/index";
    }
    
    /**
     * 访问用户管理页面
     */
    @GetMapping("/user")
    public String userManagement(HttpSession session, Model model) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }
        
        // 获取所有用户列表
        List<User> userList = userService.getAllUsers();
        model.addAttribute("userList", userList);
        model.addAttribute("currentUser", user);
        return "admin/user_management";
    }
    
    // 注意：单词、词组、句子的管理功能已分别由专门的AdminWordController、AdminPhraseController和AdminSentenceController处理
    // 为避免RequestMapping冲突，这里不再重复定义这些路径映射
    
    // 文章管理由AdminArticleController处理
    
    /**
     * 访问游戏管理页面
     */
    @GetMapping("/game")
    public String gameManagement(HttpSession session, Model model) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }
        model.addAttribute("currentUser", user);
        return "admin/game_management";
    }

    /**
     * 访问系统设置页面
     */
    @GetMapping("/settings")
    public String systemSettings(HttpSession session, Model model) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }
        model.addAttribute("currentUser", user);
        return "admin/settings";
    }

    /**
     * 管理员退出登录
     */
    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "admin/login";
    }
}
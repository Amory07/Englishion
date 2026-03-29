package com.englishionism.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 首页控制器
 */
@Controller
public class HomeController {

    /**
     * 根路径重定向到首页
     */
    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/home/index";
    }

    /**
     * 访问首页
     */
    @GetMapping("/home/index")
    public String index(Model model) {
        return "modern_index";
    }

    /**
     * 重定向到游戏列表页面
     */
    @GetMapping("/home/games")
    public String gameList() {
        return "game/wordmaster";
    }
}
package com.englishionism.controller;

import com.englishionism.entity.Article;
import com.englishionism.entity.User;
import com.englishionism.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;

/**
 * 管理员文章管理控制器
 */
@Controller
@RequestMapping("/admin/article")
public class AdminArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 文章管理页面 - 支持分页
     */
    @GetMapping("")
    public String articleManagement(HttpSession session, Model model,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int pageSize,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) String category) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            List<Article> articleList;
            int total;
            
            // 如果有关键词，执行搜索
            if (keyword != null && !keyword.isEmpty()) {
                articleList = articleService.searchArticles(keyword);
                total = articleList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    articleList = articleList.subList(start, end);
                } else {
                    // 修复：使用 Collections.emptyList() 替代 List.of()
                    articleList = Collections.emptyList(); // 替代List.of()
                }
            } 
            // 如果有分类，按分类查询
            else if (category != null && !category.isEmpty()) {
                articleList = articleService.getArticlesByCategory(category);
                total = articleList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    articleList = articleList.subList(start, end);
                } else {
                    // 修复：使用 Collections.emptyList() 替代 List.of()
                    articleList = Collections.emptyList();
                }
            }
            // 否则执行分页查询
            else {
                articleList = articleService.getArticleList(page, pageSize);
                total = articleService.getArticleCount();
            }
            
            int totalPages = (total + pageSize - 1) / pageSize;

            model.addAttribute("articleList", articleList);
            model.addAttribute("currentUser", user);
            model.addAttribute("page", page);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("total", total);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("keyword", keyword);
            model.addAttribute("category", category);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "加载文章数据失败");
        }

        return "admin/article_management";
    }

    /**
     * 添加文章页面
     */
    @GetMapping("/add")
    public String addArticlePage(HttpSession session, Model model) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }
        model.addAttribute("currentUser", user);
        return "admin/article_add"; // 需要创建对应的添加页面
    }

    /**
     * 编辑文章页面
     */
    @GetMapping("/edit/{id}")
    public String editArticlePage(@PathVariable Long id, HttpSession session, Model model) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            Article article = articleService.getArticleById(id);
            if (article == null) {
                model.addAttribute("error", "文章不存在");
                return "redirect:/admin/article";
            }
            model.addAttribute("article", article);
            model.addAttribute("currentUser", user);
            return "admin/article_edit"; // 需要创建对应的编辑页面
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "获取文章信息失败");
            return "redirect:/admin/article";
        }
    }

    /**
     * 删除文章
     */
    @PostMapping("/delete/{id}")
    public String deleteArticle(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = articleService.deleteArticle(id);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "删除成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "删除出错：" + e.getMessage());
        }

        return "redirect:/admin/article";
    }

    /**
     * 审核文章
     */
    @PostMapping("/review/{id}")
    public String reviewArticle(@PathVariable Long id, @RequestParam String status,
                              HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = articleService.approveArticle(id, status);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "审核成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "审核失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "审核出错：" + e.getMessage());
        }

        return "redirect:/admin/article";
    }
}
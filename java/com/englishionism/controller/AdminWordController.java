package com.englishionism.controller;

import com.englishionism.entity.User;
import com.englishionism.entity.Word;
import com.englishionism.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;
// 添加Collections导入
import java.util.Collections;

/**
 * 管理员单词管理控制器
 */
@Controller
@RequestMapping("/admin/word")
public class AdminWordController {

    @Autowired
    private WordService wordService;

    /**
     * 单词管理页面 - 支持分页和搜索
     */
    @GetMapping("")
    public String wordManagement(HttpSession session, Model model,
                                @RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int pageSize,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String category) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            System.out.println("未登录或非管理员用户尝试访问单词管理页面，重定向到登录页面");
            return "redirect:/user/login";
        }

        try {
            List<Word> wordList;
            int total;
            
            // 如果有关键词，执行搜索
            if (keyword != null && !keyword.isEmpty()) {
                wordList = wordService.searchWords(keyword);
                total = wordList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    wordList = wordList.subList(start, end);
                } else {
                    wordList = Collections.emptyList(); // 替代List.of()
                }
            } 
            // 如果有分类，按分类查询
            else if (category != null && !category.isEmpty()) {
                wordList = wordService.getWordsByCategory(category, 1, 1000); // 使用较大的页码和每页数量来获取所有数据
                total = wordService.getWordCountByCategory(category);
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    wordList = wordList.subList(start, end);
                } else {
                    wordList = Collections.emptyList(); // 替代List.of()
                }
            }
            // 否则执行分页查询
            else {
                wordList = wordService.getWordList(page, pageSize);
                total = wordService.getWordCount();
            }
            
            int totalPages = (total + pageSize - 1) / pageSize;

            model.addAttribute("wordList", wordList);
            model.addAttribute("currentUser", user);
            model.addAttribute("page", page);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("total", total);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("keyword", keyword);
            model.addAttribute("category", category);
        } catch (Exception e) {
            System.err.println("加载单词数据时发生异常: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "加载单词数据失败: " + e.getMessage());
        }

        return "admin/word_management";
    }

    /**
     * 添加单词
     */
    @PostMapping("/add")
    public String addWord(@ModelAttribute Word word, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            System.out.println("未登录或非管理员用户尝试添加单词，重定向到登录页面");
            return "redirect:/user/login";
        }

        try {
            boolean success = wordService.addWord(word);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "添加成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "添加失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "添加出错：" + e.getMessage());
        }

        return "redirect:/admin/word";
    }

    /**
     * 更新单词
     */
    @PostMapping("/update")
    public String updateWord(@ModelAttribute Word word, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            System.out.println("未登录或非管理员用户尝试更新单词，重定向到登录页面");
            return "redirect:/user/login";
        }

        try {
            boolean success = wordService.updateWord(word);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "更新成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "更新出错：" + e.getMessage());
        }

        return "redirect:/admin/word";
    }

    /**
     * 删除单词
     */
    @PostMapping("/delete/{id}")
    public String deleteWord(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            System.out.println("未登录或非管理员用户尝试删除单词，重定向到登录页面");
            return "redirect:/user/login";
        }

        try {
            boolean success = wordService.deleteWord(id);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "删除成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "删除出错：" + e.getMessage());
        }

        return "redirect:/admin/word";
    }
}
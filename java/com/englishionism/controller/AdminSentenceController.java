package com.englishionism.controller;

import com.englishionism.entity.Sentence;
import com.englishionism.entity.User;
import com.englishionism.service.SentenceService;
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
 * 管理员句子管理控制器
 */
@Controller
@RequestMapping("/admin/sentence")
public class AdminSentenceController {

    @Autowired
    private SentenceService sentenceService;

    /**
     * 句子管理页面 - 支持分页和搜索
     */
    @GetMapping("")
    public String sentenceManagement(HttpSession session, Model model,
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
            List<Sentence> sentenceList;
            int total;
            
            // 如果有关键词，执行搜索
            if (keyword != null && !keyword.isEmpty()) {
                sentenceList = sentenceService.searchSentences(keyword);
                total = sentenceList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    sentenceList = sentenceList.subList(start, end);
                } else {
                    sentenceList = Collections.emptyList(); // 替代List.of()
                }
            } 
            // 如果有分类，按分类查询
            else if (category != null && !category.isEmpty()) {
                sentenceList = sentenceService.getSentencesByCategory(category);
                total = sentenceList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    sentenceList = sentenceList.subList(start, end);
                } else {
                    sentenceList = Collections.emptyList(); // 替代List.of()
                }
            }
            // 否则执行分页查询
            else {
                sentenceList = sentenceService.getSentenceList(page, pageSize);
                total = sentenceService.getSentenceCount();
            }
            
            int totalPages = (total + pageSize - 1) / pageSize;

            model.addAttribute("sentenceList", sentenceList);
            model.addAttribute("currentUser", user);
            model.addAttribute("page", page);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("total", total);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("keyword", keyword);
            model.addAttribute("category", category);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "加载句子数据失败");
        }

        return "admin/sentence_management";
    }

    /**
     * 添加句子
     */
    @PostMapping("/add")
    public String addSentence(@ModelAttribute Sentence sentence, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = sentenceService.addSentence(sentence);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "添加成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "添加失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "添加出错：" + e.getMessage());
        }

        return "redirect:/admin/sentence";
    }

    /**
     * 更新句子
     */
    @PostMapping("/update")
    public String updateSentence(@ModelAttribute Sentence sentence, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = sentenceService.updateSentence(sentence);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "更新成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "更新出错：" + e.getMessage());
        }

        return "redirect:/admin/sentence";
    }

    /**
     * 删除句子
     */
    @PostMapping("/delete/{id}")
    public String deleteSentence(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = sentenceService.deleteSentence(id);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "删除成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "删除出错：" + e.getMessage());
        }

        return "redirect:/admin/sentence";
    }
}
package com.englishionism.controller;

import com.englishionism.entity.Phrase;
import com.englishionism.entity.User;
import com.englishionism.service.PhraseService;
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
 * 管理员词组管理控制器
 */
@Controller
@RequestMapping("/admin/phrase")
public class AdminPhraseController {

    @Autowired
    private PhraseService phraseService;

    /**
     * 词组管理页面 - 支持分页和搜索
     */
    @GetMapping("")
    public String phraseManagement(HttpSession session, Model model,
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
            List<Phrase> phraseList;
            int total;
            
            // 如果有关键词，执行搜索
            if (keyword != null && !keyword.isEmpty()) {
                phraseList = phraseService.searchPhrases(keyword);
                total = phraseList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    phraseList = phraseList.subList(start, end);
                } else {
                    phraseList = Collections.emptyList(); // 替代List.of()
                }
            } 
            // 如果有分类，按分类查询
            else if (category != null && !category.isEmpty()) {
                phraseList = phraseService.getPhrasesByCategory(category);
                total = phraseList.size();
                // 简单的内存分页
                int start = (page - 1) * pageSize;
                int end = Math.min(start + pageSize, total);
                if (start < total) {
                    phraseList = phraseList.subList(start, end);
                } else {
                    phraseList = Collections.emptyList(); // 替代List.of()
                }
            }
            // 否则执行分页查询
            else {
                phraseList = phraseService.getPhraseList(page, pageSize);
                total = phraseService.getPhraseCount();
            }
            
            int totalPages = (total + pageSize - 1) / pageSize;

            model.addAttribute("phraseList", phraseList);
            model.addAttribute("currentUser", user);
            model.addAttribute("page", page);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("total", total);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("keyword", keyword);
            model.addAttribute("category", category);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "加载词组数据失败");
        }

        return "admin/phrase_management";
    }

    /**
     * 添加词组
     */
    @PostMapping("/add")
    public String addPhrase(@ModelAttribute Phrase phrase, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = phraseService.addPhrase(phrase);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "添加成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "添加失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "添加出错：" + e.getMessage());
        }

        return "redirect:/admin/phrase";
    }

    /**
     * 更新词组
     */
    @PostMapping("/update")
    public String updatePhrase(@ModelAttribute Phrase phrase, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = phraseService.updatePhrase(phrase);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "更新成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "更新出错：" + e.getMessage());
        }

        return "redirect:/admin/phrase";
    }

    /**
     * 删除词组
     */
    @PostMapping("/delete/{id}")
    public String deletePhrase(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        // 检查是否已登录且是管理员
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/admin/login";
        }

        try {
            boolean success = phraseService.deletePhrase(id);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "删除成功");
            } else {
                redirectAttributes.addFlashAttribute("error", "删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "删除出错：" + e.getMessage());
        }

        return "redirect:/admin/phrase";
    }
}
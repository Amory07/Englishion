package com.englishionism.controller;

import com.englishionism.dto.response.Response;
import com.englishionism.entity.Phrase;
import com.englishionism.service.PhraseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 词组控制器
 */
@Controller
@RequestMapping("/phrase")
public class PhraseController {

    @Autowired
    private PhraseService phraseService;

    /**
     * 词组学习首页
     */
    @GetMapping("")
    public String phraseHome() {
        return "redirect:/phrase/list";
    }
    
    /**
     * 词组列表页面
     */
    @GetMapping("/detail")
    public String phraseListPage(Model model, 
                               @RequestParam(required = false) String category) {
        List<Phrase> phraseList;
        
        try {
            if (category != null && !category.isEmpty()) {
                // 如果有分类筛选，获取指定分类的所有词组
                phraseList = phraseService.getPhrasesByCategory(category);
            } else {
                // 获取所有词组数据
                // 使用新的getAllPhrases方法提高性能
                phraseList = phraseService.getAllPhrases();
            }
            
            // 确保即使出现异常也有默认值
            if (phraseList == null) {
                phraseList = java.util.Collections.emptyList();
            }

            model.addAttribute("phraseList", phraseList);
            model.addAttribute("total", phraseList.size());
            model.addAttribute("category", category);

            return "phrase/detail"; 
        } catch (Exception e) {
            e.printStackTrace();
            // 出错时设置默认值，避免页面白屏
            model.addAttribute("phraseList", java.util.Collections.emptyList());
            model.addAttribute("total", 0);
            model.addAttribute("category", category);
            // 添加错误信息
            model.addAttribute("errorMessage", "加载词组列表失败，请稍后再试");
            return "phrase/detail"; 
        }
    }

    /**
     * 添加词组页面
     */
    @GetMapping("/add")
    public String addPhrasePage() {
        return "phrase/add";
    }

    /**
     * 添加词组
     */
    @PostMapping("/add")
    @ResponseBody
    public Response<Boolean> addPhrase(Phrase phrase) {
        boolean success = phraseService.addPhrase(phrase);
        return success ? Response.success(true) : Response.fail(400, "添加失败");
    }

    /**
     * 搜索词组
     */
    @GetMapping("/search")
    @ResponseBody
    public Response<List<Phrase>> searchPhrases(@RequestParam String keyword) {
        List<Phrase> phrases = phraseService.searchPhrases(keyword);
        return Response.success(phrases);
    }

    /**
     * 根据分类获取词组
     */
    @GetMapping("/byCategory")
    @ResponseBody
    public Response<List<Phrase>> getPhrasesByCategory(@RequestParam String category) {
        List<Phrase> phrases = phraseService.getPhrasesByCategory(category);
        return Response.success(phrases);
    }

    /**
     * 管理员页面 - 词组审核
     */
    @GetMapping("/review")
    public String reviewPhrasesPage(Model model) {
        List<Phrase> pendingPhrases = phraseService.getPhrasesByCategory("PENDING");
        model.addAttribute("pendingPhrases", pendingPhrases);
        return "admin/phrase_review";
    }

    /**
     * 审核词组
     */
    @PostMapping("/approve")
    @ResponseBody
    public Response<Boolean> approvePhrase(@RequestParam Long id, @RequestParam String status) {
        boolean success = phraseService.approvePhrase(id, status);
        return success ? Response.success(true) : Response.fail(400, "审核失败");
    }
}
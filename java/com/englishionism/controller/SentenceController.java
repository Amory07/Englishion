package com.englishionism.controller;

import com.englishionism.dto.response.Response;
import com.englishionism.entity.Sentence;
import com.englishionism.service.SentenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 语句控制器
 */
@Controller
@RequestMapping("/sentence")
public class SentenceController {

    @Autowired
    private SentenceService sentenceService;

    /**
     * 语句学习首页
     */
    @GetMapping("")
    public String sentenceHome() {
        return "redirect:/sentence/detail";
    }
    
    /**
     * 语句列表页面（通过detail路径访问时）
     */
    @GetMapping("/detail")
    public String sentenceDetailListPage(Model model) {
        // 获取所有句子数据
        try {
            List<Sentence> sentences = sentenceService.getSentenceList(1, Integer.MAX_VALUE);
            if (sentences == null) {
                sentences = java.util.Collections.emptyList();
            }
            model.addAttribute("sentences", sentences);
            return "sentence/detail";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("sentences", java.util.Collections.emptyList());
            model.addAttribute("errorMessage", "加载句子列表失败，请稍后再试");
            return "sentence/detail";
        }
    }
    
    /**
     * 语句详情页面
     */
    @GetMapping("/detail/{id}")
    public String sentenceDetailPage(@PathVariable Long id, Model model) {
        Sentence sentence = sentenceService.getSentenceById(id);
        model.addAttribute("sentence", sentence);
        return "sentence/sentence_detail";
    }
    
    /**
     * 语句列表页面
     */
    @GetMapping("/list")
    public String sentenceListPage(Model model, 
                                 @RequestParam(required = false) String category) {
        List<Sentence> sentenceList;
        
        try {
            if (category != null && !category.isEmpty()) {
                // 如果有分类筛选，获取指定分类的所有句子
                sentenceList = sentenceService.getSentencesByCategory(category);
            } else {
                // 获取所有句子数据
                // 使用1和一个很大的数来获取所有数据
                sentenceList = sentenceService.getSentenceList(1, Integer.MAX_VALUE);
            }
            
            // 确保即使出现异常也有默认值
            if (sentenceList == null) {
                sentenceList = java.util.Collections.emptyList();
            }

            model.addAttribute("sentenceList", sentenceList);
            model.addAttribute("total", sentenceList.size());
            model.addAttribute("category", category);

            return "sentence/list"; 
        } catch (Exception e) {
            e.printStackTrace();
            // 出错时设置默认值，避免页面白屏
            model.addAttribute("sentenceList", java.util.Collections.emptyList());
            model.addAttribute("total", 0);
            model.addAttribute("category", category);
            // 添加错误信息
            model.addAttribute("errorMessage", "加载句子列表失败，请稍后再试");
            return "sentence/list"; 
        }
    }

    /**
     * 添加语句页面
     */
    @GetMapping("/add")
    public String addSentencePage() {
        return "sentence/add";
    }

    /**
     * 添加语句
     */
    @PostMapping("/add")
    @ResponseBody
    public Response<Boolean> addSentence(Sentence sentence) {
        boolean success = sentenceService.addSentence(sentence);
        return success ? Response.success(true) : Response.fail(400, "添加失败");
    }

    /**
     * 搜索语句
     */
    @GetMapping("/search")
    @ResponseBody
    public Response<List<Sentence>> searchSentences(@RequestParam String keyword) {
        List<Sentence> sentences = sentenceService.searchSentences(keyword);
        return Response.success(sentences);
    }

    /**
     * 根据分类获取语句
     */
    @GetMapping("/byCategory")
    @ResponseBody
    public Response<List<Sentence>> getSentencesByCategory(@RequestParam String category) {
        List<Sentence> sentences = sentenceService.getSentencesByCategory(category);
        return Response.success(sentences);
    }

    /**
     * 管理员页面 - 语句审核
     */
    @GetMapping("/review")
    public String reviewSentencesPage(Model model) {
        List<Sentence> pendingSentences = sentenceService.getSentencesByCategory("PENDING");
        model.addAttribute("pendingSentences", pendingSentences);
        return "admin/sentence_review";
    }

    /**
     * 审核语句
     */
    @PostMapping("/approve")
    @ResponseBody
    public Response<Boolean> approveSentence(@RequestParam Long id, @RequestParam String status) {
        boolean success = sentenceService.approveSentence(id, status);
        return success ? Response.success(true) : Response.fail(400, "审核失败");
    }
}
package com.englishionism.controller;

import com.englishionism.entity.Article;
import com.englishionism.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 测试控制器
 */
@Controller
@RequestMapping("/test")
public class TestController {

    @Autowired
    private ArticleService articleService;

    @GetMapping("/hello")
    @ResponseBody
    public String hello() {
        return "Hello, Englishion!";
    }
    
    @GetMapping("/articles")
    @ResponseBody
    public String testArticles() {
        try {
            System.out.println("[DEBUG] 测试获取文章列表");
            List<Article> articles = articleService.getAllArticles();
            System.out.println("[DEBUG] 测试获取到的文章数量: " + (articles != null ? articles.size() : "null"));
            
            if (articles == null || articles.isEmpty()) {
                return "没有获取到文章数据";
            }
            
            StringBuilder result = new StringBuilder();
            result.append("获取到 ").append(articles.size()).append(" 篇文章：\n");
            for (Article article : articles) {
                result.append("ID: ").append(article.getId())
                      .append(", 标题: ").append(article.getTitle())
                      .append(", 状态: ").append(article.getStatus())
                      .append("\n");
            }
            return result.toString();
        } catch (Exception e) {
            System.out.println("[DEBUG] 测试异常: " + e.getMessage());
            e.printStackTrace();
            return "发生异常: " + e.getMessage();
        }
    }
}
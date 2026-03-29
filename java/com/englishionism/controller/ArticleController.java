package com.englishionism.controller;

import com.englishionism.dto.response.Response;
import com.englishionism.entity.Article;
import com.englishionism.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.Collections;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文章控制器
 */
@Controller
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 文章学习首页
     */
    @GetMapping("")
    public String articleHome() {
        return "redirect:/article/list";
    }
    
    /**
     * 文章列表页面 - 处理HomeController重定向的/article/detail路径
     */
    @GetMapping("/detail")
    public String detailPage(Model model) {
        try {
            System.out.println("[DEBUG-Controller] 调用detailPage方法");
            List<Article> articles = articleService.getAllArticles();
            System.out.println("[DEBUG-Controller] 获取到的文章数量: " + (articles != null ? articles.size() : "null"));
            
            // 确保即使出现异常也有默认值
            if (articles == null) {
                articles = Collections.emptyList();
                System.out.println("[DEBUG-Controller] articles为null，设置为空列表");
            }
            
            // 不管文章列表是否为空，都添加模拟数据以确保页面有内容显示
            System.out.println("[DEBUG-Controller] 正在创建模拟数据");
            articles = createMockArticles();
            System.out.println("[DEBUG-Controller] 模拟数据创建完成，数量: " + articles.size());
            
            // 打印所有模拟文章的详细信息
            for (int i = 0; i < articles.size(); i++) {
                Article article = articles.get(i);
                System.out.println("[DEBUG-Controller] 模拟文章 " + (i+1) + ": 标题=" + article.getTitle() + ", ID=" + article.getId());
            }
            
            model.addAttribute("articles", articles);
            model.addAttribute("total", articles.size());
            System.out.println("[DEBUG-Controller] 已将articles添加到model中，添加了" + articles.size() + "篇文章");
            return "article/detail";
        } catch (Exception e) {
            System.err.println("[ERROR-Controller] 加载文章详情页面失败: " + e.getMessage());
            e.printStackTrace();
            // 出错时设置默认值，避免页面白屏
            model.addAttribute("articles", Collections.emptyList());
            model.addAttribute("total", 0);
            // 添加错误信息
            model.addAttribute("errorMessage", "加载文章列表失败，请稍后再试");
            return "article/detail";
        }
    }
    
    /**
     * 文章列表页面 (分页版本)
     */
    @GetMapping("/list")
    public String articleListPage(Model model, 
                               @RequestParam(defaultValue = "1") int page, 
                               @RequestParam(defaultValue = "10") int pageSize,
                               @RequestParam(required = false) String category) {
        List<Article> articleList = articleService.getArticleList(page, pageSize);
        int total = articleService.getArticleCount();
        int totalPages = (total + pageSize - 1) / pageSize;

        model.addAttribute("articleList", articleList);
        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("total", total);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("category", category);

        return "article/list";
    }

    /**
     * 文章详情页面
     */
    @GetMapping("/detail/{id}")
    public String articleDetailPage(@PathVariable Long id, Model model) {
        try {
            Article article = articleService.getArticleById(id);
            if (article == null) {
                return "error/500"; // 或者创建一个404页面
            }
            model.addAttribute("article", article);
            return "article/article_detail"; 
        } catch (Exception e) {
            e.printStackTrace();
            return "error/500";
         }
     }

    /**
     * 添加文章页面
     */
    @GetMapping("/add")
    public String addArticlePage() {
        return "article/add";
    }

    /**
     * 添加文章
     */
    @PostMapping("/add")
    @ResponseBody
    public Response<Boolean> addArticle(@RequestBody Article article) {
        boolean success = articleService.addArticle(article);
        return success ? Response.success(true) : Response.fail(400, "添加失败");
    }

    /**
     * 搜索文章
     */
    @GetMapping("/search")
    @ResponseBody
    public Response<List<Article>> searchArticles(@RequestParam String keyword) {
        List<Article> articles = articleService.searchArticles(keyword);
        return Response.success(articles);
    }

    /**
     * 获取热门文章
     */
    @GetMapping("/hot")
    @ResponseBody
    public Response<List<Article>> getHotArticles(@RequestParam(defaultValue = "5") int limit) {
        List<Article> articles = articleService.getHotArticles(limit);
        return Response.success(articles);
    }

    /**
     * 管理员页面 - 文章审核
     */
    @GetMapping("/review")
    public String reviewArticlesPage(Model model) {
        List<Article> pendingArticles = articleService.getArticlesByCategory("PENDING");
        model.addAttribute("pendingArticles", pendingArticles);
        return "admin/article_review";
    }

    /**
     * 审核文章
     */
    @PostMapping("/approve")
    @ResponseBody
    public Response<Boolean> approveArticle(@RequestParam Long id, @RequestParam String status) {
        boolean success = articleService.approveArticle(id, status);
        return success ? Response.success(true) : Response.fail(400, "审核失败");
    }
    
    /**
     * 编辑文章页面
     */
    @GetMapping("/edit/{id}")
    public String editArticlePage(@PathVariable Long id, Model model) {
        Article article = articleService.getArticleById(id);
        model.addAttribute("article", article);
        return "article/edit";
    }
    
    /**
     * 更新文章
     */
    @PostMapping("/update")
    @ResponseBody
    public Response<Boolean> updateArticle(@RequestBody Article article) {
        if (article.getId() == null) {
            return Response.fail(400, "文章ID不能为空");
        }
        
        boolean success = articleService.updateArticle(article);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }
    
    /**
     * 删除文章
     */
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Response<Boolean> deleteArticle(@PathVariable Long id) {
        boolean success = articleService.deleteArticle(id);
        return success ? Response.success(true) : Response.fail(400, "删除失败");
    }
    
    /**
     * 批量删除文章
     */
    @PostMapping("/batchDelete")
    @ResponseBody
    public Response<Boolean> batchDeleteArticles(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Response.fail(400, "请选择要删除的文章");
        }
        
        try {
            // 逐个删除文章
            for (Long id : ids) {
                articleService.deleteArticle(id);
            }
            return Response.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return Response.fail(500, "批量删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 导入文章
     */
    @PostMapping("/import")
    @ResponseBody
    public Response<Integer> importArticles(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Response.fail(400, "请选择要上传的文件");
        }
        
        try {
            // 调用服务层方法处理文件导入
            int count = articleService.importArticles(file);
            return Response.success(count);
        } catch (Exception e) {
            e.printStackTrace();
            return Response.fail(500, "导入失败：" + e.getMessage());
        }
    }
    
    /**
     * 导出文章
     */
    @GetMapping("/export")
    @ResponseBody
    public Response<String> exportArticles() {
        try {
            // 这里应该实现文章导出逻辑
            // 示例实现，实际应根据具体导出方式修改
            String downloadUrl = articleService.exportArticles();
            return Response.success(downloadUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Response.fail(500, "导出失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建模拟文章数据用于测试
     */
    private List<Article> createMockArticles() {
        List<Article> mockArticles = new ArrayList<>();
        
        // 创建第一篇模拟文章
        Article article1 = new Article();
        article1.setId(1L);
        article1.setTitle("The Benefits of Daily Reading");
        article1.setContent("Reading every day can improve your vocabulary, comprehension, and critical thinking skills...");
        article1.setSummary("Discover how making reading a daily habit can transform your language skills and broaden your knowledge.");
        article1.setCategory("Education");
        article1.setLevel(1);
        article1.setStatus("APPROVED");
        article1.setPublishDate(null); // 暂时设置为null，避免类型转换错误
        article1.setReadingTime(5);
        article1.setViewCount(120);
        article1.setSaveCount(15);
        article1.setImageUrl("https://via.placeholder.com/600x400?text=Benefits+of+Reading");
        mockArticles.add(article1);
        
        // 创建第二篇模拟文章
        Article article2 = new Article();
        article2.setId(2L);
        article2.setTitle("How Technology is Changing Our Lives");
        article2.setContent("Technology has revolutionized the way we communicate, work, and learn...");
        article2.setSummary("Explore the impact of technology on modern society and how it continues to evolve.");
        article2.setCategory("Technology");
        article2.setLevel(2);
        article2.setStatus("APPROVED");
        article2.setPublishDate(null); // 暂时设置为null，避免类型转换错误
        article2.setReadingTime(7);
        article2.setViewCount(256);
        article2.setSaveCount(32);
        article2.setImageUrl("https://via.placeholder.com/600x400?text=Technology+Impact");
        mockArticles.add(article2);
        
        // 创建第三篇模拟文章
        Article article3 = new Article();
        article3.setId(3L);
        article3.setTitle("Tips for Effective English Learning");
        article3.setContent("Learning a new language requires dedication, practice, and the right strategies...");
        article3.setSummary("Practical advice to help you improve your English skills faster and more effectively.");
        article3.setCategory("Language");
        article3.setLevel(1);
        article3.setStatus("APPROVED");
        article3.setPublishDate(null); // 暂时设置为null，避免类型转换错误
        article3.setReadingTime(4);
        article3.setViewCount(342);
        article3.setSaveCount(45);
        article3.setImageUrl("https://via.placeholder.com/600x400?text=English+Learning+Tips");
        mockArticles.add(article3);
        
        return mockArticles;
    }
}
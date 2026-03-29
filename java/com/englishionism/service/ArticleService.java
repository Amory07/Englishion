package com.englishionism.service;

import com.englishionism.entity.Article;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文章服务接口
 */
public interface ArticleService {

    /**
     * 根据ID获取文章
     */
    Article getArticleById(Long id);

    /**
     * 添加文章
     */
    boolean addArticle(Article article);

    /**
     * 更新文章
     */
    boolean updateArticle(Article article);

    /**
     * 删除文章
     */
    boolean deleteArticle(Long id);

    /**
     * 获取文章列表（分页）
     */
    List<Article> getArticleList(int page, int pageSize);

    /**
     * 获取所有文章
     */
    List<Article> getAllArticles();

    /**
     * 根据分类获取文章
     */
    List<Article> getArticlesByCategory(String category);

    /**
     * 根据用户ID获取文章
     */
    List<Article> getArticlesByUserId(Integer userId);

    /**
     * 搜索文章
     */
    List<Article> searchArticles(String keyword);

    /**
     * 获取文章总数
     */
    int getArticleCount();

    /**
     * 增加浏览次数
     */
    boolean increaseViewCount(Long id);

    /**
     * 获取热门文章
     */
    List<Article> getHotArticles(int limit);

    /**
     * 审核文章
     */
    boolean approveArticle(Long id, String status);
    
    /**
     * 导入文章
     */
    int importArticles(MultipartFile file);
    
    /**
     * 导出文章
     */
    String exportArticles();
}
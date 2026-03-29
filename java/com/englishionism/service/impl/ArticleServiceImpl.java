package com.englishionism.service.impl;

import com.englishionism.dao.ArticleDao;
import com.englishionism.entity.Article;
import com.englishionism.service.ArticleService;
import com.englishionism.util.IdUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 文章服务实现类
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleDao articleDao;

    @Override
    public Article getArticleById(Long id) {
        Article article = articleDao.findById(id);
        if (article != null) {
            // 增加浏览次数
            increaseViewCount(id);
        }
        return article;
    }

    @Override
    public boolean addArticle(Article article) {
        article.setId(IdUtil.generateId());
        article.setCreateTime(new Date());
        article.setViewCount(0);
        // 用户添加的文章默认状态为待审核
        if (article.getUserId() != null && article.getUserId() > 0) {
            article.setStatus("PENDING");
        } else {
            article.setStatus("APPROVED");
        }
        return articleDao.insert(article) > 0;
    }

    @Override
    public boolean updateArticle(Article article) {
        return articleDao.update(article) > 0;
    }

    @Override
    public boolean deleteArticle(Long id) {
        return articleDao.delete(id) > 0;
    }

    @Override
    public List<Article> getArticleList(int page, int pageSize) {
        int start = (page - 1) * pageSize;
        return articleDao.findByPage(start, pageSize);
    }

    @Override
    public List<Article> getArticlesByCategory(String category) {
        return articleDao.findByCategory(category);
    }

    @Override
    public List<Article> getArticlesByUserId(Integer userId) {
        return articleDao.findByUserId(userId);
    }

    @Override
    public List<Article> searchArticles(String keyword) {
        return articleDao.search(keyword);
    }

    @Override
    public int getArticleCount() {
        return articleDao.count();
    }

    @Override
    public boolean increaseViewCount(Long id) {
        return articleDao.updateViewCount(id) > 0;
    }

    @Override
    public List<Article> getHotArticles(int limit) {
        return articleDao.findHotArticles(limit);
    }

    @Override
    public boolean approveArticle(Long id, String status) {
        Article article = articleDao.findById(id);
        if (article != null) {
            article.setStatus(status);
            return articleDao.update(article) > 0;
        }
        return false;
    }

    @Override
    public List<Article> getAllArticles() {
        try {
            // 获取所有已审核的文章，并包含前端模板所需的额外字段
            System.out.println("[DEBUG-SERVICE] 调用getAllArticles方法");
            List<Article> articles = articleDao.findAll();
            System.out.println("[DEBUG-SERVICE] 从数据库获取到的文章数量: " + (articles != null ? articles.size() : "null"));
            
            // 输出前3篇文章的基本信息
            if (articles != null && !articles.isEmpty()) {
                int displayCount = Math.min(3, articles.size());
                for (int i = 0; i < displayCount; i++) {
                    Article article = articles.get(i);
                    System.out.println("[DEBUG-SERVICE] 文章" + (i+1) + ": ID=" + article.getId() + ", 标题=" + article.getTitle());
                }
            }
            
            return articles;
        } catch (Exception e) {
            System.out.println("[DEBUG-SERVICE] 获取文章时发生异常: " + e.getMessage());
            e.printStackTrace();
            // 发生异常时返回空列表
            return new ArrayList<>();
        }
    }
    
    @Override
    public int importArticles(MultipartFile file) {
        // 实现从CSV文件导入文章的逻辑
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null) {
                throw new RuntimeException("文件名不能为空");
            }
            
            // 读取文件内容
            byte[] bytes = file.getBytes();
            String content = new String(bytes, "UTF-8");
            
            // 简单的CSV解析
            String[] lines = content.split("\\n");
            int importCount = 0;
            
            // 跳过表头行（假设第一行是表头）
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;
                
                // 假设CSV格式：title,category,summary,content,author,level,readingTime
                String[] parts = line.split(",");
                if (parts.length >= 7) {
                    Article article = new Article();
                    article.setId(IdUtil.generateId());
                    article.setTitle(parts[0]);
                    article.setCategory(parts[1]);
                    article.setSummary(parts[2]);
                    article.setContent(parts[3]);
                    article.setAuthor(parts[4]);
                    try {
                        // 尝试将级别字符串转换为整数
                        article.setLevel(Integer.parseInt(parts[5]));
                    } catch (NumberFormatException e) {
                        // 如果转换失败，设置默认值
                        article.setLevel(1); // 默认初级
                    }
                    article.setCreateTime(new Date());
                    article.setViewCount(0);
                    article.setStatus("APPROVED"); // 管理员导入的文章直接通过审核
                    
                    // 保存到数据库
                    if (articleDao.insert(article) > 0) {
                        importCount++;
                    }
                }
            }
            
            return importCount;
        } catch (Exception e) {
            throw new RuntimeException("导入文章失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public String exportArticles() {
        // 这里实现文章导出逻辑
        // 示例实现，实际应根据需要生成相应格式的文件
        try {
            // 获取所有文章数据
            List<Article> articles = getAllArticles();
            
            // 在实际项目中，应该根据需要生成CSV、Excel或其他格式的文件
            // 然后将文件保存到服务器，并返回可下载的URL
            
            // 模拟导出成功，返回下载URL
            // 实际应用中应该返回真实的文件下载路径
            return "/download/articles_export_" + System.currentTimeMillis() + ".csv";
        } catch (Exception e) {
            throw new RuntimeException("导出文章失败：" + e.getMessage(), e);
        }
    }
}
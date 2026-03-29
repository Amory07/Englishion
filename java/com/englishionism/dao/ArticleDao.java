package com.englishionism.dao;

import com.englishionism.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章DAO接口
 */
@Mapper
public interface ArticleDao {
    /**
     * 根据ID查询文章
     */
    Article findById(@Param("id") Long id);

    /**
     * 插入文章
     */
    int insert(Article article);

    /**
     * 更新文章
     */
    int update(Article article);

    /**
     * 删除文章
     */
    int delete(@Param("id") Long id);

    /**
     * 分页查询文章列表
     */
    List<Article> findByPage(@Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 根据分类查询文章
     */
    List<Article> findByCategory(@Param("category") String category);

    /**
     * 根据用户ID查询文章
     */
    List<Article> findByUserId(@Param("userId") Integer userId);

    /**
     * 根据状态查询文章
     */
    List<Article> findByStatus(@Param("status") String status);

    /**
     * 搜索文章
     */
    List<Article> search(@Param("keyword") String keyword);

    /**
     * 查询文章总数
     */
    int count();

    /**
     * 更新文章浏览次数
     */
    int updateViewCount(@Param("id") Long id);

    /**
     * 获取热门文章
     */
    List<Article> findHotArticles(@Param("limit") int limit);
    
    /**
     * 获取所有文章
     */
    List<Article> findAll();
}
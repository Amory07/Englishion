package com.englishionism.dao;

import com.englishionism.entity.Word;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 单词DAO接口
 */
@Mapper
public interface WordDao {
    /**
     * 根据ID查询单词
     */
    Word findById(@Param("id") Long id);

    /**
     * 根据单词查询
     */
    Word findByWord(@Param("word") String word);

    /**
     * 插入单词
     */
    int insert(Word word);

    /**
     * 更新单词
     */
    int update(Word word);

    /**
     * 删除单词
     */
    int delete(@Param("id") Long id);

    /**
     * 分页查询单词列表
     */
    List<Word> findByPage(@Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 根据分类查询单词
     */
    List<Word> findByCategory(@Param("category") String category, @Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 根据难度级别查询单词
     */
    List<Word> findByLevel(@Param("level") Integer level);

    /**
     * 搜索单词
     */
    List<Word> search(@Param("keyword") String keyword);

    /**
     * 查询单词总数
     */
    int count();

    /**
     * 根据分类查询单词总数
     */
    int countByCategory(@Param("category") String category);

    /**
     * 更新单词统计信息
     */
    int updateWordStats(@Param("id") Long id, @Param("isCorrect") boolean isCorrect);

    /**
     * 随机获取指定数量的单词
     */
    List<Word> findRandomWords(@Param("count") int count);

    /**
     * 获取用户常错单词
     */
    List<Word> findErrorWords(@Param("limit") int limit);
}
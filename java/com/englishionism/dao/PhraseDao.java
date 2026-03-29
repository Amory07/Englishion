package com.englishionism.dao;

import com.englishionism.entity.Phrase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 词组DAO接口
 */
@Mapper
public interface PhraseDao {
    /**
     * 根据ID查询词组
     */
    Phrase findById(@Param("id") Long id);

    /**
     * 插入词组
     */
    int insert(Phrase phrase);

    /**
     * 更新词组
     */
    int update(Phrase phrase);

    /**
     * 删除词组
     */
    int delete(@Param("id") Long id);

    /**
     * 分页查询词组列表
     */
    List<Phrase> findByPage(@Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 根据分类查询词组
     */
    List<Phrase> findByCategory(@Param("category") String category);

    /**
     * 根据用户ID查询词组
     */
    List<Phrase> findByUserId(@Param("userId") Integer userId);

    /**
     * 根据状态查询词组
     */
    List<Phrase> findByStatus(@Param("status") String status);

    /**
     * 搜索词组
     */
    List<Phrase> search(@Param("keyword") String keyword);

    /**
     * 查询词组总数
     */
    int count();
    
    /**
     * 获取所有词组
     */
    List<Phrase> findAll();
}
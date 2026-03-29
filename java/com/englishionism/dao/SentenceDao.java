package com.englishionism.dao;

import com.englishionism.entity.Sentence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 语句DAO接口
 */
@Mapper
public interface SentenceDao {
    /**
     * 根据ID查询语句
     */
    Sentence findById(@Param("id") Long id);

    /**
     * 插入语句
     */
    int insert(Sentence sentence);

    /**
     * 更新语句
     */
    int update(Sentence sentence);

    /**
     * 删除语句
     */
    int delete(@Param("id") Long id);

    /**
     * 分页查询语句列表
     */
    List<Sentence> findByPage(@Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 根据分类查询语句
     */
    List<Sentence> findByCategory(@Param("category") String category);

    /**
     * 根据用户ID查询语句
     */
    List<Sentence> findByUserId(@Param("userId") Integer userId);

    /**
     * 根据状态查询语句
     */
    List<Sentence> findByStatus(@Param("status") String status);

    /**
     * 搜索语句
     */
    List<Sentence> search(@Param("keyword") String keyword);

    /**
     * 查询语句总数
     */
    int count();
    
    /**
     * 获取所有语句
     */
    List<Sentence> findAll();
}
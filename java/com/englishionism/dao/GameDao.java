package com.englishionism.dao;

import com.englishionism.entity.Game;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 游戏DAO接口
 */
@Mapper
public interface GameDao {
    /**
     * 根据ID查询游戏
     */
    Game findById(@Param("id") Long id);

    /**
     * 插入游戏
     */
    int insert(Game game);

    /**
     * 更新游戏
     */
    int update(Game game);

    /**
     * 删除游戏
     */
    int delete(@Param("id") Long id);

    /**
     * 分页查询游戏列表
     */
    List<Game> findByPage(@Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 根据类型查询游戏
     */
    List<Game> findByType(@Param("type") String type);

    /**
     * 根据级别查询游戏
     */
    List<Game> findByLevel(@Param("level") Integer level);

    /**
     * 根据状态查询游戏
     */
    List<Game> findByStatus(@Param("status") String status);

    /**
     * 查询游戏总数
     */
    int count();
}
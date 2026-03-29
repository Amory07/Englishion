package com.englishionism.service;

import com.englishionism.entity.Game;

import java.util.List;

/**
 * 游戏服务接口
 */
public interface GameService {
    /**
     * 根据ID获取游戏
     */
    Game getGameById(Long id);

    /**
     * 添加游戏
     */
    boolean addGame(Game game);

    /**
     * 更新游戏
     */
    boolean updateGame(Game game);

    /**
     * 删除游戏
     */
    boolean deleteGame(Long id);

    /**
     * 分页查询游戏列表
     */
    List<Game> getGameList(int page, int pageSize);

    /**
     * 根据类型查询游戏
     */
    List<Game> getGamesByType(String type);

    /**
     * 根据级别查询游戏
     */
    List<Game> getGamesByLevel(Integer level);

    /**
     * 获取游戏总数
     */
    int getGameCount();

    /**
     * 更新游戏状态
     */
    boolean updateGameStatus(Long id, String status);
}
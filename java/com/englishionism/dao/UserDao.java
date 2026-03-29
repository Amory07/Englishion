package com.englishionism.dao;

import com.englishionism.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户DAO接口
 */
@Mapper
public interface UserDao {
    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户
     */
    User findById(@Param("id") Long id);

    /**
     * 插入用户
     */
    int insert(User user);

    /**
     * 更新用户
     */
    int update(User user);

    /**
     * 删除用户
     */
    int delete(@Param("id") Long id);

    /**
     * 分页查询用户列表
     */
    List<User> findByPage(@Param("start") int start, @Param("pageSize") int pageSize);

    /**
     * 查询用户总数
     */
    int count();

    /**
     * 根据角色查询用户
     */
    List<User> findByRole(@Param("role") String role);

    /**
     * 根据状态查询用户
     */
    List<User> findByStatus(@Param("status") String status);

    /**
     * 更新用户最后登录时间
     */
    int updateLastLoginTime(@Param("id") Long id);

    /**
     * 更新用户密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);
}
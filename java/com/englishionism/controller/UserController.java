package com.englishionism.controller;

import com.englishionism.dto.request.LoginRequest;
import com.englishionism.dto.request.RegisterRequest;
import com.englishionism.dto.response.Response;
import com.englishionism.entity.User;
import com.englishionism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 用户控制器
 */
@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    /**
     * 注册页面
     */
    @GetMapping("/register")
    public String registerPage() {
        return "user/register";
    }

    /**
     * 用户登录 - 由Spring Security接管处理
     * 这个方法可能不会被直接调用，因为Spring Security会拦截/login请求
     * 但保留以防万一需要自定义登录后的处理
     */
    @PostMapping("/login")
    public String login(LoginRequest request, HttpSession session) {
        // 尝试从Spring Security获取已认证的用户
        org.springframework.security.core.Authentication auth = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        if (auth != null && auth.isAuthenticated() && !(auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)) {
            // 如果用户已认证，获取用户名并加载用户信息
            String username = auth.getName();
            User user = userService.getUserByUsername(username);
            if (user != null) {
                // 将用户信息存入session
                session.setAttribute("user", user);
                System.out.println("用户登录成功并存储到session: " + username);
            }
        }
        
        // 登录成功后重定向到首页
        return "redirect:/";
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public String register(RegisterRequest request, RedirectAttributes redirectAttributes) {
        System.out.println("接收到注册请求: " + request.getUsername());
        try {
            boolean success = userService.register(request);
            if (success) {
                redirectAttributes.addAttribute("success", "true");
                return "redirect:/user/login";
            }
            // 默认错误信息
            redirectAttributes.addAttribute("error", "true");
            redirectAttributes.addAttribute("message", "注册失败，请检查输入信息");
            return "redirect:/user/register";
        } catch (Exception e) {
            // 捕获可能的异常并记录
            System.out.println("注册过程中出现异常: " + e.getMessage());
            redirectAttributes.addAttribute("error", "true");
            
            // 根据异常信息提供更具体的错误提示
            if (e.getMessage() != null) {
                if (e.getMessage().contains("email")) {
                    redirectAttributes.addAttribute("message", "注册失败: 邮箱已被使用");
                } else if (e.getMessage().contains("phone")) {
                    redirectAttributes.addAttribute("message", "注册失败: 手机号已被使用");
                } else if (e.getMessage().contains("username")) {
                    redirectAttributes.addAttribute("message", "注册失败: 用户名已存在");
                } else {
                    redirectAttributes.addAttribute("message", "注册失败: " + e.getMessage());
                }
            } else {
                redirectAttributes.addAttribute("message", "注册失败，请稍后重试");
            }
            return "redirect:/user/register";
        }
    }

    /**
     * 用户退出
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/user/login";
    }

    /**
     * 用户中心首页
     */
    @GetMapping("/center")
    public String userCenter(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        // 重新从数据库获取最新用户信息
        User latestUser = userService.getUserById(user.getId());
        model.addAttribute("user", latestUser);
        return "user/center";
    }
    
    /**
     * 个人资料页面
     * 作为/center的别名，方便导航栏调用
     */
    @GetMapping("/profile")
    public String userProfile(HttpSession session, Model model) {
        // 直接调用userCenter方法，保持逻辑一致
        return userCenter(session, model);
    }

    /**
     * 编辑个人信息页面
     */
    @GetMapping("/edit")
    public String editProfile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        User latestUser = userService.getUserById(user.getId());
        model.addAttribute("user", latestUser);
        return "user/edit_profile";
    }

    /**
     * 更新个人信息
     */
    @PostMapping("/updateProfile")
    public String updateProfile(User user, HttpSession session, RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/user/login";
        }
        
        // 确保只能更新自己的信息
        user.setId(sessionUser.getId());
        // 不允许修改用户名和密码
        user.setUsername(null);
        user.setPassword(null);
        
        try {
            boolean success = userService.updateUser(user);
            if (success) {
                // 更新session中的用户信息
                User updatedUser = userService.getUserById(user.getId());
                session.setAttribute("user", updatedUser);
                redirectAttributes.addAttribute("success", "true");
            } else {
                redirectAttributes.addAttribute("error", "true");
                redirectAttributes.addAttribute("message", "更新失败，请稍后重试");
            }
        } catch (Exception e) {
            System.out.println("更新个人信息异常: " + e.getMessage());
            redirectAttributes.addAttribute("error", "true");
            redirectAttributes.addAttribute("message", "更新失败: " + e.getMessage());
        }
        return "redirect:/user/center";
    }

    /**
     * 修改密码页面
     */
    @GetMapping("/changePassword")
    public String changePasswordPage() {
        return "user/change_password";
    }

    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public String changePassword(@RequestParam String oldPassword, 
                                @RequestParam String newPassword, 
                                @RequestParam String confirmPassword,
                                HttpSession session, 
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        
        // 验证新密码和确认密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addAttribute("error", "true");
            redirectAttributes.addAttribute("message", "新密码和确认密码不一致");
            return "redirect:/user/changePassword";
        }
        
        try {
            boolean success = userService.updatePassword(user.getId(), oldPassword, newPassword);
            if (success) {
                redirectAttributes.addAttribute("success", "true");
                redirectAttributes.addAttribute("message", "密码修改成功，请重新登录");
                // 强制用户重新登录
                session.invalidate();
                return "redirect:/user/login";
            } else {
                redirectAttributes.addAttribute("error", "true");
                redirectAttributes.addAttribute("message", "原密码错误，请重试");
            }
        } catch (Exception e) {
            System.out.println("修改密码异常: " + e.getMessage());
            redirectAttributes.addAttribute("error", "true");
            redirectAttributes.addAttribute("message", "密码修改失败: " + e.getMessage());
        }
        return "redirect:/user/changePassword";
    }

    /**
     * 用户列表页面（管理员）
     */
    @GetMapping("/list")
    public String userListPage(Model model, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int pageSize) {
        List<User> userList = userService.getUserList(page, pageSize);
        int total = userService.getUserCount();
        int totalPages = (total + pageSize - 1) / pageSize;

        model.addAttribute("userList", userList);
        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("total", total);
        model.addAttribute("totalPages", totalPages);

        return "admin/user_list";
    }

    /**
     * 修改用户信息
     */
    @PostMapping("/update")
    @ResponseBody
    public Response<Boolean> updateUser(User user) {
        boolean success = userService.updateUser(user);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }

    /**
     * 删除用户
     */
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Response<Boolean> deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);
        return success ? Response.success(true) : Response.fail(400, "删除失败");
    }
    
    /**
     * 批量删除用户
     */
    @PostMapping("/batchDelete")
    @ResponseBody
    public Response<Boolean> batchDeleteUsers(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Response.fail(400, "请选择要删除的用户");
        }
        
        try {
            // 逐个删除用户
            for (Long id : ids) {
                userService.deleteUser(id);
            }
            return Response.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return Response.fail(500, "批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户状态
     */
    @PostMapping("/updateStatus")
    @ResponseBody
    public Response<Boolean> updateStatus(@RequestParam Long id, @RequestParam String status) {
        boolean success = userService.updateUserStatus(id, status);
        return success ? Response.success(true) : Response.fail(400, "更新失败");
    }

    /**
     * 重置密码
     */
    @PostMapping("/resetPassword/{id}")
    @ResponseBody
    public Response<Boolean> resetPassword(@PathVariable Long id) {
        boolean success = userService.resetPassword(id);
        return success ? Response.success(true) : Response.fail(400, "重置失败");
    }
}
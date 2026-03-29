package com.englishionism.config;
import com.englishionism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.ArrayList;

/**
 * Spring Security配置类
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired(required = false)
    private UserService userService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 使用标准BCryptPasswordEncoder并额外支持明文密码验证
        return new BCryptPasswordEncoder() {
            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                try {
                    // 首先尝试标准BCrypt验证
                    return super.matches(rawPassword, encodedPassword);
                } catch (IllegalArgumentException e) {
                    // 如果BCrypt验证失败（例如密码格式不正确），回退到直接比较
                    System.out.println("回退到明文密码比较，用户名: " + rawPassword);
                    return rawPassword.toString().equals(encodedPassword);
                }
            }
        };
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            try {
                // 尝试从数据库获取用户
                if (userService != null) {
                    com.englishionism.entity.User user = userService.getUserByUsername(username);
                    if (user != null) {
                        // 创建Spring Security的UserDetails对象
                        // 确保角色正确映射，使用authorities而非roles避免自动添加ROLE_前缀
                        return org.springframework.security.core.userdetails.User
                            .withUsername(user.getUsername())
                            .password(user.getPassword())
                            .authorities("ROLE_" + (user.getRole() != null ? user.getRole() : "USER"))
                            .build();
                    }
                }
                
                // 如果数据库连接失败或用户不存在，使用内存用户作为备选
                System.out.println("数据库连接失败或用户不存在，使用内存用户: " + username);
                PasswordEncoder encoder = passwordEncoder(); // 使用已配置的密码编码器
                if ("admin".equals(username)) {
                    System.out.println("使用内存管理员用户: admin");
                    return org.springframework.security.core.userdetails.User
                        .withUsername("admin")
                        .password(encoder.encode("123456")) // 生成密码
                        .authorities("ROLE_ADMIN")
                        .build();
                } else if ("testuser".equals(username)) {
                    System.out.println("使用内存测试用户: testuser");
                    return org.springframework.security.core.userdetails.User
                        .withUsername("testuser")
                        .password(encoder.encode("123456")) // 生成密码
                        .authorities("ROLE_USER")
                        .build();
                }
                
                throw new UsernameNotFoundException("用户名不存在");
            } catch (Exception e) {
                System.err.println("获取用户失败: " + e.getMessage());
                throw new UsernameNotFoundException("获取用户信息失败", e);
            }
        };
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable() // 关闭CSRF保护
            .authorizeRequests()
                // 修正允许访问的路径，包含resources目录、管理员登录页面和游戏相关页面
                .antMatchers("/", "/user/login", "/admin/login", "/user/register", "/game/**", "/article/**", "/test/**", "/css/**", "/js/**", "/images/**", "/resources/**").permitAll()
                .antMatchers("/admin/**").hasAuthority("ROLE_ADMIN") // 需要ROLE_ADMIN权限
                .anyRequest().authenticated() // 其他路径需要认证
            .and()
            .formLogin()
                .loginPage("/user/login") // 默认登录页面
                .loginProcessingUrl("/user/login") // 登录处理URL
                .usernameParameter("username") // 用户名参数名
                .passwordParameter("password") // 密码参数名
                .successHandler((request, response, authentication) -> {
                    System.out.println("登录成功处理开始");
                    // 登录成功后，将用户信息存入session
                    String username = authentication.getName();
                    System.out.println("登录用户: " + username);
                    
                    // 检查用户角色
                    boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
                    System.out.println("用户角色检查: " + (isAdmin ? "管理员" : "普通用户"));
                    
                    try {
                        if (userService != null) {
                            System.out.println("尝试从数据库获取用户信息");
                            com.englishionism.entity.User user = userService.getUserByUsername(username);
                            if (user != null) {
                                HttpSession session = request.getSession();
                                session.setAttribute("user", user);
                                System.out.println("数据库用户登录成功并存储到session: " + username + ", 角色: " + user.getRole());
                                // 根据角色重定向 - 管理员重定向到管理员首页
                                response.sendRedirect(isAdmin ? "/Englishion/admin/index" : "/Englishion/user/center");
                                return;
                            }
                        }
                        
                        // 如果数据库用户不存在，创建临时用户对象存储到session
                        System.out.println("使用内存用户登录，创建临时用户对象");
                        HttpSession session = request.getSession();
                        com.englishionism.entity.User tempUser = new com.englishionism.entity.User();
                        tempUser.setUsername(username);
                        tempUser.setNickname(username.equals("admin") ? "系统管理员" : "测试用户");
                        tempUser.setRole(username.equals("admin") ? "ADMIN" : "USER");
                        session.setAttribute("user", tempUser);
                        System.out.println("临时用户对象创建完成: " + username + ", 角色: " + tempUser.getRole());
                        
                        // 根据角色重定向 - 管理员重定向到管理员首页，普通用户重定向到用户中心
                        System.out.println("准备重定向到角色对应页面");
                        response.sendRedirect(isAdmin ? "/Englishion/admin/index" : "/Englishion/user/center");
                    } catch (Exception e) {
                        System.err.println("登录处理失败: " + e.getMessage());
                        e.printStackTrace();
                        // 出错时重定向到错误页面或登录页面
                        response.sendRedirect("/Englishion/user/login?error=true");
                    }
                })
                .failureHandler((request, response, exception) -> {
                    String username = request.getParameter("username");
                    String rawPassword = request.getParameter("password");
                    System.out.println("登录失败处理开始 - 用户名: " + username);
                    System.out.println("登录失败 - 错误类型: " + exception.getClass().getName());
                    System.out.println("登录失败原因: " + exception.getMessage());
                    
                    // 尝试直接验证数据库密码（作为最后的解决方案）
                    if (username != null && userService != null) {
                        System.out.println("开始手动密码验证 - 用户名: " + username);
                        try {
                            com.englishionism.entity.User user = userService.getUserByUsername(username);
                            System.out.println("数据库查询结果: " + (user != null ? "找到用户" : "未找到用户"));
                            
                            if (user != null) {
                                System.out.println("用户密码字段值: " + user.getPassword());
                                System.out.println("输入密码值: " + rawPassword);
                                
                                // 直接字符串比较
                                boolean passwordMatches = rawPassword != null && rawPassword.equals(user.getPassword());
                                System.out.println("密码比较结果: " + passwordMatches);
                                
                                if (passwordMatches) {
                                    System.out.println("直接密码匹配成功，手动创建认证");
                                    // 手动创建认证对象
                                    List<GrantedAuthority> authorities = new ArrayList<>();
                                    String role = (user.getRole() != null) ? user.getRole() : "USER";
                                    System.out.println("用户角色: " + role);
                                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                                    
                                    UsernamePasswordAuthenticationToken auth = 
                                            new UsernamePasswordAuthenticationToken(
                                                    user.getUsername(), null, authorities);
                                    SecurityContextHolder.getContext().setAuthentication(auth);
                                    System.out.println("手动认证设置成功");
                                    
                                    // 将用户信息存入session
                                    HttpSession session = request.getSession();
                                    session.setAttribute("user", user);
                                    System.out.println("用户信息已存入session");
                                    
                                    // 重定向到对应角色页面 - 管理员重定向到管理员首页，普通用户重定向到用户中心
                                    boolean isAdmin = role.equals("ADMIN");
                                    String redirectUrl = isAdmin ? "/Englishion/admin/index" : "/Englishion/user/center";
                                    System.out.println("准备重定向到: " + redirectUrl);
                                    response.sendRedirect(redirectUrl);
                                    return;
                                }
                            }
                        } catch (Exception e) {
                            System.err.println("直接密码验证异常: " + e.getMessage());
                            e.printStackTrace();
                        }
                    }
                    
                    System.out.println("所有验证方法均失败，重定向到登录错误页面");
                    response.sendRedirect("/Englishion/user/login?error=true");
                })
                .permitAll()
            .and()
            .logout()
                .logoutUrl("/user/logout") // 登出URL
                .logoutSuccessUrl("/user/login") // 登出成功跳转到登录页
                .invalidateHttpSession(true) // 登出时使session失效
                .deleteCookies("JSESSIONID") // 删除JSESSIONID cookie
                .permitAll()
            .and()
            .sessionManagement()
                .maximumSessions(1) // 每个用户最多一个会话
                .expiredUrl("/user/login?expired=true"); // 会话过期跳转
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // 使用自定义的UserDetailsService进行认证
        auth.userDetailsService(userDetailsService()).passwordEncoder(passwordEncoder());
    }
}
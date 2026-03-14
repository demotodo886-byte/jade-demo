package org.javasm.jade.common.filter;


import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.JwtUtils;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.service.details.DetailsServiceByJade;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;

@Component
public class JwtFilter extends OncePerRequestFilter {


    @Autowired
    private JadeUserService sysUserService; // 的用户Service
    @Autowired
    private UserDetailsService userDetailsService; // Security的用户详情服务
    @Autowired
    private RequestMappingHandlerMapping handlerMapping; // 用于解析请求对应的Controller方法

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                // ========== 新增：手动添加跨域响应头 ==========
                response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
                response.setHeader("Access-Control-Allow-Credentials", "true");
                response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                response.setHeader("Access-Control-Max-Age", "3600");
                // ========== 原有放行逻辑保留 ==========
                filterChain.doFilter(request, response);
                return;
            }
            // 步骤1：判断当前请求是否对应加了@Shield注解的Controller方法
            boolean needCheck = isNeedCheckShield(request);
            if (!needCheck) {
                filterChain.doFilter(request, response); // 无需校验，直接放行
                return;
            }

            // 步骤2：原有JWT校验逻辑
            String token = request.getHeader(JwtUtils.SERVER_TOKEN);
            if (token == null || token.isEmpty()) {
                response.setStatus(401);
                throw JadeExceptionEnum.TOKEN_ERROR.getJadeException(); // 替换为的JadeException
            }

            // 步骤3：原有token解析逻辑
            String uid = JwtUtils.parseKey(token); // 解析出用户名/用户ID

            // 步骤4：校验用户是否存在，并将认证信息存入SecurityContext（核心：让Security识别用户）
            if (uid != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 从数据库查询用户（SysUserService）
                JadeUser sysUser = sysUserService.getById(Long.valueOf(uid));
                if (sysUser == null) {
                    response.setStatus(401);
                    throw new RuntimeException("USER_NOT_FOUND");
                }

                // 封装为Security的UserDetails（复用之前的逻辑）
                UserDetails userDetails = userDetailsService.loadUserByUsername(sysUser.getUserName());

                // 存入SecurityContext，后续Security权限校验会用到
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        } catch (Exception e) {
            // 异常处理：返回401，替换为的异常处理逻辑
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"" + e.getMessage() + "\"}");
            return; // 校验失败，不再放行
        }

        // 步骤5：校验通过，放行请求
        filterChain.doFilter(request, response);
    }

    /**
     * 核心方法：判断当前请求是否需要校验@Shield注解（复用原有逻辑）
     */
    private boolean isNeedCheckShield(HttpServletRequest request) {
        try {
            // 1. 获取请求对应的HandlerMethod（Controller方法）
            HandlerMethod handlerMethod = getHandlerMethod(request);
            if (handlerMethod == null) {
                return false; // 非控制器请求（静态资源/OPTIONS），无需校验
            }

            // 2. 检查方法上是否有@Shield注解（复用原有逻辑）
            Method method = handlerMethod.getMethod();
            Shield shieldAnnotation = AnnotationUtils.findAnnotation(method, Shield.class);
            return shieldAnnotation != null;

        } catch (Exception e) {
            return false; // 解析失败，默认不校验
        }
    }

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class); // 替换成的类名

    /**
     * 获取请求对应的Controller方法（彻底修复路径解析+空指针异常）
     * @return 匹配到的HandlerMethod，无匹配/异常则返回null
     */
    private HandlerMethod getHandlerMethod(HttpServletRequest request) {
        // 外层try-catch：捕获所有异常，避免影响主流程
        try {
            // ========== 修复1：手动解析请求路径（解决PATH属性缺失异常） ==========
            ServletRequestPathUtils.parseAndCache(request);

            // ========== 修复2：分步获取HandlerExecutionChain，先判空（解决核心空指针） ==========
            HandlerExecutionChain handlerChain = handlerMapping.getHandler(request);
            if (handlerChain == null) {
                log.debug("请求URI [{}] 未匹配到任何Controller方法（无对应的@RequestMapping）", request.getRequestURI());
                return null;
            }

            // ========== 修复3：获取Handler并校验类型（避免非Controller方法转换异常） ==========
            Object rawHandler = handlerChain.getHandler();
            if (!(rawHandler instanceof HandlerMethod)) {
                log.debug("请求URI [{}] 匹配到的处理器非Controller方法：{}",
                        request.getRequestURI(), rawHandler.getClass().getSimpleName());
                return null;
            }

            // 所有校验通过，返回HandlerMethod
            return (HandlerMethod) rawHandler;

        } catch (Exception e) {
            // 捕获所有异常（路径解析/映射匹配等），仅打日志不抛异常
            log.error("获取Controller方法失败（URI：{}）：{}",
                    request.getRequestURI(), e.getMessage(), e);
            return null;
        }
    }
}

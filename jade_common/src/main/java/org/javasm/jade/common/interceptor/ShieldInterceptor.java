package org.javasm.jade.common.interceptor;

import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.JwtUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class ShieldInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 关键修复：先判断 handler 类型，非 HandlerMethod 直接放行（如 OPTIONS 预检请求）
        if (!(handler instanceof HandlerMethod)) {
            return true; // 放行非控制器请求（OPTIONS/静态资源等）
        }
        HandlerMethod handlerMethod  = (HandlerMethod)handler;

        Shield methodAnnotation = handlerMethod.getMethodAnnotation(Shield.class);
        if(methodAnnotation != null){
            String token = request.getHeader(JwtUtils.SERVER_TOKEN);
            if(token == null || token.equals("")){
                response.setStatus(401);
                throw JadeExceptionEnum.TOKEN_ERROR.getJadeException();
            }else{
                String s = JwtUtils.parseKey(token);
            }
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }
}

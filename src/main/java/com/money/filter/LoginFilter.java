package com.money.filter;

import com.money.utils.CurrentHolder;
import com.money.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
@WebFilter("/*")
public class LoginFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String requestURI = req.getRequestURI();

        if(requestURI.contains("/login")){
            log.info("登录请求,放行");
            chain.doFilter(request, response);
            return;
        }

        String token = req.getHeader("token");
        if(token == null || token.length() == 0){
            token = req.getHeader("X-Token");
        }

        if(token == null || token.length() == 0){
            log.info("没有令牌，返回401");
            resp.setStatus(401);
            return;
        }

        log.info("有令牌，验证令牌");
        try {
            Claims claims = JwtUtils.parseJwt(token);
            Integer id = Integer.valueOf(claims.get("id").toString());
            CurrentHolder.setCurrentId(id);
            log.info("当前用户ID:{},将其存入ThreadLocal", id);
        }catch (Exception e){
            log.info("令牌验证失败,返回401");
            resp.setStatus(401);
            return;
        }

        log.info("令牌验证成功，放行");
        chain.doFilter(request, response);

        //删除ThreadLocal中的数据
        CurrentHolder.remove();
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }
}

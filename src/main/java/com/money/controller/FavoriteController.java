package com.money.controller;

import com.money.anno.Log;
import com.money.pojo.Result;
import com.money.service.FavoriteService;
import com.money.utils.KnowledgeUserUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Log
    @RequestMapping(value = "/api/articles/{articleId}/favorite", method = RequestMethod.POST)
    public Result favorite(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        String error = favoriteService.favorite(articleId, userId);
        if (error != null) {
            return Result.err(error);
        }
        return Result.success();
    }

    @Log
    @RequestMapping(value = "/api/articles/{articleId}/favorite", method = RequestMethod.DELETE)
    public Result cancel(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        favoriteService.cancel(articleId, userId);
        return Result.success();
    }

    @RequestMapping(value = "/api/favorites", method = RequestMethod.GET)
    public Result page(Integer page, Integer size, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        return Result.success(favoriteService.findPage(userId, page, size));
    }
}

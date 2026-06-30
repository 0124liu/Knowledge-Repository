package com.money.controller;

import com.money.anno.Log;
import com.money.pojo.KnowledgeArticle;
import com.money.pojo.Result;
import com.money.service.KnowledgeArticleService;
import com.money.utils.KnowledgeUserUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class KnowledgeArticleController {

    @Autowired
    private KnowledgeArticleService articleService;

    @Log
    @RequestMapping(value = "/api/articles", method = RequestMethod.POST)
    public Result insert(@RequestBody KnowledgeArticle article, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        KnowledgeArticle result = articleService.insert(article, userId);
        if (result == null) {
            return Result.err("文章参数错误");
        }
        return Result.success(result);
    }

    @Log
    @RequestMapping(value = "/api/articles/{id}", method = RequestMethod.PUT)
    public Result update(@PathVariable Long id, @RequestBody KnowledgeArticle article, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        if (!articleService.update(id, article, userId)) {
            return Result.err("文章不存在或参数错误");
        }
        return Result.success();
    }

    @Log
    @RequestMapping(value = "/api/articles/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        if (!articleService.delete(id, userId)) {
            return Result.err("文章不存在");
        }
        return Result.success();
    }

    @RequestMapping(value = "/api/articles/{id}", method = RequestMethod.GET)
    public Result detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        KnowledgeArticle article = articleService.findById(id, userId);
        if (article == null) {
            return Result.err("文章不存在");
        }
        return Result.success(article);
    }

    @RequestMapping(value = "/api/articles", method = RequestMethod.GET)
    public Result page(String keyword, Long categoryId, Long tagId, String status, String orderBy,
                       Integer page, Integer size, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        return Result.success(articleService.findPage(userId, keyword, categoryId, tagId, status, orderBy, page, size));
    }

    @Log
    @RequestMapping(value = "/api/articles/{id}/publish", method = RequestMethod.POST)
    public Result publish(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        String error = articleService.publish(id, userId);
        if (error != null) {
            return Result.err(error);
        }
        return Result.success();
    }

    @Log
    @RequestMapping(value = "/api/articles/{id}/cancel-publish", method = RequestMethod.POST)
    public Result cancelPublish(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        String error = articleService.cancelPublish(id, userId);
        if (error != null) {
            return Result.err(error);
        }
        return Result.success();
    }

    @RequestMapping(value = "/api/articles/hot", method = RequestMethod.GET)
    public Result hot(Integer limit, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        return Result.success(articleService.hot(userId, limit));
    }
}

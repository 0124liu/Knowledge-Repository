package com.money.controller;

import com.money.anno.Log;
import com.money.pojo.DailyDigest;
import com.money.pojo.Result;
import com.money.service.DailyDigestService;
import com.money.utils.KnowledgeUserUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class DailyDigestController {

    @Autowired
    private DailyDigestService dailyDigestService;

    @Log
    @RequestMapping(value = "/api/digests/generate", method = RequestMethod.POST)
    public Result generate(HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        DailyDigest digest = dailyDigestService.generate(userId);
        if (digest == null) {
            return Result.err("摘要正在生成");
        }
        return Result.success(digest);
    }

    @RequestMapping(value = "/api/digests", method = RequestMethod.GET)
    public Result page(Integer page, Integer size, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        return Result.success(dailyDigestService.findPage(userId, page, size));
    }

    @RequestMapping(value = "/api/digests/{id}", method = RequestMethod.GET)
    public Result detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        DailyDigest digest = dailyDigestService.findById(id, userId);
        if (digest == null) {
            return Result.err("摘要不存在");
        }
        return Result.success(digest);
    }
}

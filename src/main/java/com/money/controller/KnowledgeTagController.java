package com.money.controller;

import com.money.anno.Log;
import com.money.pojo.KnowledgeTag;
import com.money.pojo.Result;
import com.money.service.KnowledgeTagService;
import com.money.utils.KnowledgeUserUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class KnowledgeTagController {

    @Autowired
    private KnowledgeTagService tagService;

    @Log
    @RequestMapping(value = "/api/tags", method = RequestMethod.POST)
    public Result insert(@RequestBody KnowledgeTag tag, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        KnowledgeTag result = tagService.insert(tag, userId);
        if (result == null) {
            return Result.err("标签名称不能为空或已存在");
        }
        return Result.success(result);
    }

    @RequestMapping(value = "/api/tags", method = RequestMethod.GET)
    public Result list(HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        return Result.success(tagService.findAll(userId));
    }

    @Log
    @RequestMapping(value = "/api/tags/{id}", method = RequestMethod.PUT)
    public Result update(@PathVariable Long id, @RequestBody KnowledgeTag tag, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        if (!tagService.update(id, tag, userId)) {
            return Result.err("标签不存在、名称为空或名称重复");
        }
        return Result.success();
    }

    @Log
    @RequestMapping(value = "/api/tags/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        if (!tagService.delete(id, userId)) {
            return Result.err("标签不存在");
        }
        return Result.success();
    }
}

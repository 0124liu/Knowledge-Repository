package com.money.controller;

import com.money.anno.Log;
import com.money.pojo.KnowledgeCategory;
import com.money.pojo.Result;
import com.money.service.KnowledgeCategoryService;
import com.money.utils.KnowledgeUserUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class KnowledgeCategoryController {

    @Autowired
    private KnowledgeCategoryService categoryService;

    @Log
    @RequestMapping(value = "/api/categories", method = RequestMethod.POST)
    public Result insert(@RequestBody KnowledgeCategory category, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        KnowledgeCategory result = categoryService.insert(category, userId);
        if (result == null) {
            return Result.err("分类名称不能为空或已存在");
        }
        return Result.success(result);
    }

    @RequestMapping(value = "/api/categories", method = RequestMethod.GET)
    public Result list(HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        return Result.success(categoryService.findAll(userId));
    }

    @Log
    @RequestMapping(value = "/api/categories/{id}", method = RequestMethod.PUT)
    public Result update(@PathVariable Long id, @RequestBody KnowledgeCategory category, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        if (!categoryService.update(id, category, userId)) {
            return Result.err("分类不存在、名称为空或名称重复");
        }
        return Result.success();
    }

    @Log
    @RequestMapping(value = "/api/categories/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = KnowledgeUserUtils.getLoginUserId(request);
        if (userId == null) {
            return Result.err("请先登录");
        }
        String error = categoryService.delete(id, userId);
        if (error != null) {
            return Result.err(error);
        }
        return Result.success();
    }
}

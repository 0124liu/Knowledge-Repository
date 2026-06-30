package com.money.controller;

import com.money.pojo.Result;
import com.money.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OperateLogController {

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping(value = "/api/operation-logs", method = RequestMethod.GET)
    public Result page(Integer page, Integer size) {
        return Result.success(operateLogService.findPage(page, size));
    }
}

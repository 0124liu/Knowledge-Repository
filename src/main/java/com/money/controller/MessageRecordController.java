package com.money.controller;

import com.money.pojo.Result;
import com.money.service.MessageRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageRecordController {

    @Autowired
    private MessageRecordService messageRecordService;

    @RequestMapping(value = "/api/message-records", method = RequestMethod.GET)
    public Result page(Integer page, Integer size) {
        return Result.success(messageRecordService.findPage(page, size));
    }
}

package com.money.controller;

import com.money.pojo.LoginInfo;
import com.money.pojo.PlatformUser;
import com.money.pojo.Result;
import com.money.service.PlatformUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class LoginController {

    @Autowired
    private PlatformUserService platformUserService;

    @RequestMapping(value = "/login" , method = RequestMethod.POST)
    public Result login(@RequestBody PlatformUser platformUser) {
        log.info("用户登录{}" , platformUser);
        LoginInfo loginInfo = platformUserService.login(platformUser);
        if(loginInfo != null){
            return Result.success(loginInfo);
        }
        return Result.err("用户名或密码错误");
    }
}

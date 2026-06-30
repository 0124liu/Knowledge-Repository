package com.money.service.impl;

import com.money.mapper.PlatformUserMapper;
import com.money.pojo.LoginInfo;
import com.money.pojo.PlatformUser;
import com.money.service.PlatformUserService;
import com.money.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PlatformUserServiceImpl implements PlatformUserService {

    @Autowired
    private PlatformUserMapper platformUserMapper;

    @Override
    public LoginInfo login(PlatformUser platformUser) {
        //1.查询用户是否存在
        PlatformUser user = platformUserMapper.login(platformUser);
        //2.根据结果返回登录信息
        if(user != null){

            Map<String, Object> claims = new HashMap<>();

            //必须要有唯一标识ID
            claims.put("id", user.getId());
            claims.put("email", user.getEmail());
            String jwt = JwtUtils.generateJwt(claims);
            return new LoginInfo(user.getId(), user.getEmail(), user.getPasswordHash(), jwt);
        }
        return null;
    }
}

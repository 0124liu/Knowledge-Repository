package com.money.service;

import com.money.pojo.LoginInfo;
import com.money.pojo.PlatformUser;

public interface PlatformUserService {
    LoginInfo login(PlatformUser platformUser);
}

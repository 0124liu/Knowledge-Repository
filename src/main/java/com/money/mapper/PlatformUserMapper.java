package com.money.mapper;

import com.money.pojo.PlatformUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PlatformUserMapper {

    PlatformUser login(PlatformUser platformUser);
}

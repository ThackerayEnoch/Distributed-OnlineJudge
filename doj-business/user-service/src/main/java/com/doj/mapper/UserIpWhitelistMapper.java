package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.UserIpWhitelist;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserIpWhitelistMapper extends BaseMapper<com.doj.domain.UserIpWhitelist> {
    int batchInsert(@Param("list") List<UserIpWhitelist> list);
}
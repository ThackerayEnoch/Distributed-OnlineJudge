package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestUser;
import com.doj.domain.UserInfo;
import com.doj.pojo.bo.AdminContestUserInfoBO;
import com.doj.pojo.bo.ContestUserInfoBO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ContestUserMapper extends BaseMapper<ContestUser> {
    List<String> getContestUsernames(Long id);
    List<ContestUserInfoBO> getContestUserInfo(Long id);
    List<AdminContestUserInfoBO> getContestUserInfos(Long cid);
    List<AdminContestUserInfoBO> getContestUserInfosInRecords(Long cid);
}
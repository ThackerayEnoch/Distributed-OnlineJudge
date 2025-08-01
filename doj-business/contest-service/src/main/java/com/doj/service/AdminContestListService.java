package com.doj.service;

import com.doj.pojo.vo.AdminContestsVO;

import java.util.List;

/**
 * 管理员比赛列表服务接口
 *
 * @author ThackerayEnoch
 **/
public interface AdminContestListService {
    List<AdminContestsVO> getAdminContests(Integer offset, String type, String searchContent);

    Integer getAdminContestsCount(String type, String searchContent);
}

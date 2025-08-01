package com.doj.service.impl;

import com.doj.mapper.ContestMapper;
import com.doj.pojo.bo.AdminContestsPageBO;
import com.doj.pojo.vo.AdminContestsVO;
import com.doj.service.AdminContestListService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理员比赛列表服务实现类
 *
 * @author ThackerayEnoch
 * @since 2025/7/28 10:08
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminContestListServiceImpl implements AdminContestListService {

    private final ContestMapper contestMapper;

    @Override
    public List<AdminContestsVO> getAdminContests(Integer offset, String type, String searchContent) {
        Long uid = null;
        if ("own".equals(type)) {
            uid = AuthUtils.getLoginUserId();
        }
        List<AdminContestsPageBO> result = contestMapper.getAdminContests(offset, 20, uid, searchContent);
        List<AdminContestsVO> homeworks = new ArrayList<>();
        for (AdminContestsPageBO adminContestsPageBO : result) {
            AdminContestsVO adminContestsVO = AdminContestsVO.builder()
                    .id(adminContestsPageBO.getId())
                    .title(adminContestsPageBO.getTitle())
                    .auth(adminContestsPageBO.getAuth())
                    .type(adminContestsPageBO.getType())
                    .visible(adminContestsPageBO.getVisible())
                    .startTime(adminContestsPageBO.getStartTime())
                    .endTime(adminContestsPageBO.getEndTime())
                    .creator(adminContestsPageBO.getNickname())
                    .build();
            homeworks.add(adminContestsVO);
        }
        return homeworks;
    }

    @Override
    public Integer getAdminContestsCount(String type, String searchContent) {
        Long uid = null;
        if ("own".equals(type)) {
            uid = AuthUtils.getLoginUserId();
        }
        return contestMapper.getAdminContestsCount(uid, searchContent);
    }
}

package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.pojo.bo.AdminHomeworksPageBO;
import com.doj.pojo.vo.AdminHomeworksVO;
import com.doj.service.AdminHomeworkService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/2/13 20:14
 */
@Service
@RequiredArgsConstructor
public class AdminHomeworkServiceImpl implements AdminHomeworkService {

    private final RedisTemplate<String, String> redisTemplate;
    private final HttpServletRequest request;
    private final ContestMapper contestMapper;

    @Override
    public List<AdminHomeworksVO> getAdminHomeworks(Integer offset, String type) {
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);
        JSONObject userInfo = JSONObject.parseObject(userJson);
        if (userInfo == null) {
            throw new APIException(AuthStatusEnum.TOKEN_EXPIRED, "Token已过期, 请重新登录");
        }
        Long uid = "own".equals(type) ? userInfo.getLong("uid") : -1;

        List<AdminHomeworksPageBO> result = contestMapper.getAdminContests(offset, 20, uid);
        List<AdminHomeworksVO> homeworks = new ArrayList<>();
        for (AdminHomeworksPageBO adminHomeworksPageBO : result) {
            AdminHomeworksVO adminHomeworksVO = AdminHomeworksVO.builder()
                    .id(adminHomeworksPageBO.getId())
                    .title(adminHomeworksPageBO.getTitle())
                    .auth(adminHomeworksPageBO.getAuth())
                    .type(adminHomeworksPageBO.getType())
                    .visible(adminHomeworksPageBO.getVisible())
                    .startTime(adminHomeworksPageBO.getStartTime())
                    .endTime(adminHomeworksPageBO.getEndTime())
                    .creator(adminHomeworksPageBO.getNickname() )
                    .build();
            homeworks.add(adminHomeworksVO);
        }
        return homeworks;
    }

    @Override
    public Integer getAdminHomeworksCount(String type) {
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);
        JSONObject userInfo = JSONObject.parseObject(userJson);
        if (userInfo == null) {
            throw new APIException(AuthStatusEnum.TOKEN_EXPIRED, "Token已过期, 请重新登录");
        }
        Long uid = "own".equals(type) ? userInfo.getLong("uid") : -1;
        return contestMapper.getAdminContestsCount(uid);
    }
}

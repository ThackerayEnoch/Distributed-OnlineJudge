package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.AuthConstants;
import com.doj.mapper.ContestMapper;
import com.doj.pojo.dto.HomeworkDTO;
import com.doj.pojo.vo.HomeworkProblemVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.service.HomeworkService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 作业服务实现类
 *
 * @author ThackerayEnoch
 * @since 2025/1/24 20:03
 */
@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private ContestMapper contestMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private HttpServletRequest request;

    /**
     * 获取所有作业
     *
     * @param currentPage 当前页
     * @return 作业列表
     */
    @Override
    public List<HomeworksVO> getHomeworks(int currentPage) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);


        List<HomeworkDTO> result = contestMapper.getHomeworks(currentPage, 30, (Integer) userInfo.get("uid"));
        List<HomeworksVO> res = new ArrayList<>();
        for (HomeworkDTO homeworkDTO : result) {
            HomeworksVO homeworksVO = new HomeworksVO();
            homeworksVO.setId(homeworkDTO.getId());
            homeworksVO.setUid(homeworkDTO.getUid());
            homeworksVO.setAuth(homeworkDTO.getAuth());
            homeworksVO.setVisible(homeworkDTO.getVisible());
            homeworksVO.setTotal(homeworkDTO.getTotal());
            homeworksVO.setSolved(homeworkDTO.getSolved());
            homeworksVO.setNickname(homeworkDTO.getNickname());
            homeworksVO.setDescription(homeworkDTO.getDescription());
            homeworksVO.setTitle(homeworkDTO.getTitle());
            homeworksVO.setStartTime(homeworkDTO.getStartTime());
            homeworksVO.setEndTime(homeworkDTO.getEndTime());
            res.add(homeworksVO);
        }
        return res;
    }

    @Override
    @Cacheable(value = "getHomeworksCount")
    public Integer getHomeworksCount() {
        return contestMapper.getHomeworksCount();
    }

    @Override
    public List<HomeworksVO> searchHomeworks(int currentPage, String type, String homeworkName) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);

        List<HomeworkDTO> result = contestMapper.searchHomeworks(currentPage, 30, (Integer) userInfo.get("uid"), homeworkName, type);
        List<HomeworksVO> res = new ArrayList<>();
        for (HomeworkDTO homeworkDTO : result) {
            HomeworksVO homeworksVO = new HomeworksVO();
            homeworksVO.setId(homeworkDTO.getId());
            homeworksVO.setUid(homeworkDTO.getUid());
            homeworksVO.setAuth(homeworkDTO.getAuth());
            homeworksVO.setVisible(homeworkDTO.getVisible());
            homeworksVO.setTotal(homeworkDTO.getTotal());
            homeworksVO.setSolved(homeworkDTO.getSolved());
            homeworksVO.setNickname(homeworkDTO.getNickname());
            homeworksVO.setDescription(homeworkDTO.getDescription());
            homeworksVO.setTitle(homeworkDTO.getTitle());
            homeworksVO.setStartTime(homeworkDTO.getStartTime());
            homeworksVO.setEndTime(homeworkDTO.getEndTime());
            res.add(homeworksVO);
        }
        return res;
    }

    @Override
    public Integer searchHomeworksCount(String type, String homeworkName) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        return contestMapper.searchHomeworksCount(type, homeworkName, (Integer) userInfo.get("uid"));
    }

    @Override
    public HomeworksVO searchHomeworksById(Long homeworkId) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        HomeworkDTO homeworkDTO = contestMapper.searchHomeworksById(homeworkId, (Integer) userInfo.get("uid"));
        HomeworksVO homeworksVO = new HomeworksVO();
        homeworksVO.setId(homeworkDTO.getId());
        homeworksVO.setUid(homeworkDTO.getUid());
        homeworksVO.setAuth(homeworkDTO.getAuth());
        homeworksVO.setVisible(homeworkDTO.getVisible());
        homeworksVO.setTotal(homeworkDTO.getTotal());
        homeworksVO.setSolved(homeworkDTO.getSolved());
        homeworksVO.setNickname(homeworkDTO.getNickname());
        homeworksVO.setDescription(homeworkDTO.getDescription());
        homeworksVO.setTitle(homeworkDTO.getTitle());
        homeworksVO.setStartTime(homeworkDTO.getStartTime());
        homeworksVO.setEndTime(homeworkDTO.getEndTime());
        return homeworksVO;
    }

    @Override
    public List<HomeworkProblemVO> searchProblemsByHomeworkId(Long homeworkId) {
        // Retrieve the token from the request header
        String token = request.getHeader(AuthConstants.AUTHORIZATION);
        // Retrieve user JSON object from Redis using the token
        String userJson = redisTemplate.opsForValue().get(AuthConstants.LOGIN_TOKEN_PREFIX + token);

        JSONObject userInfo = JSONObject.parseObject(userJson);
        return contestMapper.searchProblemsByHomeworkId(homeworkId, (Integer) userInfo.get("uid"));
    }
}

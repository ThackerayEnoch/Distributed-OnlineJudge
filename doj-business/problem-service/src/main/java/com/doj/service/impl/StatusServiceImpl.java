package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.domain.JudgeCase;
import com.doj.mapper.JudgeMapper;
import com.doj.pojo.dto.StatusDetailJudgeDTO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.StatusVO;
import com.doj.pojo.vo.TestCaseVO;
import com.doj.service.StatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 判题状态Service
 *
 * @author ThackerayEnoch
 * @since 2025/1/3 20:31
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatusServiceImpl implements StatusService {
    private final JudgeMapper judgeMapper;

    /**
     * 获取所有判题状态
     *
     * @return 所有判题状态
     */
    @Override
    public List<JSONObject> getAllStatus(int currentPage, int pageSize) {
        List<JSONObject> jsons = new ArrayList<>();
        List<StatusVO> result = judgeMapper.getStatusPage(currentPage, pageSize);
        for (StatusVO judge : result) {
            JSONObject json = new JSONObject();
            json.put("submitId", judge.getSubmitId());
            json.put("title", judge.getTitle());
            json.put("pid", judge.getPId());
            json.put("uid", judge.getUId());
            json.put("nickname", judge.getNickname());
            json.put("status", judge.getStatus());
            json.put("share", judge.getShare());
            json.put("oiRankScore", judge.getOiRankScore());
            json.put("time", judge.getTime());
            json.put("memory", judge.getMemory());
            json.put("length", judge.getLength());
            json.put("language", judge.getLanguage());
            json.put("judger", judge.getJudger());
            json.put("createTime", judge.getCreateTime());
            jsons.add(json);
        }
        return jsons;
    }
    /**
     * 获取所有判题状态的总数量
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    // 启用Redis缓存方法结果
    @Cacheable(value = "getStatusCountCache")
    public JSONObject getStatusCount() {
        JSONObject json = new JSONObject();
        json.put("count", judgeMapper.getStatusCount());
        return json;
    }
    /**
     * 根据提交ID获取判题状态具体信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:45
     **/
    @Override
    public StatusDetailVO getStatusBySubmitId(Long submitId) {
        StatusDetailJudgeDTO judge = judgeMapper.getJudgeBySubmitId(submitId);
        List<JudgeCase> cases = judgeMapper.getJudgeCasesBySubmitId(submitId);

        List<TestCaseVO> testCaseVOList = new ArrayList<>();
        for (JudgeCase judgeCase : cases) {
            TestCaseVO testCaseVO = new TestCaseVO()
                    .setId(judgeCase.getId())
                    .setStatus(judgeCase.getStatus())
                    .setTime(judgeCase.getTime())
                    .setMemory(judgeCase.getMemory())
                    .setScore(judgeCase.getScore());
            testCaseVOList.add(testCaseVO);
        }
        return new StatusDetailVO()
                .setId(judge.getId())
                .setPId(judge.getPId())
                .setStatus(judge.getStatus())
                .setTime(judge.getTime())
                .setMemory(judge.getMemory())
                .setLength(judge.getLength())
                .setScore(judge.getScore())
                .setLanguage(judge.getLanguage())
                .setTitle(judge.getTitle())
                .setCreateTime(judge.getCreateTime())
                .setNickname(judge.getNickname())
                .setCode(judge.getCode())
                .setErrorMessage(judge.getErrorMessage())
                .setTestcase(testCaseVOList);
    }
}

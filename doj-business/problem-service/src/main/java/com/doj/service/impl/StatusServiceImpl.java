package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.doj.mapper.JudgeMapper;
import com.doj.pojo.vo.StatusVO;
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
    @Cacheable(value = "getAllStatusCache",key = "#currentPage")
    public List<JSONObject> getAllStatus(int currentPage, int pageSize) {
        List<JSONObject> jsons =new ArrayList<>();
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

    @Override
    @Cacheable(value = "getStatusCountCache")
    public JSONObject getStatusCount() {
        JSONObject json = new JSONObject();
        json.put("count", judgeMapper.getStatusCount());
        return json;
    }
}

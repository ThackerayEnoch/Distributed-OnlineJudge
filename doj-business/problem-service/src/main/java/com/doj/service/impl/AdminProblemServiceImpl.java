package com.doj.service.impl;

import com.doj.mapper.ProblemMapper;
import com.doj.pojo.bo.AdminProblemBO;
import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.service.AdminProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin里的题目管理部分Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/2/6 21:41
 */
@Service
@RequiredArgsConstructor
public class AdminProblemServiceImpl implements AdminProblemService {
    private final ProblemMapper problemMapper;

    @Override
    public List<AdminProblemsVO> getAdminProblems(Integer offset) {
        List<AdminProblemBO> result = problemMapper.getAdminProblems(offset, 20);
        return result.stream()
                .map(adminProblemBO -> AdminProblemsVO.builder()
                        .id(adminProblemBO.getId())
                        .displayId(adminProblemBO.getDisplayId())
                        .title(adminProblemBO.getTitle())
                        .creator(adminProblemBO.getCreatedUser())
                        .createTime(adminProblemBO.getCreateTime())
                        .modifier(adminProblemBO.getModifiedUser())
                        .updateTime(adminProblemBO.getUpdateTime())
                        .status(adminProblemBO.getAuth())
                        .build())
                .collect(Collectors.toList());

    }

    @Override
    public Integer getAdminProblemsCount() {
        return problemMapper.getAdminProblemsCount();
    }
}

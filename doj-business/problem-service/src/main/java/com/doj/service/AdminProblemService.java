package com.doj.service;

import com.doj.pojo.vo.AdminProblemsVO;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/2/6 21:41
 **/
public interface AdminProblemService {
    /**
     * Admin界面获取所有题目
     * @param offset DataTable分页的偏移量
     * @return 题目列表
     */
    List<AdminProblemsVO> getAdminProblems(Integer offset);
    /**
     * Admin界面获取所有题目数量
     * @return 题目总数量
     */
    Integer getAdminProblemsCount();
}

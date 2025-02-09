package com.doj.service;

import com.doj.pojo.dto.AdminCreateProblemDTO;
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
    /**
     * 更新题目状态
     * @param id 题目ID
     * @param status 题目状态
     * @return 更新成功
     */
    String updateProblemStatus(Long id, Integer status);
    /**
     * 创建题目
     * @param problem 题目信息
     * @return 创建成功
     * @author ThackerayEnoch
     * @since 2025/2/9 15:00
     **/
    String createProblem(AdminCreateProblemDTO problem);
}

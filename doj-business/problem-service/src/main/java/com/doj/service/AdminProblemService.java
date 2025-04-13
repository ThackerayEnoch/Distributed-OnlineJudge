package com.doj.service;

import com.doj.domain.Problem;
import com.doj.pojo.dto.AdminCreateProblemDTO;
import com.doj.pojo.dto.AdminLoadProblemsDTO;
import com.doj.pojo.dto.UpdateProblemTagsDTO;
import com.doj.pojo.vo.AdminProblemVO;
import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.pojo.vo.ProblemAndTagVO;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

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
    List<AdminProblemsVO> getAdminProblems(AdminLoadProblemsDTO data);
    /**
     * Admin界面获取所有题目数量
     * @return 题目总数量
     */
    Integer getAdminProblemsCount(AdminLoadProblemsDTO data);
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
    /**
     * 根据题目id获取题目信息
     *
     * @param id 题目ID
     * @return 题目信息
     * @author ThackerayEnoch
     * @since 2025/2/10 12:22
     **/
    AdminProblemVO getProblemById(Long id);
    /**
     * 更新题目信息
     * @param id 题目ID
     * @param problem 题目信息
     * @return 更新成功
     * @author ThackerayEnoch
     * @since 2025/2/10 12:24
     **/
    String updateProblem(Long id, AdminCreateProblemDTO problem);
    /**
     * 获取题目语言列表
     * @param id 题目ID
     * @return 语言列表
     * @author ThackerayEnoch
     * @since 2025/2/10 13:57
     **/
    List<Long> getProblemLanguages(Long id);

    List<String> uploadImages(MultipartFile[] files);

    String updateProblemTags(UpdateProblemTagsDTO dto);

    List<ProblemAndTagVO> getAdminProblemAndTagVO(Integer offset, Boolean own, Integer auth, String content);
}

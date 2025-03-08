package com.doj.service;

import com.doj.domain.ProblemCase;
import com.doj.pojo.dto.AdminCreateAndUpdateTestcaseDTO;
import com.doj.pojo.dto.AdminTestcaseRenameDTO;
import com.doj.pojo.vo.AdminTestCaseInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 题目测试点服务接口
 * @author ThackerayEnoch
 * @since 2025/2/10 19:06
 */
public interface AdminTestCaseService {
    List<ProblemCase> getTestcases(Long pid);
    AdminTestCaseInfoVO getTestcaseById(Long tid);
    String uploadTestcase(Long id, String type, MultipartFile[] files);

    String updateTestcase(Long tid, AdminCreateAndUpdateTestcaseDTO data);

    String createTestcase(AdminCreateAndUpdateTestcaseDTO data);

    String deleteTestcase(String ids);

    String renameTestcase(AdminTestcaseRenameDTO data);
}

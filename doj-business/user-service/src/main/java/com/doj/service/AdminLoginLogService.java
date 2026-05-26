package com.doj.service;

import com.doj.pojo.dto.LoginLogQueryDTO;
import com.doj.pojo.vo.AdminLoginLogResultVO;
import com.doj.pojo.vo.AdminLoginLogsStatVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2026/5/26 11:53
 */
public interface AdminLoginLogService {
    AdminLoginLogResultVO getAdminLoginLogs(LoginLogQueryDTO dto);

    AdminLoginLogsStatVO getStat();
}

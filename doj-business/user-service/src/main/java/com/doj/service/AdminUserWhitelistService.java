package com.doj.service;

import com.doj.model.UserIpStrategy;
import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.vo.UserIpStrategyVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface AdminUserWhitelistService {
    List<UserIpStrategyVO> getAdminUserWhitelist(Integer offset, Integer status, String searchContent);
    Integer getAdminUserWhitelistCount(Integer status, String searchContent);

    String createUserWhitelist(UserWhitelistDTO dto);

    String updateUserWhitelistStatus(Long userId, Integer status);

    String updateUserWhitelist(UserWhitelistDTO dto);

    String deleteUserWhitelist(Long userId);
}

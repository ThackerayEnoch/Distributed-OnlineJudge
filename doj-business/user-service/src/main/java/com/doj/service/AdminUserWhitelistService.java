package com.doj.service;

import com.doj.model.UserIpStrategy;
import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.vo.SearchUsersVO;
import com.doj.pojo.vo.UserIpStrategyVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface AdminUserWhitelistService {
    List<UserIpStrategyVO> getAdminUserWhitelist(Integer offset, Integer status,String filter, String searchContent);
    Integer getAdminUserWhitelistCount(Integer status,String filter, String searchContent);

    String createUserWhitelist(UserWhitelistDTO dto);

    String updateUserWhitelistStatus(Long userId, Integer status);

    String updateUserWhitelist(UserWhitelistDTO dto);

    String deleteUserWhitelist(Long userId);

    List<SearchUsersVO> searchUserWhitelist(String searchContent);
}

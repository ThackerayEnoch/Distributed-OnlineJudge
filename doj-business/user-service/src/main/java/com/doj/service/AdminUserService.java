package com.doj.service;


import com.doj.pojo.dto.AdminCreateUserInfoDTO;
import com.doj.pojo.dto.AdminUpdateUserDTO;
import com.doj.pojo.dto.EnableUser;
import com.doj.pojo.dto.UpdateUserExpireTimeDTO;
import com.doj.pojo.vo.AdminUserInfoVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface AdminUserService {
    List<AdminUserInfoVO> getAdminUserInfo(Integer offset, Integer limit, String content);

    Integer getAdminUserCount(String content);

    String updateUserInfo(AdminUpdateUserDTO data);

    String addUserInfo(AdminCreateUserInfoDTO data);

    String addUserInfoBatch(List<AdminCreateUserInfoDTO> data);

    String enableUser(List<EnableUser> users);

    String updateUserExpireTime(UpdateUserExpireTimeDTO dto);
}

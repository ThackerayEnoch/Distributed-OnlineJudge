package com.doj.service;

import com.doj.pojo.dto.FirstUpdatePasswordDTO;
import com.doj.pojo.dto.UserInfoUpdateDTO;
import com.doj.pojo.dto.UserPasswordUpdateDTO;
import com.doj.pojo.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

public interface UserService {
    UserInfoVO getUserInfo(Long id);

    String updateUserInfo(UserInfoUpdateDTO data, HttpServletRequest request);

    String updatePassword(UserPasswordUpdateDTO data);

    String updateFirstPassword(FirstUpdatePasswordDTO data,HttpServletRequest request);
}

package com.doj.controller;

import com.doj.pojo.dto.FirstUpdatePasswordDTO;
import com.doj.pojo.dto.UserInfoUpdateDTO;
import com.doj.pojo.dto.UserPasswordUpdateDTO;
import com.doj.pojo.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.doj.service.UserService;
/**
 * @author ThackerayEnoch
 * @since 2025/3/24 16:47
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取用户信息
     * @param id 用户ID
     * @author ThackerayEnoch
     * @since 2025/3/24 16:48
     **/
    @GetMapping("/user/{id}")
    public UserInfoVO getUserInfo(@PathVariable Long id) {
        return userService.getUserInfo(id);
    }
    /**
     * 更新用户信息
     * @param data 用户信息
     * @author ThackerayEnoch
     * @since 2025/3/24 23:29
     **/
    @PutMapping("/user")
    public String updateUserInfo(@Valid @RequestBody UserInfoUpdateDTO data,HttpServletRequest request) {
       return userService.updateUserInfo(data,request);
    }
    /**
     * 更新用户密码
     * @param data 原密码与新密码
     * @author ThackerayEnoch
     * @since 2025/3/24 23:29
     **/
    @PutMapping("/user/password")
    public String updatePassword(@Valid @RequestBody UserPasswordUpdateDTO data) {
        return userService.updatePassword(data);
    }
    /**
     * 首次更新密码
     * @param data 新密码
     * @author ThackerayEnoch
     * @since 2025/3/29 22:04
     **/
    @PutMapping("/user/password/first")
    public String updateFirstPassword(@Valid @RequestBody FirstUpdatePasswordDTO data, HttpServletRequest request) {
        return userService.updateFirstPassword(data,request);
    }
}

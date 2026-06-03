package com.doj.service;

import com.doj.pojo.dto.OnlineUserDTO;
import com.doj.pojo.vo.AdminTokenListVO;
import jakarta.validation.Valid;

public interface AdminTokenService {
    AdminTokenListVO listOnlineUsers(OnlineUserDTO dto);

    String kickOutOnlineUser(Long uid);
}

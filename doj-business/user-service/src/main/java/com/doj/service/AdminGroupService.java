package com.doj.service;

import com.doj.pojo.dto.AdminCreateGroupDTO;
import com.doj.pojo.vo.AdminGroupInfoVO;
import com.doj.pojo.vo.AdminGroupVO;
import jakarta.validation.Valid;

import java.util.List;

public interface AdminGroupService {
    List<AdminGroupVO> adminGroup(Integer offset, String type, Integer[] auth, Integer status);

    String createGroup(AdminCreateGroupDTO dto);

    AdminGroupInfoVO getGroup(Long id);

    String updateGroup(AdminCreateGroupDTO dto);

    String deleteGroup(Long id);

    Integer adminGroupCount(String type, Integer[] auth, Integer status);
}

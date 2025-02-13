package com.doj.service;

import com.doj.pojo.vo.AdminHomeworksVO;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public interface AdminHomeworkService {
    List<AdminHomeworksVO> getAdminHomeworks(Integer offset,String type);

    Integer getAdminHomeworksCount(String type);
}

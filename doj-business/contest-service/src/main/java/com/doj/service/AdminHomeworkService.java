package com.doj.service;

import com.doj.domain.Contest;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.AdminHomeworkGroupVO;
import com.doj.pojo.vo.AdminHomeworkVO;
import com.doj.pojo.vo.AdminHomeworksVO;
import com.doj.pojo.vo.AdminParseUsers;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public interface AdminHomeworkService {
    List<AdminHomeworksVO> getAdminHomeworks(Integer offset,String type);

    Integer getAdminHomeworksCount(String type);

    List<AdminParseUsers> createHomeworkParseUser(List<String> usernames);

    List<AdminHomeworkGroupVO> createHomeworkParseUserGroup(String type);

    String createHomework(CreateHomeworkDTO data);

    AdminHomeworkVO getAdminHomework(Long id);

    String updateAdminHomework(CreateHomeworkDTO data);
}

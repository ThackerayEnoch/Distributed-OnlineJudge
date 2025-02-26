package com.doj.service;

import com.doj.domain.Contest;
import com.doj.pojo.dto.AdminContestStatusUpdateDTO;
import com.doj.pojo.dto.AdminUpdateContestProblemEntityDTO;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.*;
import com.doj.pojo.vo.Statistics.StatVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface AdminHomeworkService {
    List<AdminHomeworksVO> getAdminHomeworks(Integer offset,String type, String searchContent);

    Integer getAdminHomeworksCount(String type,String searchContent);

    List<AdminParseUsers> createHomeworkParseUser(List<String> usernames);

    List<AdminHomeworkGroupVO> createHomeworkParseUserGroup(String type);

    String createHomework(CreateHomeworkDTO data);

    AdminHomeworkVO getAdminHomework(Long id);

    String updateAdminHomework(CreateHomeworkDTO data);

    Integer getAdminHomeworkProblemsCount(String type, String content);

    List<AdminAllProblemVO> getAdminHomeworkAllProblems(Integer offset, String type, String content);

    List<AdminProblemVO> getAdminHomeworkProblems(Long id);

    String addAdminHomeworkProblems(Long id, List<Long> problemIds);

    String updateAdminHomeworkProblems( Long id, List<AdminUpdateContestProblemEntityDTO> problems);

    String deleteAdminHomeworkProblems(Long id, Long problemId);

    StatVO getHomeworkStatistics(Long cid);

    String updateHomeworkStatus(AdminContestStatusUpdateDTO data);
}

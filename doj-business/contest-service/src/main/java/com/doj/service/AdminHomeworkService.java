package com.doj.service;

import com.doj.pojo.dto.AdminContestStatusUpdateDTO;
import com.doj.pojo.dto.CreateHomeworkDTO;
import com.doj.pojo.vo.*;
import com.doj.pojo.vo.Statistics.StatVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdminHomeworkService {
    List<AdminHomeworksVO> getAdminHomeworks(Integer offset,String type, String searchContent);

    Integer getAdminHomeworksCount(String type,String searchContent);

    List<AdminParseUsers> createHomeworkParseUser(List<String> usernames);

    List<AdminHomeworkGroupVO> createHomeworkParseUserGroup(String type);

    String createHomework(CreateHomeworkDTO data);

    AdminHomeworkVO getAdminHomework(Long id);

    String updateAdminHomework(CreateHomeworkDTO data);

    Integer getAdminHomeworkProblemsCount(String type, String content,List<Long> tagIds);

    List<AdminAllProblemVO> getAdminHomeworkAllProblems(Integer offset, String type, String content,List<Long> tagIds);

    List<AdminProblemVO> getAdminHomeworkProblems(Long id);


    StatVO getHomeworkStatistics(Long cid);

    String updateHomeworkStatus(AdminContestStatusUpdateDTO data);

    List<String> uploadImages(MultipartFile[] files);

    List<AdminParseUsers> getAdminHomeworkCollaborators(String content);
}

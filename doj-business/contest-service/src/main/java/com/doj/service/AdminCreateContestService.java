package com.doj.service;

import com.doj.pojo.dto.AdminContestStatusUpdateDTO;
import com.doj.pojo.dto.CreateContestDTO;
import com.doj.pojo.vo.*;
import com.doj.pojo.vo.Statistics.StatVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * * 管理员创建比赛的Controller接口
 * @author ThackerayEnoch
 **/
public interface AdminCreateContestService {
    List<AdminParseUsers> createContestParseUser(List<String> usernames);

    List<AdminContestGroupVO> createContestParseUserGroup(String type);

    String createContest(CreateContestDTO data);

    AdminContestVO getAdminContest(Long id);

    String updateAdminContest(CreateContestDTO data);

    Integer getAdminContestProblemsCount(String type, String content,List<Long> tagIds);

    List<AdminAllProblemVO> getAdminContestAllProblems(Integer offset, String type, String content, List<Long> tagIds);

    List<AdminProblemVO> getAdminContestProblems(Long id);


    StatVO getContestStatistics(Long cid);

    String updateContestStatus(AdminContestStatusUpdateDTO data);

    List<String> uploadImages(MultipartFile[] files);

    List<AdminParseUsers> getAdminContestCollaborators(String content);
}

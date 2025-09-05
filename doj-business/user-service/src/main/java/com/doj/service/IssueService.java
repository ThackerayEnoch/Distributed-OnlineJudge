package com.doj.service;

import com.doj.pojo.dto.AddIssueDTO;
import com.doj.pojo.vo.CommentVO;
import com.doj.pojo.vo.IssueVO;
import com.doj.pojo.vo.IssuesVO;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface IssueService {
    List<IssuesVO> getAllIssues(Boolean isOwn,Integer offset, Integer priority, Integer[] status, Integer type);

    IssueVO getIssueById(Long id);

    String createIssue(AddIssueDTO dto);

    CommentVO appendMessage(Long id, String message);

    Integer getIssuesCount(Boolean isOwn,Integer priority, Integer[] status,Integer type);

    void updateIssueVisible(Long id, Boolean visible);

    void updateIssueStatus(Long id, Integer status);

    List<String> uploadFiles(MultipartFile[] files);

    ResponseEntity<Resource> getImage(String filename);
}

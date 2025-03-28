package com.doj.service;

import com.doj.domain.CommentVO;
import com.doj.domain.IssuesVO;
import com.doj.pojo.dto.AddIssueDTO;
import com.doj.pojo.vo.IssueVO;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface IssueService {
    List<IssuesVO> getAllIssues(Integer offset, Integer priority, Integer[] status, Integer type);

    IssueVO getIssueById(Long id);

    String createIssue(AddIssueDTO dto);

    CommentVO appendMessage(Long id, String message);

    Integer getIssuesCount(Integer priority, Integer[] status,Integer type);

    void updateIssueVisible(Long id, Boolean visible);

    void updateIssueStatus(Long id, Integer status);

    List<String> uploadFiles(MultipartFile[] files);

    ResponseEntity<Resource> getImage(String filename);
}

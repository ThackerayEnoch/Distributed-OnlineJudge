package com.doj.controller;

import com.doj.pojo.dto.AddIssueDTO;
import com.doj.pojo.dto.AddMessageDTO;
import com.doj.pojo.dto.UpdateIssueStatusDTO;
import com.doj.pojo.dto.UpdateIssueVisibleDTO;
import com.doj.pojo.vo.CommentVO;
import com.doj.pojo.vo.IssueVO;
import com.doj.pojo.vo.IssuesVO;
import com.doj.service.IssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Issue模块Controller
 *
 * @author ThackerayEnoch
 * @since 2025/3/18 09:56
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;

    /**
     * 获取所有问题
     *
     * @param offset   分页偏移量
     * @param priority 问题优先级
     * @param status   问题状态
     * @author ThackerayEnoch
     * @since 2025/3/18 10:14
     **/
    @GetMapping("/issues")
    public List<IssuesVO> getAllIssues(@RequestParam Integer offset, @RequestParam Integer priority, @RequestParam Integer[] status, @RequestParam Integer type) {
        return issueService.getAllIssues(offset, priority, status,type);
    }

    /**
     * 获取问题数量
     *
     * @param priority 问题优先级
     * @param status   问题状态
     * @return 问题数量
     * @since 2025/3/18 14:48
     **/
    @GetMapping("/issues/count")
    public Integer getIssuesCount(@RequestParam Integer priority, @RequestParam Integer[] status,@RequestParam Integer type) {
        return issueService.getIssuesCount(priority, status,type);
    }

    /**
     * 获取问题的详情
     *
     * @param id 问题ID
     * @author ThackerayEnoch
     * @since 2025/3/18 14:50
     **/
    @GetMapping("/issue/{id}")
    public IssueVO getIssueById(@PathVariable Long id) {
        return issueService.getIssueById(id);
    }

    /**
     * 新建问题
     *
     * @param dto 问题数据
     * @author ThackerayEnoch
     * @since 2025/3/18 15:19
     **/
    @PostMapping("/issue")
    public String createIssue(@Valid @RequestBody AddIssueDTO dto) {
        return issueService.createIssue(dto);
    }

    /**
     * 添加评论
     *
     * @param dto 评论数据
     * @author ThackerayEnoch
     * @since 2025/3/18 15:21
     **/
    @PostMapping("/issue/message")
    public CommentVO appendMessage(@Valid @RequestBody AddMessageDTO dto) {
        return issueService.appendMessage(dto.getId(), dto.getMessage());
    }

    /**
     * 更新问题的可见性
     * @since 2025/3/18 15:23
     **/
    @PutMapping("/issue/visible")
    @PreAuthorize("hasAuthority('issue:update:visible')")
    public void updateIssueVisible(@Valid @RequestBody UpdateIssueVisibleDTO dto) {
        issueService.updateIssueVisible(dto.getId(),dto.getVisible());
    }

    /**
     * 更新问题的状态
     * @since 2025/3/18 15:24
     **/
    @PutMapping("/issue/status")
    @PreAuthorize("hasAuthority('issue:update:status')")
    public void updateIssueStatus(@Valid @RequestBody UpdateIssueStatusDTO dto) {
        issueService.updateIssueStatus(dto.getId(),dto.getStatus());
    }

    /**
     * 上传文件
     *
     * @param id    问题ID
     * @param files 文件
     * @since 2025/3/18 15:25
     **/
    @PostMapping("/issue/upload")
    public List<String> uploadFile(@RequestPart("files") MultipartFile[] files) {
        return issueService.uploadFiles(files);
    }

    @GetMapping("/issue/upload/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        return issueService.getImage(filename);
    }
}

package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.enums.IssueStatus;
import com.doj.service.FileService;
import com.doj.constant.FileConstants;
import com.doj.constant.IssueConstants;
import com.doj.domain.*;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.IssueStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.model.ImageData;
import com.doj.pojo.dao.IssueLabelMapperService;
import com.doj.pojo.dto.AddIssueDTO;
import com.doj.pojo.vo.CommentVO;
import com.doj.pojo.vo.IssueVO;
import com.doj.pojo.vo.IssuesVO;
import com.doj.service.IssueService;
import com.doj.service.MessageService;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/18 10:08
 */
@Service
@Transactional
@RequiredArgsConstructor
public class IssueServiceImpl implements IssueService {
    private final FileService fileService;
    private final IssuesMapper issuesMapper;
    private final IssueLabelMapper issueLabelMapper;
    private final CommentsMapper commentsMapper;
    private final UserInfoMapper userInfoMapper;
    private final IssueLabelMapperService issueLabelMapperService;
    private final LabelsMapper labelsMapper;
    private final MessageService messageService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<IssuesVO> getAllIssues(Boolean isOwn, Integer offset, Integer priority, Integer[] status, Integer type) {
        Set<String> perm = AuthUtils.getLoginUserPerms();
        boolean accessAll = perm.contains("issue:view:all");
        int[] arrayInt = Arrays.stream(status).mapToInt(Integer::intValue).toArray();
        return issuesMapper.getAllIssues(offset, priority, arrayInt, accessAll, type, isOwn, AuthUtils.getLoginUserId());
    }

    @Override
    public IssueVO getIssueById(Long id) {
        Issues issue = issuesMapper.selectById(id);
        if (ObjectUtils.isEmpty(issue)) {
            throw new APIException(IssueStatusEnum.ISSUE_NOT_FOUND);
        }
        if (!issue.getVisible() && !AuthUtils.getLoginUserPerms().contains("issue:view:all")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您无权查看该反馈");
        }
        UserInfo nickname = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, issue.getUserId())
                .select(UserInfo::getNickname));
        List<String> labels = issueLabelMapper.getIssueLabels(id);
        List<CommentVO> comments = commentsMapper.getIssueComments(id);
        //List<IssueTimeline> timelines = issueTimelineMapper.selectList(new LambdaQueryWrapper<IssueTimeline>()
        //        .eq(IssueTimeline::getIssueId, id));
        return IssueVO.builder()
                .id(issue.getId())
                .title(issue.getTitle())
                .content(issue.getDescription())
                .status(issue.getStatus())
                .priority(issue.getPriority())
                .author(nickname.getNickname())
                .date(issue.getCreateTime())
                .visible(issue.getVisible())
                .labels(labels)
                .comments(comments)
                //         .issueTimelines(timelines)
                .build();
    }

    @Override
    public String createIssue(AddIssueDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Issues issue = Issues.builder()
                .title(dto.getTitle())
                .description(dto.getContent())
                .priority(dto.getPriority())
                .visible(true)
                .userId(uid)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        // 确认Label都存在
        List<Integer> labels = dto.getLabels();
        // 使用 IN 查询一次性检查所有 label 是否存在
        List<Long> existingLabels = labelsMapper.selectList(
                        new LambdaQueryWrapper<Labels>()
                                .in(Labels::getId, labels)
                                .select(Labels::getId)
                ).stream()
                .map(Labels::getId)
                .toList();
        if (labels.size() != existingLabels.size()) {
            throw new APIException(IssueStatusEnum.LABEL_NOT_FOUND);
        }
        // 保存 Issue
        issuesMapper.insert(issue);
        // 保存label
        List<IssueLabel> issueLabels = new ArrayList<>();
        existingLabels.forEach(labelId -> issueLabels.add(IssueLabel.builder().issueId(issue.getId()).labelId(labelId).build()));
        issueLabelMapperService.saveBatch(issueLabels);
        return "发送成功";
    }

    @Override
    public CommentVO appendMessage(Long id, String message) {
        Issues issue = issuesMapper.selectOne(new LambdaQueryWrapper<Issues>()
                .eq(Issues::getId, id)
                .select(Issues::getStatus, Issues::getVisible, Issues::getUserId, Issues::getTitle)
        );
        if (ObjectUtils.isEmpty(issue)) {
            throw new APIException(IssueStatusEnum.ISSUE_NOT_FOUND);
        }
        if (!issue.getVisible() && !AuthUtils.getLoginUserPerms().contains("issue:view:all")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您无权查看该反馈");
        }
        if (issue.getStatus() == IssueConstants.ISSUE_STATUS_CLOSED) {
            throw new APIException(IssueStatusEnum.ISSUE_CLOSED);
        }
        Long uid = AuthUtils.getLoginUserId();
        Comments comments = Comments.builder()
                .issueId(id)
                .content(message)
                .userId(uid)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        commentsMapper.insert(comments);
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, uid)
                .select(UserInfo::getNickname));
        if (!Objects.equals(uid, issue.getUserId())) {
            String subject = "您的问题" + issue.getTitle() + "有了新的回复";
            String content = userInfo.getNickname() + "回复了您的问题：\n" + message;
            messageService.sendNotificationMessage(issue.getUserId(), subject, content);
            redisTemplate.delete("unreadNotifications:" + issue.getUserId());
        }
        return CommentVO.builder()
                .id(comments.getId())
                .author(userInfo.getNickname())
                .content(comments.getContent())
                .date(comments.getCreateTime())
                .build();
    }

    @Override
    public Integer getIssuesCount(Boolean isOwn, Integer priority, Integer[] status, Integer type) {
        Set<String> perm = AuthUtils.getLoginUserPerms();
        boolean accessAll = perm.contains("issue:view:all");
        int[] arrayInt = Arrays.stream(status).mapToInt(Integer::intValue).toArray();
        return issuesMapper.getIssueCount(priority, arrayInt, accessAll, type, isOwn, AuthUtils.getLoginUserId());
    }

    @Override
    public void updateIssueVisible(Long id, Boolean visible) {
        Issues issue = issuesMapper.selectOne(new LambdaQueryWrapper<Issues>()
                .eq(Issues::getId, id)
                .select(Issues::getVisible));
        if (ObjectUtils.isEmpty(issue)) {
            throw new APIException(IssueStatusEnum.ISSUE_NOT_FOUND);
        }
        issue.setId(id);
        issue.setVisible(visible);
        issuesMapper.updateById(issue);
    }

    @Override
    public void updateIssueStatus(Long id, Integer status) {
        Long uid = AuthUtils.getLoginUserId();
        if (status < 0 || status > 4) {
            throw new APIException(IssueStatusEnum.INVALID_STATUS);
        }
        Issues issue = issuesMapper.selectOne(new LambdaQueryWrapper<Issues>()
                .eq(Issues::getId, id)
                .select(Issues::getStatus, Issues::getVisible, Issues::getUserId, Issues::getTitle));
        if (ObjectUtils.isEmpty(issue)) {
            throw new APIException(IssueStatusEnum.ISSUE_NOT_FOUND);
        }
        if (!issue.getVisible() && !AuthUtils.getLoginUserPerms().contains("issue:view:all")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您无权查看该反馈");
        }
        if (!uid.equals(issue.getUserId()) && !AuthUtils.getLoginUserPerms().contains("issue:update:status")) {
            throw new APIException(CommonStatusEnum.ACCESS_DENIED, "您无权修改该反馈的状态");
        }
        issue.setId(id);
        issue.setStatus(status);
        issuesMapper.updateById(issue);
        String subject = "您的问题" + issue.getTitle() + "状态已更新";
        String content = "您的问题状态已更新为：" + IssueStatus.fromValue(status).getLabel();
        messageService.sendNotificationMessage(issue.getUserId(), subject, content);
    }

    @Override
    public List<String> uploadFiles(MultipartFile[] files) {
        List<String> paths = FileUtils.uploadFiles(FileConstants.ISSUE_FILE_BASE_PATH, files);
        return paths.stream()
                .map(path -> "/api/u/issue/upload/" + path)
                .toList();
    }

    @Override
    public ResponseEntity<Resource> getImage(String filename) {
        ImageData imageData = fileService.getCachedImageData(FileConstants.ISSUE_FILE_BASE_PATH, filename);
        ByteArrayResource resource = new ByteArrayResource(imageData.getContent());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(FileUtils.getImageContentType(filename)))
                .body(resource);
    }
}

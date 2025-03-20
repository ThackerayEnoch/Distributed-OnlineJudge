package com.doj.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.FileConstants;
import com.doj.constant.IssueConstants;
import com.doj.domain.*;
import com.doj.domain.CommentVO;
import com.doj.domain.IssuesVO;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.IssueStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.*;
import com.doj.pojo.dao.IssueLabelMapperService;
import com.doj.pojo.dto.AddIssueDTO;
import com.doj.pojo.vo.IssueVO;
import com.doj.service.IssueService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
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

    private final IssuesMapper issuesMapper;
    private final IssueLabelMapper issueLabelMapper;
    private final CommentsMapper commentsMapper;
    private final IssueTimelineMapper issueTimelineMapper;
    private final UserInfoMapper userInfoMapper;
    private final IssueLabelMapperService issueLabelMapperService;
    private final LabelsMapper labelsMapper;
    // 支持的图片格式
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Override
    public List<IssuesVO> getAllIssues(Integer offset, Integer priority, Integer status) {
        Set<String> perm = AuthUtils.getLoginUserPerms();
        boolean accessAll = perm.contains("issue:view:all");
        return issuesMapper.getAllIssues(offset, priority, status, accessAll);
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
                .eq(UserInfo::getId, AuthUtils.getLoginUserId())
                .select(UserInfo::getNickname));
        List<String> labels = issueLabelMapper.getIssueLabels(id);
        List<CommentVO> comments = commentsMapper.getIssueComments(id);
        List<IssueTimeline> timelines = issueTimelineMapper.selectList(new LambdaQueryWrapper<IssueTimeline>()
                .eq(IssueTimeline::getIssueId, id));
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
                .issueTimelines(timelines)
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
                .select(Issues::getStatus, Issues::getVisible)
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
        return CommentVO.builder()
                .id(comments.getId())
                .author(userInfo.getNickname())
                .content(comments.getContent())
                .date(comments.getCreateTime())
                .build();
    }

    @Override
    public Integer getIssuesCount(Integer priority, Integer status) {
        List<Issues> issues = issuesMapper.selectList(new LambdaQueryWrapper<Issues>()
                .eq(Issues::getPriority, priority)
                .eq(Issues::getStatus, status)
                .select(Issues::getId, Issues::getVisible)
        );
        if (!AuthUtils.getLoginUserPerms().contains("issue:view:all")) {
            issues.removeIf(issue -> !issue.getVisible());
        }
        return issues.size();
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
        issuesMapper.updateById(issue);
    }

    @Override
    public void updateIssueStatus(Long id, Integer status) {
        if (status < 0 || status > 4) {
            throw new APIException(IssueStatusEnum.INVALID_STATUS);
        }
        Issues issue = issuesMapper.selectOne(new LambdaQueryWrapper<Issues>()
                .eq(Issues::getId, id)
                .select(Issues::getStatus));
        if (ObjectUtils.isEmpty(issue)) {
            throw new APIException(IssueStatusEnum.ISSUE_NOT_FOUND);
        }
        issue.setId(id);
        issue.setStatus(status);
        issuesMapper.updateById(issue);
    }

    @Override
    public List<String> uploadFiles(MultipartFile[] files) {
        // Initialize collections
        List<String> fileUrls = new ArrayList<>();
        // Validate file array
        if (files == null || files.length == 0) {
            throw new APIException(IssueStatusEnum.FILE_NOT_EMPTY);
        }
        // Prepare upload directory
        String uploadDir = buildUploadDir();
        FileUtil.mkdir(uploadDir);
        // Process each file
        for (MultipartFile file : files) {
            try {
                validateFile(file);
                // Generate unique filename and destination
                String originalFilename = file.getOriginalFilename();
                String uniqueFileName = generateUniqueFileName(originalFilename);
                File destination = new File(uploadDir, uniqueFileName);
                // Save file and add URL
                saveFile(file, destination);
                fileUrls.add("/api/u/issue/" + "/upload/" + uniqueFileName);
            } catch (Exception e) {
                throw new APIException(IssueStatusEnum.FILE_SAVE_ERROR, e.getMessage());
            }
        }
        return fileUrls;
    }

    @Override
    public ResponseEntity<Resource> getImage(String filename) {
        // 校验文件名，只允许合法字符
        if (!filename.matches("^[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_]+)?$")) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件名非法");
        }
        try {
            String basePath = FileConstants.ISSUE_FILE_BASE_PATH;
            File file = new File(basePath, filename);
            String canonicalPath = file.getCanonicalPath();
            if (!canonicalPath.startsWith(new File(basePath).getCanonicalPath())) {
                throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "非法文件路径");
            }
            if (!file.exists() || !file.isFile() || !file.canRead() || Files.isSymbolicLink(file.toPath())) {
                throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "文件不存在或非法访问");
            }
            String contentType = getContentType(filename);
            // 直接返回 FileSystemResource，依赖 Spring 和 Servlet 容器管理资源
            FileSystemResource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (IOException e) {
            throw new APIException(IssueStatusEnum.FILE_NOT_FOUND, "文件读取失败");
        }
    }

    private String getContentType(String filename) {
        if (!filename.contains(".")) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件名无扩展名");
        }
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            default -> throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "不支持的文件类型");
        };
    }

    // Helper methods
    private String buildUploadDir() {
        return FileConstants.ISSUE_FILE_BASE_PATH + File.separator;
    }

    private void validateFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件名为空");
        }
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new APIException(IssueStatusEnum.FILE_NOT_EMPTY);
        }
        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件大小超过限制");
        }
        // 校验文件名，只允许合法字符
        if (!filename.matches("^[a-zA-Z0-9_]+(\\.[a-zA-Z0-9_]+)?$")) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件名非法");
        }

        // 检查 MIME 类型
        String contentType = file.getContentType();
        Set<String> allowedTypes = Set.of("image/jpeg", "image/png", "image/gif");
        if (contentType == null || !allowedTypes.contains(contentType.toLowerCase())) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件类型错误");
        }
        // Implement file format validation logic
        String[] allowedExtensions = {".jpg", ".png", ".gif", ".jpeg"};
        if (Arrays.stream(allowedExtensions).noneMatch(filename.toLowerCase()::endsWith)) {
            throw new APIException(IssueStatusEnum.FILE_FORMAT_ERROR, "文件后缀格式错误");
        }
    }

    private String generateUniqueFileName(String originalFilename) {
        // 提取文件扩展名
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        // 使用 UUID 作为主文件名，避免用户控制文件名
        return UUID.randomUUID() + extension;
    }

    private void saveFile(MultipartFile file, File destination) throws IOException {
        try (FileOutputStream out = new FileOutputStream(destination)) {
            IoUtil.copy(file.getInputStream(), out);
        }
    }

}

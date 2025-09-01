package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.OperationType;
import com.doj.domain.Labels;
import com.doj.domain.Problem;
import com.doj.domain.ProblemTag;
import com.doj.enums.impl.LabelStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.LabelsMapper;
import com.doj.mapper.ProblemMapper;
import com.doj.mapper.ProblemTagMapper;
import com.doj.pojo.dao.LabelsMapperService;
import com.doj.pojo.dao.ProblemTagCacheService;
import com.doj.pojo.dto.AdminCreateAndUpdateTagDTO;
import com.doj.pojo.vo.TagVO;
import com.doj.service.AdminTagService;
import com.doj.service.OperationLogService;
import com.doj.service.manager.ProblemRedisCacheManager;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 15:46
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminTagServiceImpl implements AdminTagService {

    private final LabelsMapper labelsMapper;
    private final LabelsMapperService labelsMapperService;
    private final ProblemTagMapper problemTagMapper;
    private final ProblemMapper problemMapper;
    private final ProblemTagCacheService problemTagCacheService;

    private final ProblemRedisCacheManager problemRedisCacheManager;

    // 济南大学主题色板（包含UJN蓝）
    private static final String[] COLOR_PALETTE = {
            "#8b5cf6",  // 深紫
            "#6366f1",  // 靛蓝
            "#d946ef",  // 紫红
            "#a855f7",  // 学士服紫
            "#ef4444",  // 警戒红
            "#64748b",  // 石板灰
            "#f472b6",  // 粉红
            "#14b8a6",  // 蓝绿
            "#06b6d4",  // 青色
            "#10b981",  // 翡翠绿
            "#22c55e",  // 成功绿
            "#0ea5e9",  // 天空蓝
            "#f59e0b",  // 琥珀黄
            "#eab308",  // 黄金黄
            "#84cc16"   // 酸橙绿
    };

    private final Random random = new Random();
    private final OperationLogService operationLogService;

    /**
     * 随机获取一个颜色
     */
    private String getRandomColor() {
        return COLOR_PALETTE[random.nextInt(COLOR_PALETTE.length)];
    }

    @Override
    public List<TagVO> getTags(String content) {
        List<Labels> labels = labelsMapper.getAdminAllTags(content);
        return labels.stream()
                .map(label -> TagVO.builder()
                        .id(label.getId())
                        .name(label.getName())
                        .color(label.getColor())
                        .build())
                .toList();
    }

    @Override
    public String createTag(AdminCreateAndUpdateTagDTO dto) {
        Labels labels = Labels.builder()
                .name(dto.getName())
                .color(dto.getColor())
                .build();
        try {
            labelsMapper.insert(labels);
        } catch (DuplicateKeyException e) {
            throw new APIException(LabelStatusEnum.LABEL_NAME_DUPLICATE);
        }
        problemRedisCacheManager.clearAllTagCache();
        problemRedisCacheManager.clearSearchProblemCache();
        return "创建成功";
    }

    @Override
    public String updateTag(AdminCreateAndUpdateTagDTO dto) {
        Labels labels = Labels.builder()
                .id(dto.getId())
                .name(dto.getName())
                .color(dto.getColor())
                .build();
        try {
            labelsMapper.updateById(labels);
        } catch (DuplicateKeyException e) {
            throw new APIException(LabelStatusEnum.LABEL_NAME_DUPLICATE);
        }
        problemRedisCacheManager.clearAllTagCache();
        problemRedisCacheManager.clearSearchProblemCache();
        return "更新成功";
    }

    @Override
    public String deleteTag(Long id) {
        Labels labels = labelsMapper.selectById(id);
        if (labels == null) {
            throw new APIException(LabelStatusEnum.LABEL_NOT_FOUND);
        }
        if (labels.getId() <= 1000) {
            throw new APIException(LabelStatusEnum.LABEL_CANNOT_DELETE);
        }
        int result = labelsMapper.deleteById(id);
        if (result != 0) {
            problemTagMapper.delete(new LambdaQueryWrapper<ProblemTag>()
                    .eq(ProblemTag::getLabelId, id));
        }
        problemRedisCacheManager.clearAllTagCache();
        problemRedisCacheManager.clearSearchProblemCache();
        String content = AuthUtils.getLoginUser().getNickname() + " 删除了标签 " + labels.getName();
        operationLogService.simpleRecordOperation(OperationType.DELETE, "删除标签", id, "TAG", new Date(), content);
        return "删除成功";
    }

    @Override
    public List<TagVO> getTagsByPid(Long id) {
        return labelsMapper.getTagsByPid(id);
    }

    @Override
    public String addTagToProblem(Long id, List<Long> tagIds) {
        if (!problemMapper.exists(new LambdaQueryWrapper<Problem>()
                .eq(Problem::getId, id))) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        List<Long> existIds = problemTagMapper.selectList(new LambdaQueryWrapper<ProblemTag>()
                        .eq(ProblemTag::getProblemId, id))
                .stream()
                .map(ProblemTag::getLabelId)
                .toList();
        tagIds.removeAll(existIds);
        if (tagIds.isEmpty()) {
            return "没有新增标签";
        }
        List<ProblemTag> problemTags = tagIds.stream()
                .map(tagId -> ProblemTag.builder()
                        .problemId(id)
                        .labelId(tagId)
                        .createTime(new Date())
                        .build())
                .toList();
        problemTagCacheService.saveBatch(problemTags);
        problemRedisCacheManager.clearProblemTags(id);
        problemRedisCacheManager.clearSearchProblemCache();
        return "添加成功";
    }

    @Override
    public String updateTagToProblem(Long id, List<Long> tagIds) {
        if (!problemMapper.exists(new LambdaQueryWrapper<Problem>()
                .eq(Problem::getId, id))) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        List<ProblemTag> problemTags = problemTagMapper.selectList(new LambdaQueryWrapper<ProblemTag>()
                .eq(ProblemTag::getProblemId, id));
        List<Long> existIds = problemTags.stream()
                .map(ProblemTag::getLabelId)
                .toList();
        // 筛选出需要删除的标签
        List<Long> deleteIds = existIds.stream()
                .filter(tagId -> !tagIds.contains(tagId))
                .toList();
        // 筛选出需要添加的标签
        tagIds.removeAll(existIds);
        if (tagIds.isEmpty() && deleteIds.isEmpty()) {
            return "没有新增标签";
        }
        // 删除标签
        if (!deleteIds.isEmpty()) {
            problemTagMapper.delete(new LambdaQueryWrapper<ProblemTag>()
                    .eq(ProblemTag::getProblemId, id)
                    .in(ProblemTag::getLabelId, deleteIds));
        }
        // 添加标签
        List<ProblemTag> newTags = tagIds.stream()
                .map(tagId -> ProblemTag.builder()
                        .problemId(id)
                        .labelId(tagId)
                        .build())
                .toList();
        problemTagCacheService.saveBatch(newTags);
        problemRedisCacheManager.clearProblemTags(id);
        problemRedisCacheManager.clearAllTagCache();
        problemRedisCacheManager.clearSearchProblemCache();
        String content = AuthUtils.getLoginUser().getNickname() + " 更新了题目 " + id + " 的标签";
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新题目标签", id, "PROBLEM", new Date(), content);
        return "更新成功";
    }

    @Override
    public String deleteTagToProblem(Long id, Long lid) {
        problemTagMapper.delete(new LambdaQueryWrapper<ProblemTag>()
                .eq(ProblemTag::getProblemId, id)
                .eq(ProblemTag::getLabelId, lid));
        problemRedisCacheManager.clearProblemTags(id);
        problemRedisCacheManager.clearSearchProblemCache();
        String content = AuthUtils.getLoginUser().getNickname() + " 删除了题目 " + id + " 的标签 " + lid;
        operationLogService.simpleRecordOperation(OperationType.DELETE, "删除题目标签", id, "PROBLEM", new Date(), content);
        return "删除成功";
    }

    @Override
    public List<Long> importConvertTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        // 去重输入标签并去除前后空格
        List<String> distinctTags = tags.stream()
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .toList();

        if (distinctTags.isEmpty()) {
            return List.of();
        }

        // 查询已存在的标签
        List<Labels> existingLabels = labelsMapper.selectList(new LambdaQueryWrapper<Labels>()
                .in(Labels::getName, distinctTags)
                .select(Labels::getId, Labels::getName));

        // 使用Set提高查找性能，存储时也去除空格
        Set<String> existingNames = existingLabels.stream()
                .map(Labels::getName)
                .map(String::trim)
                .collect(Collectors.toSet());

        List<Long> allIds = new ArrayList<>(existingLabels.stream()
                .map(Labels::getId)
                .toList());

        // 筛选出需要创建的新标签，对比时去除前后空格
        List<String> newTags = distinctTags.stream()
                .filter(tag -> !existingNames.contains(tag.trim()))
                .toList();

        // 如果有新标签需要创建
        if (!newTags.isEmpty()) {
            List<Labels> newLabels = newTags.stream()
                    .map(tag -> Labels.builder()
                            .name(tag.trim())
                            .color(getRandomColor())
                            .build())
                    .toList();

            // 批量插入新标签
            try {
                labelsMapperService.saveBatch(newLabels);
                // 查询新插入标签的ID
                allIds.addAll(newLabels.stream()
                        .map(Labels::getId)
                        .toList());
            } catch (Exception e) {
                // 如果批量插入失败，回退到单个插入
                for (String tagName : newTags) {
                    try {
                        Labels label = Labels.builder()
                                .name(tagName.trim())
                                .color(getRandomColor())
                                .build();
                        labelsMapper.insert(label);
                        allIds.add(label.getId());
                    } catch (DuplicateKeyException ex) {
                        // 并发情况下标签可能已被其他线程创建，查询获取ID
                        Labels existingLabel = labelsMapper.selectOne(new LambdaQueryWrapper<Labels>()
                                .eq(Labels::getName, tagName.trim()));
                        if (existingLabel != null) {
                            allIds.add(existingLabel.getId());
                        }
                    }
                }
            }
        }
        problemRedisCacheManager.clearAllTagCache();
        problemRedisCacheManager.clearSearchProblemCache();
        String content = AuthUtils.getLoginUser().getNickname() + " 导入了标签 " + newTags.size() + "个标签";
        operationLogService.simpleRecordOperation(OperationType.CREATE, "导入标签", null,
                "TAG", new Date(), content);
        return allIds;
    }
}

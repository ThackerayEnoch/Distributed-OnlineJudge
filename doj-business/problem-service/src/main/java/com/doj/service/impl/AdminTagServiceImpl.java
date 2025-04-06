package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.domain.Labels;
import com.doj.domain.Problem;
import com.doj.domain.ProblemTag;
import com.doj.enums.impl.LabelStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.LabelsMapper;
import com.doj.mapper.ProblemMapper;
import com.doj.mapper.ProblemTagMapper;
import com.doj.pojo.dao.ProblemTagCacheService;
import com.doj.pojo.dto.AdminCreateAndUpdateTagDTO;
import com.doj.pojo.vo.TagVO;
import com.doj.service.AdminTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    private final ProblemTagMapper problemTagMapper;
    private final ProblemMapper problemMapper;
    private final ProblemTagCacheService problemTagCacheService;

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
                        .build())
                .toList();
        problemTagCacheService.saveBatch(problemTags);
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
        return "更新成功";
    }

    @Override
    public String deleteTagToProblem(Long id, Long lid) {
        problemTagMapper.delete(new LambdaQueryWrapper<ProblemTag>()
                .eq(ProblemTag::getProblemId, id)
                .eq(ProblemTag::getLabelId, lid));
        return "删除成功";
    }
}

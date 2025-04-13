package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.domain.Labels;
import com.doj.mapper.LabelsMapper;
import com.doj.mapper.ProblemTagMapper;
import com.doj.pojo.vo.TagVO;
import com.doj.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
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
public class TagServiceImpl implements TagService {
    private final LabelsMapper labelsMapper;

    @Override
    @Cacheable(value = "problemTags", key = "#id")
    public List<TagVO> getTags(Long id) {
        return labelsMapper.getTagsByPid(id);
    }

    @Override
    @Cacheable(value = "allTags")
    public List<TagVO> getTags() {
        List<Labels> result = labelsMapper.selectList(new LambdaQueryWrapper<Labels>()
                .gt(Labels::getId,1000)
                .select(Labels::getId, Labels::getName, Labels::getColor));
        return result.stream()
                .map(label -> TagVO.builder()
                        .id(label.getId())
                        .name(label.getName())
                        .color(label.getColor())
                        .build())
                .toList();
    }
}

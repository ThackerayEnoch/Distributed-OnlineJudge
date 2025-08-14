package com.doj.service;

import com.doj.pojo.dto.AdminCreateAndUpdateTagDTO;
import com.doj.pojo.vo.TagVO;
import jakarta.validation.Valid;

import java.util.List;

public interface AdminTagService {
    List<TagVO> getTags(String content);

    String createTag(AdminCreateAndUpdateTagDTO dto);

    String updateTag(AdminCreateAndUpdateTagDTO dto);

    String deleteTag(Long id);

    List<TagVO> getTagsByPid(Long id);

    String addTagToProblem(Long id, List<Long> tagIds);

    String updateTagToProblem(Long id, List<Long> tagIds);

    String deleteTagToProblem(Long id, Long lid);

    List<Long> importConvertTags(List<String> tags);
}

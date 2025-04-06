package com.doj.controller;

import com.doj.pojo.dto.AdminCreateAndUpdateTagDTO;
import com.doj.pojo.vo.TagVO;
import com.doj.service.AdminTagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 15:42
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminTagController {
    private final AdminTagService adminTagService;
    // 基础增删改查
    /**
     * 获取所有标签
     * @param content 搜索内容
     * @author ThackerayEnoch
     * @since 2025/4/4 18:44
     **/
    @GetMapping("/admin/tags")
    @PreAuthorize("hasAuthority('tag:view:all')")
    public List<TagVO> getTags(@RequestParam("content") String content) {
        return adminTagService.getTags(content);
    }
    /**
     * 新建标签
     * @author ThackerayEnoch
     * @since 2025/4/4 18:45
     **/
    @PostMapping("/admin/tags")
    @PreAuthorize("hasAuthority('tag:create')")
    public String createTag(@Valid @RequestBody AdminCreateAndUpdateTagDTO dto) {
        return adminTagService.createTag(dto);
    }
    /**
     * 更新标签
     * @author ThackerayEnoch
     * @since 2025/4/4 18:45
     **/
    @PutMapping("/admin/tags")
    @PreAuthorize("hasAuthority('tag:update')")
    public String updateTag(@Valid @RequestBody AdminCreateAndUpdateTagDTO dto) {
        return adminTagService.updateTag(dto);
    }
    /**
     * 删除标签
     * @param id 标签id
     * @author ThackerayEnoch
     * @since 2025/4/4 18:45
     **/
    @DeleteMapping("/admin/tags/{id}")
    @PreAuthorize("hasAuthority('tag:delete')")
    public String deleteTag(@PathVariable Long id) {
        return adminTagService.deleteTag(id);
    }
    // 题目标签操作
    /**
     * 获取题目标签
     * @param id 题目id
     * @author ThackerayEnoch
     * @since 2025/4/4 18:45
     **/
    @GetMapping("/admin/{id}/tags")
    @PreAuthorize("hasAuthority('tag:view:all')")
    public List<TagVO> getTagsByPid(@PathVariable Long id) {
        return adminTagService.getTagsByPid(id);
    }
    /**
     * 给题目添加标签
     * @param id 题目id
     * @param tagIds 标签id列表
     * @author ThackerayEnoch
     * @since 2025/4/4 18:46
     **/
    @PostMapping("/admin/{id}/tags")
    @PreAuthorize("hasAuthority('tag:assign')")
    public String addTagToProblem(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        return adminTagService.addTagToProblem(id, tagIds);
    }
    /**
     * 更新题目标签
     * @param id 题目id
     * @param tagIds 标签id列表
     * @author ThackerayEnoch
     * @since 2025/4/4 18:46
     **/
    @PutMapping("/admin/{id}/tags")
    @PreAuthorize("hasAuthority('tag:assign')")
    public String updateTagToProblem(@PathVariable Long id, @RequestBody List<Long> tagIds) {
        return adminTagService.updateTagToProblem(id, tagIds);
    }
    /**
     * 删除题目标签
     * @param id 题目id
     * @param lid 标签id
     * @author ThackerayEnoch
     * @since 2025/4/4 18:46
     **/
    @DeleteMapping("/admin/{id}/tags/{lid}")
    @PreAuthorize("hasAuthority('tag:assign:delete')")
    public String deleteTagToProblem(@PathVariable Long id, @PathVariable Long lid) {
        return adminTagService.deleteTagToProblem(id, lid);
    }
}

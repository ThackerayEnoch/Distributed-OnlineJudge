package com.doj.controller;

import com.doj.pojo.vo.TagVO;
import com.doj.service.TagService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/4/4 15:42
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;
    /**
     * 获取指定题目的标签
     * @param id 题目id
     * @author ThackerayEnoch
     * @since 2025/4/4 18:47
     **/
    @GetMapping("/{id}/tags")
    public List<TagVO> getTags(@PathVariable Long id) {
        return tagService.getTags(id);
    }
    /**
     * 获取所有标签
     * @author ThackerayEnoch
     * @since 2025/4/4 18:48
     **/
    @GetMapping("/tags")
    public List<TagVO> getTags() {
        return tagService.getTags();
    }
}

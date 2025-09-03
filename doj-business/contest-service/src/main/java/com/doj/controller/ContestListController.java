package com.doj.controller;

import com.doj.pojo.dto.JoinContestDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.ContestListVO;
import com.doj.service.ContestListService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 比赛和作业列表API
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 21:43
 */
@RestController
@RequestMapping
@AllArgsConstructor
public class ContestListController {

    private ContestListService contestListService;

    /**
     * 获取全部比赛
     *
     * @param currentPage 当前页数(offset偏移量)
     * @param type        类型[own:只显示自己，all:显示全部(非私有)]
     * @param content     搜索的标题文本
     * @author ThackerayEnoch
     **/
    @GetMapping("/contests")
    List<ContestListVO> getContests(@RequestParam Integer currentPage, @NotBlank @RequestParam String type, @RequestParam String content) {
        return contestListService.getContests(currentPage, type, content);
    }

    /**
     * 获取全部比赛数量(用于分页)
     *
     * @param type    类型[own:只显示自己，all:显示全部(非私有)]
     * @param content 搜索的标题文本
     * @author ThackerayEnoch
     **/
    @GetMapping("/contests/count")
    Integer getHomeworksCount(@NotBlank @RequestParam String type, @RequestParam String content) {
        return contestListService.getContestListCount(type, content);
    }

    /**
     * 加入竞赛
     *
     * @param dto 比赛ID，用户输入密码
     * @author ThackerayEnoch
     * @since 2025/3/26 13:21
     **/
    @PostMapping("/contest/join")
    String joinContest(@Valid @RequestBody JoinContestDTO dto) {
        return contestListService.joinContest(dto);
    }

    /**
     * 获取受限竞赛信息
     *
     * @param id 竞赛ID
     * @author ThackerayEnoch
     * @since 2025/3/26 13:40
     **/
    @GetMapping("/contest/join/{id}")
    BlockContestInfoVO getBlockContestInfo(@PathVariable("id") Long id) {
        return contestListService.getBlockContestInfo(id);
    }
}

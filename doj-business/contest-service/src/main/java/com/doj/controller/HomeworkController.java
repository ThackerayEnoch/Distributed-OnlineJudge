package com.doj.controller;

import com.doj.pojo.vo.HomeworkProblemsVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.pojo.vo.Rank.RankVO;
import com.doj.service.HomeworkService;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 作业API
 *
 * @author ThackerayEnoch & rainli
 * @since 2025/1/24 19:56
 */
@RestController
@RequestMapping
@AllArgsConstructor
public class HomeworkController {
    private HomeworkService homeworkService;

    /**
     * 获取全部作业
     *
     * @author ThackerayEnoch
     **/
    @GetMapping("/homeworks")
    List<HomeworksVO> getHomeworks(@RequestParam int currentPage, @NotBlank @RequestParam String type, @RequestParam String content) {
        return homeworkService.getHomeworks(currentPage, type, content);
    }

    /**
     * 获取全部作业数量
     *
     * @author ThackerayEnoch
     **/
    @GetMapping("/homeworks/count")
    Integer getHomeworksCount(@NotBlank @RequestParam String type, @RequestParam String content) {
        return homeworkService.getHomeworksCount(type, content);
    }

    /**
     * 作业详情
     *
     * @param id 作业ID
     **/
    @GetMapping("/homework/{id}")
    HomeworkSummaryVO getHomeworkDetail(@PathVariable Long id) {
        return homeworkService.searchHomeworksById(id);
    }

    // 根据作业ID获取作业题目
    @GetMapping("/homework/{id}/problems")
    List<HomeworkProblemsVO> getHomeworkProblems(@PathVariable Long id) {
        return homeworkService.searchProblemsByHomeworkId(id);
    }

    // 根据作业id查询排行榜数据
    @GetMapping("/homework/{id}/rank")
    RankVO getRankByHomeworkId(@PathVariable Long id) {
        return homeworkService.searchRankByHomeworkId(id);
    }
}

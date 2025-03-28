package com.doj.controller;

import com.doj.pojo.dto.JoinHomeworkDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.HomeworkProblemsVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.pojo.vo.Rank.RankVO;
import com.doj.service.HomeworkService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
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

    /**
     * 根据作业ID获取作业题目
     *
     * @param id 作业id
     * @author ThackerayEnoch
     * @since 2025/3/26 13:18
     **/
    @GetMapping("/homework/{id}/problems")
    List<HomeworkProblemsVO> getHomeworkProblems(@PathVariable Long id) {
        return homeworkService.searchProblemsByHomeworkId(id);
    }

    /**
     * 根据作业id查询排行榜数据
     *
     * @param id 作业ID
     * @author ThackerayEnoch
     * @since 2025/3/26 13:18
     **/
    @GetMapping("/homework/{id}/rank")
    RankVO getRankByHomeworkId(@PathVariable Long id) {
        return homeworkService.searchRankByHomeworkId(id);
    }

    /**
     * 加入作业
     *
     * @param dto 参数
     * @author ThackerayEnoch
     * @since 2025/3/26 13:21
     **/
    @PostMapping("/homework/join")
    String joinHomework(@Valid @RequestBody JoinHomeworkDTO dto) {
        return homeworkService.joinHomework(dto);
    }

    /**
     * 获取受限作业信息
     *
     * @param id 作业ID
     * @author ThackerayEnoch
     * @since 2025/3/26 13:40
     **/
    @GetMapping("/homework/join/{id}")
    BlockContestInfoVO getBlockContestInfo(@PathVariable("id") Long id) {
        return homeworkService.getBlockContestInfo(id);
    }

    /**
     * 获取比赛图片信息
     *
     * @param filename 文件名
     * @author ThackerayEnoch
     * @since 2025/3/27 18:22
     **/
    @GetMapping("/homework/upload/{filename}")
    public ResponseEntity<Resource> loadImages(@PathVariable("filename") String filename) {
        return homeworkService.loadImages(filename);
    }
}

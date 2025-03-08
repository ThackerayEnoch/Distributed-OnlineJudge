package com.doj.controller;

import com.doj.pojo.vo.PersonalHomeworkProblemsVO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.HomeworkProblemsStatusVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.pojo.vo.SubmissionStatusVO;
import com.doj.service.HomeworkService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 作业API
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
     * @author ThackerayEnoch
     **/
    @GetMapping("/homeworks")
    List<HomeworksVO> getHomeworks(@RequestParam int currentPage) {
        return homeworkService.getHomeworks(currentPage);
    }
    /**
     * 获取全部作业数量
     * @author ThackerayEnoch
     **/
    @GetMapping("/homeworks/count")
    Integer getHomeworksCount() {
        return homeworkService.getHomeworksCount();
    }
    
    // 获取所有的作业
    @GetMapping("/homeworks/search")
    List<HomeworksVO> searchHomeworks(@RequestParam int currentPage, @RequestParam String type, @RequestParam String homeworkName) {
        return homeworkService.searchHomeworks(currentPage, type, homeworkName);
    }

    // 获取所有作业数量
    @GetMapping("/homeworks/search/count")
    Integer searchHomeworksCount(@RequestParam String type, @RequestParam String homeworkName) {
        return homeworkService.searchHomeworksCount(type, homeworkName);
    }
    
    // 根据作业ID获取作业
    @GetMapping("/homeworks/search/id")
    HomeworkSummaryVO searchHomeworksById(@RequestParam Long homeworkId) {
        return homeworkService.searchHomeworksById(homeworkId);
    }

    // 根据作业ID获取作业题目
    @GetMapping("/homeworks/id/problems")
    List<PersonalHomeworkProblemsVO> searchProblemsByHomeworkId(@RequestParam Long homeworkId) {
        return homeworkService.searchProblemsByHomeworkId(homeworkId);
    }

    // 根据作业ID获取作业题目状态
    @GetMapping("/homeworks/id/problems/status")
    List<HomeworkProblemsStatusVO> searchProblemsStatusByHomeworkId(@RequestParam Long homeworkId) {
        return homeworkService.searchProblemsStatusByHomeworkId(homeworkId);
    }

    // 根据作业ID获取所有题目的评测记录
    @GetMapping("/homeworks/submission/statuses")
    List<SubmissionStatusVO> searchSubmissionStatusesByHomeworkId(@RequestParam int currentPage, @RequestParam Long homeworkId, @RequestParam Boolean type) {
        return homeworkService.searchSubmissionStatusesByHomeworkId(currentPage, homeworkId, type);
    }

    // 根据作业ID获取所有题目的评测记录数量
    @GetMapping("/homeworks/submission/statuses/count")
    Integer searchSubmissionStatusesCountByHomeworkId(@RequestParam Long homeworkId, @RequestParam Boolean type) {
        return homeworkService.searchSubmissionStatusesCountByHomeworkId(homeworkId, type);
    }

    // 根据提交记录的id获取提交记录
    @GetMapping("/homeworks/submission")
    StatusDetailVO searchSubmissionStatusesById(@RequestParam Long submitId) {
        return homeworkService.searchSubmissionStatusesById(submitId);
    }

    // 根据作业id查询该用户是否有资格写该作业
    @GetMapping("/homeworks/auth")
    Boolean searchAuthByHomeworkId(@RequestParam Long homeworkId) {
        return homeworkService.searchAuthByHomeworkId(homeworkId);
    }

    // 根据作业id查询排行榜数据
    @GetMapping("/homeworks/rank")
    List<Map<String,Object>> searchRankByHomeworkId(@RequestParam Long homeworkId) {
        return homeworkService.searchRankByHomeworkId(homeworkId);
    }
}

package com.doj.controller;

import com.doj.pojo.vo.PersonalHomeworkProblemsVO;
import com.doj.pojo.vo.HomeworkProblemsStatusVO;
import com.doj.pojo.vo.HomeworkSummaryVO;
import com.doj.pojo.vo.HomeworksVO;
import com.doj.service.HomeworkService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    
    @GetMapping("/homeworks/search")
    List<HomeworksVO> searchHomeworks(@RequestParam int currentPage, @RequestParam String type, @RequestParam String homeworkName) {
        return homeworkService.searchHomeworks(currentPage, type, homeworkName);
    }

    @GetMapping("/homeworks/search/count")
    Integer searchHomeworksCount(@RequestParam String type, @RequestParam String homeworkName) {
        return homeworkService.searchHomeworksCount(type, homeworkName);
    }
    
    @GetMapping("/homeworks/search/id")
    HomeworkSummaryVO searchHomeworksById(@RequestParam Long homeworkId) {
        return homeworkService.searchHomeworksById(homeworkId);
    }

    @GetMapping("/homeworks/id/problems")
    List<PersonalHomeworkProblemsVO> searchProblemsByHomeworkId(@RequestParam Long homeworkId) {
        return homeworkService.searchProblemsByHomeworkId(homeworkId);
    }

    @GetMapping("/homeworks/id/problems/status")
    List<HomeworkProblemsStatusVO> searchProblemsStatusByHomeworkId(@RequestParam Long homeworkId) {
        return homeworkService.searchProblemsStatusByHomeworkId(homeworkId);
    }
}

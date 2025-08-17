package com.doj.controller;

import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireContestPreview;
import com.doj.pojo.vo.ContestSummaryVO;
import com.doj.pojo.vo.ContestProblemsVO;
import com.doj.pojo.vo.Rank.RankVO;
import com.doj.service.ContestInfoService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 比赛详情API
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 22:32
 */
@RestController
@RequestMapping
@AllArgsConstructor
public class ContestInfoController {

    private final ContestInfoService contestInfoService;
    /**
     * 比赛详情信息
     *
     * @param id 作业ID
     * @author ThackerayEnoch
     **/
    @GetMapping("/contest/{id}")
    @RequireContestPreview(contestId = "#id")
    ContestSummaryVO getContestDetail(@PathVariable Long id) {
        return contestInfoService.getContestDetail(id);
    }
        /**
     * 根据作业ID获取作业题目
     *
     * @param id 作业id
     * @author ThackerayEnoch
     * @since 2025/3/26 13:18
     **/
    @GetMapping("/contest/{id}/problems")
    @RequireContestAccess(contestId = "#id")
    List<ContestProblemsVO> getContestProblems(@PathVariable Long id) {
        return contestInfoService.getContestProblems(id);
    }
        /**
     * 根据作业id查询排行榜数据
     *
     * @param id 作业ID
     * @author ThackerayEnoch
     * @since 2025/3/26 13:18
     **/
    @GetMapping("/contest/{id}/rank")
    @RequireContestAccess(contestId = "#id")
    RankVO getRankByHomeworkId(@PathVariable Long id) {
        return contestInfoService.getContestRank(id);
    }
        /**
     * 获取比赛图片信息
     *
     * @param filename 文件名
     * @author ThackerayEnoch
     * @since 2025/3/27 18:22
     **/
    @GetMapping("/contest/upload/{filename}")
    public ResponseEntity<Resource> loadContestImages(@PathVariable("filename") String filename) {
        return contestInfoService.loadContestImages(filename);
    }
}

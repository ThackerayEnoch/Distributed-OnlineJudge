package com.doj.controller;

import com.doj.annotation.RequireContestAccess;
import com.doj.annotation.RequireProblemAccess;
import com.doj.pojo.dto.StatusListDTO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.StatusVO;
import com.doj.service.StatusService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 判题状态Controller
 * @author ThackerayEnoch
 * @since 2025/1/3 20:24
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class StatusController {
    private final StatusService statusService;
    /**
     * 获取所有判题状态
     * @author ThackerayEnoch
     * @since 2025/1/12 18:42
     **/
    @GetMapping("/statuses")
    @RequireContestAccess(contestId = "#statusListDTO.contestId")
    @RequireProblemAccess(problemId = "#statusListDTO.problemId", contestId = "#statusListDTO.contestId")
    List<StatusVO> getAllStatus(@Valid @ModelAttribute StatusListDTO statusListDTO) {
        return statusService.getAllStatus(statusListDTO, 30);
    }
    /**
     * 获取所有判题状态的总数量
     * @author ThackerayEnoch
     * @since 2025/1/12 18:42
     **/
    @GetMapping("/status/count")
    @RequireContestAccess(contestId = "#statusListDTO.contestId")
    @RequireProblemAccess(problemId = "#statusListDTO.problemId" ,contestId = "#statusListDTO.contestId")
    Integer getStatusCount(@Valid @ModelAttribute StatusListDTO statusListDTO) {
        return statusService.getStatusCount(statusListDTO);
    }
    /**
     * 根据提交ID获取判题状态具体信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:43
     **/
    @GetMapping("/status/{submitId}")
    StatusDetailVO getStatusBySubmitId(@NotNull @PathVariable Long submitId) {
        return statusService.getStatusBySubmitId(submitId);
    }
}

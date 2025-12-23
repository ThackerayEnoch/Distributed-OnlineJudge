package com.doj.controller;

import com.doj.annotation.RequireContestPreview;
import com.doj.pojo.vo.ContestNoticeVO;
import com.doj.service.ContestNotificationsService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/12/22 20:36
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ContestNotificationsController {

    private  final ContestNotificationsService contestNotificationsService;

    @GetMapping("/contest/notices")
    @RequireContestPreview(contestId = "#contestId")
    public List<ContestNoticeVO> getContestNotices(@NotNull @RequestParam Long contestId){
        return contestNotificationsService.getContestNotices(contestId);
    }
}

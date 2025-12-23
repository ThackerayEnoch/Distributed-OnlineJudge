package com.doj.controller;

import com.doj.annotation.RequireContestAdminAccess;
import com.doj.pojo.dto.CreateContestNoticeDTO;
import com.doj.service.ContestNotificationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ThackerayEnoch
 * @since  2025/12/22 20:37
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ContestAdminNotAndClaController {
    private final ContestNotificationsService contestNotificationsService;

    @PostMapping("/contest/admin/notice")
    @RequireContestAdminAccess(contestId = "#dto.contestId")
    public String createContestNotice(@Valid @RequestBody CreateContestNoticeDTO dto){
        return contestNotificationsService.createContestNotice(dto);
    }
}

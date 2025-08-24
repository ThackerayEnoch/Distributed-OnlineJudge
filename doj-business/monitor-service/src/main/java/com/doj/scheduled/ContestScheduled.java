package com.doj.scheduled;

import com.doj.service.ContestNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 18:53
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContestScheduled {
    private final ContestNotificationService contestNotificationService;
    @Scheduled(cron = "0 0 0/1 * * ?")
    void sendContestEndNotification() {
        contestNotificationService.sendContestEndNotification();
    }
}

package com.doj.service;

public interface ContestNotificationService {
    // 扫描即将结束的作业，给未完成用户发送通知。
    void sendContestEndNotification();
}

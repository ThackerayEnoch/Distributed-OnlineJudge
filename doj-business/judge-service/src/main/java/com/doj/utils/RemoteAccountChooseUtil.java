package com.doj.utils;

import com.doj.pojo.dao.RemoteAccountMapperService;
import com.doj.pojo.domain.RemoteJudgeAccount;
import com.doj.pojo.mapper.RemoteJudgeAccountMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/19 10:03
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RemoteAccountChooseUtil {

    private final int BASE_WAIT_TIME_MS = 100;

    private final RemoteJudgeAccountMapper remoteJudgeAccountMapper;
    private final RemoteAccountMapperService remoteAccountMapperService;

    public RemoteJudgeAccount chooseRemoteAccount(String remoteOjAccountType, String username, Boolean isNeedAccountRejudge) {

        int retryCount = 0;
        int maxRetries = 60;

        while (retryCount < maxRetries) {
            // 先查询可用账户（不加锁）
            List<RemoteJudgeAccount> remoteJudgeAccountList = remoteJudgeAccountMapper.getAvailableAccountWithoutLock(remoteOjAccountType);
            // 如果有可用账户，尝试逐个获取
            if (!remoteJudgeAccountList.isEmpty()) {
                for (RemoteJudgeAccount remoteJudgeAccount : remoteJudgeAccountList) {
                    // POJ已有submitId的重判需要使用原来的账号获取结果
                    if (isNeedAccountRejudge) {
                        if (remoteJudgeAccount.getUsername().equals(username)) {
                            // 尝试原子性地更新账户状态（乐观锁）
                            int count = remoteAccountMapperService.tryLockAccountInTransaction(remoteJudgeAccount.getId());
                            if (count > 0) {
                                log.info("成功获取远程账户: {}, 重试次数: {}", remoteJudgeAccount.getUsername(), retryCount);
                                return remoteJudgeAccount;
                            }
                        }
                    } else {
                        // 尝试原子性地更新账户状态（乐观锁）
                        int count = remoteAccountMapperService.tryLockAccountInTransaction(remoteJudgeAccount.getId());
                        if (count > 0) {
                            log.info("成功获取远程账户: {}, 重试次数: {}", remoteJudgeAccount.getUsername(), retryCount);
                            return remoteJudgeAccount;
                        }
                    }
                }
            }

            // 如果没有获取到账户，等待2秒后重试
            retryCount++;
            if (retryCount < maxRetries) {
                log.warn("暂无可用的远程账户 (类型: {}), 第{}次重试, 等待2秒后重新查询...", remoteOjAccountType, retryCount);
                try {
                    // 等待
                    Thread.sleep(Math.min(100 * (2L << retryCount), 4000));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("等待过程中被中断", e);
                    break;
                }
            }
        }

        log.error("经过{}次重试后仍无法获取到可用的远程账户 (类型: {})", maxRetries, remoteOjAccountType);
        return null;
    }
}

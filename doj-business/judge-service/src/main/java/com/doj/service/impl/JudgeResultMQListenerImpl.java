package com.doj.service.impl;

import com.doj.common.CommonResult;
import com.doj.service.JudgeResultMQListener;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;

/**
 * 判题结果接受接口实现类
 * @author ThackerayEnoch
 * @since 2025/1/10 15:22
 */
@Slf4j
public class JudgeResultMQListenerImpl implements JudgeResultMQListener {
    @Override
    public Consumer<CommonResult<Void>> judgeResultConsumer() {
        return result -> {
            log.atInfo().log("Received judge result: " + result.getMsg());
        };
    }
}

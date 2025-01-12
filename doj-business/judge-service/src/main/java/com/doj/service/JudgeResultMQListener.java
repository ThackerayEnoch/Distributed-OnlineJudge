package com.doj.service;

import com.doj.common.CommonResult;
import org.springframework.context.annotation.Bean;

import java.util.function.Consumer;

/**
 * 判题结果接受接口
 * @author ThackerayEnoch
 * @since 2025/1/10 15:20
 **/
public interface JudgeResultMQListener {
     /**
     * 监听判题结果
     */
    @Bean
    Consumer<CommonResult<Void>> judgeResultConsumer();
}

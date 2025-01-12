package com.doj.service;

import com.doj.pojo.dto.ToJudgeDTO;
/**
 * MQ发送者接口
 * @author ThackerayEnoch
 * @since 2025/1/10 15:18
 **/
public interface JudgeMQSender {

    /**
     * 发送判题请求
     */
   void sendJudgeRequest(ToJudgeDTO judgeRequest);
}

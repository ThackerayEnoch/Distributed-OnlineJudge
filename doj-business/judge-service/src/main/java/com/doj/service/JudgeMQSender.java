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

   void sendRemoteJudgeRequest(ToJudgeDTO judgeRequest);

   /**
    * 发送远程判题请求到等待队列（等待账户分配）
    */
   void sendRemoteJudgeWaitingRequest(ToJudgeDTO judgeRequest);

   /**
    * 发送高优先级远程判题请求到等待队列
    */
   void sendRemoteHighPriorityJudgeWaitingRequest(ToJudgeDTO judgeRequest);
}

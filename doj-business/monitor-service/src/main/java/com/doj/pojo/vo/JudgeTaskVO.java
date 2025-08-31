package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/24 14:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JudgeTaskVO {
    private Integer queueLength;
    private Integer remoteWaitingQueueLength;
    private Integer remoteJudgingQueueLength;
    private Integer judgeCount;
    private Integer onlineJudgerCount;
    private Integer judgerTotalCount;
}

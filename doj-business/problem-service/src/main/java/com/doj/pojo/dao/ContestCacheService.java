package com.doj.pojo.dao;

import com.doj.domain.Contest;

/**
 * @author ThackerayEnoch
 */
public interface ContestCacheService {
     /**
     * 获取竞赛简要信息（缓存版本）
     * 包含字段：
     * - Id: 竞赛ID
     * - Uid: 创建人ID
     * - Type: 竞赛类型
     * - Auth: 权限设置
     * - Password: 竞赛密码
     * - StartTime: 开始时间
     * - EndTime: 结束时间
     * - Visible: 可见性
     * - DuplicateCheck: 重复检查
     * - OpenCaseResult: 公开测试点结果
     * - CodeShare: 代码共享设置
     *
     * @param contestId 竞赛ID
     * @return 竞赛简要信息，不包含长文本字段
     */
    Contest getContestSummaryCache(Long contestId);
}

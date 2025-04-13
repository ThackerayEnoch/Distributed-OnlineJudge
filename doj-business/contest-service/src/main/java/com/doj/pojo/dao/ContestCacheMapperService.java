package com.doj.pojo.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.doj.domain.Contest;
import com.doj.domain.ContestProblem;
import com.doj.domain.ContestRecord;
import com.doj.domain.UserInfo;
import com.doj.pojo.vo.HomeworkSummaryVO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ContestCacheMapperService extends IService<Contest> {
    Boolean contestUserAccessCheck(Long contestId, Long uid);
    HomeworkSummaryVO contestStaticInfoCache(Long contestId);
    List<ContestProblem> contestProblemCache(Long contestId);
    List<UserInfo> contestUserInfoCache(Long contestId);
    List<ContestRecord> contestRecordCache(Long contestId);
    Boolean isContestCreatorOrCollaborator(Long contestId, Long uid);
    void clearContestUserCache(Long contestId, Long uid);
}

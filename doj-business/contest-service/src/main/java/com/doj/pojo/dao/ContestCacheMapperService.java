package com.doj.pojo.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.doj.domain.Contest;
import com.doj.domain.ContestProblem;
import com.doj.domain.ContestRecord;
import com.doj.domain.UserInfo;
import com.doj.pojo.vo.ContestListVO;
import com.doj.pojo.vo.ContestProblemsVO;
import com.doj.pojo.vo.ContestSummaryVO;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ContestCacheMapperService extends IService<Contest> {
    /**
     * 获取比赛静态信息缓存
     *
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/7/28 20:10
     **/
    ContestSummaryVO contestStaticInfoCache(Long contestId);

    /**
     * 获取比赛题目缓存
     *
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/7/28 20:10
     **/
    List<ContestProblem> contestProblemCache(Long contestId);

    /**
     * 获取参与比赛的用户信息缓存
     *
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/7/28 20:10
     **/
    List<UserInfo> contestUserInfoCache(Long contestId);

    /**
     * 实时提交记录缓存(会缓存旧提交，实时更新新提交到缓存)
     *
     * @param contestId 比赛ID
     * @return 比赛提交记录列表
     * @author ThackerayEnoch
     * @since 2025/7/28 20:11
     **/
    List<ContestRecord> contestRecordCache(Long contestId);

    /**
     * 清除隐藏比赛缓存，用于更新比赛是否隐藏
     *
     * @param contestId 比赛ID
     * @author ThackerayEnoch
     * @since 2025/7/28 20:12
     **/
    void clearContestHideCache(Long contestId);

    /**
     * 清除比赛管理员权限缓存，用于管理员更新和合作者更新
     *
     * @param contestId 比赛ID
     * @param uid       用户ID
     * @author ThackerayEnoch
     * @since 2025/7/28 20:13
     **/
    void clearContestAdminAccessCache(Long contestId, Long uid);

    /**
     * 清除比赛访问权限缓存，用于更新比赛访问权限(比赛用户更新或组更新 )
     *
     * @param contestId 比赛ID
     * @param uid       用户ID
     * @author ThackerayEnoch
     * @since 2025/7/28 20:14
     **/
    void clearContestAccessCache(Long contestId, Long uid);

    /**
     * 搜索比赛列表静态缓存
     *
     * @param searchContent 搜索内容
     * @param isAdmin       是否为管理员
     * @return 比赛列表
     * @author ThackerayEnoch
     * @since 2025/7/28 20:15
     **/
    List<ContestListVO> searchContestListStaticCache(String searchContent, boolean isAdmin);

    List<ContestListVO> searchContestListUserDataCache(String type, String searchContent, Long uid, Integer page, boolean isAdmin);

    List<ContestProblemsVO> getContestProblemsStatic(Long contestId);
    List<ContestProblemsVO> getContestProblemStat(Long contestId);
}

package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.Service.FileService;
import com.doj.constant.AppConstants;
import com.doj.constant.ContestConstants;
import com.doj.domain.Contest;
import com.doj.domain.ContestUser;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ContestMapper;
import com.doj.mapper.ContestProblemMapper;
import com.doj.mapper.ContestUserMapper;
import com.doj.pojo.dao.ContestCacheMapperService;
import com.doj.pojo.dto.JoinContestDTO;
import com.doj.pojo.vo.BlockContestInfoVO;
import com.doj.pojo.vo.ContestListVO;
import com.doj.service.ContestListService;
import com.doj.util.AuthUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 作业列表API的实现
 *
 * @author ThackerayEnoch
 * @since 2025/7/26 21:52
 */
@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class ContestListServiceImpl implements ContestListService {
    private final ContestUserMapper contestUserMapper;
    private ContestMapper contestMapper;
    private final ContestCacheMapperService contestCacheMapperService;

    @Override
    public List<ContestListVO> getContests(int currentPage, String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        // 类型异常
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        // 搜索文本超长
        if (content.length() > AppConstants.getMaxSearchLength()) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "请求失败，搜索内容过长");
        }
        // 偏移量非法
        if (currentPage < 0) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "偏移量非法");
        }
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("contest:view:all");
        return contestMapper.getContestList(currentPage, 20, type, uid, content, isAdmin);
    }

    @Override
    public Integer getContestListCount(String type, String content) {
        Long uid = AuthUtils.getLoginUserId();
        if (!"all".equals(type) && !"own".equals(type)) {
            throw new APIException(ContestStatusEnum.TYPE_NOT_SUPPORT);
        }
        // 搜索文本超长
        if (content.length() > AppConstants.getMaxSearchLength()) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "请求失败，搜索内容过长");
        }
        boolean isAdmin = AuthUtils.getLoginUserPerms().contains("contest:view:all");
        return contestMapper.getContestListCount(type, uid, content, isAdmin);
    }

    @Override
    public String joinContest(JoinContestDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, dto.getContestId())
                .select(Contest::getAuth, Contest::getPassword, Contest::getEndTime));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        // 时间校验
        if (contest.getEndTime().before(new Date())) {
            throw new APIException(ContestStatusEnum.CONTEST_HAS_ENDED);
        }
        if (Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PROTECTED)) {
            if (ObjectUtils.isEmpty(dto.getPassword())) {
                throw new APIException(CommonStatusEnum.BAD_REQUEST, "密码不可为空");
            }
            if (!contest.getPassword().equals(dto.getPassword())) {
                throw new APIException(ContestStatusEnum.PASSWORD_ERROR);
            }
        } else if (Objects.equals(contest.getAuth(), ContestConstants.CONTEST_AUTH_PRIVATE)) {
            throw new APIException(ContestStatusEnum.PRIVATE_CONTEST);
        }
        try {
            ContestUser contestUser = ContestUser.builder()
                    .contestId(dto.getContestId())
                    .userId(uid)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            contestUserMapper.insert(contestUser);
        } catch (DuplicateKeyException e) {
            throw new APIException(ContestStatusEnum.USER_ALREADY_EXIST);
        }
        // 清除Redis中关于比赛权限校验缓存
        contestCacheMapperService.clearContestAccessCache(dto.getContestId(), uid);
        return "加入成功";
    }

    @Override
    public BlockContestInfoVO getBlockContestInfo(Long id) {
        Contest contest = contestMapper.selectOne(new LambdaQueryWrapper<Contest>()
                .eq(Contest::getId, id)
                .select(Contest::getAuth, Contest::getTitle));
        if (ObjectUtils.isEmpty(contest)) {
            throw new APIException(ContestStatusEnum.CONTEST_NOT_EXIST);
        }
        return BlockContestInfoVO.builder()
                .title(contest.getTitle())
                .auth(contest.getAuth())
                .build();
    }
}

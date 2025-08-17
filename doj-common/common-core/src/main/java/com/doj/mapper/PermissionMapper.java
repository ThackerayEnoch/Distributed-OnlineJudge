package com.doj.mapper;

import com.doj.domain.PermContest;
import com.doj.domain.PermUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.Date;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 14:57
 */
@Mapper
public interface PermissionMapper {
    // Contest
    PermUser loadUserAccess(@Param("userId")Long userId,@Param("contestId") Long contestId);
    PermContest loadContestAccess(@Param("contestId") Long contestId);
    Date loadContestTime(@Param("contestId") Long contestId);
    Boolean isCreatorOrCollaborator(@Param("contestId") Long contestId, @Param("userId") Long userId);
    // Problem
    Boolean isProblemVisible(@Param("problemId") Long problemId);
    Long hasProblemUsed(@Param("problemId") Long problemId);
    Boolean isCreator(@Param("userId") Long userId, @Param("problemId") Long problemId);
}

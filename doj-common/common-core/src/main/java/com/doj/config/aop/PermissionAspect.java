package com.doj.config.aop;

import com.doj.service.permission.ContestPermissionService;
import com.doj.service.permission.ProblemPermissionService;
import com.doj.annotation.*;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.enums.impl.ContestStatusEnum;
import com.doj.exception.APIException;
import com.doj.model.PermissionResult;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * @author ThackerayEnoch
 * @since 2025/4/30 09:35
 */
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {

    private final ContestPermissionService contestPermissionService;

    private final ProblemPermissionService problemPermissionService;

    /**
     * 普通用户访问比赛权限校验
     * 包括 是否是成员，是否是创建者或协作者或管理员，比赛是否隐藏，比赛是否开始等
     *
     * @author ThackerayEnoch
     * @since 2025/7/31 16:18
     **/
    @Before("@annotation(requireContestAccess)")
    public void checkContestAccess(JoinPoint joinPoint, RequireContestAccess requireContestAccess) {
        Long userId = AuthUtils.getLoginUserId();
        Long contestId = parseExpressionToLong(requireContestAccess.contestId(), joinPoint);
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId) || contestId < 1000) {
            return;
        }
        // 非特权用户校验权限
        if (!perm.contains("contest:view:all") && !contestPermissionService.isContestCreatorOrCollaborator(userId, contestId).isHasAccess()) {
            // 检查比赛是否隐藏，如隐藏直接禁止访问。
            PermissionResult.checkResult(contestPermissionService.isContestHide(contestId));
            // 检查是否是参与用户
            PermissionResult.checkResult(contestPermissionService.hasContestAccess(userId, contestId));
            // 检查比赛是否开始
            PermissionResult.checkResult(contestPermissionService.isContestTimeAccessible(contestId));
        }
    }

    /**
     * 比赛管理员访问权限校验, 用于检测当前管理员是否有权限修改当前比赛。
     * 包括，是否是创建者或协作者或管理员。
     * 通用管理员权限校验请使用权限字符串
     *
     * @author ThackerayEnoch
     * @since 2025/7/31 16:19
     **/
    @Before("@annotation(requireContestAdminAccess)")
    public void checkContestAdminAccess(JoinPoint joinPoint, RequireContestAdminAccess requireContestAdminAccess) {
        Long userId = AuthUtils.getLoginUserId();
        Long contestId = parseExpressionToLong(requireContestAdminAccess.contestId(), joinPoint);
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId) || contestId < 1000) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "参数不可为空!");
        }
        // 非特权用户校验权限
        if (!perm.contains("contest:view:all") && !contestPermissionService.isContestCreatorOrCollaborator(userId, contestId).isHasAccess()) {
            throw new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "禁止访问!");
        }
    }

    /**
     * 题目访问权限校验, 用于检测当前用户是否有权限访问当前题目。
     * 包括，题目是否隐藏，题目是否用于其他正在进行中的比赛。
     *
     * @author ThackerayEnoch
     * @since 2025/7/31 16:22
     **/
    @Before("@annotation(requireProblemAccess)")
    public void checkProblemAccess(JoinPoint joinPoint, RequireProblemAccess requireProblemAccess) {
        Long userId = AuthUtils.getLoginUserId();
        Long problemId = parseExpressionToLong(requireProblemAccess.problemId(), joinPoint);
        Long contestId = parseExpressionToLong(requireProblemAccess.contestId(), joinPoint);
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(problemId) || problemId < 1000L) {
            return;
        }
        // 非特权用户校验权限
        if (!perm.contains("problem:view:all") && !problemPermissionService.hasProblemAdminAccess(userId, problemId).isHasAccess()) {
            if (contestId != null && contestId >= 1000) {
                // isContestHide 方法中包含了contestId的非法校验
                PermissionResult.checkResult(contestPermissionService.isContestHide(contestId));
                PermissionResult.checkResult(contestPermissionService.hasContestAccess(userId, contestId));
                PermissionResult.checkResult(problemPermissionService.hasProblemInContest(problemId, contestId));
            } else {
                // 不是比赛访问，且如果题目在比赛中或被隐藏，则禁止访问
                PermissionResult.checkResult(problemPermissionService.hasProblemHide(problemId));
                PermissionResult.checkResult(problemPermissionService.hasProblemUsed(problemId));
            }
        }
    }

    /**
     * 题目管理员访问权限校验, 用于检测当前管理员是否有权限修改当前题目。
     *
     * @author ThackerayEnoch
     * @since 2025/7/31 16:23
     **/
    @Before("@annotation(requireProblemAdminAccess)")
    public void checkProblemAdminAccess(JoinPoint joinPoint, RequireProblemAdminAccess requireProblemAdminAccess) {
        Long userId = AuthUtils.getLoginUserId();
        Long problemId = parseExpressionToLong(requireProblemAdminAccess.problemId(), joinPoint);
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(problemId)) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "权限校验参数不可为空!");
        }
        // 非特权用户校验权限
        if (!perm.contains("problem:view:all") && !problemPermissionService.hasProblemAdminAccess(userId, problemId).isHasAccess()) {
            throw new APIException(ContestStatusEnum.CONTEST_ACCESS_DENIED, "禁止访问!");
        }
    }

    /**
     * 解析SpEL表达式，返回Long类型结果
     *
     * @param expression SpEL表达式或数字字符串
     * @param joinPoint  切点
     * @return 解析后的Long值
     */
    private Long parseExpressionToLong(String expression, JoinPoint joinPoint) {
        if (expression == null || expression.trim().isEmpty()) {
            return null;
        }
        // 处理SpEL表达式
        if (expression.startsWith("#")) {
            Object[] args = joinPoint.getArgs();
            String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
            StandardEvaluationContext context = new StandardEvaluationContext();

            // 设置方法参数到上下文
            for (int i = 0; i < paramNames.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }

            ExpressionParser parser = new SpelExpressionParser();
            Expression expr = parser.parseExpression(expression);
            return expr.getValue(context, Long.class);
        } else {
            // 直接解析数字
            return Long.parseLong(expression);
        }
    }

    @Before("@annotation(requireContestPreview)")
    public void checkContestPreview(JoinPoint joinPoint, RequireContestPreview requireContestPreview) {
        Long userId = AuthUtils.getLoginUserId();
        Long contestId = parseExpressionToLong(requireContestPreview.contestId(), joinPoint);
        Set<String> perm = AuthUtils.getLoginUserPerms();
        if (ObjectUtils.isEmpty(userId) || ObjectUtils.isEmpty(contestId)) {
            return;
        }
        // 非特权用户校验权限
        if (!perm.contains("contest:view:all") && !contestPermissionService.isContestCreatorOrCollaborator(userId, contestId).isHasAccess()) {
            // 检查比赛是否隐藏，如隐藏直接禁止访问。
            PermissionResult.checkResult(contestPermissionService.isContestHide(contestId));
            // 检查是否是参与用户
            PermissionResult.checkResult(contestPermissionService.hasContestAccess(userId, contestId));
        }
    }
}

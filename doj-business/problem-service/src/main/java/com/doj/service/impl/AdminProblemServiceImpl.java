package com.doj.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doj.constant.AuthConstants;
import com.doj.constant.Constants;
import com.doj.constant.FileConstants;
import com.doj.constant.OperationType;
import com.doj.domain.Problem;
import com.doj.domain.ProblemLanguage;
import com.doj.domain.ProblemTag;
import com.doj.enums.impl.AuthStatusEnum;
import com.doj.enums.impl.LabelStatusEnum;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.mapper.LabelsMapper;
import com.doj.mapper.ProblemLanguageMapper;
import com.doj.mapper.ProblemMapper;
import com.doj.mapper.ProblemTagMapper;
import com.doj.pojo.bo.AdminProblemBO;
import com.doj.pojo.dao.ProblemLanguageEntityMapper;
import com.doj.pojo.dao.ProblemTagCacheService;
import com.doj.pojo.dto.*;
import com.doj.pojo.vo.AdminProblemVO;
import com.doj.pojo.vo.AdminProblemsVO;
import com.doj.pojo.vo.ProblemAndTagVO;
import com.doj.pojo.vo.TagVO;
import com.doj.service.AdminProblemService;
import com.doj.service.CompileService;
import com.doj.service.OperationLogService;
import com.doj.service.manager.ProblemRedisCacheManager;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin里的题目管理部分Service实现类
 *
 * @author ThackerayEnoch
 * @since 2025/2/6 21:41
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AdminProblemServiceImpl implements AdminProblemService {

    private final ProblemLanguageEntityMapper problemLanguageEntityMapper;
    private final CompileService compileService;
    private final ProblemMapper problemMapper;
    private final ProblemTagMapper problemTagMapper;
    private final ProblemTagCacheService problemTagCacheService;
    private final LabelsMapper labelsMapper;
    private final ProblemRedisCacheManager problemRedisCacheManager;
    private final OperationLogService operationLogService;


    @Override
    public List<AdminProblemsVO> getAdminProblems(AdminLoadProblemsDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        List<AdminProblemBO> result = problemMapper.getAdminProblems(data.getOffset(), 10, uid, data.getOwn(), data.getAuth(), data.getContent());
        return result.stream()
                .map(adminProblemBO -> AdminProblemsVO.builder()
                        .id(adminProblemBO.getId())
                        .displayId(adminProblemBO.getDisplayId())
                        .title(adminProblemBO.getTitle())
                        .creator(adminProblemBO.getCreatedUser())
                        .createTime(adminProblemBO.getCreateTime())
                        .modifier(adminProblemBO.getModifiedUser())
                        .updateTime(adminProblemBO.getUpdateTime())
                        .isRemote(adminProblemBO.getIsRemote())
                        .status(adminProblemBO.getAuth())
                        .build())
                .collect(Collectors.toList());

    }

    @Override
    public Integer getAdminProblemsCount(AdminLoadProblemsDTO data) {
        Long uid = AuthUtils.getLoginUserId();
        return problemMapper.getAdminProblemsCount(uid, data.getOwn(), data.getAuth(), data.getContent());
    }

    @Override
    public String updateProblemStatus(Long id, Integer status) {
        // 查询数据库中是否存在该题目
        LambdaUpdateWrapper<Problem> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Problem::getId, id)
                .set(Problem::getAuth, status);
        try {
            problemMapper.update(null, updateWrapper);
        } catch (EmptyResultDataAccessException e) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        problemRedisCacheManager.clearAllProblemCacheOnUpdate(id);
        return "更新成功";
    }

    @Override
    @Transactional
    public String createProblem(AdminCreateProblemDTO problem) throws APIException {
        // 题目DisplayId查询
        LambdaQueryWrapper<Problem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Problem::getTitle, problem.getTitle());
        /*
        * 2025/11/16 修改为允许重复标题
        * if (problemMapper.exists(queryWrapper)) {
            throw new APIException(ProblemEnum.PROBLEM_ALREADY_EXIST, "题目标题重复");
        }
        */
        // 获取用户信息
        Long uid = AuthUtils.getLoginUserId();

        // 构建Problem对象
        Problem newProblem = Problem.builder()
                .title(problem.getTitle())
                .judgeMode(problem.getJudgeMode() == 0 ? "default" : problem.getJudgeMode() == 1 ? "spj" : "interactive")
                .title(problem.getTitle())
                .type(problem.getProblemType())
                .timeLimit(problem.getTimeLimit())
                .memoryLimit(problem.getMemoryLimit())
                .stackLimit(problem.getStackLimit())
                .description(problem.getProblemDesc())
                .input(problem.getInputDesc())
                .output(problem.getOutputDesc())
                .source(1)
                .spjCode(problem.getSpjCode())
                .isRemote(false)
                .difficulty(problem.getSelectedDifficulty())
                .hint(problem.getHintDesc())
                .auth(problem.getAuth())
                .ioScore(100)
                .codeShare(problem.getShare())
                .openCaseResult(problem.getJudgeCaseStatus())
                .isRemoveEndBlank(problem.getRemoveBlank())
                .caseVersion("1.0.0")
                .isUploadCase(false)
                .createdUser(uid)
                .modifiedUser(uid)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        // 字段特殊处理
        // 输入输出样例
        JSONObject inputJson = new JSONObject();
        JSONObject outputJson = new JSONObject();
        int exampleCount = 0;
        for (AdminCreateProblemSampleDTO sample : problem.getSamples()) {
            inputJson.put(Integer.toString(exampleCount), sample.getInput());
            outputJson.put(Integer.toString(exampleCount), sample.getOutput());
            exampleCount++;
        }
        newProblem.setInputExamples(inputJson.toJSONString());
        newProblem.setOutputExamples(outputJson.toJSONString());

        // ACM OI模式
        if (problem.getProblemType() == 0) {
            // ACM模式
            newProblem.setIoScore(100);
            if (problem.getAcmJudgeCaseMode() == 1) {
                newProblem.setJudgeCaseMode(Constants.JudgeCaseMode.ERGODIC_WITHOUT_ERROR.toString().toLowerCase());
            } else {
                newProblem.setJudgeCaseMode(Constants.JudgeCaseMode.DEFAULT.toString().toLowerCase());
            }
        } else {
            // OI模式
            int totalScore = 0;
            for (AdminCreateProblemSampleDTO sample : problem.getSamples()) {
                totalScore += sample.getScore();
            }
            newProblem.setIoScore(totalScore);
            // OI判题模式
            String caseMode = "";
            if (problem.getOiJudgeCaseMode() == 0) {
                caseMode = Constants.JudgeCaseMode.DEFAULT.toString();
            } else if (problem.getOiJudgeCaseMode() == 1) {
                caseMode = Constants.JudgeCaseMode.SUBTASK_LOWEST.toString();
            } else {
                caseMode = Constants.JudgeCaseMode.SUBTASK_AVERAGE.toString();
            }
            newProblem.setJudgeCaseMode(caseMode);

        }

        // 用户文件
        if (problem.getUserJudgeFile()) {
            JSONObject userFiles = new JSONObject();
            for (AdminCreateProblemFileDTO file : problem.getUserFiles()) {
                userFiles.put(file.getName(), file.getCode());
            }
            newProblem.setUserExtraFile(userFiles.toJSONString());
        }
        // 特判文件
        if (problem.getSpjJudgeFile()) {
            JSONObject spjFiles = new JSONObject();
            for (AdminCreateProblemFileDTO file : problem.getSpjFiles()) {
                spjFiles.put(file.getName(), file.getCode());
            }
            newProblem.setJudgeExtraFile(spjFiles.toJSONString());
        }
        // 特判或者交互模式
        if (problem.getJudgeMode() == 1 | problem.getJudgeMode() == 2) {
                newProblem.setSpjCode(problem.getSpjCode());
                newProblem.setSpjLanguage("C++");
        }
        // 将题目信息插入数据库
        try {
            problemMapper.insert(newProblem);
        } catch (Exception e) {
            log.atError().log(e.toString());
            throw new APIException(ProblemEnum.PROBLEM_CREATE_FAILED);
        }
        // 题目Tag
        if (ObjectUtils.isNotEmpty(problem.getTags()) && ObjectUtils.isNotEmpty(newProblem.getId())) {
            List<ProblemTag> problemTags = new ArrayList<>();
            for (Long tagId : problem.getTags()) {
                ProblemTag problemTag = ProblemTag.builder()
                        .problemId(newProblem.getId())
                        .labelId(tagId)
                        .build();
                problemTags.add(problemTag);
            }
            try {
                problemTagCacheService.saveBatch(problemTags);
            } catch (DuplicateKeyException e) {
                throw new APIException(LabelStatusEnum.LABEL_NAME_DUPLICATE, "标签已存在");
            }
        }
        String returnDisplayId;
        if (ObjectUtils.isNotEmpty(newProblem.getId())) {
            // 处理提交语言
            if (problem.getSelectedLanguages().isEmpty()) {
                throw new APIException(ProblemEnum.MUST_HAVE_ONE_LANGUAGE);
            }
            List<ProblemLanguage> languages = new ArrayList<>();
            for (Long languageId : problem.getSelectedLanguages()) {
                ProblemLanguage language = ProblemLanguage.builder()
                        .pid(newProblem.getId())
                        .lid(languageId)
                        .build();
                languages.add(language);
            }
            try {
                problemLanguageEntityMapper.saveBatch(languages);
            } catch (Exception e) {
                log.atError().log(e.toString());
                throw new APIException(ProblemEnum.LANGUAGE_SAVE_FAILED);
            }
            // 处理displayId
            if (ObjectUtils.isNotEmpty(problem.getDisplayId())) {
                newProblem.setDisplayId(problem.getDisplayId());
            } else {
                newProblem.setDisplayId("P" + newProblem.getId());
            }
            // 更新displayId
            LambdaUpdateWrapper<Problem> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Problem::getId, newProblem.getId())
                    .set(Problem::getDisplayId, newProblem.getDisplayId())
                    .set(Problem::getUpdateTime, new Date());
            problemMapper.update(null, updateWrapper);
            returnDisplayId = newProblem.getDisplayId();
        } else {
            log.atError().log("创建题目后获取题目ID失败");
            throw new APIException(ProblemEnum.PROBLEM_CREATE_FAILED);
        }
        // 处理SPJ或INTERACTIVE的本地存储
        if (problem.getJudgeMode() == 1 || problem.getJudgeMode() == 2) {
            CompileDTO compileDTO = CompileDTO.builder()
                    .code(newProblem.getSpjCode())
                    .type(newProblem.getJudgeMode())
                    .pid(newProblem.getId())
                    .build();
            compileService.compileCode(compileDTO);
        }
        String content = AuthUtils.getLoginUser().getNickname() + "创建了题目：" + newProblem.getId();
        operationLogService.simpleRecordOperation(OperationType.CREATE, "创建题目", newProblem.getId(), "problem",
                new Date(), content);

        return returnDisplayId;
    }

    @Override
    public AdminProblemVO getProblemById(Long id) {
        Long uid = AuthUtils.getLoginUserId();
        Problem problem = problemMapper.selectById(id);
        if (ObjectUtils.isEmpty(problem)) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        if (!AuthUtils.getLoginUserPerms().contains("problem:view:all") && !problem.getCreatedUser().equals(uid)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "您无权查看该题目具体信息");
        }
        // 获取题目Tags
        List<TagVO> tagVos = labelsMapper.getTagsByPid(id);
        return AdminProblemVO.builder()
                .id(problem.getId())
                .displayId(problem.getDisplayId())
                .judgeMode(problem.getJudgeMode())
                .title(problem.getTitle())
                .type(problem.getType())
                .timeLimit(problem.getTimeLimit())
                .memoryLimit(problem.getMemoryLimit())
                .stackLimit(problem.getStackLimit())
                .description(problem.getDescription())
                .input(problem.getInput())
                .isRemote(problem.getIsRemote())
                .output(problem.getOutput())
                .inputExamples(problem.getInputExamples())
                .outputExamples(problem.getOutputExamples())
                .source(problem.getSource())
                .difficulty(problem.getDifficulty())
                .hint(problem.getHint())
                .auth(problem.getAuth())
                .ioScore(problem.getIoScore())
                .codeShare(problem.getCodeShare())
                .spjCode(problem.getSpjCode())
                .spjLanguage(problem.getSpjLanguage())
                .userExtraFile(problem.getUserExtraFile())
                .judgeExtraFile(problem.getJudgeExtraFile())
                .judgeCaseMode(problem.getJudgeCaseMode())
                .isRemoveEndBlank(problem.getIsRemoveEndBlank())
                .openCaseResult(problem.getOpenCaseResult())
                .caseVersion(problem.getCaseVersion())
                .isUploadCase(problem.getIsUploadCase())
                .modifiedUser(problem.getModifiedUser())
                .isGroup(problem.getIsGroup())
                .gid(problem.getGid())
                .isFileIo(problem.getIsFileIo())
                .ioReadFileName(problem.getIoReadFileName())
                .ioWriteFileName(problem.getIoWriteFileName())
                .createdUser(problem.getCreatedUser())
                .createTime(problem.getCreateTime())
                .updateTime(problem.getUpdateTime())
                .tags(tagVos)
                .build();
    }

    @Override
    @Transactional
    public String updateProblem(Long id, AdminCreateProblemDTO problem) {
        // 查询数据库中是否存在该题目
        Long uid = AuthUtils.getLoginUserId();
        Problem existingProblem = problemMapper.selectById(id);
        if (existingProblem == null) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        if (!AuthUtils.getLoginUserPerms().contains("problem:view:all") && !existingProblem.getCreatedUser().equals(uid)) {
            throw new APIException(ProblemEnum.PROBLEM_ACCESS_DENIED, "您无权更新该题目");
        }
        // 更新题目信息
        existingProblem.setDisplayId(problem.getDisplayId());
        existingProblem.setTitle(problem.getTitle());
        existingProblem.setJudgeMode(problem.getJudgeMode() == 0 ? "default" : problem.getJudgeMode() == 1 ? "spj" : "interactive");
        existingProblem.setType(problem.getProblemType());
        existingProblem.setTimeLimit(problem.getTimeLimit());
        existingProblem.setMemoryLimit(problem.getMemoryLimit());
        existingProblem.setStackLimit(problem.getStackLimit());
        existingProblem.setDescription(problem.getProblemDesc());
        existingProblem.setInput(problem.getInputDesc());
        existingProblem.setOutput(problem.getOutputDesc());
        existingProblem.setDifficulty(problem.getSelectedDifficulty());
        existingProblem.setHint(problem.getHintDesc());
        existingProblem.setAuth(problem.getAuth());
        existingProblem.setCodeShare(problem.getShare());
        existingProblem.setOpenCaseResult(problem.getJudgeCaseStatus());
        existingProblem.setIsRemoveEndBlank(problem.getRemoveBlank());
        existingProblem.setModifiedUser(uid);
        existingProblem.setUpdateTime(new Date());

        // 处理输入输出样例
        JSONObject inputJson = new JSONObject();
        JSONObject outputJson = new JSONObject();
        int exampleCount = 0;
        for (AdminCreateProblemSampleDTO sample : problem.getSamples()) {
            inputJson.put(Integer.toString(exampleCount), sample.getInput());
            outputJson.put(Integer.toString(exampleCount), sample.getOutput());
            exampleCount++;
        }
        existingProblem.setInputExamples(inputJson.toJSONString());
        existingProblem.setOutputExamples(outputJson.toJSONString());

        // 处理 ACM/OI 模式
        if (problem.getProblemType() == 0) {
            existingProblem.setIoScore(100);
            existingProblem.setJudgeCaseMode(problem.getAcmJudgeCaseMode() == 1 ? Constants.JudgeCaseMode.ERGODIC_WITHOUT_ERROR.toString().toLowerCase() : Constants.JudgeCaseMode.DEFAULT.toString().toLowerCase());
        } else {
            int totalScore = 0;
            for (AdminCreateProblemSampleDTO sample : problem.getSamples()) {
                totalScore += sample.getScore();
            }
            existingProblem.setIoScore(totalScore);
            existingProblem.setJudgeCaseMode(problem.getOiJudgeCaseMode() == 0 ? Constants.JudgeCaseMode.DEFAULT.toString() : problem.getOiJudgeCaseMode() == 1 ? Constants.JudgeCaseMode.SUBTASK_LOWEST.toString() : Constants.JudgeCaseMode.SUBTASK_AVERAGE.toString());
        }

        // 处理用户文件
        if (problem.getUserJudgeFile()) {
            JSONObject userFiles = new JSONObject();
            for (AdminCreateProblemFileDTO file : problem.getUserFiles()) {
                userFiles.put(file.getName(), file.getCode());
            }
            existingProblem.setUserExtraFile(userFiles.toJSONString());
        } else {
            existingProblem.setUserExtraFile("");
        }

        // 处理特判文件
        if (problem.getSpjJudgeFile()) {
            JSONObject spjFiles = new JSONObject();
            for (AdminCreateProblemFileDTO file : problem.getSpjFiles()) {
                spjFiles.put(file.getName(), file.getCode());
            }
            existingProblem.setJudgeExtraFile(spjFiles.toJSONString());
        } else {
            existingProblem.setJudgeExtraFile("");
        }

        // 处理特判或交互模式
        if (problem.getJudgeMode() == 1 || problem.getJudgeMode() == 2) {
            existingProblem.setSpjCode(problem.getSpjCode());
            existingProblem.setSpjLanguage("C++");
        } else {
            existingProblem.setSpjCode("");
            existingProblem.setSpjLanguage("");
        }

        // 更新数据库中的题目信息
        try {
            problemMapper.updateById(existingProblem);
        } catch (DuplicateKeyException e) {
            throw new APIException(ProblemEnum.PROBLEM_ALREADY_EXIST, "展示ID已存在");
        } catch (Exception e) {
            log.atError().log(e.toString());
            throw new APIException(ProblemEnum.PROBLEM_UPDATE_FAILED);
        }
        if (problem.getTags() == null) {
            problem.setTags(new ArrayList<>());
        }
        // 处理标签
        List<Long> existTagIds = problemTagMapper.selectList(new LambdaQueryWrapper<ProblemTag>()
                        .eq(ProblemTag::getProblemId, id)
                        .select(ProblemTag::getLabelId))
                .stream()
                .map(ProblemTag::getLabelId)
                .toList();
        // 要删除的TagIds
        List<Long> tagIdsToDelete = existTagIds.stream()
                .filter(tagId -> !problem.getTags().contains(tagId))
                .toList();
        // 要添加的TagIds
        List<Long> tagIdsToAdd = problem.getTags().stream()
                .filter(tagId -> !existTagIds.contains(tagId))
                .toList();
        // 处理语言
        List<Long> existLanIds = problemLanguageEntityMapper.getBaseMapper().selectList(new LambdaQueryWrapper<ProblemLanguage>()
                        .eq(ProblemLanguage::getPid, id)
                        .select(ProblemLanguage::getLid))
                .stream()
                .map(ProblemLanguage::getLid)
                .toList();
        // 要删除的语言Ids
        List<Long> languageIdsToDelete = existLanIds.stream()
                .filter(lanId -> !problem.getSelectedLanguages().contains(lanId))
                .toList();
        // 要添加的语言Ids
        List<Long> languageIdsToAdd = problem.getSelectedLanguages().stream()
                .filter(lanId -> !existLanIds.contains(lanId))
                .toList();
        try {
            if (!tagIdsToDelete.isEmpty()) {
                problemTagMapper.delete(new LambdaQueryWrapper<ProblemTag>()
                        .eq(ProblemTag::getProblemId, id)
                        .in(ProblemTag::getLabelId, tagIdsToDelete));
            }
            if (!tagIdsToAdd.isEmpty()) {
                List<ProblemTag> problemTags = new ArrayList<>();
                for (Long tagId : tagIdsToAdd) {
                    ProblemTag problemTag = ProblemTag.builder()
                            .problemId(id)
                            .labelId(tagId)
                            .createTime(new Date())
                            .build();
                    problemTags.add(problemTag);
                }
                problemTagCacheService.saveBatch(problemTags);
            }
            if (!languageIdsToDelete.isEmpty()) {
                problemLanguageEntityMapper.getBaseMapper().delete(new LambdaQueryWrapper<ProblemLanguage>()
                        .eq(ProblemLanguage::getPid, id)
                        .in(ProblemLanguage::getLid, languageIdsToDelete));
            }
            if (!languageIdsToAdd.isEmpty()) {
                List<ProblemLanguage> languages = new ArrayList<>();
                for (Long languageId : languageIdsToAdd) {
                    ProblemLanguage language = ProblemLanguage.builder()
                            .pid(id)
                            .lid(languageId)
                            .createTime(new Date())
                            .updateTime(new Date())
                            .build();
                    languages.add(language);
                }
                problemLanguageEntityMapper.saveBatch(languages);
            }
        } catch (Exception e) {
            log.atError().log(e.toString());
            throw new APIException(ProblemEnum.LANGUAGE_SAVE_FAILED, e.getMessage());
        }
        problemRedisCacheManager.clearAllProblemCacheOnUpdate(id);
        String content = AuthUtils.getLoginUser().getNickname() + "更新了题目：" + existingProblem.getId();
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新题目", existingProblem.getId(), "problem",
                new Date(), content);
        return "更新成功";
    }


    @Override
    public List<Long> getProblemLanguages(Long id) {
        // 查询数据库中是否存在该题目
        List<ProblemLanguage> languages = problemLanguageEntityMapper.getBaseMapper().selectList(new LambdaQueryWrapper<ProblemLanguage>().eq(ProblemLanguage::getPid, id));
        List<Long> result = new ArrayList<>();
        for (ProblemLanguage language : languages) {
            result.add(language.getLid());
        }
        return result;
    }

    @Override
    public List<String> uploadImages(MultipartFile[] files) {
        List<String> paths = FileUtils.uploadFiles(FileConstants.PROBLEM_FILE_BASE_PATH, files);
        return paths.stream()
                .map(path -> "/api/p/problem/upload/" + path)
                .toList();
    }

    @Override
    public String updateProblemTags(UpdateProblemTagsDTO dto) {
        if (!problemMapper.exists(new LambdaQueryWrapper<Problem>().eq(Problem::getId, dto.getId()))) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND);
        }
        List<TagVO> problemTags = labelsMapper.getTagsByPid(dto.getId());
        List<Long> tagIds = problemTags.stream()
                .map(TagVO::getId)
                .toList();
        // 筛选出需要添加的tagIds
        List<Long> tagIdsToAdd = dto.getTagIds().stream()
                .filter(tagId -> !tagIds.contains(tagId))
                .toList();
        // 筛选出需要删除的tagIds
        List<Long> tagIdsToDelete = tagIds.stream()
                .filter(tagId -> !dto.getTagIds().contains(tagId))
                .toList();
        // 删除标签
        if (!tagIdsToDelete.isEmpty()) {
            problemTagMapper.delete(new LambdaQueryWrapper<ProblemTag>()
                    .eq(ProblemTag::getProblemId, dto.getId())
                    .in(ProblemTag::getLabelId, tagIdsToDelete));
        }
        // 添加标签
        if (!tagIdsToAdd.isEmpty()) {
            List<ProblemTag> problemTagsToAdd = new ArrayList<>();
            for (Long tagId : tagIdsToAdd) {
                ProblemTag problemTag = ProblemTag.builder()
                        .problemId(dto.getId())
                        .labelId(tagId)
                        .createTime(new Date())
                        .build();
                problemTagsToAdd.add(problemTag);
            }
            try {
                problemTagCacheService.saveBatch(problemTagsToAdd);
            } catch (DuplicateKeyException e) {
                throw new APIException(LabelStatusEnum.LABEL_NAME_DUPLICATE, "标签已存在");
            }
        }
        String content = AuthUtils.getLoginUser().getNickname() + "更新了题目：" + dto.getId() + "的标签";
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新题目标签", dto.getId(), "problem",
                new Date(), content);
        problemRedisCacheManager.clearProblemTagCache(dto.getId());
        problemRedisCacheManager.clearAllProblemCacheOnUpdate(dto.getId());
        problemRedisCacheManager.clearAllTagCache();
        return "更新成功";
    }

    @Override
    public List<ProblemAndTagVO> getAdminProblemAndTagVO(Integer offset, Boolean own, Integer auth, String content) {
        return problemMapper.getProblemsAndTags(offset, 20, AuthUtils.getLoginUserId(), own, auth, content);
    }
}

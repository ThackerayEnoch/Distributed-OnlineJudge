package com.doj.service.impl;

import cn.hutool.core.exceptions.UtilException;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.lang.Pair;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.doj.constant.FileConstants;
import com.doj.constant.OperationType;
import com.doj.domain.OperationLog;
import com.doj.domain.Problem;
import com.doj.domain.ProblemCase;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.exception.TryInternalException;
import com.doj.mapper.ProblemCaseMapper;
import com.doj.mapper.ProblemMapper;
import com.doj.pojo.dao.ProblemCacheService;
import com.doj.pojo.dao.ProblemCaseAdvancedMapper;
import com.doj.pojo.dto.AdminCreateAndUpdateTestcaseDTO;
import com.doj.pojo.dto.AdminTestcaseRenameDTO;
import com.doj.pojo.vo.AdminTestCaseInfoVO;
import com.doj.service.AdminTestCaseService;
import com.doj.service.OperationLogService;
import com.doj.service.manager.TestcaseRedisCacheManager;
import com.doj.util.AuthUtils;
import com.doj.util.FileUtils;
import com.doj.utils.TestcaseUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author ThackerayEnoch
 * @since 2025/2/10 19:10
 */
@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class AdminTestCaseServiceImpl implements AdminTestCaseService {

    private final ProblemCaseMapper problemCaseMapper;

    private final ProblemCaseAdvancedMapper problemCaseAdvancedMapper;

    private final ProblemCacheService problemCacheService;

    private final ProblemMapper problemMapper;

    private final OperationLogService operationLogService;

    private final TestcaseRedisCacheManager testcaseRedisCacheManager;

    @Override
    public List<ProblemCase> getTestcases(Long pid) {
        return problemCaseMapper.selectList(new LambdaQueryWrapper<ProblemCase>().eq(ProblemCase::getPid, pid));
    }

    @Override
    public AdminTestCaseInfoVO getTestcaseById(Long tid) {
        ProblemCase testcase = problemCaseMapper.selectById(tid);
        if (ObjectUtils.isEmpty(testcase)) {
            throw new APIException(ProblemEnum.TESTCASE_NOT_FOUND);
        }
        problemCacheService.adminProblemAccessCheck(testcase.getPid());
        String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                testcase.getPid() + "/";
        String input, output;
        try {
            input = FileUtil.readUtf8String(problemTestcaseFolder + testcase.getInput());
            output = FileUtil.readUtf8String(problemTestcaseFolder + testcase.getOutput());
        } catch (IORuntimeException e) {
            log.atError().log(e.getMessage());
            throw new APIException(ProblemEnum.TESTCASE_READ_FAILED);
        }
        return AdminTestCaseInfoVO.builder()
                .id(testcase.getId())
                .input(input)
                .output(output)
                .score(testcase.getScore())
                .subtask(testcase.getGroupNum())
                .build();
    }

    @Override
    public String uploadTestcase(Long id, String type, MultipartFile[] files) {
        if (!problemMapper.exists(new LambdaQueryWrapper<Problem>().eq(Problem::getId, id))) {
            throw new APIException(ProblemEnum.PROBLEM_NOT_FOUND, "题目不存在!");
        }
        String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                id + File.separator;
        // 检查文件列表是否为空
        if (files.length == 0) {
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "文件列表为空! 请检查文件列表!");
        }
        // 检查文件夹是否存在
        if (!FileUtil.exist(problemTestcaseFolder)) {
            try {
                FileUtil.mkdir(problemTestcaseFolder);
            } catch (IORuntimeException e) {
                log.atError().log(e.getMessage());
                throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "创建文件夹失败, 请联系管理员处理!");
            }
        }
        // 检查后缀格式是否正确
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            if (ObjectUtils.isEmpty(filename)) {
                throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "存在文件名为空! 请检查文件名!");
            }
            if ("zip".equals(type) && !filename.endsWith(".zip")) {
                throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "压缩文件格式错误! 请确保文件后缀为zip!");
            }
        }
        // 如果上传的是压缩包, 进行压缩包解压操作。
        List<String> savedFiles = new ArrayList<>();
        if ("zip".equals(type)) {
            final long MAX_UNZIP_SIZE = 512L * 1024 * 1024; // 解压后最大总大小：512MB
            final double MAX_COMPRESSION_RATIO = 400.0; // 最大允许压缩比：400:1
            long totalUncompressedSize = 0;

            for (MultipartFile file : files) {
                String filename = file.getOriginalFilename();
                if (ObjectUtils.isEmpty(filename)) {
                    throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "存在文件名为空! 请检查文件名!");
                }
                String zipFilePath = problemTestcaseFolder + filename;
                try {
                    // 保存压缩文件
                    FileUtil.writeFromStream(file.getInputStream(), zipFilePath);

                    File destDir = new File(problemTestcaseFolder);
                    if (!destDir.exists()) {
                        destDir.mkdirs();
                    }
                    String destCanonicalPath = destDir.getCanonicalPath() + File.separator;
                    long zipFileSize = new File(zipFilePath).length();
                    boolean hasExtractedFile = false;

                    // 使用 ZipFile 流式解压，实时校验压缩比与总大小
                    try (ZipFile zipFile = new ZipFile(zipFilePath, StandardCharsets.UTF_8)) {
                        Enumeration<? extends ZipEntry> entries = zipFile.entries();
                        byte[] buffer = new byte[8192];

                        while (entries.hasMoreElements()) {
                            ZipEntry entry = entries.nextElement();
                            String entryName = entry.getName();

                            // 检查是否存在子文件夹（目录条目或包含路径分隔符）
                            if (entry.isDirectory() || entryName.contains("/") || entryName.contains("\\")) {
                                throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED,
                                        "错误: ZIP 文件中包含子文件夹, 不符合要求!");
                            }

                            File outFile = new File(destDir, entryName);
                            // 防止 Zip Slip 路径穿越漏洞
                            if (!outFile.getCanonicalPath().startsWith(destCanonicalPath)) {
                                throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "解压文件失败! 存在非法文件路径!");
                            }

                            long entryCompressedSize = entry.getCompressedSize();
                            long entryUncompressedSize = 0;

                            // 写入前先登记路径，确保中途触发限制或异常时 rollbackFiles 能彻底清理
                            savedFiles.add(outFile.getAbsolutePath());
                            hasExtractedFile = true;

                            try (InputStream is = zipFile.getInputStream(entry);
                                    FileOutputStream fos = new FileOutputStream(outFile)) {
                                int len;
                                while ((len = is.read(buffer)) > 0) {
                                    entryUncompressedSize += len;
                                    totalUncompressedSize += len;

                                    // 1. 限制解压后总大小不超过 512MB
                                    if (totalUncompressedSize > MAX_UNZIP_SIZE) {
                                        throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED,
                                                "解压文件失败! 解压后总大小超过 512MB 限制!");
                                    }

                                    // 2. 限制压缩比不超过 400:1（优先按单条目压缩大小计算，缺失时按整个压缩包大小兜底）
                                    long baseCompressedSize = entryCompressedSize > 0 ? entryCompressedSize
                                            : zipFileSize;
                                    if (baseCompressedSize > 0 && (double) entryUncompressedSize
                                            / baseCompressedSize > MAX_COMPRESSION_RATIO) {
                                        throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED,
                                                "解压文件失败! 文件压缩比超过 400:1 限制!");
                                    }

                                    fos.write(buffer, 0, len);
                                }
                            }
                        }
                    } catch (ZipException | IllegalArgumentException e) {
                        throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "解压文件失败! 请检查压缩文件!");
                    }

                    // 判断是否解压出有效文件
                    if (!hasExtractedFile) {
                        throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "解压文件失败! 压缩包内无有效文件!");
                    }
                } catch (TryInternalException | IORuntimeException | IOException e) {
                    log.atError().log(e.getMessage());
                    // 出现异常回滚操作 删除所有已保存的文件
                    try {
                        FileUtils.rollbackFiles(savedFiles);
                    } catch (IORuntimeException e1) {
                        throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "出现IO异常文件回滚错误, 请联系管理员处理!");
                    }
                    if (e instanceof TryInternalException) {
                        throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, e.getMessage());
                    } else {
                        throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "出现IO异常上传失败, 请联系管理员处理!");
                    }
                } finally {
                    // 删除压缩包
                    FileUtil.del(zipFilePath);
                }
            }

            for (String savedFile : savedFiles) {
                if (savedFile.substring(savedFile.lastIndexOf("/") + 1).isEmpty()) {
                    throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "存在文件名为空! 请检查文件名!");
                }
            }
        }
        // 普通文件上传
        if ("normal".equals(type))

        {
            for (MultipartFile file : files) {
                if (ObjectUtils.isEmpty(file)) {
                    continue;
                }
                String filename = file.getOriginalFilename();
                String path = problemTestcaseFolder + filename;
                try {
                    FileUtil.writeFromStream(file.getInputStream(), path);
                    savedFiles.add(path);
                } catch (IORuntimeException | IOException e) {
                    log.atError().log(e.getMessage());
                    // 出现异常回滚操作 删除所有已保存的文件
                    try {
                        for (String savedFile : savedFiles) {
                            FileUtil.del(savedFile);
                        }
                    } catch (IORuntimeException e1) {
                        throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "出现IO异常文件回滚错误, 请联系管理员处理!");
                    }
                    throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "出现IO异常上传失败, 请联系管理员处理!");
                }
            }
        }
        // 构建为input/output组
        List<Pair<String, String>> transformedFiles = new ArrayList<>();
        Map<String, String> inputMap = new HashMap<>();
        Map<String, String> outputMap = new HashMap<>();

        // 正则匹配 "xxx数字字母混合.(in|out)"
        // Pattern pattern = Pattern.compile("(.+?[\\w\\d]+)\\.(in|out)$");
        Pattern pattern = Pattern.compile("([^\\\\/]+)\\.(in|out)$");

        for (String filePath : savedFiles) {
            String fileName = FileUtil.getName(filePath); // Hutool 获取文件名，跨平台
            Matcher matcher = pattern.matcher(fileName);
            if (matcher.find()) {
                String baseName = matcher.group(1);
                String fType = matcher.group(2);
                if ("in".equals(fType)) {
                    inputMap.put(baseName, fileName);
                } else {
                    outputMap.put(baseName, fileName);
                }
            } else {
                // 非合法文件名，删除或记录错误
                FileUtil.del(filePath);
            }
        }
        // 匹配输入输出
        for (String key : new HashSet<>(inputMap.keySet())) {
            if (outputMap.containsKey(key)) {
                transformedFiles.add(new Pair<>(inputMap.get(key), outputMap.get(key)));
            } else {
                // input 有但 output 没有 -> 删除 input 文件
                FileUtil.del(problemTestcaseFolder + inputMap.get(key));
            }
        }
        // 处理只存在 output 的文件
        for (String key : new HashSet<>(outputMap.keySet())) {
            if (!inputMap.containsKey(key)) {
                FileUtil.del(problemTestcaseFolder + outputMap.get(key));
            }
        }
        // 查询已有的测试点
        List<ProblemCase> existTestcases = new LambdaQueryChainWrapper<>(problemCaseMapper)
                .eq(ProblemCase::getPid, id)
                .list();
        // 3. 去除已在 DB 中存在的测试点，避免在遍历列表时直接修改集合
        Set<String> existingPairs = existTestcases.stream()
                .map(tc -> tc.getInput() + "||" + tc.getOutput())
                .collect(Collectors.toSet());

        List<Pair<String, String>> filtered = transformedFiles.stream()
                .filter(p -> !existingPairs.contains(p.getKey() + "||" + p.getValue()))
                .collect(Collectors.toList());

        transformedFiles = filtered;
        // 将剩余的测试点添加到待保存的测试点列表
        // 待保存的测试点
        List<ProblemCase> testcases = new ArrayList<>();
        for (Pair<String, String> transformedFile : transformedFiles) {
            ProblemCase testcase = ProblemCase.builder()
                    .pid(id)
                    .input(transformedFile.getKey())
                    .output(transformedFile.getValue())
                    .createTime(new Date())
                    .updateTime(new Date())
                    .score(0)
                    .groupNum(1)
                    .build();
            testcases.add(testcase);
        }
        // 批量保存到数据库
        try {
            if (!testcases.isEmpty()) {
                problemCaseAdvancedMapper.saveBatch(testcases);
            }
        } catch (Exception e) {
            log.atError().log(e.getMessage());
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "保存测试点失败, 请联系管理员处理!");
        }
        // 删除info
        if (!TestcaseUtils.deleteTestcaseInfoFile(id)) {
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "删除测试点info文件失败, 请联系管理员处理!");
        }
        testcaseRedisCacheManager.clearTestcaseInfoCache(id);
        // 记录操作日志
        String remark = "上传测试点, 题目ID: " + id + ", 上传方式: " + type + ", 上传文件数: " + files.length +
                ", 成功入库测试点数: " + testcases.size();
        String title = "上传测试点";
        String content = AuthUtils.getLoginUser().getNickname() + "上传测试点: " + id;
        OperationLog operationLog = OperationLog.builder()
                .type(OperationType.IMPORT)
                .name(title)
                .targetType("PROBLEM")
                .targetId(id)
                .operationTime(new Date())
                .remark(remark)
                .content(content)
                .build();
        operationLogService.recordOperation(operationLog);
        return "上传成功!";
    }

    @Override
    public String updateTestcase(Long tid, AdminCreateAndUpdateTestcaseDTO data) {
        ProblemCase testcase = problemCaseMapper.selectById(tid);
        if (ObjectUtils.isEmpty(testcase)) {
            throw new APIException(ProblemEnum.TESTCASE_NOT_FOUND);
        }
        String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                testcase.getPid() + File.separator;
        // 更新文件
        try {
            FileUtil.writeUtf8String(data.getInput(), problemTestcaseFolder + testcase.getInput());
            FileUtil.writeUtf8String(data.getOutput(), problemTestcaseFolder + testcase.getOutput());
        } catch (UtilException | IORuntimeException e) {
            log.atError().log(e.getMessage());
            throw new APIException(ProblemEnum.TESTCASE_UPDATE_FAILED, "保存测试点失败, 请联系管理员处理!");
        }
        // 删除info
        if (!TestcaseUtils.deleteTestcaseInfoFile(testcase.getPid())) {
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "删除测试点info文件失败, 请联系管理员处理!");
        }
        testcaseRedisCacheManager.clearTestcaseInfoCache(testcase.getPid());
        String content = "更新测试点, 题目ID: " + data.getPid() + ", 测试点ID: " + tid;
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新测试点", tid,
                "TESTCASE", new Date(), AuthUtils.getLoginUser().getNickname() + content);
        return "更新成功";
    }

    @Override
    public String createTestcase(AdminCreateAndUpdateTestcaseDTO data) {
        List<ProblemCase> existTestcases = new LambdaQueryChainWrapper<>(problemCaseMapper)
                .eq(ProblemCase::getPid, data.getPid())
                .list();
        Set<String> existNames = existTestcases.stream()
                .flatMap(tc -> Stream.of(tc.getInput(), tc.getOutput()))
                .filter(Objects::nonNull)
                .map(s -> s.replaceAll("\\.(in|out)$", ""))
                .collect(Collectors.toSet());
        // 生成测试点名字
        // 从 1 开始找到第一个未被占用的编号
        int num = 1;
        while (existNames.contains(String.valueOf(num))) {
            num++;
        }
        String inputName = num + ".in";
        String outputName = num + ".out";
        // 保存测试点
        String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                data.getPid() + "/";
        try {
            FileUtil.writeUtf8String(data.getInput(), problemTestcaseFolder + inputName);
            FileUtil.writeUtf8String(data.getOutput(), problemTestcaseFolder + outputName);
        } catch (UtilException | IORuntimeException e) {
            log.atError().log(e.getMessage());
            throw new APIException(ProblemEnum.TESTCASE_CREATE_FAILED, "保存测试点失败, 请联系管理员处理!");
        }

        ProblemCase testcase = ProblemCase.builder()
                .pid(data.getPid())
                .input(inputName)
                .output(outputName)
                .score(data.getScore())
                .groupNum(data.getSubtask())
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        try {
            problemCaseMapper.insert(testcase);
        } catch (DuplicateKeyException e) {
            throw new APIException(ProblemEnum.TESTCASE_CREATE_FAILED, "测试点已存在!");
        }
        // 删除info
        if (!TestcaseUtils.deleteTestcaseInfoFile(testcase.getPid())) {
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "删除测试点info文件失败, 请联系管理员处理!");
        }
        testcaseRedisCacheManager.clearTestcaseInfoCache(testcase.getPid());
        return "新建成功!";
    }

    @Override
    public String deleteTestcase(String ids) {
        List<Long> tids = Arrays.stream(ids.split(",")).map(Long::parseLong).toList();
        List<ProblemCase> testcases = problemCaseMapper.selectByIds(tids);
        Set<Long> pids = testcases.stream().map(ProblemCase::getPid).collect(Collectors.toSet());
        for (Long pid : pids) {
            problemCacheService.adminProblemAccessCheck(pid);
        }
        for (Long tid : tids) {
            ProblemCase testcase = testcases.stream().filter(t -> t.getId().equals(tid)).findFirst().orElse(null);
            if (ObjectUtils.isEmpty(testcase)) {
                throw new APIException(ProblemEnum.TESTCASE_NOT_FOUND, "测试点不存在!");
            }
            String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                    FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                    testcase.getPid() + "/";
            try {
                FileUtil.del(problemTestcaseFolder + testcase.getInput());
                FileUtil.del(problemTestcaseFolder + testcase.getOutput());
            } catch (IORuntimeException e) {
                log.atError().log(e.getMessage());
                throw new APIException(ProblemEnum.TESTCASE_DELETE_FAILED, "删除测试点失败, 请联系管理员处理!");
            }
        }
        problemCaseMapper.deleteByIds(tids);
        // 删除info
        if (!TestcaseUtils.deleteTestcaseInfoFile(testcases.get(0).getPid())) {
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "删除测试点info文件失败, 请联系管理员处理!");
        }
        testcaseRedisCacheManager.clearTestcaseInfoCache(testcases.get(0).getPid());
        String content = "删除测试点, 测试点ID: " + ids;
        operationLogService.simpleRecordOperation(OperationType.DELETE, "删除测试点", null,
                "TESTCASE", new Date(), AuthUtils.getLoginUser().getNickname() + content);
        return "删除成功";
    }

    @Override
    public String renameTestcase(AdminTestcaseRenameDTO data) {
        ProblemCase testcase = problemCaseMapper.selectById(data.getId());
        if (ObjectUtils.isEmpty(testcase)) {
            throw new APIException(ProblemEnum.TESTCASE_NOT_FOUND, "测试点不存在!");
        }
        String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                testcase.getPid() + "/";
        try {
            FileUtil.move(new File(problemTestcaseFolder + testcase.getInput()),
                    new File(problemTestcaseFolder + data.getName() + ".in"),
                    true);
            FileUtil.move(new File(problemTestcaseFolder + testcase.getOutput()),
                    new File(problemTestcaseFolder + data.getName() + ".out"),
                    true);
        } catch (IORuntimeException e) {
            log.atError().log(e.getMessage());
            throw new APIException(ProblemEnum.TESTCASE_RENAME_FAILED, "重命名测试点失败, 请联系管理员处理!");
        }
        // 更新数据库
        testcase.setInput(data.getName() + ".in");
        testcase.setOutput(data.getName() + ".out");
        testcase.setUpdateTime(new Date());
        problemCaseMapper.updateById(testcase);
        // 删除info
        if (!TestcaseUtils.deleteTestcaseInfoFile(testcase.getPid())) {
            throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "删除测试点info文件失败, 请联系管理员处理!");
        }
        testcaseRedisCacheManager.clearTestcaseInfoCache(testcase.getPid());
        return "重命名成功";
    }

}

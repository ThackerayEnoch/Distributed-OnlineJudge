package com.doj.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ZipUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.doj.constant.FileConstants;
import com.doj.domain.ProblemCase;
import com.doj.enums.impl.ProblemEnum;
import com.doj.exception.APIException;
import com.doj.exception.TryInternalException;
import com.doj.mapper.ProblemCaseMapper;
import com.doj.pojo.dao.ProblemCaseAdvancedMapper;
import com.doj.pojo.vo.AdminTestCaseInfoVO;
import com.doj.service.AdminTestCaseService;
import com.doj.util.FileUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.doj.util.FileUtils.containsSubdirectory;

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
        String problemTestcaseFolder = FileConstants.TESTCASE_FOLDER_PATH +
                                       FileConstants.PROBLEM_TESTCASE_FOLDER_PREFIX +
                                       id + "/";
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
            List<String> zipFiles = new ArrayList<>();
            for (MultipartFile file : files) {
                String filename = file.getOriginalFilename();
                if (ObjectUtils.isEmpty(filename)) {
                    throw new APIException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "存在文件名为空! 请检查文件名!");
                }
                String zipFilePath = problemTestcaseFolder + filename;
                try {
                    // 保存压缩文件
                    FileUtil.writeFromStream(file.getInputStream(), zipFilePath);
                    savedFiles.add(zipFilePath);

                    // 解压文件
                    File extractedFolder = ZipUtil.unzip(zipFilePath, problemTestcaseFolder);
                    // 判断是否解压成功
                    if (ObjectUtils.isEmpty(extractedFolder)) {
                        throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "解压文件失败! 请检查压缩文件!");
                    }
                    // 检查是否存在子文件夹
                    if (containsSubdirectory(extractedFolder)) {
                        throw new TryInternalException(ProblemEnum.TESTCASE_UPLOAD_FAILED, "错误: ZIP 文件中包含子文件夹, 不符合要求!");
                    }
                    // 获取解压后的文件列表
                    List<File> unzippedFiles = FileUtil.loopFiles(extractedFolder);
                    // 遍历解压后的文件列表
                    for (File unzippedFile : unzippedFiles) {
                        savedFiles.add(unzippedFile.getAbsolutePath());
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
        if ("normal".equals(type)) {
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

        // 正则匹配 "xxx数字.(in|out)"
        Pattern pattern = Pattern.compile("(.+?\\d+)\\.(in|out)$");

        for (String filePath : savedFiles) {
            Matcher matcher = pattern.matcher(filePath);
            if (matcher.find()) {
                // 提取 "xxx数字"
                String baseName = matcher.group(1);
                // in 或 out
                String fType = matcher.group(2);
                // 提取文件名（去除路径）
                String fileName = filePath.substring(filePath.lastIndexOf("/") + 1);
                if ("in".equals(fType)) {
                    inputMap.put(baseName, fileName);
                } else if ("out".equals(fType)) {
                    outputMap.put(baseName, fileName);
                }
            }
        }
        // 匹配输入输出
        for (String key : inputMap.keySet()) {
            if (outputMap.containsKey(key)) {
                transformedFiles.add(new Pair<>(inputMap.get(key), outputMap.get(key)));
            }
        }
        // 查询已有的测试点
        List<ProblemCase> existTestcases = new LambdaQueryChainWrapper<>(problemCaseMapper)
                .eq(ProblemCase::getPid, id)
                .list();
        // 遍历去除数据库中已存在的测试点
        for (ProblemCase existTestcase : existTestcases) {
            for (Pair<String, String> transformedFile : transformedFiles) {
                String input = transformedFile.getKey();
                String output = transformedFile.getValue();
                if (existTestcase.getInput().equals(input) && existTestcase.getOutput().equals(output)) {
                    transformedFiles.remove(transformedFile);
                    break;
                }
            }
        }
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
        return "上传成功!";
    }
}

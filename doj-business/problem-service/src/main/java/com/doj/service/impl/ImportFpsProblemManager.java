package com.doj.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.XmlUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.doj.constant.Constants;
import com.doj.constant.FileConstants;
import com.doj.constant.LanguageConstants;
import com.doj.constant.OperationType;
import com.doj.domain.Language;
import com.doj.domain.Problem;
import com.doj.enums.impl.CommonStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.ProblemMapper;
import com.doj.pojo.dao.LanguageMapperService;
import com.doj.pojo.dto.AdminCreateAndUpdateTestcaseDTO;
import com.doj.pojo.dto.AdminCreateProblemDTO;
import com.doj.pojo.dto.AdminCreateProblemSampleDTO;
import com.doj.pojo.vo.ProblemImportResultVO;
import com.doj.service.AdminProblemService;
import com.doj.service.AdminTagService;
import com.doj.service.AdminTestCaseService;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/9 14:57
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportFpsProblemManager {
    private final AdminProblemService adminProblemService;
    private final AdminTestCaseService adminTestCaseService;
    private final AdminTagService adminTagService;
    private final ProblemMapper problemMapper;
    private final LanguageMapperService languageMapperService;

    private final static List<String> TIME_UNITS = Arrays.asList("ms", "s");
    private final static List<String> MEMORY_UNITS = Arrays.asList("kb", "mb");
    private final OperationLogService operationLogService;

    /**
     * zip文件导入题目 仅超级管理员可操作
     *
     * @param file xml文件
     * @throws IOException  文件读写异常
     * @throws APIException 校验异常
     * @since 2025/8/9/17:24
     */
    public List<ProblemImportResultVO> importFPSProblem(MultipartFile file) throws APIException {
        String suffix = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        if (!"xml".toUpperCase().contains(suffix.toUpperCase())) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "请上传xml后缀格式的fps题目文件！");
        }
        // 获取当前登录的用户
        Long uid = AuthUtils.getLoginUserId();
        List<AdminCreateProblemDTO> problemDTOList = new ArrayList<>();
        try {
            List<Pair<AdminCreateProblemDTO, String>> pairs = parseFps(file.getInputStream(), uid);
            for (Pair<AdminCreateProblemDTO, String> pair : pairs) {
                problemDTOList.add(pair.getKey());
            }
        } catch (IOException e) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "读取xml文件失败，请检查文件格式是否正确！");
        }
        if (problemDTOList.isEmpty()) {
            throw new APIException(CommonStatusEnum.CREATED, "警告：未成功导入一道以上的题目，请检查文件格式是否正确！");
        } else {
            List<ProblemImportResultVO> resultVOList = new ArrayList<>();
            for (AdminCreateProblemDTO problemDto : problemDTOList) {
                resultVOList.add(importSingleProblem(problemDto));
            }
            String content = AuthUtils.getLoginUser().getNickname() + "导入了" + resultVOList.size() + "道FPS题目";
            operationLogService.simpleRecordOperation(OperationType.IMPORT, "导入FPS题目", null, null, new Date(), content);
            return resultVOList;
        }
    }

    /**
     * 导入单个题目，每个题目使用独立事务
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ProblemImportResultVO importSingleProblem(AdminCreateProblemDTO problemDto) {
        StringBuilder sb = new StringBuilder();
        boolean success = false;

        try {
            String displayId = adminProblemService.createProblem(problemDto);
            Problem problem = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                    .eq(Problem::getDisplayId, displayId)
                    .select(Problem::getId));
            if (problem == null) {
                sb.append("不应存在的题目创建异常，请联系管理员处理！");
            } else {
                // 保存测试样例
                for (AdminCreateAndUpdateTestcaseDTO dto : problemDto.getProblemCases()) {
                    dto.setPid(problem.getId());
                    adminTestCaseService.createTestcase(dto);
                }
                success = true;
                sb.append("题目导入成功");
            }
        } catch (APIException e) {
            sb.append(e.getMessage());
            log.warn("导入题目失败: {}, 错误: {}", problemDto.getTitle(), e.getMessage());
        } catch (Exception e) {
            sb.append("系统异常: ").append(e.getMessage());
            log.error("导入题目异常: {}", problemDto.getTitle(), e);
        }

        return ProblemImportResultVO.builder()
                .title(problemDto.getTitle())
                .result(success)
                .message(sb.toString())
                .build();
    }

    private List<Pair<AdminCreateProblemDTO, String>> parseFps(InputStream inputStream, Long uid) throws APIException {

        Document document = null;
        try {
            DocumentBuilderFactory documentBuilderFactory = XmlUtil.createDocumentBuilderFactory();
            documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
            document = documentBuilder.parse(inputStream);
        } catch (ParserConfigurationException e) {
            log.error("build  DocumentBuilder error:", e);
        } catch (IOException e) {
            log.error("read xml file error:", e);
        } catch (SAXException e) {
            log.error("parse xml file error:", e);
        }
        if (document == null) {
            throw new APIException(CommonStatusEnum.BAD_REQUEST, "读取xml失败，请检查FPS文件格式是否准确！");
        }

        Element rootElement = XmlUtil.getRootElement(document);
        String version = rootElement.getAttribute("version");

        List<Pair<AdminCreateProblemDTO, String>> problemDTOList = new ArrayList<>();
        for (Element item : XmlUtil.getElements(rootElement, "item")) {
            StringBuilder sb = new StringBuilder();
            AdminCreateProblemDTO problem = AdminCreateProblemDTO.builder()
                    .problemType(0)
                    .selectedDifficulty(1)
                    .judgeCaseStatus(true)
                    .acmJudgeCaseMode(1)
                    .removeBlank(true)
                    .userJudgeFile(false)
                    .spjJudgeFile(false)
                    .problemType(0)
                    .stackLimit(128)
                    .share(false)
                    .auth(1)
                    .build();
            Element title = XmlUtil.getElement(item, "title");
            // 标题
            problem.setTitle(title.getTextContent());

            HashMap<String, String> srcMapUrl = new HashMap<>();
            List<Element> images = XmlUtil.getElements(item, "img");
            for (Element img : images) {
                Element srcElement = XmlUtil.getElement(img, "src");
                if (srcElement == null) {
                    continue;
                }
                String src = srcElement.getTextContent();
                String base64 = XmlUtil.getElement(img, "base64").getTextContent();
                String[] split = src.split("\\.");

                byte[] decode = Base64.getDecoder().decode(base64);
                String fileName = IdUtil.fastSimpleUUID() + "." + split[split.length - 1];

                FileUtil.writeBytes(decode, FileConstants.BASE_FOLDER_PATH + FileConstants.PROBLEM_FILE_BASE_PATH + File.separator + fileName);
                srcMapUrl.put(src, FileConstants.PROBLEM_IMAGE_PREFIX_URL + "/" + fileName);
            }

            Element descriptionElement = XmlUtil.getElement(item, "description");
            String description = descriptionElement.getTextContent();
            for (Map.Entry<String, String> entry : srcMapUrl.entrySet()) {
                description = description.replaceAll(entry.getKey(), entry.getValue());
            }
            // 题目描述
            problem.setProblemDesc(description);

            Element inputElement = XmlUtil.getElement(item, "input");
            String input = inputElement.getTextContent();
            for (Map.Entry<String, String> entry : srcMapUrl.entrySet()) {
                input = input.replaceAll(entry.getKey(), entry.getValue());
            }
            // 输入描述
            problem.setInputDesc(input);

            Element outputElement = XmlUtil.getElement(item, "output");
            String output = outputElement.getTextContent();
            for (Map.Entry<String, String> entry : srcMapUrl.entrySet()) {
                output = output.replaceAll(entry.getKey(), entry.getValue());
            }
            // 输出描述
            problem.setOutputDesc(output);

            // 提示
            Element hintElement = XmlUtil.getElement(item, "hint");
            String hint = hintElement.getTextContent();
            for (Map.Entry<String, String> entry : srcMapUrl.entrySet()) {
                hint = hint.replaceAll(entry.getKey(), entry.getValue());
            }
            problem.setHintDesc(hint);

            // ms
            Integer timeLimit = getTimeLimit(version, item);
            problem.setTimeLimit(timeLimit);

            // mb
            Integer memoryLimit = getMemoryLimit(version, item);
            problem.setMemoryLimit(memoryLimit);

            // 题面用例
            List<Element> sampleInputs = XmlUtil.getElements(item, "sample_input");
            List<Element> sampleOutputs = XmlUtil.getElements(item, "sample_output");

            // 构建输入样例JSON
            List<AdminCreateProblemSampleDTO> samples = new ArrayList<>();
            for (int i = 0; i < Math.min(sampleInputs.size(), sampleOutputs.size()); i++) {
                AdminCreateProblemSampleDTO sample = AdminCreateProblemSampleDTO.builder()
                        .input(sampleInputs.get(i).getTextContent())
                        .output(sampleOutputs.get(i).getTextContent())
                        .score(100)
                        .subtask(0)
                        .build();
                samples.add(sample);
            }
            // 设置到problem对象中
            problem.setSamples(samples);


            QueryWrapper<Language> languageQueryWrapper = new QueryWrapper<>();
            languageQueryWrapper.eq("oj", "ME");
            List<Language> languageList = languageMapperService.list(languageQueryWrapper);
            // 去除不在支持列表的语言
            languageList.removeIf(language -> !LanguageConstants.getLocalLanguages().contains(language.getName()));
            HashMap<String, Long> languageMap = new HashMap<>();
            for (Language language : languageList) {
                languageMap.put(language.getName(), language.getId());
            }

            problem.setSelectedLanguages(languageMap.values().stream()
                    .filter(Objects::nonNull)
                    .toList());
            // spj
            Element spjNode = XmlUtil.getElement(item, "spj");
            if (spjNode != null) {
                String spjLanguage = spjNode.getAttribute("language");
                String spjCode = spjNode.getTextContent();
                if (("C".equals(spjLanguage) || "C++".equals(spjLanguage)) && !spjCode.isEmpty()) {
                    problem.setSpjLanguage(spjLanguage)
                            .setSpjCode(spjCode)
                            .setJudgeMode(1);
                }
            }
            // 题目评测数据
            List<Element> testInputs = XmlUtil.getElements(item, "test_input");
            List<Element> testOutputs = XmlUtil.getElements(item, "test_output");
            List<AdminCreateAndUpdateTestcaseDTO> problemCases = new ArrayList<>();
            for (int i = 0; i < Math.min(testInputs.size(), testOutputs.size()); i++) {
                AdminCreateAndUpdateTestcaseDTO problemCase = AdminCreateAndUpdateTestcaseDTO.builder()
                        .input(testInputs.get(i).getTextContent())
                        .output(testOutputs.get(i).getTextContent())
                        .score(100)
                        .subtask(0)
                        .build();
                problemCases.add(problemCase);
            }
            if (problemCases.isEmpty()) {
                sb.append("警告：未成功导入测试用例，请检查xml文件或进入题目测试点管理���导入测试点压缩包！");
            }
            problem.setProblemCases(problemCases);
            // Source -> Tag
            Element sourceElement = XmlUtil.getElement(item, "source");
            String source = sourceElement.getTextContent();
            if (source != null && !source.isEmpty()) {
                // 尝试将source转换为标签
                List<Long> tagIds = adminTagService.importConvertTags(List.of(source.split(" ")));
                if (!tagIds.isEmpty()) {
                    problem.setTags(tagIds);
                }
            }
            String mode = Constants.JudgeMode.DEFAULT.getMode();
            if (problem.getSpjLanguage() != null) {
                mode = Constants.JudgeMode.SPJ.getMode();
            }
            problem.setJudgeMode(Objects.equals(mode, Constants.JudgeMode.SPJ.getMode()) ? 1 : 0);
            Pair<AdminCreateProblemDTO, String> pair = new Pair<>(problem, sb.toString());
            problemDTOList.add(pair);
        }
        return problemDTOList;
    }


    private Integer getTimeLimit(String version, Element item) {
        Element timeLimitNode = XmlUtil.getElement(item, "time_limit");
        String timeUnit = timeLimitNode.getAttribute("unit");
        String timeLimit = timeLimitNode.getTextContent();
        int index = TIME_UNITS.indexOf(timeUnit.toLowerCase());
        if ("1.1".equals(version)) {
            if (index == -1) {
                index = 1;
            }
            return Integer.parseInt(timeLimit) * (int) Math.pow(1000, index);
        } else {
            if (index == -1) {
                throw new RuntimeException("Invalid time limit unit:" + timeUnit);
            }
            double tmp = (Double.parseDouble(timeLimit) * Math.pow(1000, index));
            return (int) tmp;
        }
    }

    private Integer getMemoryLimit(String version, Element item) {
        Element memoryLimitNode = XmlUtil.getElement(item, "memory_limit");
        String memoryUnit = memoryLimitNode.getAttribute("unit");
        String memoryLimit = memoryLimitNode.getTextContent();
        int index;
        index = MEMORY_UNITS.indexOf(memoryUnit.toLowerCase());
        if ("1.1".equals(version)) {
            index = 1;
        }
        if (index == -1) {
            throw new RuntimeException("Invalid memory limit unit:" + memoryUnit);
        }
        return Integer.parseInt(memoryLimit) * (int) Math.pow(1000, index - 1);
    }
}

package com.doj.pojo.dto;

import com.doj.domain.ProblemCase;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 创建题目DTO
 * @author ThackerayEnoch
 * @since 2025/2/9 14:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AdminCreateProblemDTO {
    private String displayId;
    @NotBlank(message = "标题不能为空")
    private String title;
    @NotNull(message = "时间限制不能为空")
    @Min(value = 1, message = "时间限制必须大于等于1")
    private Integer timeLimit;
    @NotNull(message = "内存限制不能为空")
    @Min(value = 1, message = "内存限制必须大于等于1")
    private Integer memoryLimit;
    @NotNull(message = "栈限制不能为空")
    @Min(value = 1, message = "栈限制必须大于等于1")
    private Integer stackLimit;
    @NotEmpty(message = "题目描述不能为空")
    private String problemDesc;
    @NotEmpty(message = "输入描述不能为空")
    private String inputDesc;
    @NotEmpty(message = "输出描述不能为空")
    private String outputDesc;
    private String hintDesc;
    @NotNull(message = "题目类型不能为空")
    private Integer problemType;
    @NotNull(message = "题目难度不能为空")
    private Integer selectedDifficulty;
    @NotNull(message = "必须选择是否情况")
    private Integer auth;
    @NotNull(message = "必须选择是否可分享源代码")
    private Boolean share;
    @NotEmpty(message = "必须选择至少一种语言")
    private List<Long> selectedLanguages;
    private List<AdminCreateProblemSampleDTO> samples;
    private String spjCode;
    private String spjLanguage;
    private Boolean userJudgeFile;
    private Boolean spjJudgeFile;
    private List<AdminCreateProblemFileDTO> userFiles;
    private List<AdminCreateProblemFileDTO> spjFiles;
    @NotNull(message = "必须选择判题模式")
    private Integer judgeMode;
    private Integer acmJudgeCaseMode;
    private Integer oiJudgeCaseMode;
    @NotNull(message = "必须选择是否去除末尾空格")
    private Boolean removeBlank;
    @NotNull(message = "必须选择是否允许查看测评点判题信息")
    private Boolean judgeCaseStatus;
    private List<Long> tags;
    // 测试样例
    private List<AdminCreateAndUpdateTestcaseDTO> problemCases;
}

package com.doj.pojo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

/**
 * 提交题目数据传输类
 * @author ThackerayEnoch
 * @since 2025/1/12 18:39
 **/
@Data
@Accessors(chain = true)
public class SubmitJudgeDTO {
    @NotNull(message = "题目id不能为空")
    @Min(value = 1000,message = "题目id不能小于1000")
    @Max(value = 999999,message = "题目id过大")
    private Long pid;

    @NotBlank(message = "代码语言选择不能为空")
    @Length(max = 20, message = "代码语言选择过长")
    private String language;

    @NotBlank(message = "提交的代码不能为空")
    @Length(max = 65536, message = "提交的代码过长")
    private String code;

    @NotNull(message = "提交的比赛id所属不能为空，若并非比赛提交，请设置为0")
    @Min(value = 0,message = "比赛id不能小于0")
    private Long cid;

    private Long tid;

    private Long gid;

    private Boolean isRemote;

}
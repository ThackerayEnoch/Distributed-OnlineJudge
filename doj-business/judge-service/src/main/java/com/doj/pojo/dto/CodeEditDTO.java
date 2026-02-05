package com.doj.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 代码编辑数据传输类
 * @author ThackerayEnoch
 * @since 2026/2/5
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class CodeEditDTO {
    /**
     * 提交id
     */
    private Long submitId;
    
    /**
     * 题目id
     */
    private Long pid;
    
    /**
     * 代码语言
     */
    private String language;
    
    /**
     * 代码内容
     */
    private String code;
    
    /**
     * 判题状态
     */
    private Integer status;
    
    /**
     * 提交时间
     */
    private String submitTime;
}

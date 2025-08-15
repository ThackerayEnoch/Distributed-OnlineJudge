package com.doj.domain;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class Language {
    /**
    * 主键
    */
    private Long id;

    /**
    * 语言类型
    */
    private String contentType;

    private String description;

    /**
    * 语言名字
    */
    private String name;

    /**
    * 编译指令
    */
    private String compileCommand;

    /**
    * 模板
    */
    private String template;

    /**
    * 语言默认代码模板
    */
    private String codeTemplate;

    /**
    * 是否可作为特殊判题的一种语言
    */
    private Boolean isSpj;

    /**
    * 该语言属于哪个oj，自身oj用ME
    */
    private String oj;

    /**
    * 语言排序
    */
    private Integer seq;

    private Date gmtCreate;

    private Date gmtModified;
}
package com.doj.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Labels {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
    * 标签名
    */
    private String name;

    /**
    * 16进制颜色
    */
    private String color;

    /**
    * 描述
    */
    private String description;
}
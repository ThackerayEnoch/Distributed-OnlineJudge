package com.doj.pojo.bo;

import lombok.Data;

import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 19:29
 */
@Data
public class ContestEndBO {
    private Long id;
    private String title;
    private Date endTime;
}

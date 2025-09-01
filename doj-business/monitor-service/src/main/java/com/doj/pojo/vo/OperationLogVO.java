package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/9/1 09:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogVO {
    Long id;
    String title;
    String type;
    Date time;
}

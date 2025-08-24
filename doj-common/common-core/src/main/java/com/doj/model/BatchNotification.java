package com.doj.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 20:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchNotification {
    String subject;
    String content;
    Long receiver;
}

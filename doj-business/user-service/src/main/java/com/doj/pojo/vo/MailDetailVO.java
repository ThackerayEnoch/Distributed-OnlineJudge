package com.doj.pojo.vo;

import com.doj.pojo.bo.MailBO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/24 14:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MailDetailVO implements Serializable {
    private Boolean isNotification;
    private MailBO parentMail;
    private List<MailBO> childMails;
}

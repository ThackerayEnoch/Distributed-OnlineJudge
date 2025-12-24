package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/20 12:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoteJudgeAccountVO  implements Serializable {
     private Long id;
    private String oj;
    private String username;
    private String password;
    private Boolean status;
    private Boolean isValid;
    private Boolean isPrivate;
    private String creator;
    private Date createTime;
}

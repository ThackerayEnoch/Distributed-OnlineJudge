package com.doj.pojo.dto;

import com.doj.pojo.domain.Judge;
import com.doj.pojo.domain.RemoteJudgeAccount;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * 与判题机交互的DTO
 * @author ThackerayEnoch
 * @since 2025/1/12 18:40
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToJudgeDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 999L;

    /**
     *  判题数据实体类
     */
    private Judge judge;

    /**
     *  调用评测验证的token
     */
    private String token;

    /**
     *  远程判题不为空，hoj判题为null，例如HDU-1000
     */
    private String remoteJudgeProblem;

    /**
     *  是否为远程判题重判，仅限于已有远程OJ的提交id的重判
     */
    private Boolean isHasSubmitIdRemoteReJudge;


    /**
     *  远程判题所用账号
     */
    private String username;

    /**
     *  远程判题所用密码
     */
    private String password;

    /**
     *  调用判题机的ip
     */
    private String judgeServerIp;

    /**
     *  调用判题机的port
     */
    private Integer judgeServerPort;

    /**
     * VJ判題辅助选择判题机序号使用
     */
    private Integer index;
    private Integer size;

}
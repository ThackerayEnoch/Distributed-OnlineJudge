package com.doj.strategy;

import com.doj.pojo.bo.RemoteProblemInfoBO;

/**
 * @author ThackerayEnoch
 * @since 2025/8/14 22:41
 **/
public abstract class ProblemStrategy {
    public abstract RemoteProblemInfoBO getProblemInfo(String problemId,Long uid) throws Exception;

    public RemoteProblemInfoBO getProblemInfoByLogin(String problemId, String username, String password) throws Exception {
        return null;
    }
}

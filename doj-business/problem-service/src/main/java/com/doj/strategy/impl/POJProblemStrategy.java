package com.doj.strategy.impl;

import cn.hutool.core.util.ReUtil;
import com.alibaba.fastjson2.JSONObject;
import com.doj.constant.ProblemConstants;
import com.doj.constant.ProblemSourceConstants;
import com.doj.constant.RemoteOJConstants;
import com.doj.strategy.ProblemStrategy;
import com.doj.util.JsoupUtils;
import org.jsoup.Connection;
import org.jsoup.nodes.Document;
import org.springframework.util.Assert;
import com.doj.domain.Problem;
import com.doj.pojo.bo.RemoteProblemInfoBO;

import java.util.Arrays;
import java.util.Date;

/**
 * @Author: Himit_ZH
 * @Date: 2021/6/24 23:27
 * @Description:
 */
public class POJProblemStrategy extends ProblemStrategy {

    public static final String JUDGE_NAME = "POJ";
    public static final String HOST = "http://poj.org";
    public static final String PROBLEM_URL = "/problem?id=%s";

    @Override
    public RemoteProblemInfoBO getProblemInfo(String problemId, Long uid) throws Exception {

        // 验证题号是否符合规范
        Assert.isTrue(problemId.matches("[1-9]\\d*"), "POJ题号格式错误！");
        Problem info = new Problem();
        String url = HOST + String.format(PROBLEM_URL, problemId);
        Connection connection = JsoupUtils.getConnectionFromUrl(url, null, null);
        Document document = JsoupUtils.getDocument(connection, null);
        String html = document.html();
        html = html.replaceAll("<br>", "\n");
        info.setDisplayId(JUDGE_NAME + "-" + problemId);
        info.setTitle(ReUtil.get("<title>\\d{3,} -- ([\\s\\S]*?)</title>", html, 1).trim());
        info.setTimeLimit(Integer.parseInt(ReUtil.get("<b>Time Limit:</b> (\\d{3,})MS</td>", html, 1)));
        info.setMemoryLimit(Integer.parseInt(ReUtil.get("<b>Memory Limit:</b> (\\d{2,})K</td>", html, 1)) / 1024);
        info.setDescription(ReUtil.get("<p class=\"pst\">Description</p><div class=.*?>([\\s\\S]*?)</div><p class=\"pst\">", html, 1)
                .replaceAll("src=\"[../]*", "src=\"" + HOST + "/"));

        info.setInput(ReUtil.get("<p class=\"pst\">Input</p><div class=.*?>([\\s\\S]*?)</div><p class=\"pst\">", html, 1));
        info.setOutput(ReUtil.get("<p class=\"pst\">Output</p><div class=.*?>([\\s\\S]*?)</div><p class=\"pst\">", html, 1));
        // new
        JSONObject inputJson = new JSONObject();
        JSONObject outputJson = new JSONObject();
        inputJson.put("0", ReUtil.get(">Sample Input</p><pre class=.*?>([\\s\\S]*?)</pre><p class=\"pst\">", html, 1));
        outputJson.put("0", ReUtil.get(">Sample Output</p><pre class=.*?>([\\s\\S]*?)</pre><p class=\"pst\">", html, 1));
        info.setInputExamples(inputJson.toJSONString());
        info.setOutputExamples(outputJson.toJSONString());
        info.setHint(ReUtil.get("<p class=.*?>Hint</p><div class=.*?>([\\s\\S]*?)</div><p class=\"pst\">", html, 1));
        info.setIsRemote(true);
        info.setSource(ProblemSourceConstants.POJ);
        info.setType(ProblemConstants.PROBLEM_TYPE_ACM)
                .setAuth(ProblemConstants.PROBLEM_AUTH_PUBLIC)
                .setJudgeMode(ProblemConstants.PROBLEM_JUDGE_MODE_DEFAULT)
                .setJudgeCaseMode(ProblemConstants.PROBLEM_JUDGE_CASE_MODE_ERGODIC_WITHOUT_ERROR)
                .setCreatedUser(uid)
                .setModifiedUser(uid)
                .setOpenCaseResult(false)
                .setIsRemoveEndBlank(false)
                .setIsGroup(false)
                .setIsRemote(true)
                .setCreateTime(new Date())
                .setUpdateTime(new Date())
                .setDifficulty(1);
        return new RemoteProblemInfoBO()
                .setProblem(info)
                .setTagList(Arrays.asList("POJ", "远程判题"))
                .setRemoteOJ(RemoteOJConstants.POJ);
    }
}
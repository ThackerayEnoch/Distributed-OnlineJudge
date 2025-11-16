package com.doj.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.doj.enums.impl.JudgeStatusEnum;
import com.doj.exception.APIException;
import com.doj.pojo.dto.CompileDTO;
import com.doj.service.CompileService;
import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;


import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * @author ThackerayEnoch
 * @since 2025/11/16 17:48
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CompileServiceImpl implements CompileService {

    // 注入 Nacos NamingService，用于解析判题机实例地址（参考 MetricsServiceImpl）
    private final NamingService namingService;

    // 调用判题机的凭证常量（参考 JudgeServer 的 application.properties）
    private static final String JUDGE_TOKEN = "sfTodFZHPuBIoRCCySXHXQ==";

    // 判题机编译接口常量
    private static final String COMPILE_SPJ_PATH = "/compile-spj";
    private static final String COMPILE_INTERACTIVE_PATH = "/compile-interactive";

    private final WebClient webClient = WebClient.builder()
            .clientConnector(new ReactorClientHttpConnector(HttpClient.create()
                    .responseTimeout(Duration.ofSeconds(10))
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)))
            .build();

    @Override
    public String compileCode(CompileDTO compileDTO) {
        // generate a per-request id to correlate logs
        String reqId = UUID.randomUUID().toString();
        MDC.put("reqId", reqId);
        long overallStart = System.nanoTime();

        try {
            if (compileDTO == null || compileDTO.getCode() == null || compileDTO.getType() == null) {
                return "请求体为空或参数不完整";
            }

            String path;
            if ("spj".equalsIgnoreCase(compileDTO.getType())) {
                path = COMPILE_SPJ_PATH;
            } else if ("interactive".equalsIgnoreCase(compileDTO.getType())) {
                path = COMPILE_INTERACTIVE_PATH;
            } else {
                return "不支持的编译类型: " + compileDTO.getType();
            }

            try {
                // 构造请求体
                HashMap<String, Object> body = new HashMap<>();
                body.put("code", compileDTO.getCode());
                body.put("pid", compileDTO.getPid());
                body.put("language", "C++");
                body.put("token", JUDGE_TOKEN);

                // Resolve judge server base and time the operation
                long resolveStart = System.nanoTime();
                String base = resolveJudgeServerBase(reqId);
                long resolveMs = (System.nanoTime() - resolveStart) / 1_000_000;
                log.info("[{}] resolveJudgeServerBase finished in {} ms, base={}", reqId, resolveMs, base);

                if (base == null) {
                    log.error("[{}] 无法从 Nacos 获取可用的判题机实例，请检查 judge-server 服务是否注册", reqId);
                    return "无法从 Nacos 获取可用的判题机实例，请检查 judge-server 服务是否注册";
                }

                String url = base + path;
                log.info("[{}] will POST to {}", reqId, url);

                long httpStart = System.nanoTime();
                String responseStr = webClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(JSON.toJSONString(body))
                        .retrieve()
                        .bodyToMono(String.class)
                        .block(Duration.ofSeconds(10));
                long httpMs = (System.nanoTime() - httpStart) / 1_000_000;

                if (responseStr == null) {
                    log.warn("[{}] 调用判题机无返回，可能超时或不可达, httpDuration={}ms", reqId, httpMs);
                    return "调用判题机无返回，可能超时或不可达";
                }

                log.info("[{}] HTTP call completed in {} ms, responseLen={}", reqId, httpMs, responseStr.length());

                // 解析 CommonResult JSON，判断 status 字段
                JSONObject resp = JSONObject.parseObject(responseStr);
                Integer status = resp.getInteger("status");
                String msg = resp.getString("msg");

                long overallMs = (System.nanoTime() - overallStart) / 1_000_000;
                log.info("[{}] compileCode total duration: {} ms; status={}", reqId, overallMs, status);

                if (status != null && status.equals(200)) {
                    return "编译成功: " + (msg == null ? "OK" : msg);
                } else {
                    throw new Exception("编译失败: " + (msg == null ? responseStr : msg));
                }

            } catch (Exception e) {
                log.error("[{}] 调用判题机编译失败: {}", reqId, e.getMessage(), e);
                throw new APIException(JudgeStatusEnum.SPJ_COMPILE_FAILED,"调用判题机编译时发生异常,"+e.getMessage());
            }

        } finally {
            // Ensure we always clear MDC
            MDC.remove("reqId");
        }
    }

    // 从 Nacos NamingService 中解析 judge-server 的可用实例并返回 base URL，格式如 http://ip:port
    // (removed the unused no-arg overload to avoid analyzer warning)

    // New overloaded method that accepts reqId for better logging
    private String resolveJudgeServerBase(String reqId) {
        long start = System.nanoTime();
        try {
            List<Instance> instances = namingService.getAllInstances("judge-server");
            long fetchMs = (System.nanoTime() - start) / 1_000_000;
            log.debug("[{}] namingService.getAllInstances returned {} instances in {} ms", reqId, instances == null ? 0 : instances.size(), fetchMs);
            if (instances != null && !instances.isEmpty()) {
                // 首先过滤出健康实例
                List<Instance> healthy = instances.stream().filter(Instance::isHealthy).toList();
                Instance inst;
                if (!healthy.isEmpty()) {
                    int idx = (int) (Math.random() * healthy.size());
                    inst = healthy.get(idx);
                    log.debug("[{}] selected healthy instance index={} ip={} port={}", reqId, idx, inst.getIp(), inst.getPort());
                } else {
                    int idx = (int) (Math.random() * instances.size());
                    inst = instances.get(idx);
                    log.debug("[{}] no healthy instances, selected instance index={} ip={} port={}", reqId, idx, inst.getIp(), inst.getPort());
                }
                if (inst.getIp() != null && inst.getPort() > 0) {
                    String base = "http://" + inst.getIp() + ":" + inst.getPort();
                    long totalMs = (System.nanoTime() - start) / 1_000_000;
                    log.info("[{}] resolveJudgeServerBase picked {} in {} ms", reqId, base, totalMs);
                    return base;
                }
            }
        } catch (Exception e) {
            log.error("[{}] 从 Nacos 获取 judge-server 实例失败: {}", reqId, e.getMessage(), e);
        }
        return null;
    }

}

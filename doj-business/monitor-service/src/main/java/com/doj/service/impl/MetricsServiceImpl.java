package com.doj.service.impl;

import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.doj.domain.OperationLog;
import com.doj.mapper.*;
import reactor.netty.http.client.HttpClient;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.doj.domain.Judge;
import com.doj.domain.LogDbMetrics;
import com.doj.domain.LogError;
import com.doj.pojo.bo.JudgeLanguageMetricsBO;
import com.doj.pojo.vo.*;
import com.doj.service.MetricsService;
import com.doj.service.RabbitMQService;
import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.alibaba.fastjson2.JSON;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * @author ThackerayEnoch
 * @since 2025/2/27 22:20
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MetricsServiceImpl implements MetricsService {

    private final LogDbMetricsMapper databaseMapper;
    private final DiscoveryClient discoveryClient;
    private final NamingService namingService;
    private final JudgeMapper judgeMapper;
    private final UserInfoMapper userInfoMapper;
    private final StringRedisTemplate redisTemplate;
    private final LogErrorMapper logErrorMapper;
    private final RabbitMQService rabbitMQService;
    private final OperationLogMapper operationLogMapper;


    @Override
    public ServerInfoMetricsVO getMetrics() {
        List<LogDbMetrics> logDbMetrics = databaseMapper.selectList(
                new QueryWrapper<LogDbMetrics>()
                        .orderByDesc("id")
                        .last("LIMIT 10")
        );
        DbNode dbNode = new DbNode();
        long sumQueries = 0;
        if (logDbMetrics.size() > 1) {
            LogDbMetrics firstRecord = logDbMetrics.get(logDbMetrics.size() - 1);
            LogDbMetrics lastRecord = logDbMetrics.get(0);
            sumQueries = lastRecord.getQueries() - firstRecord.getQueries();
            dbNode.setName(firstRecord.getNodeName());
            dbNode.setRole(firstRecord.getRole());
            dbNode.setLatency(pingDatabase());
            dbNode.setConnection(databaseMapper.getConnectionCount());
            dbNode.setInSync(null);
        }
        long qps = sumQueries / 20;
        int healthyNodes = 1;

        // 获取所有微服务
        List<String> services = getAllServices();

        // 并行获取微服务实例信息
        List<CompletableFuture<List<ServiceVO>>> futureList = services.stream()
                .map(service -> CompletableFuture.supplyAsync(() -> getServiceInstances(service), Executors.newFixedThreadPool(7)))
                .toList();

        // 等待所有任务完成
        List<ServiceVO> servicesVos = futureList.stream()
                .map(CompletableFuture::join)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        return ServerInfoMetricsVO.builder()
                .masterLoad(0)
                .qps(qps)
                .healthyNodes(healthyNodes)
                .copyDelay(0)
                .dbNodes(List.of(dbNode))
                .serviceVOS(servicesVos)
                .build();
    }

    private List<ServiceVO> getServiceInstances(String service) {
        List<ServiceVO> serviceVOList = new ArrayList<>();
        try {
            List<Instance> instances = namingService.getAllInstances(service);
            for (Instance instance : instances) {
                JSONObject systemInfo = metrics(instance.getIp() + ":" + instance.getPort());
                serviceVOList.add(ServiceVO.builder()
                        .name(service)
                        .ip(instance.getIp())
                        .port(instance.getPort())
                        .status(instance.isHealthy())
                        .uptime(String.valueOf(systemInfo.getLong("uptime")))
                        .cpu((Integer) systemInfo.get("cpu"))
                        .mem((Integer) systemInfo.get("mem"))
                        .build());
            }
        } catch (Exception e) {
            log.atError().log("Failed to get service instances for {}: {}", service, e.getMessage());
        }
        return serviceVOList;
    }

    @Override
    public JudgeMonitorVO getJudgeMonitor() {
        // Get current date and time
        Date now = new Date();
        // Convert to today's midnight
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date todayMidnight = calendar.getTime();
        // Convert to tomorrow's midnight
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Date tomorrowMidnight = calendar.getTime();
        // 格式化为 'yyyy-MM-dd HH:mm:ss'
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String todayStr = sdf.format(todayMidnight);
        String tomorrowStr = sdf.format(tomorrowMidnight);
        JudgeLanguageMetricsBO res = judgeMapper.getJudgeMetrics(todayStr, tomorrowStr);
        Integer totalUser = userInfoMapper.getAllUserCount();
        JudgeMonitorVO vo = JudgeMonitorVO.builder()
                .submitCount(res.getTotal())
                .solvedCount(res.getAc())
                .languageCount(new ArrayList<>())
                .totalUserCount(totalUser)
                .userCount(countUniqueOnlineUsers())
                .build();
        vo.getLanguageCount().add(res.getC());
        vo.getLanguageCount().add(res.getCpp());
        vo.getLanguageCount().add(res.getJava());
        vo.getLanguageCount().add(res.getPython());
        vo.getLanguageCount().add(res.getOther());
        return vo;
    }

    @Override
    public List<ErrorVO> getErrors() {
        QueryWrapper<LogError> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "timestamp", "error_level", "error_message")
                .orderByDesc("id")
                .last("LIMIT 50");
        List<LogError> res = logErrorMapper.selectList(queryWrapper);
        return res.stream()
                .map(error -> ErrorVO.builder()
                        .id(error.getId())
                        .date(String.valueOf(error.getTimestamp()))
                        .errorLevel(error.getErrorLevel())
                        .errorMessage(error.getErrorMessage())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public LogError getErrorInfo(Long id) {
        return logErrorMapper.selectById(id);
    }

    @Override
    public JudgeTaskVO getJudgeTaskInfo() {
        int length1 = rabbitMQService.getQueueMessageCount("JudgeTaskQueue");
        int length2 = rabbitMQService.getQueueMessageCount("RemoteJudgeTaskQueue");
        int length3 = rabbitMQService.getQueueMessageCount("RemoteJudgeWaitingQueue");
        // 获取当天零点时间
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Date startOfDay = java.sql.Timestamp.valueOf(todayStart);
        Long judgedCount = judgeMapper.selectCount(new LambdaQueryWrapper<Judge>()
                .ge(Judge::getCreateTime, startOfDay));
        return JudgeTaskVO.builder()
                .queueLength(length1)
                .remoteJudgingQueueLength(length2)
                .remoteWaitingQueueLength(length3)
                .judgeCount(judgedCount.intValue())
                .onlineJudgerCount(1)
                .judgerTotalCount(1)
                .build();
    }

    @Override
    public List<OperationLogVO> getOperationLogs() {
        List<OperationLog> res = operationLogMapper.selectList(
                new LambdaQueryWrapper<OperationLog>()
                        .select(OperationLog::getId, OperationLog::getOperationTime, OperationLog::getType, OperationLog::getContent)
                        .orderByDesc(OperationLog::getId)
                        .last("LIMIT 50")
        );
        List<OperationLogVO> vos = new ArrayList<>();
        for (OperationLog log : res) {
            OperationLogVO vo = new OperationLogVO();
            vo.setId(log.getId());
            vo.setTime(log.getOperationTime());
            vo.setType(log.getType());
            vo.setTitle(log.getContent());
            vos.add(vo);
        }
        return vos;
    }

    public int countUniqueOnlineUsers() {

        Set<String> loginKeys = redisTemplate.keys("login_token:*");
        if (loginKeys.isEmpty()) {
            return 0;
        }
        Set<String> uniqueUsernames = new HashSet<>();

        loginKeys.forEach(key -> {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                try {
                    // Fastjson2解析
                    JSONObject jsonObj = JSON.parseObject(json);

                    // 更健壮的字段检查方式
                    if (jsonObj.containsKey("username")) {
                        String username = jsonObj.getString("username");
                        if (username != null && !username.trim().isEmpty()) {
                            uniqueUsernames.add(username);
                        }
                    }
                } catch (JSONException e) {
                    // 添加异常处理逻辑
                    log.atError().log("Failed to parse JSON: {}", e.getMessage());
                }
            }
        });

        return uniqueUsernames.size();
    }

    private final WebClient webClient = WebClient.builder()
            .clientConnector(new ReactorClientHttpConnector(HttpClient.create()
                    .responseTimeout(Duration.ofSeconds(5))
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)))
            .build();

    public JSONObject metrics(String url) {
        try {
            String response = webClient.get()
                    .uri("http://" + url + "/metrics/system")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofSeconds(5)); // 阻塞超时5秒
            if (response != null && JSONObject.parseObject(response).getJSONObject("data") != null) {
                return JSONObject.parseObject(response).getJSONObject("data");
            }
            return JSONObject.parseObject(response);
        } catch (Exception e) {
            log.error("Failed to fetch metrics from {}: {}", url, e.getMessage());
            return new JSONObject(); // 返回空JSON，避免阻塞
        }
    }


    // 获取所有微服务名称
    public List<String> getAllServices() {
        return discoveryClient.getServices();
    }

    // 获取数据库延迟信息
    public long pingDatabase() {
        Instant start = Instant.now();
        databaseMapper.pingDatabase();
        Instant end = Instant.now();
        return Duration.between(start, end).toMillis();
    }
}

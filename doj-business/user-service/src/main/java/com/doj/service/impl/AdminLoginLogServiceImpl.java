package com.doj.service.impl;

import com.doj.mapper.LoginLogMapper;
import com.doj.pojo.dto.LoginLogQueryDTO;
import com.doj.pojo.vo.AdminLoginLogResultVO;
import com.doj.pojo.vo.AdminLoginLogVO;
import com.doj.domain.LoginLog;
import com.doj.pojo.vo.AdminLoginLogsStatVO;
import com.doj.service.AdminLoginLogService;
import com.doj.utils.Ip2RegionService;
import eu.bitwalker.useragentutils.Browser;
import eu.bitwalker.useragentutils.OperatingSystem;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.util.StringUtils;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * @description:
 * @author: ThackerayEnoch
 * @time: 2026/5/26 11:53
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminLoginLogServiceImpl implements AdminLoginLogService {

    private final LoginLogMapper loginLogMapper;
    private final Ip2RegionService ip2RegionService;

    @Override
    public AdminLoginLogResultVO getAdminLoginLogs(LoginLogQueryDTO dto) {
        Long size = dto.getSize();
        Long cursor = dto.getCursor();
        String searchContent = dto.getSearchContent();
        Integer status = dto.getStatus();

        LambdaQueryWrapper<LoginLog> listWrapper = new LambdaQueryWrapper<>();
        if (status != null && status >= 0) {
            listWrapper.eq(LoginLog::getLoginStatus, status);
        }
        if (cursor != null && cursor > 0) {
            listWrapper.lt(LoginLog::getId, cursor);
        }
        if (StringUtils.hasText(searchContent)) {
            listWrapper.and(w -> w.like(LoginLog::getUsername, searchContent)
                    .or().like(LoginLog::getIp, searchContent)
                    .or().like(LoginLog::getFailureReason, searchContent));
        }
        listWrapper.orderByDesc(LoginLog::getId)
                .last("limit " + size);

        List<LoginLog> logs = loginLogMapper.selectList(listWrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<AdminLoginLogVO> voList = logs.stream().map(log -> AdminLoginLogVO.builder()
                .id(log.getId())
                .userId(log.getUserId())
                .username(log.getUsername())
                .loginTime(log.getLoginTime() == null ? null : sdf.format(log.getLoginTime()))
                .loginIp(log.getIp())
                .ipRegion(ip2RegionService.getRegion(log.getIp()))
                .success(log.getLoginStatus() != null && log.getLoginStatus() == 1)
                .reason(log.getFailureReason())
                .device(parseDevice(log.getUserAgent()))
                .build()).toList();

        Long nextCursor = voList.isEmpty() ? (cursor == null ? 0L : cursor) : logs.get(logs.size() - 1).getId();
        boolean hasMore = logs.size() == size.intValue();

        LambdaQueryWrapper<LoginLog> countWrapper = new LambdaQueryWrapper<>();
        if (status != null && status >= 0) {
            countWrapper.eq(LoginLog::getLoginStatus, status);
        }
        if (StringUtils.hasText(searchContent)) {
            countWrapper.and(w -> w.like(LoginLog::getUsername, searchContent)
                    .or().like(LoginLog::getIp, searchContent)
                    .or().like(LoginLog::getFailureReason, searchContent));
        }
        Long total = loginLogMapper.selectCount(countWrapper);

        AdminLoginLogResultVO result = AdminLoginLogResultVO.builder()
                .list(voList)
                .nextCursor(nextCursor)
                .hasMore(hasMore)
                .total(total)
                .build();

        return result;
    }

    @Override
    public AdminLoginLogsStatVO getStat() {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        Date start = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        Long success = loginLogMapper.selectCount(new LambdaQueryWrapper<LoginLog>()
                .eq(LoginLog::getLoginStatus, 1)
                .ge(LoginLog::getLoginTime, start)
                .lt(LoginLog::getLoginTime, end));

        Long failure = loginLogMapper.selectCount(new LambdaQueryWrapper<LoginLog>()
                .eq(LoginLog::getLoginStatus, 0)
                .ge(LoginLog::getLoginTime, start)
                .lt(LoginLog::getLoginTime, end));

        return AdminLoginLogsStatVO.builder()
                .success(success)
                .failure(failure)
                .build();
    }

    private String parseDevice(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return "Unknown";
        }

        String ua = userAgent;
        String prefix = "User-Agent: ";
        if (ua.startsWith(prefix)) {
            ua = ua.substring(prefix.length());
        }
        int pipeIndex = ua.indexOf(" | ");
        if (pipeIndex > 0) {
            ua = ua.substring(0, pipeIndex);
        }
        ua = ua.trim();

        if (!StringUtils.hasText(ua)) {
            return "Unknown";
        }

        try {
            UserAgent agent = UserAgent.parseUserAgentString(ua);
            OperatingSystem os = agent.getOperatingSystem();
            Browser browser = agent.getBrowser();
            String osName = os == null ? "Unknown OS" : os.getName();
            String browserName = browser == null ? "Unknown Browser" : browser.getName();
            String version = agent.getBrowserVersion() == null ? "" : agent.getBrowserVersion().getVersion();
            String browserWithVersion = StringUtils.hasText(version) ? browserName + " " + version : browserName;
            return osName + " / " + browserWithVersion;
        } catch (Exception e) {
            return "Unknown";
        }
    }
}

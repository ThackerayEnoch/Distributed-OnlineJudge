package com.doj.service.impl;

import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.doj.service.ConnectionTestStrategy;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/9/2 15:43
 */
@Service("POJ")
public class POJConnectionTest implements ConnectionTestStrategy {
    public static final String HOST = "http://poj.org";
    public static final String LOGIN_URL = "/login";
    public static Map<String, String> headers = MapUtil
            .builder(new HashMap<String, String>())
            .put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/89.0.4389.90 Safari/537.36")
            .map();

    @Override
    public String testConnection(String username, String password) {
        // 清除当前线程的cookies缓存
        HttpRequest.getCookieManager().getCookieStore().removeAll();

        HttpRequest request = HttpUtil.createPost(HOST + LOGIN_URL);
        HttpResponse response = request.form(MapUtil.builder(new HashMap<String, Object>())
                .put("user_id1", username)
                .put("B1", "login")
                .put("url", ".")
                .put("password1", password).map()).execute();

        // 检查响应HTML中是否包含"Log Out"字符串来判断登录是否成功
        String responseBody = response.body();
        if (responseBody.contains("Log Out")) {
            return "POJ账户" + username + "登录成功";
        } else {
            return "POJ账户" + username + "登录失败，用户名或密码错误";
        }
    }
}

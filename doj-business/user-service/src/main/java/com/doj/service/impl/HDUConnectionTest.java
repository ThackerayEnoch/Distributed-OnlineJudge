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
 * @since 2025/9/2 15:21
 */
@Service("HDU")
public class HDUConnectionTest implements ConnectionTestStrategy {
    public static final String HOST = "https://acm.hdu.edu.cn";
    public static final String LOGIN_URL = "/userloginex.php?action=login";
    public static Map<String, String> headers = MapUtil
            .builder(new HashMap<String, String>())
            .put("Host", "acm.hdu.edu.cn")
            .put("origin", "https://acm.hdu.edu.cn")
            .put("referer", "https://acm.hdu.edu.cn")
            .put("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/89.0.4389.90 Safari/537.36")
            .map();

    @Override
    public String testConnection(String username, String password) {
        // 清除当前线程的cookies缓存
        HttpRequest.getCookieManager().getCookieStore().removeAll();
        HttpRequest request = HttpUtil.createPost(HOST + LOGIN_URL).addHeaders(headers);
        HttpResponse response = request.form(MapUtil
                        .builder(new HashMap<String, Object>())
                        .put("username", username)
                        .put("login", "Sign+In")
                        .put("userpass", password).map())
                .execute();

        // 获取响应体内容
        String responseBody = response.body();

        // 检查响应体中是否包含登录失败的提示信息
        if (responseBody.contains("No such user or wrong password")) {
            return "HDU账户" + username + "登录失败，用户名或密码错误";
        }

        // 如果状态码不是302且没有包含错误信息，可能是其他错误
        if (response.getStatus() != 302) {
            return "HDU账户" + username + "登录失败，错误状态码：" + response.getStatus();
        }

        return "HDU账户" + username + "登录成功";
    }
}

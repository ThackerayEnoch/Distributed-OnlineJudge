package com.doj.service;


import com.alibaba.fastjson2.JSONObject;

import java.util.List;

/**
 * 判题状态Service
 * @author ThackerayEnoch
 * @since 2025/1/3 20:30
 */
public interface StatusService {
    List<JSONObject> getAllStatus(int currentPage, int pageSize);
    JSONObject getStatusCount();
}

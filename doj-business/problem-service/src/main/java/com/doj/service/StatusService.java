package com.doj.service;


import com.alibaba.fastjson2.JSONObject;
import com.doj.pojo.vo.StatusDetailVO;

import java.util.List;

/**
 * 判题状态Service
 * @author ThackerayEnoch
 * @since 2025/1/3 20:30
 */
public interface StatusService {
    /**
     * 获取所有判题状态
     * @author ThackerayEnoch
     * @since 2025/1/12 18:44
     **/
    List<JSONObject> getAllStatus(int currentPage, int pageSize);
    /**
     * 获取所有判题状态的总数量
     * @author ThackerayEnoch
     * @since 2025/1/12 18:44
     **/
    JSONObject getStatusCount();
    /**
     * 根据提交ID获取判题状态具体信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:44
     **/
    StatusDetailVO getStatusBySubmitId(Long submitId);
}

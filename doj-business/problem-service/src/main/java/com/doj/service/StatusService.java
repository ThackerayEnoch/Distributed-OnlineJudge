package com.doj.service;


import com.alibaba.fastjson2.JSONObject;
import com.doj.pojo.dto.StatusListDTO;
import com.doj.pojo.vo.StatusDetailVO;
import com.doj.pojo.vo.StatusVO;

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
    List<StatusVO> getAllStatus(StatusListDTO statusListDTO, int pageSize);
    /**
     * 获取所有判题状态的总数量
     * @author ThackerayEnoch
     * @since 2025/1/12 18:44
     **/
    Integer getStatusCount(StatusListDTO statusListDTO);
    /**
     * 根据提交ID获取判题状态具体信息
     * @author ThackerayEnoch
     * @since 2025/1/12 18:44
     **/
    StatusDetailVO getStatusBySubmitId(Long submitId);
}

package com.doj.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.doj.common.entity.JudgeServer;

import java.util.HashMap;

public interface JudgeServerEntityService extends IService<JudgeServer> {

    public HashMap<String, Object> getJudgeServerInfo();
}

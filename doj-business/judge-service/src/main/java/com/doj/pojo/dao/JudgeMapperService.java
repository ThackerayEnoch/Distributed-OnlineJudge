package com.doj.pojo.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.doj.pojo.domain.Judge;

public interface JudgeMapperService extends IService<Judge>{
        void updateOtherTable(Long submitId, Long cid, int status, String s);
}

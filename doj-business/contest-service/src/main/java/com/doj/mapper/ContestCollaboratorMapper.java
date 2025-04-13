package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.ContestCollaborator;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ContestCollaboratorMapper extends BaseMapper<com.doj.domain.ContestCollaborator> {
    int batchInsert(@Param("list") List<ContestCollaborator> list);
}
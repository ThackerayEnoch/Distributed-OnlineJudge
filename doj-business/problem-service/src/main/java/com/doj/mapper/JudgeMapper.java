package com.doj.mapper;

import com.doj.dto.StatusDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 判题状态表Mapper
 *
 * @author ThackerayEnoch
 * @since 2025/1/3 20:29
 **/
@Mapper
public interface JudgeMapper {
    List<StatusDTO> getStatusPage(@Param("offset") int offset, @Param("limit") int limit);

    int getStatusCount();
}
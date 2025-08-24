package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.MailMessage;

import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface MailMessageMapper extends BaseMapper<MailMessage> {
    int batchInsert(@Param("list") List<MailMessage> list);
}
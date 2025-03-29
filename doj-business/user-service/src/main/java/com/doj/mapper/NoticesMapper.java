package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.vo.AdminNoticesVO;
import com.doj.pojo.vo.NoticeVO;
import com.doj.pojo.vo.NoticesVO;

import java.util.List;

public interface NoticesMapper extends BaseMapper<com.doj.domain.Notices> {
    NoticeVO getNoticeById(Long id);
    List<NoticesVO> getAllNotices(int limit);

    AdminNoticesVO getAdminNoticeById(Long id);

    List<AdminNoticesVO> getAdminNotices();
}
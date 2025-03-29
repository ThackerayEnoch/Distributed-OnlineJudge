package com.doj.service.impl;

import com.doj.mapper.NoticesMapper;
import com.doj.pojo.vo.NoticeVO;
import com.doj.pojo.vo.NoticesVO;
import com.doj.service.NoticesService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/29 13:58
 */
@Service
@Transactional
@RequiredArgsConstructor
public class NoticesServiceImpl implements NoticesService {

    private final NoticesMapper noticesMapper;

    @Override
    @Cacheable(value = "noticeInfo", key = "#id")
    public NoticeVO getNoticeById(Long id) {
        return noticesMapper.getNoticeById(id);
    }

    @Override
    @Cacheable(value = "noticeList", key = "#limit")
    public List<NoticesVO> getAllNotices(Integer limit) {
        return noticesMapper.getAllNotices(limit);
    }
}

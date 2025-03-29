package com.doj.service;

import com.doj.pojo.vo.NoticeVO;
import com.doj.pojo.vo.NoticesVO;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface NoticesService {
    NoticeVO getNoticeById(Long id);

    List<NoticesVO> getAllNotices(Integer limit);
}

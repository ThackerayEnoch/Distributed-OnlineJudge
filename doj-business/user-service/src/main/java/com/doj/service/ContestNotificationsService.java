package com.doj.service;

import com.doj.pojo.dto.CreateContestNoticeDTO;
import com.doj.pojo.vo.ContestNoticeVO;

import java.util.List;

public interface ContestNotificationsService  {
    List<ContestNoticeVO> getContestNotices(Long contestId);

    String createContestNotice(CreateContestNoticeDTO dto);
}

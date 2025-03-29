package com.doj.service;

import com.doj.pojo.dto.AddUpdateNoticeDTO;
import com.doj.pojo.vo.AdminNoticesVO;

import java.util.List;

public interface AdminNoticesService {
    AdminNoticesVO getAdminNoticeById(Long id);

    String createAdminNotice(AddUpdateNoticeDTO dto);

    String updateAdminNotice(Long id,AddUpdateNoticeDTO dto);

    String deleteAdminNotice(Long id);

    List<AdminNoticesVO> getAdminNotices();
}

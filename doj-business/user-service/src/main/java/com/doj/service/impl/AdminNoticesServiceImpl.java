package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.OperationType;
import com.doj.domain.Notices;
import com.doj.domain.UserInfo;
import com.doj.enums.impl.NoticeStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.NoticesMapper;
import com.doj.pojo.dto.AddUpdateNoticeDTO;
import com.doj.pojo.vo.AdminNoticesVO;
import com.doj.service.AdminNoticesService;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/29 13:59
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminNoticesServiceImpl implements AdminNoticesService {

    private final NoticesMapper noticesMapper;
    private final OperationLogService operationLogService;

    @Override
    public AdminNoticesVO getAdminNoticeById(Long id) {
        return noticesMapper.getAdminNoticeById(id);
    }

    @Override
    public List<AdminNoticesVO> getAdminNotices() {
        return noticesMapper.getAdminNotices();
    }

    @Override
    public String createAdminNotice(AddUpdateNoticeDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Notices notices = Notices.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .authorId(uid)
                .visible(true)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        try {
            noticesMapper.insert(notices);
        } catch (DuplicateKeyException e) {
            throw new APIException(NoticeStatusEnum.NOTICE_TITLE_ALREADY_EXIST);
        }
        String content = AuthUtils.getLoginUser().getNickname() + " 创建了公告: " + dto.getTitle();
        operationLogService.simpleRecordOperation(OperationType.CREATE, "创建公告", notices.getId(), "NOTICES", new Date(), content);
        return "创建成功";
    }

    @Override
    public String updateAdminNotice(Long id, AddUpdateNoticeDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Notices notices = noticesMapper.selectOne(new LambdaQueryWrapper<Notices>()
                .eq(Notices::getId, id)
                .select(Notices::getId));
        if (ObjectUtils.isEmpty(notices)) {
            throw new APIException(NoticeStatusEnum.NOTICE_NOT_FOUND);
        }
        notices.setTitle(dto.getTitle());
        notices.setContent(dto.getContent());
        notices.setUpdateTime(new Date());
        notices.setUpdateUserId(uid);
        try {
            noticesMapper.updateById(notices);
        } catch (DuplicateKeyException e) {
            throw new APIException(NoticeStatusEnum.NOTICE_TITLE_ALREADY_EXIST);
        }
        String content = AuthUtils.getLoginUser().getNickname() + " 更新了公告: " + dto.getTitle();
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新公告", notices.getId(), "NOTICES", new Date(), content);
        return "更新成功";
    }

    @Override
    public String deleteAdminNotice(Long id) {
        noticesMapper.deleteById(id);
        String content = AuthUtils.getLoginUser().getNickname() + " 删除了公告ID: " + id;
        operationLogService.simpleRecordOperation(OperationType.DELETE, "删除公告", id, "NOTICES", new Date(), content);
        return "删除成功";
    }
}

package com.doj.controller;

import com.doj.pojo.vo.NoticeVO;
import com.doj.pojo.vo.NoticesVO;
import com.doj.service.NoticesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/3/29 13:34
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class NoticesController {

    private final NoticesService noticesService;

    /**
     * 查看公告
     * @param id 公告ID
     * @author ThackerayEnoch
     * @since 2025/3/29 14:00
     **/
    @GetMapping("/notices/{id}")
    public NoticeVO getNotices(@PathVariable Long id) {
        return noticesService.getNoticeById(id);
    }

    /**
     * 获取所有公告
     * @author ThackerayEnoch
     * @since 2025/3/29 14:01
     **/
    @GetMapping("/notices")
    public List<NoticesVO> getAllNotices(@RequestParam Integer limit) {
        return noticesService.getAllNotices(limit);
    }
}

package com.doj.controller;

import com.doj.pojo.vo.AdminHomeworksVO;
import com.doj.service.AdminHomeworkService;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理员作业API
 * @author ThackerayEnoch
 * @since 2025/2/13 19:55
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class AdminHomeworkController {

    private final AdminHomeworkService adminHomeworkService;
    /**
     * 获取管理员作业列表
     * @param offset 分页偏移量
     * @param type own:自己创建的, all:全部
     * @return 作业列表
     * @author ThackerayEnoch
     * @since 2025/2/13 20:19
     **/

    @GetMapping("/admin/homeworks")
    public List<AdminHomeworksVO> getAdminHomeworks(@NotNull @RequestParam Integer offset, @NotEmpty @RequestParam String type) {
        return adminHomeworkService.getAdminHomeworks(offset,type);
    }
    @GetMapping("/admin/homeworks/count")
    public Integer getAdminHomeworksCount(@NotEmpty @RequestParam String type) {
        return adminHomeworkService.getAdminHomeworksCount(type);
    }
}

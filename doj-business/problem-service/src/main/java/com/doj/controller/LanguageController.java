package com.doj.controller;

import com.doj.pojo.vo.LanguageVO;
import com.doj.service.LanguageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/15 19:33
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class LanguageController {

    private final LanguageService languageService;

    @GetMapping("/all-languages")
    List<LanguageVO> getAllLanguages(){
        return languageService.getAllLanguages();
    }
}

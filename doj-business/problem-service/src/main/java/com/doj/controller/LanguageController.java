package com.doj.controller;

import com.doj.enums.LanguageType;
import com.doj.pojo.vo.LanguageVO;
import com.doj.service.LanguageService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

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
    List<LanguageVO> getAllLanguages() {
        return languageService.getAllLanguages();
    }

    @GetMapping("/local-languages")
    List<LanguageVO> getLocalLanguages() {
        return languageService.getLanguagesByType(LanguageType.ME)
                .stream()
                .filter(vo -> vo.getId() != null && vo.getId() <= 10)
                .collect(Collectors.toList());
    }
    @GetMapping("/remote-languages")
    List<LanguageVO> getRemoteLanguages(@RequestParam @NotBlank String ojName) {
        return languageService.getLanguagesByType(LanguageType.valueOf(ojName));
    }
}

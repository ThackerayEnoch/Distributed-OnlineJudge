package com.doj.controller;

import com.doj.pojo.dto.ImportRemoteProblemDTO;
import com.doj.pojo.vo.ProblemImportResultVO;
import com.doj.service.ImportProblemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 导入题目
 *
 * @author ThackerayEnoch
 * @since 2025/8/9 14:38
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class ImportProblemController {

    private final ImportProblemService importProblemService;

    @PostMapping("/admin/problem/import-remote")
    @PreAuthorize("hasAuthority('problem:create')")
    public List<ProblemImportResultVO> importRemote(@Valid @RequestBody List<ImportRemoteProblemDTO> data){
        return importProblemService.importRemoteProblem(data);
    }

    /**
     * 导入FPS格式题目
     *
     * @param file FPS格式的文本文件
     * @author ThackerayEnoch
     * @since 2025/8/9 14:42
     **/
    @PostMapping("/admin/problem/import-fps")
    @PreAuthorize("hasAuthority('problem:create')")
    public List<ProblemImportResultVO> importFPSProblem(@RequestParam("file") MultipartFile file) {
        return importProblemService.importFPSProblem(file);
    }

    /**
     * 导入Hydro格式题目
     *
     * @param file Hydro格式的文本文件
     * @author ThackerayEnoch
     * @since 2025/8/9 14:42
     **/
    @PostMapping("/admin/problem/import-hydro")
    @PreAuthorize("hasAuthority('problem:create')")
    public List<ProblemImportResultVO> importHydroProblem(@RequestParam("file") MultipartFile file) {
        return importProblemService.importHydroProblem(file);
    }

    /**
     * 导入QDU格式题目
     *
     * @param file QDU格式的文本文件
     * @author ThackerayEnoch
     * @since 2025/8/9 14:42
     **/
    @PostMapping("/admin/problem/import-qdu")
    @PreAuthorize("hasAuthority('problem:create')")
    public List<ProblemImportResultVO> importQDUProblem(@RequestParam("file") MultipartFile file) {
        return importProblemService.importQDUProblem(file);
    }
}

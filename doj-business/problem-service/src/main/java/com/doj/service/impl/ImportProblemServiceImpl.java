package com.doj.service.impl;

import com.doj.pojo.vo.ProblemImportResultVO;
import com.doj.service.ImportProblemService;
import com.doj.service.ProblemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/9 14:44
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ImportProblemServiceImpl implements ImportProblemService {

    private final ImportFpsProblemManager importFpsProblemManager;

    @Override
    public List<ProblemImportResultVO> importFPSProblem(MultipartFile file) {
        return importFpsProblemManager.importFPSProblem(file);

    }

    @Override
    public List<ProblemImportResultVO> importHydroProblem(MultipartFile file) {
        return List.of();
    }

    @Override
    public List<ProblemImportResultVO> importQDUProblem(MultipartFile file) {
        return List.of();
    }
}

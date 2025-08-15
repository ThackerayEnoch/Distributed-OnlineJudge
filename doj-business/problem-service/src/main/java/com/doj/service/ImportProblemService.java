package com.doj.service;

import com.doj.pojo.dto.ImportRemoteProblemDTO;
import com.doj.pojo.vo.ProblemImportResultVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface ImportProblemService {
    List<ProblemImportResultVO> importFPSProblem(MultipartFile file);

    List<ProblemImportResultVO> importHydroProblem(MultipartFile file);

    List<ProblemImportResultVO> importQDUProblem(MultipartFile file);

    List<ProblemImportResultVO> importRemoteProblem(List<ImportRemoteProblemDTO> data);
}

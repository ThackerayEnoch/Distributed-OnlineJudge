package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.OperationType;
import com.doj.domain.Problem;
import com.doj.mapper.ProblemMapper;
import com.doj.pojo.bo.RemoteProblemInfoBO;
import com.doj.pojo.dto.ImportRemoteProblemDTO;
import com.doj.pojo.vo.ProblemImportResultVO;
import com.doj.service.ImportProblemService;
import com.doj.service.OperationLogService;
import com.doj.service.RemoteProblemManager;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/9 14:44
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportProblemServiceImpl implements ImportProblemService {

    private final ImportFpsProblemManager importFpsProblemManager;
    private final RemoteProblemManager remoteProblemManager;
    private final ProblemMapper problemMapper;
    private final OperationLogService operationLogService;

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

    @Override
    public List<ProblemImportResultVO> importRemoteProblem(List<ImportRemoteProblemDTO> data) {
        List<ProblemImportResultVO> results = new ArrayList<>();
        for (ImportRemoteProblemDTO importRemoteProblemDTO : data) {
            ProblemImportResultVO resultVO = new ProblemImportResultVO();
            Problem problem = problemMapper.selectOne(new LambdaQueryWrapper<Problem>()
                    .eq(Problem::getDisplayId, importRemoteProblemDTO.getOjName() + "-" + importRemoteProblemDTO.getProblemId())
                    .select(Problem::getTitle, Problem::getId));
            if (problem != null) {
                resultVO.setTitle(problem.getTitle());
                resultVO.setResult(false);
                resultVO.setMessage("题目已存在，跳过导入");
                results.add(resultVO);
                continue;
            }
            try {
                RemoteProblemInfoBO remoteProblemInfo = remoteProblemManager.getProblemInfo(importRemoteProblemDTO.getOjName(), importRemoteProblemDTO.getProblemId());
                if (remoteProblemInfo == null) {
                    resultVO.setTitle(importRemoteProblemDTO.getOjName() + "-" + importRemoteProblemDTO.getProblemId());
                    resultVO.setResult(false);
                    resultVO.setMessage("获取题目失败，可能是题目不存在或网络异常");
                    results.add(resultVO);
                    continue;
                }
                Problem newProblem = remoteProblemManager.adminAddOtherOJProblem(remoteProblemInfo, importRemoteProblemDTO.getOjName());
                resultVO.setTitle(newProblem.getTitle());
                resultVO.setResult(true);
                resultVO.setMessage("导入成功");
            } catch (Exception e) {
                log.error("导入远程题目失败", e);
                resultVO.setTitle(importRemoteProblemDTO.getOjName() + "-" + importRemoteProblemDTO.getProblemId());
                resultVO.setResult(false);
                resultVO.setMessage("导入失败，" + e.getMessage());
            }
            results.add(resultVO);
        }
        String content = AuthUtils.getLoginUser().getNickname() + "导入了远程题目"
                + (data.size() == 1 ? (data.get(0).getOjName() + "-" + data.get(0).getProblemId()) : data.size())
                + "道题目";
        operationLogService.simpleRecordOperation(OperationType.IMPORT, "导入远程题目", null, null, new Date(), content);

        return results;
    }
}

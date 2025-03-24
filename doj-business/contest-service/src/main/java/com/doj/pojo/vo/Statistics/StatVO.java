package com.doj.pojo.vo.Statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author ThackerayEnoch
 * @since 2025/2/19 16:44
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatVO implements Serializable {
    private Integer auth;
    private Integer totalUser;
    private TopRateVO topRateVO;
    private List<StudentsVO> studentsVO;
    private List<ProblemVO> problemVO;
    private List<DataSetVO> countDataSetVO;
    private List<Integer> submitDataSetVO;
}

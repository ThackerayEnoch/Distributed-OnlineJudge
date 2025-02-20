package com.doj.pojo.vo.Statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/2/19 16:41
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataSetVO {
    private String type;
    private String label;
    private List<Integer> data;
}

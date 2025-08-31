package com.doj.pojo.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 题目和其统计数据DTO
 *
 * @author ThackerayEnoch
 * @since 2025/1/2 14:32
 */
@Data
public class ProblemAndStatisticsVO implements Serializable {
    private Long id;
    /**
     * 题目id
     */
    private String displayId;

    /**
     * 题目标题
     */
    private String title;

    /**
     * 难度
     */
    private int difficulty;

    /**
     * 总提交数
     */
    private Integer submissionCount;

    /**
     * AC数量
     */
    private Integer acCount;

    /**
     * WA数量
     */
    private Integer waCount;

    /**
     * TLE数量
     */
    private Integer tleCount;

    /**
     * MLE数量
     */
    private Integer mleCount;

    /**
     * RE数量
     */
    private Integer reCount;

    /**
     * CE数量
     */
    private Integer ceCount;

    /**
     * 其他状态数量
     */
    private Integer otherCount;

    /**
     * OI模式提交次数
     */
    private Integer oiSubmissionCount;

    /**
     * OI模式平均得分
     */
    private Float oiAverageScore;

    /**
     * 用户是否已做
     */
    private Boolean hasDo;

    private List<TagVO> tags;

    public void setTags(String tags) {
        this.tags = new ArrayList<>();
        if (tags != null && !tags.isEmpty()) {
            String[] tagArray = tags.split("\\|");
            for (String tag : tagArray) {
                String[] parts = tag.split(":");
                if (parts.length == 3) {
                    TagVO tagVO = new TagVO();
                    tagVO.setId(Long.parseLong(parts[0]));
                    tagVO.setName(parts[1]);
                    tagVO.setColor(parts[2]);
                    this.tags.add(tagVO);
                }
            }
        }
    }
}

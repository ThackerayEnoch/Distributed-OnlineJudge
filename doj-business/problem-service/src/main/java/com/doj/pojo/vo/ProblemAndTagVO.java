package com.doj.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProblemAndTagVO {
    private Long id;
    private String title;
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
package com.doj.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProblemTagsDTO {
    @NotNull(message = "题目ID不能为空")
    private Long id;

    @NotEmpty(message = "标签ID不能为空")
    private List<Long> tagIds;
}
package com.doj.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/8/3 15:36
 */
@Data
public class WhitelistImportParseDTO {
    @NotEmpty
    private List<String> usernames;
}

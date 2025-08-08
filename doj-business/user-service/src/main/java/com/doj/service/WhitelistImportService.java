package com.doj.service;

import com.doj.pojo.dto.UserWhitelistDTO;
import com.doj.pojo.vo.WhitelistImportParseVO;
import jakarta.validation.Valid;

import java.util.List;

public interface WhitelistImportService {
    List<WhitelistImportParseVO> parseUsers(List<String> usernames);

    String importWhitelist(List<UserWhitelistDTO> dto);
}

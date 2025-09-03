package com.doj.service;

import com.doj.pojo.dto.CreateRemoteAccountDTO;
import com.doj.pojo.dto.UpdateRemoteAccountDTO;
import com.doj.pojo.vo.RemoteJudgeAccountVO;
import jakarta.validation.Valid;

import java.util.List;

public interface RemoteAccountService {
    List<RemoteJudgeAccountVO> getAdminRemoteJudgeAccounts(Integer offset, String username, String oj, Integer status,Integer privateStatus);

    Integer getAdminRemoteJudgeAccountCounts(String username,  String oj, Integer status,Integer privateStatus);

    String createRemoteJudgeAccount(CreateRemoteAccountDTO dto);

    String updateRemoteJudgeAccount(UpdateRemoteAccountDTO dto);

    String deleteRemoteJudgeAccount(Long id);

    String testConnection(Long id);
}

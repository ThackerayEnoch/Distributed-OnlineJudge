package com.doj.service.impl;

import com.doj.constant.ResultConstants;
import com.doj.domain.Perm;
import com.doj.enums.impl.PermStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.PermMapper;
import com.doj.pojo.dto.AddPermDTO;
import com.doj.pojo.vo.PermsVO;
import com.doj.service.PermService;
import lombok.AllArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 权限模块服务实现类
 *
 * @author ThackerayEnoch
 * @since 2025/2/1 13:43
 */
@Service
@AllArgsConstructor
public class PermServiceImpl implements PermService {

    // 不要用@Autowired，使用构造注入方式。
    // 即添加全参构造方法@AllArgsConstructor
    private final PermMapper permMapper;

    @Override
    public List<PermsVO> getPerms(int currentPage, String type) {
        int maxCount = "MENU".equals(type) ? 10 : 20;
        List<Perm> perms = permMapper.selectPerms(type, (currentPage - 1) * maxCount, maxCount);
        if (perms != null) {
            return perms.stream().map(perm -> PermsVO.builder()
                    .id(perm.getId())
                    .name(perm.getName())
                    .description(perm.getDescription())
                    .perm(perm.getPerm())
                    .type(perm.getType())
                    .parentId(perm.getParentId())
                    .status(perm.getStatus())
                    .createTime(perm.getCreateTime())
                    .updateTime(perm.getUpdateTime())
                    .build()).toList();
        }
        return List.of();
    }

    @Override
    public Integer getPermsCount(String type) {
        return permMapper.selectPermsCount(type);
    }

    @Override
    public String addPerm(AddPermDTO permsDTO) {
        Perm perm = Perm.builder()
                .name(permsDTO.getName())
                .description(permsDTO.getDescription())
                .perm(permsDTO.getPerm())
                .type(permsDTO.getType())
                .parentId(permsDTO.getParentId())
                .status(permsDTO.getStatus())
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        try {
            permMapper.insert(perm);
        } catch (DuplicateKeyException e) {
            throw new APIException(PermStatusEnum.PERM_ALREADY_EXIST);
        }
        return ResultConstants.SUCCESS;
    }

    @Override
    public String updatePerm(AddPermDTO permsDTO) {
        Perm perm = Perm.builder()
                .name(permsDTO.getName())
                .description(permsDTO.getDescription())
                .perm(permsDTO.getPerm())
                .type(permsDTO.getType())
                .parentId(permsDTO.getParentId())
                .status(permsDTO.getStatus())
                .updateTime(new Date())
                .build();
        try {
            permMapper.updateById(perm);
        } catch (EmptyResultDataAccessException e) {
            throw new APIException(PermStatusEnum.PERM_NOT_FOUND);
        } catch (DuplicateKeyException e) {
            throw new APIException(PermStatusEnum.PERM_ALREADY_EXIST);
        }

        return ResultConstants.SUCCESS;
    }

    @Override
    public String deletePerm(Long permId) {
        try {
            permMapper.selectById(permId);
        } catch (EmptyResultDataAccessException e) {
            throw new APIException(PermStatusEnum.PERM_NOT_FOUND);
        }
        return ResultConstants.SUCCESS;
    }
}

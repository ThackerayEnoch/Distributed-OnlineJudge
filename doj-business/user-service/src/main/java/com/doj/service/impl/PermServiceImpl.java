package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.springframework.transaction.annotation.Transactional;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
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
    public List<PermsVO> getPerms(String type, String parentId) {
        List<Long> parentIds = Arrays.stream(parentId.split(","))
                .map(Long::parseLong)
                .toList();
        List<Perm> perms = permMapper.selectPerms(type, parentIds);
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
    public List<Perm> getPerm(String context, String type) {
        if("NAME".equals(type)){
            context = URLDecoder.decode(context, StandardCharsets.UTF_8);
        }
        return switch (type) {
            case "ID" -> permMapper.selectList(new LambdaQueryWrapper<Perm>()
                    .eq(Perm::getId, Long.parseLong(context))
            );
            case "NAME" -> {
                if ("MENU".equals(context)) {
                    yield permMapper.selectList(new LambdaQueryWrapper<Perm>()
                            .eq(Perm::getType, "MENU")
                            .eq(Perm::getParentId, 0)
                    );
                }
                yield permMapper.selectList(new LambdaQueryWrapper<Perm>()
                        .like(Perm::getName, context)
                );
            }
            case "PERM" -> permMapper.selectList(new LambdaQueryWrapper<Perm>()
                    .eq(Perm::getPerm, context)
            );
            default -> null;
        };
    }

    @Override
    public Integer getPermsCount(String type, String parentId) {
        List<Long> parentIds = Arrays.stream(parentId.split(","))
                .map(Long::parseLong)
                .toList();
        return permMapper.selectPermsCount(type, parentIds);
    }

    @Override
    @Transactional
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
        if ("MENU".equals(perm.getType())) {
            perm.setParentId(0L);
            perm.setPerm(null);
        }
        try {
            permMapper.insert(perm);
        } catch (DuplicateKeyException e) {
            throw new APIException(PermStatusEnum.PERM_ALREADY_EXIST);
        }
        return ResultConstants.SUCCESS;
    }

    @Override
    @Transactional
    public String updatePerm(AddPermDTO permsDTO) {
        Perm perm = Perm.builder()
                .id(permsDTO.getId())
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
    @Transactional
    public String deletePerm(Long permId) {
        try {
            permMapper.deleteById(permId);
        } catch (EmptyResultDataAccessException e) {
            throw new APIException(PermStatusEnum.PERM_NOT_FOUND);
        }
        return ResultConstants.SUCCESS;
    }
}

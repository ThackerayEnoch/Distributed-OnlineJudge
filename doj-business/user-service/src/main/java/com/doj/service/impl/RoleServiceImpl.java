package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.ResultConstants;
import com.doj.domain.*;
import com.doj.enums.impl.PermStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.RoleMapper;
import com.doj.mapper.RolePermMapper;
import com.doj.mapper.UserInfoMapper;
import com.doj.mapper.UserRoleMapper;
import com.doj.pojo.dao.PermServiceMapper;
import com.doj.pojo.dao.RolePermServiceMapper;
import com.doj.pojo.dto.AddRolePermDTO;
import com.doj.pojo.dto.AddRoleUserDTO;
import com.doj.pojo.vo.PermInRoleDataVO;
import com.doj.pojo.vo.PermInRoleVO;
import com.doj.pojo.vo.RoleUser;
import com.doj.service.RoleService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 *
 * @author ThackerayEnoch
 * @since 2025/2/3 13:54
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RolePermServiceMapper rolePermServiceMapper;

    private final RoleMapper roleMapper;

    private final RolePermMapper rolePermMapper;

    private final PermServiceMapper permServiceMapper;

    private final UserRoleMapper userRoleMapper;

    private final UserInfoMapper userInfoMapper;

    @Override
    public List<Role> getRoles() {
        return roleMapper.selectList(null);
    }

    @Override
    public List<PermInRoleVO> getRolePerm(Long roleId) {
        List<Perm> perms = rolePermMapper.selectPermsByRoleId(roleId);
        Set<Long> parentIds = perms.stream().map(Perm::getParentId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (parentIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Perm> menus = permServiceMapper.listByIds(parentIds);
        // 返回结果的构建
        List<PermInRoleVO> result = new ArrayList<>();
        for (Perm menu : menus) {
            PermInRoleVO permInRoleVO = new PermInRoleVO();
            permInRoleVO.setKey(menu.getId().toString());
            permInRoleVO.setData(PermInRoleDataVO.builder()
                    .id(menu.getId())
                    .name(menu.getName())
                    .code(menu.getPerm())
                    .description(menu.getDescription())
                    .createTime(menu.getCreateTime())
                    .updateTime(menu.getUpdateTime())
                    .build());
            List<PermInRoleVO> children = new ArrayList<>();
            for (Perm perm : perms) {
                if (menu.getId().equals(perm.getParentId())) {
                    PermInRoleVO child = new PermInRoleVO();
                    child.setKey(perm.getId().toString());
                    child.setData(PermInRoleDataVO.builder()
                            .id(perm.getId())
                            .name(perm.getName())
                            .code(perm.getPerm())
                            .description(perm.getDescription())
                            .createTime(perm.getCreateTime())
                            .updateTime(perm.getUpdateTime())
                            .build());
                    children.add(child);
                }
            }
            permInRoleVO.setChildren(children);
            result.add(permInRoleVO);
        }
        return result;
    }

    @Override
    @Transactional
    public String updateRolePerm(AddRolePermDTO perms) {
        // 根据roleId查询角色已拥有的权限
        List<RolePerm> existPerms = rolePermMapper.selectList(new LambdaQueryWrapper<RolePerm>()
                .eq(RolePerm::getRoleId, perms.getRoleId()));
        // 把已有权限转换为 Set 方便查重
        Set<Long> existPermIds = existPerms.stream()
                .map(RolePerm::getPermId)
                .collect(Collectors.toSet());

        // 过滤出需要插入的权限（permId 不在 existPermIds 里）
        List<Long> newPermIds = perms.getPermIds().stream()
                .filter(permId -> !existPermIds.contains(permId))
                .toList();
        // 计算需要删除的权限（permId 在 existPermIds 里，但不在新的 permIds 里）
        List<Long> deletePermIds = existPermIds.stream()
                .filter(permId -> !perms.getPermIds().contains(permId))
                .toList();
        // 批量插入新的权限（如果有新权限）
        try {
            if (!newPermIds.isEmpty()) {
                // 将新权限ID转换为 RolePerm 对象，并插入到数据库
                List<RolePerm> insertList = newPermIds.stream()
                        .map(permId -> RolePerm.builder()
                                .roleId(perms.getRoleId())
                                .permId(permId)
                                .createTime(new Date())
                                .updateTime(new Date())
                                .build())
                        .collect(Collectors.toList());

                // 批量插入
                rolePermServiceMapper.saveBatch(insertList);
            }
            // 批量删除权限（如果有删除的权限）
            if (!deletePermIds.isEmpty()) {
                rolePermMapper.delete(new LambdaQueryWrapper<RolePerm>()
                        .eq(RolePerm::getRoleId, perms.getRoleId())
                        .in(RolePerm::getPermId, deletePermIds));
            }
        } catch (DuplicateKeyException e) {
            throw new APIException(PermStatusEnum.ROLE_PERM_ALREADY_EXIST);
        }

        return ResultConstants.SUCCESS;
    }

    @Override
    public List<RoleUser> getRoleUsers(Long roleId, Integer currentPage, Integer pageSize) {
        List<UserInfo> users = userInfoMapper.getUserByRoleId(roleId, currentPage, pageSize);
        if (users != null && !users.isEmpty()) {
            return users.stream()
                    .map(user -> RoleUser.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .nickname(user.getNickname())
                            .status(user.getStatus())
                            .createTime(user.getCreateTime())
                            .updateTime(user.getUpdateTime())
                            .build())
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    @Override
    public Integer getRoleUsersCount(Long roleId) {
        return roleMapper.getUserCountByRoleId(roleId);
    }

    @Override
    @Transactional
    public String addRoleUser(AddRoleUserDTO roleUser) {
        Set<String> perms = AuthUtils.getLoginUserPerms();
        if((roleUser.getRoleId()==1&&!perms.contains("role:assign:sysadmin"))||
           (roleUser.getRoleId()==2&&!perms.contains("role:assign:admin"))||
           (roleUser.getRoleId()==3&&!perms.contains("role:assign:problemeditor"))||
           (roleUser.getRoleId()==4&&!perms.contains("role:assign:teacher"))) {
            throw new AccessDeniedException("AccessDenied");
        }
        Long uid = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                        .eq(UserInfo::getUsername, roleUser.getUsername()))
                .getId();
        if (uid == null) {
            throw new APIException(PermStatusEnum.ROLE_USER_NOT_FOUND);
        }
        UserRole userRole = UserRole.builder()
                .roleId(roleUser.getRoleId())
                .uid(uid)
                .createTime(new Date())
                .updateTime(new Date())
                .build();
        try {
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                    .eq(UserRole::getUid, uid));
            userRoleMapper.insert(userRole);
        } catch (DuplicateKeyException e) {
            throw new APIException(PermStatusEnum.ROLE_USER_ALREADY_EXIST);
        }
        return ResultConstants.SUCCESS;
    }

    @Override
    @Transactional
    public String deleteRoleUser(Long roleId, Long userId) {
        int result = userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getRoleId, roleId)
                .eq(UserRole::getUid, userId));
        if (result == 0) {
            throw new APIException(PermStatusEnum.ROLE_USER_NOT_FOUND);
        }
        return ResultConstants.SUCCESS;
    }

    @Override
    public List<Role> getNormalRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<Role>()
                .ne(Role::getCode, "sysadmin")
                .ne(Role::getRole,"admin"));
    }

}

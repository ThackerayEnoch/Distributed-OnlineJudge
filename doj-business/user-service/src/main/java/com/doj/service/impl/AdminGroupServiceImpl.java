package com.doj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doj.constant.OperationType;
import com.doj.domain.Group;
import com.doj.domain.GroupUser;
import com.doj.domain.OperationLog;
import com.doj.domain.UserInfo;
import com.doj.enums.impl.GroupStatusEnum;
import com.doj.exception.APIException;
import com.doj.mapper.GroupMapper;
import com.doj.mapper.GroupUserMapper;
import com.doj.mapper.UserInfoMapper;
import com.doj.pojo.bo.AdminGroupBO;
import com.doj.pojo.dto.AdminCreateGroupDTO;
import com.doj.pojo.vo.AdminGroupInfoVO;
import com.doj.pojo.vo.AdminGroupVO;
import com.doj.service.AdminGroupService;
import com.doj.service.OperationLogService;
import com.doj.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/23 13:44
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminGroupServiceImpl implements AdminGroupService {

    private final GroupMapper groupMapper;
    private final UserInfoMapper userInfoMapper;
    private final GroupUserMapper groupUserMapper;
    private final OperationLogService operationLogService;

    @Override
    public List<AdminGroupVO> adminGroup(Integer offset, String type, Integer[] auth, Integer status) {
        Long uid = AuthUtils.getLoginUserId();
        //将Integer[]转为int[]
        int[] authArray = Arrays.stream(auth).mapToInt(Integer::intValue).toArray();
        List<AdminGroupBO> result = groupMapper.getAllGroups(offset, type, authArray, status, uid);
        List<AdminGroupVO> adminGroupVOS = new ArrayList<>();
        for (AdminGroupBO adminGroupBO : result) {
            AdminGroupVO adminGroupVO = new AdminGroupVO();
            adminGroupVO.setId(adminGroupBO.getId());
            adminGroupVO.setName(adminGroupBO.getName());
            adminGroupVO.setDescription(adminGroupBO.getDescription());
            adminGroupVO.setAuth(adminGroupBO.getAuth());
            adminGroupVO.setStartTime(adminGroupBO.getStartTime());
            adminGroupVO.setEndTime(adminGroupBO.getEndTime());
            adminGroupVO.setUserCount(adminGroupBO.getUserCount());
            adminGroupVO.setCreatorName(adminGroupBO.getCreatorName());
            adminGroupVO.setIsOwner(adminGroupBO.getCreator().equals(uid));
            adminGroupVO.setIsEnded(adminGroupBO.getEndTime() != null && System.currentTimeMillis() > adminGroupBO.getEndTime().getTime());
            adminGroupVOS.add(adminGroupVO);
        }
        return adminGroupVOS;
    }

    @Override
    public String createGroup(AdminCreateGroupDTO dto) {
        Long uid = AuthUtils.getLoginUserId();
        Group group = Group.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .auth(dto.getAuth())
                .startTime(new Date(dto.getStartTime()))
                .endTime(new Date(dto.getEndTime()))
                .password(dto.getPassword())
                .creator(uid)
                .createTime(new Date())
                .build();
        groupMapper.insert(group);
        // 保存用户
        Long groupId = group.getId();
        List<UserInfo> userInfos = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class)
                .in(UserInfo::getUsername, dto.getStudentNames())
                .select(UserInfo::getId));
        List<Long> userIds = userInfos.stream().map(UserInfo::getId).collect(ArrayList::new, List::add, List::addAll);
        groupMapper.insertGroupUsers(groupId, userIds);
        String content = AuthUtils.getLoginUser().getNickname() + "创建了班级" + dto.getName();
        operationLogService.simpleRecordOperation(OperationType.CREATE, "创建班级", groupId, "GROUP", new Date(), content);
        return "保存成功";
    }

    @Override
    public AdminGroupInfoVO getGroup(Long id) {
        Group group = groupMapper.selectById(id);
        if (ObjectUtils.isEmpty(group)) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_EXIST);
        }
        if (!Objects.equals(group.getCreator(), AuthUtils.getLoginUserId()) && !AuthUtils.getLoginUserPerms().contains("group:view:all")) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_CREATOR, "没有权限查看该组");
        }
        AdminGroupInfoVO adminGroupInfoVO = AdminGroupInfoVO.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .auth(group.getAuth())
                .status(group.getStatus() ? 1 : 0)
                .creator(group.getCreator())
                .creatorName(userInfoMapper.selectById(group.getCreator()).getUsername())
                .password(group.getPassword())
                .startTime(group.getStartTime())
                .endTime(group.getEndTime())
                .createTime(group.getCreateTime())
                .build();
        List<GroupUser> users = groupUserMapper.selectList(new LambdaQueryWrapper<>(GroupUser.class)
                .eq(GroupUser::getGroupId, id)
                .select(GroupUser::getUserId));
        adminGroupInfoVO.setStudentCount(users.size());
        adminGroupInfoVO.setStudents(groupUserMapper.getGroupUsernames(id));
        return adminGroupInfoVO;
    }

    @Override
    public String updateGroup(AdminCreateGroupDTO dto) {
        if (ObjectUtils.isEmpty(dto.getId())) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_EXIST, "Id不能为空");
        }
        if (!groupMapper.exists(new LambdaQueryWrapper<Group>().eq(Group::getId, dto.getId()))) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_EXIST);
        }
        if (!Objects.equals(groupMapper.selectById(dto.getId()).getCreator(), AuthUtils.getLoginUserId()) && !AuthUtils.getLoginUserPerms().contains("group:update:all")) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_CREATOR, "没有权限修改该组");
        }
        Group group = Group.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .auth(dto.getAuth())
                .startTime(new Date(dto.getStartTime()))
                .endTime(new Date(dto.getEndTime()))
                .password(dto.getPassword())
                .updateTime(new Date())
                .build();
        groupMapper.updateById(group);
        // 保存用户
        List<Long> userIds = userInfoMapper.selectList(new LambdaQueryWrapper<>(UserInfo.class)
                        .in(UserInfo::getUsername, dto.getStudentNames())
                        .select(UserInfo::getId))
                .stream().map(UserInfo::getId).collect(ArrayList::new, List::add, List::addAll);
        List<Long> existUserIds = groupUserMapper.selectList(new LambdaQueryWrapper<>(GroupUser.class)
                        .eq(GroupUser::getGroupId, dto.getId())
                        .select(GroupUser::getUserId))
                .stream().map(GroupUser::getUserId).collect(ArrayList::new, List::add, List::addAll);
        // 计算要增加的用户，要删除的用户
        List<Long> usersToAdd = new ArrayList<>(userIds);
        usersToAdd.removeAll(existUserIds);

        List<Long> usersToRemove = new ArrayList<>(existUserIds);
        usersToRemove.removeAll(userIds);
        if (!usersToAdd.isEmpty()) {
            groupMapper.insertGroupUsers(dto.getId(), usersToAdd);
        }
        if (!usersToRemove.isEmpty()) {
            groupUserMapper.delete(new LambdaQueryWrapper<GroupUser>()
                    .eq(GroupUser::getGroupId, dto.getId())
                    .in(GroupUser::getUserId, usersToRemove));
        }
        String content = AuthUtils.getLoginUser().getNickname() + "更新了班级" + dto.getName();
        operationLogService.simpleRecordOperation(OperationType.UPDATE, "更新班级", dto.getId(), "GROUP", new Date(), content);
        return "更新成功";
    }

    @Override
    public String deleteGroup(Long id) {
        Group group = groupMapper.selectById(id);
        if (ObjectUtils.isEmpty(group)) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_EXIST);
        }
        if (!Objects.equals(group.getCreator(), AuthUtils.getLoginUserId()) && !AuthUtils.getLoginUserPerms().contains("group:delete:all")) {
            throw new APIException(GroupStatusEnum.GROUP_NOT_CREATOR);
        }
        groupMapper.deleteById(id);
        groupUserMapper.delete(new LambdaQueryWrapper<GroupUser>().eq(GroupUser::getGroupId, id));
        String content = AuthUtils.getLoginUser().getNickname() + "删除了班级" + group.getName();
        operationLogService.simpleRecordOperation(OperationType.DELETE, "删除班级", id, "GROUP", new Date(), content);

        return "删除成功";
    }

    @Override
    public Integer adminGroupCount(String type, Integer[] auth, Integer status) {
        int[] authArray = Arrays.stream(auth).mapToInt(Integer::intValue).toArray();
        return groupMapper.getAdminGroupCount(type, authArray, status, AuthUtils.getLoginUserId());
    }
}
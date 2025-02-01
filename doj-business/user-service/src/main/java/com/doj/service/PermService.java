package com.doj.service;

import com.doj.domain.Perm;
import com.doj.exception.APIException;
import com.doj.pojo.dto.AddPermDTO;
import com.doj.pojo.vo.PermsVO;

import java.util.List;

/**
 * 权限模块服务接口
 *
 * @author ThackerayEnoch
 * @since 2025/2/1 13:43
 **/
public interface PermService {
    /**
     * 根据类型获取权限项，分页查询
     *
     * @param currentPage 当前页
     * @param type        类型(MENU/API)
     * @return 权限项数组
     * @author ThackerayEnoch
     * @since 2025/2/1 14:52
     **/
    List<PermsVO> getPerms(int currentPage, String type,String parentId);

    /**
     * 获取单个权限项信息
     *
     * @param permId 权限项ID
     * @return 权限项信息
     * @throws APIException 权限不存在
     * @since 2025/2/1 17:10
     **/
    List<Perm>  getPerm(String context,String type);

    /**
     * 获取权限项总数量，用于分页
     *
     * @param type 类型
     * @return 权限项数量
     * @author ThackerayEnoch
     * @since 2025/2/1 14:53
     **/
    Integer getPermsCount(String type,String parentId);

    /**
     * 添加权限项
     *
     * @param permsDTO 权限项信息
     * @return success
     * @throws APIException 权限已存在
     * @since 2025/2/1 14:54
     **/
    String addPerm(AddPermDTO permsDTO);

    /**
     * 更新权限项
     *
     * @param permsDTO 权限项信息
     * @return success
     * @throws APIException 权限不存在或已存在
     * @since 2025/2/1 14:55
     **/
    String updatePerm(AddPermDTO permsDTO);

    /**
     * 删除权限项
     *
     * @param permId 权限项ID
     * @return success
     * @throws APIException 权限不存在
     * @since 2025/2/1 14:56
     **/
    String deletePerm(Long permId);
}

package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.pojo.bo.AdminGroupBO;
import com.doj.pojo.vo.AdminGroupVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;
public interface GroupMapper extends BaseMapper<com.doj.domain.Group> {
    List<AdminGroupBO> getAllGroups(@Param("offset") int offset, @Param("type") String type,
                                    @Param("auth") int[] auth, @Param("status") int status,@Param("uid") Long uid);

    void insertGroupUsers(@Param("groupId") Long groupId,@Param("userIds") List<Long> userIds);

    Integer getAdminGroupCount(@Param("type")String type,@Param("auth") int[] auth,
                               @Param("status") int status,@Param("uid") Long uid);
}
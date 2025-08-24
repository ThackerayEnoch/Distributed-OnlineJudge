package com.doj.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doj.domain.Comments;
import com.doj.pojo.bo.MailBO;
import com.doj.pojo.vo.CommentVO;
import com.doj.pojo.vo.MailVO;
import com.doj.pojo.vo.NotificationVO;
import com.doj.pojo.vo.SimpleMessageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommentsMapper extends BaseMapper<Comments> {
    List<CommentVO> getIssueComments(Long id);

     List<SimpleMessageVO> loadMailUnreadMessages(Long userId);

    List<SimpleMessageVO> loadUnreadNotifications(Long userId);

    List<NotificationVO> loadAllNotifications(@Param("userId")Long userId, @Param("offset") Integer offset, @Param("read") Integer read, @Param("searchContent")String searchContent);
       Integer getNotificationsCount(@Param("userId")Long userId, @Param("read")Integer read,@Param("searchContent") String searchContent);

    List<MailVO> loadAllMails(@Param("userId")Long userId, @Param("offset") Integer offset, @Param("read") Integer read, @Param("searchContent")String searchContent);

    Integer loadAllMailsCount(@Param("userId")Long userId,@Param("read") Integer read, @Param("searchContent")String searchContent);

    MailBO getParent(Long id);

    List<MailBO> getChildMail(Long id);
}
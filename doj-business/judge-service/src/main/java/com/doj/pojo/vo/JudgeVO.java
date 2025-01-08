package com.doj.pojo.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

/**
 * @Author: Himit_ZH
 * @Date: 2020/10/29 13:08
 * @Description:
 */
@Data
public class JudgeVO {

    private Integer uId;

    @TableId(value = "submit_id", type = IdType.AUTO)
    private Long submitId;

    private String nickname;

    private Long pId;

    private String displayPid;

    private String title;

    private String displayId;

    private Date submitTime;

    private Integer status;

    private Boolean share;

    private Integer time;

    private Integer memory;

    private Integer score;

    private Integer oiRankScore;

    private Integer length;

    private String language;

    private Long cid;

    private Long cpid;

    private String source;

    private String judger;

    private String ip;

    private Boolean isManual;
}
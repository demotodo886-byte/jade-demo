package org.javasm.jade.common.web.user.entity.dto.reservation.user;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用于条件查询和普通查询的dto
 */
@Data
public class JadeSelectTimeListDto {
    private String roomName;
    private Long uid;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    //当前状态[{status:1,label:"已预约"},{status:0,label:"已过期"},{status:2,label:"使用中"}])]
    private Integer status;
   //页数
    private Integer pageNum;
    //每页条目
    private Integer pageSize;
}


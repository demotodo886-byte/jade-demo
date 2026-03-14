package org.javasm.jade.common.web.user.entity.dto.reservation;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

//用于封装起始时间列表的实体
@Data
@ToString
public class Times {
    /**
     * 起始时间
     */
    private LocalDateTime startTime;

    /**
     * 预约过期时间
     */
    private LocalDateTime endTime;

}

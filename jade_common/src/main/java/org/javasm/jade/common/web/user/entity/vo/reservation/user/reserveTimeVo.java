package org.javasm.jade.common.web.user.entity.vo.reservation.user;

import lombok.Data;

import java.time.LocalDateTime;

/*
*时间区间类
 */
@Data
public class reserveTimeVo {

   private LocalDateTime startDateTime;
   private LocalDateTime endDateTime;
}

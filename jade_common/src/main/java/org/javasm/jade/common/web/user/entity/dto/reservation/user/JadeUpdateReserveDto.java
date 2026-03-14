package org.javasm.jade.common.web.user.entity.dto.reservation.user;

import lombok.Data;
import lombok.ToString;
import org.javasm.jade.common.web.user.entity.dto.reservation.Times;

//保留表Dto
@Data
@ToString
public class JadeUpdateReserveDto {
    private Long id;
    private Long cid;
    /**
     * 起始时间
     */
   private Times time;
    /**
     * 会议室备注信息
     */
    private String info;
}

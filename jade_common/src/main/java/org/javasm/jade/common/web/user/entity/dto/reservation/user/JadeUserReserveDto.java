package org.javasm.jade.common.web.user.entity.dto.reservation.user;

import lombok.Data;
import lombok.ToString;
import org.javasm.jade.common.web.user.entity.dto.reservation.Times;

import java.util.List;

//保留表Dto
@Data
@ToString
public class JadeUserReserveDto {
    private Long uid;
    private Long cid;
   private List<Times> timesList;
    /**
     * 会议室备注信息
     */
    private String info;
}

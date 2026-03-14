package org.javasm.jade.common.web.user.entity.vo.reservation.user;


import lombok.Data;

import java.util.List;

//用户预约VO 返回列表和总数
@Data
public class UserTimesVo {
    //返回的列表
    private List<UserTimeReserve> userTimeReserves;
    //总数
    private Long count;
}

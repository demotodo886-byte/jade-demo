package org.javasm.jade.common.util;


import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeReserveInfoVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimeReserve;

import java.time.*;
import java.util.Date;

public class ParmUtils {
    public static boolean isVaildata(Object...object){
        boolean flag = true;
        if(object == null){
            return false;
        }else{
            for (Object o : object) {
                if(o instanceof String){
                    String s = (String) o;
                    if(s.isEmpty() || s == null){
                        flag = false;
                    }
                }else{
                    if(o == null){
                        flag = false;
                    }
                }
            }
        }
        return flag;
    }
//返回判断当前记录的条目预约状态[{status:1,label:"已预约"},{status:0,label:"已过期"},{status:2,label:"使用中"}])]
    public static Integer getStatus(UserTimeReserve item){
        Instant instantStart = item.getStartDateTime().toInstant(ZoneOffset.ofHours(8));
        Instant instantEnd = item.getEndDateTime().toInstant(ZoneOffset.ofHours(8));
        Date dateStart = Date.from(instantStart);
        Date dateEnd = Date.from(instantEnd);
        Date now = new Date();
        //已过期
        if(now.getTime() - dateEnd.getTime()  >= 0){
            return 0;
        }else if(now.getTime() > dateStart.getTime() && now.getTime() < dateEnd.getTime()){
            //预约的
           return 2;
        }else if(dateStart.getTime() > now.getTime()){
            //正在使用的
           return 1;
        }
        return -1;
    }

    /**
     * 提供转换JadeReserveInfoVo 获取预约时间状态
     * @param jadeReserveInfoVo
     * @return
     */
    public static Integer getStatusToConvent(JadeReserveInfoVo jadeReserveInfoVo){
        UserTimeReserve userTimeReserve = new UserTimeReserve();
        userTimeReserve.setStartDateTime(jadeReserveInfoVo.getStartTime());
        userTimeReserve.setEndDateTime(jadeReserveInfoVo.getEndTime());
        return getStatus(userTimeReserve);
    }
    //处理时区
    public static LocalDateTime toLocalDateTimeShangHai(LocalDateTime localDateTime){
        if (localDateTime == null){
            return null;
        }
        Instant instant = localDateTime.toInstant(ZoneOffset.UTC);
        ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Asia/Shanghai"));
        LocalDateTime time = zonedDateTime.toLocalDateTime();
        return time;

    }
}

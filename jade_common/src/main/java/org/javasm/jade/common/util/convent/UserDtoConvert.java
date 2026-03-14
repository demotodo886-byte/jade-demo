package org.javasm.jade.common.util.convent;


import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeUpdateReserveDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeUserReserveDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserLoginDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserRegisterDto;
import org.springframework.beans.BeanUtils;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * User 数据模型转换器
 */
public class UserDtoConvert {
    //注册Dto转换为转换为jadeUser
    public static JadeUser toJadeUserConvertByRegister(JadeUserRegisterDto jadeUserRegisterDto){

        JadeUser jadeUser = new JadeUser();
        BeanUtils.copyProperties(jadeUserRegisterDto,jadeUser);
        return jadeUser;
    }

    //登录Dto转换为转换为jadeUser
    public static JadeUser toJadeUserConvertByLogin(JadeUserLoginDto jadeUserLoginDto){
        if(jadeUserLoginDto==null){
            return null;
        }
        JadeUser jadeUser = new JadeUser();
        BeanUtils.copyProperties(jadeUserLoginDto,jadeUser);
        return jadeUser;
    }


    //预约时间信息转 JadeCroomTimeList 多时间段
    public static List<JadeCroomTime> toJadeUserReserveDto(JadeUserReserveDto jadeUserReserveDto){

        List<JadeCroomTime> jadeCroomTimes = new ArrayList<>();
        //用流把每个时间封装 添加到jadeCroomTimes
        jadeUserReserveDto.getTimesList().stream().map((crt)->{
            JadeCroomTime croomTime = new JadeCroomTime();
            //时区转换后 在存入
            LocalDateTime localDateTimeShangHaiStart = ParmUtils.toLocalDateTimeShangHai(crt.getStartTime());
            LocalDateTime localDateTimeShangHaiEnd = ParmUtils.toLocalDateTimeShangHai(crt.getEndTime());
            croomTime.setStartTime(localDateTimeShangHaiStart);
            croomTime.setEndTime(localDateTimeShangHaiEnd);
            croomTime.setUid(jadeUserReserveDto.getUid());
            croomTime.setCid(jadeUserReserveDto.getCid());
            croomTime.setInfo(jadeUserReserveDto.getInfo());
            jadeCroomTimes.add(croomTime);
            return crt;
        }).collect(Collectors.toList());
        return jadeCroomTimes;
    }


    //更新Dto时间转 JadeCroomTime 进行更新
    public static JadeCroomTime toJadeUpdateReserveDto(JadeUpdateReserveDto jadeUpdateReserveDto){
        JadeCroomTime jadeCroomTime = new JadeCroomTime();
        BeanUtils.copyProperties(jadeUpdateReserveDto,jadeCroomTime);
        jadeCroomTime.setStartTime(ParmUtils.toLocalDateTimeShangHai(jadeUpdateReserveDto.getTime().getStartTime()));
        jadeCroomTime.setEndTime(ParmUtils.toLocalDateTimeShangHai(jadeUpdateReserveDto.getTime().getEndTime()));
        System.out.println(jadeCroomTime);
        return jadeCroomTime;
    }





}



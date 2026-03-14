package org.javasm.jade.common.util.convent.entity;

import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.web.user.entity.dto.repository.*;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeCroomInfoVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeDeptMeetingRoomVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeReserveInfoVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.JadeUserReserveVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimeReserve;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserRoleNavVo;
import org.springframework.beans.BeanUtils;

/**
 * 数据库实体层DTO转换Vo
 */
public class repositoryDto {
    //用于返回数据库的会议室信息Dto实体 转换Vo实体
    public static JadeCroomInfoVo toJadeCroomInfoVo(JadeCroomInfoDto jadeCroomInfoDto){
        JadeCroomInfoVo jadeCroomInfoVo = new JadeCroomInfoVo();
        try {
            BeanUtils.copyProperties(jadeCroomInfoDto,jadeCroomInfoVo);
        }catch (Exception e){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        return jadeCroomInfoVo;
    }

    //用于返回数据库部门的会议室Dto实体 转换Vo实体
    public static JadeDeptMeetingRoomVo toJadeDeptMeetingRoomVo(JadeDeptMeetingRoomDto jadeDeptMeetingRoomDto){
        JadeDeptMeetingRoomVo jadeDeptMeetingRoomVo = new JadeDeptMeetingRoomVo();
        try {
            BeanUtils.copyProperties(jadeDeptMeetingRoomDto,jadeDeptMeetingRoomVo);
        }catch (Exception e){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        return jadeDeptMeetingRoomVo;
    }


    //预约时间管理DTO 转换Vo实体
    public static JadeUserReserveVo toJadeUserReserveVo(JadeUserDBReserveDto jadeUserReserveDto){
        JadeUserReserveVo jadeUserReserveVo = new JadeUserReserveVo();
        try {
            BeanUtils.copyProperties(jadeUserReserveDto,jadeUserReserveVo);
        }catch (Exception e){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        return jadeUserReserveVo;
    }


    //数据库权限封装导航Dto 转换Vo实体
    public static JadeUserRoleNavVo toJadeUserRoleNavVo(JadeUserRoleNavDto jadeUserRoleNavDto){
        JadeUserRoleNavVo jadeUserRoleNavVo = new JadeUserRoleNavVo();
        try {
            BeanUtils.copyProperties(jadeUserRoleNavDto,jadeUserRoleNavVo);
        }catch (Exception e){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        return jadeUserRoleNavVo;
    }



    //用户预约Dto、 转换Vo实体
    public static UserTimeReserve toUserTimeReserve(UserTimeReserveDto userTimeReserveDto){
        UserTimeReserve userTimeReserve = new UserTimeReserve();
        try {
            BeanUtils.copyProperties(userTimeReserveDto,userTimeReserve);
        }catch (Exception e){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        return userTimeReserve;
    }

    //预约审批管理员从数据库获取的预约信息 Dto、 转换Vo实体
    public static JadeReserveInfoVo toJadeReserveInfo(JadeReserveInfoDto jadeReserveInfoDto){
        JadeReserveInfoVo jadeReserveInfoVo = new JadeReserveInfoVo();
        try {
            BeanUtils.copyProperties(jadeReserveInfoDto,jadeReserveInfoVo);
        }catch (Exception e){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        return jadeReserveInfoVo;
    }
}

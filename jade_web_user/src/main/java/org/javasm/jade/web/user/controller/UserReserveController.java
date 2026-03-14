package org.javasm.jade.web.user.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.R;
import org.javasm.jade.common.util.convent.UserDtoConvert;
import org.javasm.jade.common.util.convent.entity.repositoryDto;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserDBReserveDto;
import org.javasm.jade.common.web.user.entity.dto.repository.UserTimeReserveDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeSelectTimeListDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeUpdateReserveDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeUserReserveDto;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.JadeUserReserveVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimeReserve;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimesVo;
import org.javasm.jade.common.web.user.service.department.JadeDepartmentService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomTimeService;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

//预约处理
@RestController
@RequestMapping("reserveFlow")
public class UserReserveController {
   @Resource
    JadeCroomService jadeCroomService;

   @Resource
    JadeUserService jadeUserService;

   @Resource
    JadeCroomTimeService jadeCroomTimeService;

   @Resource
    JadeDepartmentService departmentService;

   //用于前端展示预约日历
   @GetMapping("/reserveTimeList/{uid}")
   @Shield
   public R getTimeList(@PathVariable("uid") Long uid){
       if (!ParmUtils.isVaildata(uid)) {
           throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
       }
       JadeUser byId = jadeUserService.getById(uid);
       if(byId == null){
           throw JadeExceptionEnum.EXCEPTION_BY_INVALID_CREDENTIALS.getJadeException();
       }
       //db获取dto数据
       List<JadeUserDBReserveDto> dbReservationTimes = jadeCroomService.getReservationTimes(uid);
       //转换Vo
       List<JadeUserReserveVo> reservationTimes = dbReservationTimes.stream().map((item)->{
           return repositoryDto.toJadeUserReserveVo(item);
       }).collect(Collectors.toList());
       return R.ok(reservationTimes);
   }

    //用户预约时间 上传
    @PutMapping("/reserveTimeList/saveAppointment")
    @Transactional
    @Shield
    public R saveAppointment(@RequestBody JadeUserReserveDto jadeUserReserveDto){
       //判断是否为null判断关键属性是否为null
        if (!ParmUtils.isVaildata(jadeUserReserveDto,jadeUserReserveDto.getCid(),jadeUserReserveDto.getUid(),jadeUserReserveDto.getTimesList())) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        //进行Dto到实体类的列表转换
        List<JadeCroomTime> jadeUserReserveDtos = UserDtoConvert.toJadeUserReserveDto(jadeUserReserveDto);


        //批量添加
        boolean save = jadeCroomTimeService.saveBatch(jadeUserReserveDtos);
        if(save){
            return R.ok();
        }
        throw JadeExceptionEnum.EXCEPTION_BY_NO_FAILURE.getJadeException();
    }


    //用户预约时间查询 用于查询列表
    @PostMapping("/reserveTimeList/getTimeListByUser")
    @Shield
    public R getTimeListByUser(@RequestBody JadeSelectTimeListDto selectTimeListDto){

        //判断是否为null
        if (!ParmUtils.isVaildata(selectTimeListDto,selectTimeListDto.getUid())) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        JadeUser byId = jadeUserService.getById(selectTimeListDto.getUid());
        if(byId == null || byId.getIsVaild() == 1 || byId.getIsVaild() == 2){
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_CREDENTIALS.getJadeException();
        }
        UserTimesVo timeListByUser =  jadeCroomTimeService.getTimeListByUser(selectTimeListDto);

        return R.ok(timeListByUser);
    }

    //用户预约时间查询
    @DeleteMapping("/reserveTimeList/")
    @Transactional
    @Shield
    public R deleteReserveTime(@RequestBody List<Long> ids){
        //判断是否为null
        if (!ParmUtils.isVaildata(ids)) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        boolean deleteRe = jadeCroomTimeService.removeBatchByIds(ids);
        if(deleteRe){
            return R.ok();
        }else{
            throw JadeExceptionEnum.EXCEPTION_BY_NO_FAILURE.getJadeException();
        }
    }


    //用户预约时间更新
    @PutMapping("/reserveTimeList/updateByUserReserve")
    @Transactional
    @Shield
    public R updateByUserReserve(@RequestBody JadeUpdateReserveDto jadeUpdateReserveDto){
        //判断是否为null
        if (!ParmUtils.isVaildata(jadeUpdateReserveDto,jadeUpdateReserveDto.getId(),jadeUpdateReserveDto.getCid())) {
            throw JadeExceptionEnum.EXCEPTION_BY_INVALID_DATA.getJadeException();
        }
        JadeCroomTime jadeUpdate = UserDtoConvert.toJadeUpdateReserveDto(jadeUpdateReserveDto);
        boolean updateRe = jadeCroomTimeService.updateById(jadeUpdate);
        if(updateRe){
            return R.ok();
        }else{
            throw JadeExceptionEnum.EXCEPTION_BY_NO_FAILURE.getJadeException();
        }
    }


}

package org.javasm.jade.web.admin.controller.reserve;


import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.R;
import org.javasm.jade.common.web.user.entity.JadeCroom;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeTimeLikeSampleInfo;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeReserveInfoVo;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomTimeService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reserve_Admin")
public class JadeUserReserveController {
   @Resource
    JadeCroomTimeService jadeCroomTimeService;

   @PostMapping("/getAllUserReserve")
   @Shield
   @Secured("ROLE_Approver")
   public R getAllUserReserve(@RequestBody JadeTimeLikeSampleInfo jadeTimeLikeSampleInfo){
       System.out.println(jadeTimeLikeSampleInfo);
       if (!ParmUtils.isVaildata(jadeTimeLikeSampleInfo,jadeTimeLikeSampleInfo.getPageNum(),jadeTimeLikeSampleInfo.getPageSize())) {
           throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
       }
       List<JadeReserveInfoVo> reserveInfoList = jadeCroomTimeService.getReserveInfoList(jadeTimeLikeSampleInfo);
       reserveInfoList = reserveInfoList.stream().filter((item)->{
           item.setStatus(ParmUtils.getStatusToConvent(item));
           //过期直接过滤
           if(item.getStatus() == -1){
               return false;
           }else{
               return true;
           }
       }).map((item)->{
           //已经使用状态的话 不用操作审批
           if(item.getStatus() == 2){
               item.setId(null);
               item.setIsEnable(false);
               //如果预约状态 可以进行操作审批
           }else if(item.getStatus() == 1){
               item.setIsEnable(true);
           }
           return item;
       }).collect(Collectors.toList());
       return R.ok(reserveInfoList);
   }


   //审核状态更新
    /**
     *
     * @param timeId 预约记录id
     * @param approve 审核状态
     * @return
     */
    @PostMapping("/updateByApprove")
    @Shield
    @Secured("ROLE_Approver")
    public R updateByApprove(@RequestParam(value = "timeId") Long timeId,@RequestParam(value = "approve",defaultValue = "0") Integer approve){
        if (!ParmUtils.isVaildata(timeId)) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }
        JadeCroomTime jadeCroomTime = new JadeCroomTime();
        jadeCroomTime.setId(timeId);
        jadeCroomTime.setStatus(approve);
        boolean update = jadeCroomTimeService.updateById(jadeCroomTime);
        return R.ok(update);
    }

}

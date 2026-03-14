package org.javasm.jade.web.admin.controller.dept;

import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.R;
import org.javasm.jade.common.util.convent.entity.repositoryDto;
import org.javasm.jade.common.web.user.entity.JadeCroom;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeCroomLikeParm;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeCroomSampleInfo;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeDeptMeetingRoomDto;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeDeptMeetingRoomVo;
import org.javasm.jade.common.web.user.service.department.JadeDepartmentService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门会议室管理
 */
@RestController
@RequestMapping("/meeting_Admin")
public class JadeMeetingRoomMgmtController {
    @Resource
    private JadeDepartmentService jadeDepartmentService;
    @Resource
    private JadeCroomService jadeCroomService;

    /**
     * 获取会议室
     * @param jadeCroomLikeParm
     * @return
     */
    @PostMapping("/meetingRoomList")
    @Shield
    @Secured({"ROLE_DepartmentOperator","Approver"})
    public R getMeetingRoomList(@RequestBody JadeCroomLikeParm jadeCroomLikeParm) {
        //判断传递参数
        if (!ParmUtils.isVaildata(jadeCroomLikeParm)) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }

        //返回查询数据 和 总数
        HashMap<String, Object> hashMap = new HashMap<>();
        List<JadeDeptMeetingRoomVo> croomList = jadeCroomService.getCroomList(jadeCroomLikeParm);



        //存入数据
        hashMap.put("croomList", croomList);
        //如果为0则没有数据

        Long count = jadeCroomService.count();
        //判断是否和总数一致性 如果一致性不满足 返回条件查询数
        if (croomList.size() != count) {
            //条件查询数
            hashMap.put("count", croomList.size());
        } else {
            //总数
            hashMap.put("count", count);
        }
        return R.ok(hashMap);
    }

    /**
     * 逻辑删除部门
     * @param did 部门id
     * @return
     */
    @DeleteMapping("/deleteByDept/{did}")
    @Shield
    @Secured("ROLE_DepartmentOperator")
    public R deleteByDept(@PathVariable("did") Long did){
        if(!ParmUtils.isVaildata(did)){
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }
        boolean b = jadeDepartmentService.removeById(did);
        return R.ok(b);
    }


    /**
     * 逻辑删除会议室
     * @param cid 会议室id
     * @return
     */
    @DeleteMapping("/deleteByCroom/{cid}")
    @Shield
    @Secured("ROLE_DepartmentOperator")
    public R deleteByCroom(@PathVariable("cid") Long cid){
        if(!ParmUtils.isVaildata(cid)){
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }
        boolean b = jadeCroomService.removeById(cid);
        return R.ok(b);
    }




    /**
     * 添加会议室
     * @param jadeCroomSampleInfo 会议室信息
     */
    @PostMapping("/addByCroom")
    @Shield
    @Secured("ROLE_DepartmentOperator")
    public R addByCroom(@RequestBody JadeCroomSampleInfo jadeCroomSampleInfo){
        if(!ParmUtils.isVaildata(jadeCroomSampleInfo)){
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }
        JadeCroom jadeCroom = new JadeCroom();
        //信息备注
        jadeCroom.setInfo(jadeCroomSampleInfo.getInfo());
        //会议室名
        jadeCroom.setRoomName(jadeCroomSampleInfo.getRoomName());
        //部门id
        jadeCroom.setDeId(jadeCroomSampleInfo.getDeId());
        boolean b = jadeCroomService.save(jadeCroom);
        return R.ok(b);
    }
}

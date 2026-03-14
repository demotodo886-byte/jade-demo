package org.javasm.jade.common.web.user.service.reserve;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeTimeLikeSampleInfo;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeSelectTimeListDto;
import org.javasm.jade.common.web.user.entity.dto.repository.UserTimeReserveDto;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeReserveInfoVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.JadeUserReserveVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimeReserve;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimesVo;

import java.util.List;


public interface JadeCroomTimeService extends IService<JadeCroomTime> {
    //分页和条件查询用户预约列表
    UserTimesVo getTimeListByUser(JadeSelectTimeListDto dto);
    //查询总数
    Long getTimeListCount(Long uid);
    //管理员查询当前系统中的预约信息
    List<JadeReserveInfoVo> getReserveInfoList(JadeTimeLikeSampleInfo jadeTimeLikeSampleInfo);
}

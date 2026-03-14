package org.javasm.jade.common.web.user.dao.reserve;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeReserveInfoDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeTimeLikeSampleInfo;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeSelectTimeListDto;
import org.javasm.jade.common.web.user.entity.dto.repository.UserTimeReserveDto;

import java.util.List;

public interface JadeCroomTimeDao extends BaseMapper<JadeCroomTime> {
    //查询当前user用户预约的时间
    IPage<UserTimeReserveDto> getTimeListByUser(IPage<UserTimeReserveDto> page, @Param("dto") JadeSelectTimeListDto dto);

    // 用于管理员查询当前系统中预约的用户信息
    IPage<JadeReserveInfoDto> getReserveInfoList(IPage<JadeReserveInfoDto> page, @Param("dto")JadeTimeLikeSampleInfo dto);
}

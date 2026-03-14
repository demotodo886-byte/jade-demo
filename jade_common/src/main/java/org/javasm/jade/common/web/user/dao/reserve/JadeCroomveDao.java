package org.javasm.jade.common.web.user.dao.reserve;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.javasm.jade.common.web.user.entity.JadeCroom;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeCroomLikeParm;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeDeptMeetingRoomDto;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserDBReserveDto;

import java.util.List;

public interface JadeCroomveDao extends BaseMapper<JadeCroom> {
    List<JadeUserDBReserveDto> getReservationTimes(Long uid);
    List<JadeDeptMeetingRoomDto> getCroomList(JadeCroomLikeParm jadeCroomLikeParm);
}

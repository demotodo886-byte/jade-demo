package org.javasm.jade.common.web.user.service.reserve;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javasm.jade.common.web.user.entity.JadeCroom;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeCroomLikeParm;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeDeptMeetingRoomDto;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserDBReserveDto;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeDeptMeetingRoomVo;

import java.util.List;


public interface JadeCroomService extends IService<JadeCroom> {
    List<JadeUserDBReserveDto> getReservationTimes(Long uid);
    List<JadeDeptMeetingRoomVo> getCroomList(JadeCroomLikeParm jadeCroomLikeParm);

}

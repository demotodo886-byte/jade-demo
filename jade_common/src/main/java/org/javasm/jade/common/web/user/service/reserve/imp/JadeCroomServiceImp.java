package org.javasm.jade.common.web.user.service.reserve.imp;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javasm.jade.common.util.convent.entity.repositoryDto;
import org.javasm.jade.common.web.user.dao.reserve.JadeCroomveDao;
import org.javasm.jade.common.web.user.entity.JadeCroom;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeCroomLikeParm;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeDeptMeetingRoomDto;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserDBReserveDto;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeDeptMeetingRoomVo;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JadeCroomServiceImp extends ServiceImpl<JadeCroomveDao, JadeCroom> implements JadeCroomService {
    @Override
    public List<JadeUserDBReserveDto> getReservationTimes(Long uid) {

        return this.baseMapper.getReservationTimes(uid);
    }

    @Override
    public List<JadeDeptMeetingRoomVo> getCroomList(JadeCroomLikeParm jadeCroomLikeParm) {
        List<JadeDeptMeetingRoomDto> baseMapperCroomList = this.baseMapper.getCroomList(jadeCroomLikeParm);
        //转换VO
        List<JadeDeptMeetingRoomVo> croomList =   baseMapperCroomList.stream().map((item)->{
            return repositoryDto.toJadeDeptMeetingRoomVo(item);
        }).collect(Collectors.toList());
        return croomList;
    }

}

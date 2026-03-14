package org.javasm.jade.common.web.user.service.reserve.imp;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.convent.entity.repositoryDto;
import org.javasm.jade.common.web.user.dao.reserve.JadeCroomTimeDao;
import org.javasm.jade.common.web.user.entity.JadeCroomTime;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeReserveInfoDto;
import org.javasm.jade.common.web.user.entity.dto.reservation.admin.JadeTimeLikeSampleInfo;
import org.javasm.jade.common.web.user.entity.dto.reservation.user.JadeSelectTimeListDto;
import org.javasm.jade.common.web.user.entity.dto.repository.UserTimeReserveDto;
import org.javasm.jade.common.web.user.entity.vo.reservation.admin.JadeReserveInfoVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.JadeUserReserveVo;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimeReserve;
import org.javasm.jade.common.web.user.entity.vo.reservation.user.UserTimesVo;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomService;
import org.javasm.jade.common.web.user.service.reserve.JadeCroomTimeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JadeCroomTimeImp extends ServiceImpl<JadeCroomTimeDao, JadeCroomTime> implements JadeCroomTimeService {

    @Override
    public UserTimesVo getTimeListByUser(JadeSelectTimeListDto dto) {

        //总条数
        Long count = getTimeListCount(dto.getUid());
        //分页为null时 查询不到
        Page page = new Page(0,0);
        if(dto.getPageNum() != null && dto.getPageSize() != null){
            if(dto.getStatus() != -1){
                //由于状态为后端判定 所以直接后端对状态分页
                page = new Page(1,count);
            }else{
                //正常执行前端传来的分页
                page =  new Page(dto.getPageNum(),dto.getPageSize());
            }
        }

        List<UserTimeReserveDto> records = this.baseMapper.getTimeListByUser(page, dto).getRecords();
        //转换流
        List<UserTimeReserve> timeListByUser = records.stream().map((item)->{
            return repositoryDto.toUserTimeReserve(item);
        }).collect(Collectors.toList());
        UserTimesVo timesVo = new UserTimesVo();
        //时间判断 预约状态 过期为0  使用中 为 2 已预约 为 1 判定为当前时间 偏移量 +1 并重新赋值
        timeListByUser =  timeListByUser.stream().filter((item)->{

            //进行状态筛选
            if(dto.getStatus() != null){
                switch (dto.getStatus()) {
                    case 1: {
                        if (ParmUtils.getStatus(item) == 1) {
                            //在使用
                            item.setStatus(1);
                            return true;
                        }else{
                            return false;
                        }
                    }
                    case 2: {
                        if (ParmUtils.getStatus(item) == 2) {
                            //已预约
                            item.setStatus(2);
                            return true;
                        }else{
                            return false;
                        }
                    }
                    case 0: {
                        if (ParmUtils.getStatus(item) == 0) {
                            //已过期
                            item.setStatus(0);
                            return true;
                        }else{
                            return false;
                        }
                    }
                    //默认初始化走这个
                    default:{
                        item.setStatus(ParmUtils.getStatus(item));
                        return true;
                    }
                }
            }
            return false;
        }).collect(Collectors.toList());
        if(dto.getStatus() == -1){
            //查询总数
            timesVo.setCount(count);
        }else{
            //查询状态数
            timesVo.setCount(Long.valueOf(timeListByUser.size()));

            //如果大于分页数 那就进行截取
            Integer pageSize = dto.getPageSize();
            Integer pageNum = dto.getPageNum();
            //判断如果当前查询的数量 大于 需要查询的分页数 直接进入正常的list切割分页
            if(timeListByUser.size()/dto.getPageSize()>=dto.getPageNum()) {
                Integer start = (pageNum-1)*pageSize;
                //分页 加上需要每页显示的数量
                Integer end = ((pageNum-1)*pageSize) + pageSize;
                timeListByUser = timeListByUser.subList(start,end);

                //判断如果当前查询的数量 小于 需要查询的分页数 进行取余 得到最后的数量 进行分页返回 比如6 每页是 5 然后多一 进行第二页返回 就是1条
            }else if(timeListByUser.size()/dto.getPageSize()<dto.getPageNum()){
                Integer start = (pageNum-1)*pageSize;
                //分页 加上取余数量
                Integer end = ((pageNum-1)*pageSize) + timeListByUser.size()%dto.getPageSize();
                timeListByUser = timeListByUser.subList(start,end);
            }
        }
        timesVo.setUserTimeReserves(timeListByUser);
        return timesVo;
    }

    @Override
    public Long getTimeListCount(Long uid) {
        LambdaQueryWrapper<JadeCroomTime> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        //设置
        lambdaQueryWrapper.eq(JadeCroomTime::getUid,uid);
        //查询总数
        long count = this.count(lambdaQueryWrapper);
        return count;
    }

    @Override
    public List<JadeReserveInfoVo> getReserveInfoList(JadeTimeLikeSampleInfo jadeTimeLikeSampleInfo) {
        IPage<JadeReserveInfoDto> jadeUserReserveVoIPage = new Page<JadeReserveInfoDto>(jadeTimeLikeSampleInfo.getPageNum(),jadeTimeLikeSampleInfo.getPageSize());
        //转换时区
        LocalDateTime localDateTimeShangHaiStart = ParmUtils.toLocalDateTimeShangHai(jadeTimeLikeSampleInfo.getStartTime());
        LocalDateTime localDateTimeShangHaiEnd = ParmUtils.toLocalDateTimeShangHai(jadeTimeLikeSampleInfo.getEndTime());
        jadeTimeLikeSampleInfo.setStartTime(localDateTimeShangHaiStart);
        jadeTimeLikeSampleInfo.setEndTime(localDateTimeShangHaiEnd);
        List<JadeReserveInfoDto> records = this.baseMapper.getReserveInfoList(jadeUserReserveVoIPage, jadeTimeLikeSampleInfo).getRecords();
        List<JadeReserveInfoVo> jadeUserReserveVos =records.stream().map((item)->{
          return  repositoryDto.toJadeReserveInfo(item);
        }).collect(Collectors.toList());
        return jadeUserReserveVos;
    }


}

package org.javasm.jade.common.web.user.service.user.service.imp;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javasm.jade.common.util.convent.UserVoConvert;
import org.javasm.jade.common.util.convent.entity.repositoryDto;
import org.javasm.jade.common.web.user.dao.user.JadeUserDao;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserRoleNavDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserByLikeSelectInfo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserInfoVo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserRoleNavVo;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 *@Description 用户服务实现类
 *@Author chen.yu
 *@Version 1.0
 */
@Service
public class JadeUserServiceImp extends ServiceImpl<JadeUserDao, JadeUser> implements JadeUserService {
    /**
     * 用户登陆类 后续需要 完善 admin用户和普通用户登陆
     * @param user
     * @return
     */
    public JadeUser getJadeUserByObj(JadeUser user){
        LambdaQueryWrapper<JadeUser> jadeUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
        //验证账号密码 和 是否有效
        jadeUserLambdaQueryWrapper.eq(JadeUser::getUserName,user.getUserName()).notIn(JadeUser::getIsVaild,1,2);
        return getOne(jadeUserLambdaQueryWrapper);
    }

    /**
     * 检查用户名是否存在
     * @param userName
     * @return
     */
    @Override
    public JadeUser checkUserName(String userName) {
        LambdaQueryWrapper<JadeUser> jadeUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
        jadeUserLambdaQueryWrapper.eq(JadeUser::getUserName,userName);
        return getOne(jadeUserLambdaQueryWrapper);
    }

    /**
     * 导航
     * @param roleId
     * @return
     */
    @Override
    public List<JadeUserRoleNavVo> getUserPermissions(Long roleId) {
        List<JadeUserRoleNavDto> dbList = this.baseMapper.getUserPermissions(roleId);
        //转换vo
        List<JadeUserRoleNavVo> userPermissions = dbList.stream().map((item)->{
            return repositoryDto.toJadeUserRoleNavVo(item);
        }).collect(Collectors.toList());
        return userPermissions;
    }

    /**
     * 获取用户信息
     * @param jadeUserByLikeSelectInfo
     * @return
     */
    @Override
    public List<JadeUserInfoVo> getLikeUsers(JadeUserByLikeSelectInfo jadeUserByLikeSelectInfo) {
        List<JadeUser> likeUsers = this.baseMapper.getLikeUsers(jadeUserByLikeSelectInfo);
        List<JadeUserInfoVo> collect = likeUsers.stream().map((item) -> {
            JadeUserInfoVo convertJadeUserInfo = UserVoConvert.toConvertJadeUserInfo(item);
            return convertJadeUserInfo;
        }).collect(Collectors.toList());
        return collect;
    }

}

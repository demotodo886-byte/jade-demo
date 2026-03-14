package org.javasm.jade.common.web.user.service.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserRoleNavDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserByLikeSelectInfo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserInfoVo;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserRoleNavVo;

import java.util.List;


/**
 *@Description 用户服务类
 *@Author chen.yu
 *@Version 1.0
 */
public interface JadeUserService extends IService<JadeUser> {
    JadeUser getJadeUserByObj(JadeUser user);
    JadeUser checkUserName(String userName);
    List<JadeUserRoleNavVo> getUserPermissions(Long roleId);
    List<JadeUserInfoVo> getLikeUsers(JadeUserByLikeSelectInfo jadeUserSampleInfo);


}

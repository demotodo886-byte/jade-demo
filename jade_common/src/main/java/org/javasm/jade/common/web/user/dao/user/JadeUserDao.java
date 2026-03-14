package org.javasm.jade.common.web.user.dao.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.repository.JadeUserRoleNavDto;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserByLikeSelectInfo;

import java.util.List;


/**
 *@Description 用户数据层接口
 *@Author chen.yu
 *@Version 1.0
 */
public interface JadeUserDao extends BaseMapper<JadeUser> {
    public List<JadeUserRoleNavDto> getUserPermissions(Long roleId);
    public List<JadeUser> getLikeUsers(JadeUserByLikeSelectInfo jadeUserByLikeSelectInfo);
}

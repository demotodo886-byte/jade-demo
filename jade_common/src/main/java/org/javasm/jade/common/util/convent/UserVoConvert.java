package org.javasm.jade.common.util.convent;

import org.javasm.jade.common.util.FileNameUtil;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.vo.user.JadeUserInfoVo;
import org.springframework.beans.BeanUtils;

/**
 * User VO模型渲染转换器
 */
public class UserVoConvert {
    public static JadeUserInfoVo toConvertJadeUserInfo(JadeUser jadeUser){
        if(jadeUser == null){
            return null;
        }
        JadeUserInfoVo jadeUserInfoVo = new JadeUserInfoVo();
        BeanUtils.copyProperties(jadeUser,jadeUserInfoVo);
        jadeUserInfoVo.setDepartmentId(String.valueOf(jadeUser.getDepartmentId()));
        if(jadeUserInfoVo.getHeadPic() != null && jadeUserInfoVo.getHeadPic() != ""){
            try {
                jadeUserInfoVo.setHeadPic(FileNameUtil.getRequestImagePath(jadeUserInfoVo.getHeadPic()));
            }catch (Exception e){
                jadeUserInfoVo.setHeadPic(null);

            }
        }
        return jadeUserInfoVo;
    }
}

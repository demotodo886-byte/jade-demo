package org.javasm.jade.web.user.controller;

import org.javasm.jade.common.annotation.Shield;
import org.javasm.jade.common.util.FileNameUtil;
import org.javasm.jade.common.exception.JadeExceptionEnum;
import org.javasm.jade.common.util.ParmUtils;
import org.javasm.jade.common.util.R;
import org.javasm.jade.common.web.user.entity.JadeUser;
import org.javasm.jade.common.web.user.entity.dto.user.JadeUserSampleInfo;
import org.javasm.jade.common.web.user.service.user.service.JadeUserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;

@RestController
@RequestMapping("/common")
public class updateUserInfoController {
    @Resource
    JadeUserService jadeUserService;
    @PutMapping("/updateUserHeadPic")
    @Transactional
    @Shield
    public R updateUserImage(@RequestParam(value = "head_pic",defaultValue = "") MultipartFile file,@RequestParam(value = "uid") Long uid){
        //图片随机命名
       String fileName = FileNameUtil.getFileName(6,file.getOriginalFilename());
        try (
                BufferedInputStream bufferedInputStream = new BufferedInputStream(file.getInputStream());
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(FileNameUtil.getFileOutPath(fileName)));
                ){

            int len = -1;
            //经典循环
            byte[] bytes =new byte[1024];
            while ((len  = bufferedInputStream.read(bytes)) != -1){
                bufferedOutputStream.write(bytes,0,len);
                bufferedOutputStream.flush();
            }
        }catch (IOException e) {
            //抛出文件上传失败异常
            throw JadeExceptionEnum.FILE_UPLOAD_ERROR.getJadeException();
        }
        String requestImagePath = FileNameUtil. getRequestImagePath(fileName);
        JadeUser jadeUser = new JadeUser();
        jadeUser.setUid(uid);
        jadeUser.setHeadPic(fileName);
        jadeUserService.updateById(jadeUser);
        return R.ok(requestImagePath);
    }


    @PutMapping("/updateUserSampleInfo")
    @Transactional
    @Shield
    public R updateUserInfo(@RequestBody JadeUserSampleInfo jadeUserSampleInfo){
        if (!ParmUtils.isVaildata(jadeUserSampleInfo,jadeUserSampleInfo.getUid())) {
            throw JadeExceptionEnum.EXCEPTION_BY_SQL_ERROR.getJadeException();
        }

        JadeUser jadeUser = new JadeUser();
        jadeUser.setUid(jadeUserSampleInfo.getUid());
        jadeUser.setEmail(jadeUserSampleInfo.getEmail());
        jadeUser.setPhone(jadeUserSampleInfo.getPhone());
        jadeUserService.updateById(jadeUser);
        return R.ok();
    }
}

package org.javasm.jade.common.exception;


import lombok.Getter;

/**
 * 异常枚举
 */
@Getter
public enum JadeExceptionEnum {
    EXCEPTION_BY_NULL("未登录","E30001"),
    EXCEPTION_BY_INVALID_DATA("非法数据","E30002"),
    EXCEPTION_BY_SQL_ERROR("数据不合法","E30003"),
    EXCEPTION_BY_DUPLICATE_EXCEPTION("用户名已存在","E30004"),
    EXCEPTION_BY_INVALID_CREDENTIALS("用户凭据错误","E30005"),
    EXCEPTION_BY_NO_PERMISSIONS("该用户无任何权限,请联系管理员","E30006"),
    EXCEPTION_BY_NO_FAILURE("操作失败,数据已被他人修改，或服务器错误，请重新尝试","E30007"),
    EXCEPTION_BY_NO_DATA("未查询到任何数据","E30008"),
    EXCEPTION_BY_NO_USER("未查询到任何数据","E30009"),
    FILE_UPLOAD_ERROR("上传文件失败，请稍后重新尝试上传","E30010"),
    FILE_ERROR("文件错误，请稍后重新尝试上传","E30011"),
    TOKEN_ERROR("token异常，登录状态错误请重新登录","E40001"),
    SERVER_ERROR("服务器状态错误","E00001");
    private JadeException jadeException;

     JadeExceptionEnum(String msg,String code){
        this.jadeException = new JadeException(msg,code);
    }
}

package org.javasm.jade.common.util;

import lombok.Data;
import org.javasm.jade.common.exception.JadeException;

/**
 * 统一格式返回数据
 */
@Data
public class R {
    private String msg;
    private String rCode;
    private Object data;

    public static R ok(Object object){
        R r = new R();
        r.setData(object);
        r.setRCode("20001");
        r.setMsg("操作成功");
        return r;
    }

    public static R error(JadeException jadeException){
        R r = new R();

        r.setMsg(jadeException.getMsg());
        r.setRCode(jadeException.getErrorCode());
        return r;
    }

    public static R ok(){
        R r = new R();
        r.setRCode("20001");
        r.setMsg("操作成功");
        return r;
    }


    private R(){
    }
}

package org.javasm.jade.common.util;

import org.javasm.jade.common.exception.JadeExceptionEnum;

import java.io.File;
import java.util.concurrent.ThreadLocalRandom;

public class FileNameUtil {
    private static String filePath = "/usr/docker/Jade/jade-deploy/images/";
    private static String requestPath = "http://localhost:8088/images/";
    private static ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();

    public static String getFileName(Integer len, String fileName) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < len; i++) {
            //随机生成26个英文字母
            int anInt = threadLocalRandom.nextInt(26) + 97;
            //追加到后面
            stringBuilder.append((char) (anInt));

        }
        int i = fileName.lastIndexOf(".");
        if (i == -1) {
            return null;
        } else {
            //截取后缀
            stringBuilder.append(fileName.substring(i, fileName.length()));
        }
        return stringBuilder.toString();
    }

    public static String getFileOutPath(String fileName) {
        File file = new File(filePath);

        if (!file.exists()) {
            file.mkdirs();
        }

        return filePath+fileName;
    }

    public static String getRequestImagePath(String baseName) {
        File file = new File(filePath+baseName);

        if (!file.exists()) {
            throw JadeExceptionEnum.FILE_ERROR.getJadeException();
        }

        return requestPath+baseName;
    }

}

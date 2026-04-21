package com.lesheng.utils;


import java.util.UUID;

/**
 * 获取uuid
 *
 * @author xphu
 * @version 1.0
 * @date 2023/11/27
 * @company lesheng.com
 **/
public class UUIDKeyGenerator
{
    /**
     * 获取UUID
     *
     * @return
     */
    public static String getUUID()
    {
        String s = UUID.randomUUID().toString();
        // 去掉“-”符号
        return s.substring(0, 8) + s.substring(9, 13) + s.substring(14, 18) + s.substring(19, 23)
                + s.substring(24);
    }

    /**
     * @Title: getUUID
     * @Description: 一次获取多个UUID 主键值
     * @param: @param number 需要获得的UUID数量
     * @param: @return
     * @return: String[] 返回类型
     * @throws:
     */
    public static String[] getUUID(int number)
    {
        if (number < 1)
        {
            return null;
        }
        String[] ss = new String[number];
        for (int i = 0; i < number; i++ )
        {
            ss[i] = getUUID();
        }
        return ss;
    }
}

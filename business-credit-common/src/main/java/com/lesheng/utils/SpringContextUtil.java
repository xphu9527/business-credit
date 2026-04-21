package com.lesheng.utils;


/**
 * 公共方法类
 *
 * @author 1002800
 * @version 1.0
 * @since 2021/01/04
 */
import org.springframework.context.ApplicationContext;


public class SpringContextUtil
{
    private static ApplicationContext applicationContext;

    public static ApplicationContext getApplicationContext()
    {
        return applicationContext;
    }

    public static void setApplicationContext(ApplicationContext applicationContext)
    {
        SpringContextUtil.applicationContext = applicationContext;
    }

    /**
     * 根据类型获取bean
     *
     * @param cls
     * @param <T>
     * @return
     */
    public static <T> T getBean(Class<T> cls)
    {
        return applicationContext.getBean(cls);
    }
}

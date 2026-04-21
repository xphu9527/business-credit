package com.lesheng;

import com.lesheng.utils.SpringContextUtil;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.lesheng")
@MapperScan("com.lesheng.mapper")
@EnableScheduling
public class BusinessServerApplication {
    /**
     * Spring Boot应用程序的主入口方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 启动Spring Boot应用程序，并创建可配置的应用上下文
        ConfigurableApplicationContext applicationContext = SpringApplication.run(BusinessServerApplication.class, args);
        // 设置Spring上下文工具类，以便在其他地方能够获取到应用上下文
        SpringContextUtil.setApplicationContext(applicationContext);
    }
}

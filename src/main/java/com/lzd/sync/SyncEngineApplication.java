package com.lzd.sync;

import com.lzd.sync.config.SyncProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        JdbcTemplateAutoConfiguration.class
})
@EnableConfigurationProperties(SyncProperties.class)
public class SyncEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(SyncEngineApplication.class, args);

    }

}

/**
 * exclude = 从自启动名单划掉，不是删代码
 * 排除谁就得自己补谁
 * @EnableConfigurationProperties(SyncProp erties.class)
 * 这个只是说明书，告诉Spring这个类的字段要和yml的app，sync对上
 * 但是spring不会主动扫描他--必须有地方把他登记进容器
 * 两种方式二选一
 * 方式A：在哪用，在那等级
 * @EnableConfigurtaionProperties(SyncProperties.class)
 * 方式B；在启动类上加扫描，自动收编某个包下的所有@ConfigurationProperties类
 * @ConfigyrationProperties（”com.lzd.sync')
 *
 * 为什么要用EnableConfigurataionProperties，因为配置类只有SyncProperties一个，显示写出来，比全局扫描好读
 */
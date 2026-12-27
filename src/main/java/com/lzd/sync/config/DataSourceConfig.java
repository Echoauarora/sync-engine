package com.lzd.sync.config;


import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * 双数据源：源库（读业务表）+目标库（写副本+引擎元数据）
 */
@Configuration(proxyBeanMethods = false)
public class DataSourceConfig {
    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.source")
    public HikariDataSource sourceDataSource(){
        return new HikariDataSource();
    }//为什么用HikariCP做数据库的连接池，不用阿里的Druid，因为HiKariCP是boot默认，零额外依赖，性能长期拍第一，默认集成，性能，而且也不需要Druid那套监控面板

    @Bean
    @ConfigurationProperties("app.datasource.target")
    public HikariDataSource targetDataSource(){
        return new HikariDataSource();
    }

    @Bean
    @Primary
    public JdbcTemplate sourceJdbcTemplate(@Qualifier("sourceDataSource")DataSource ds){
        JdbcTemplate template = new JdbcTemplate(ds);
        template.setFetchSize(1000);
        template.setQueryTimeout(30);
        return template;
    }

    @Bean
    public JdbcTemplate targetJdbcTemplete(@Qualifier("targetDataSource")DataSource ds){
        JdbcTemplate template = new JdbcTemplate(ds);
        template.setQueryTimeout(30);
        return template;
    }
}

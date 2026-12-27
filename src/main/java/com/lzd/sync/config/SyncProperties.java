package com.lzd.sync.config;


import com.lzd.sync.meta.TableMeta;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * app.sync.*绑定
 * page-size：每次从源库中捞多少行
 * batch-size：每批发给目标库多少行
 */
@ConfigurationProperties(prefix = "app.sync")
public record SyncProperties(int pageSize, int batchSize, List<TableMeta> tables){
    public SyncProperties {
        //因为这个SyncProperties只在运行时跑一次，绑定yml时，没配的话-》配成0或负数，给他个安全值
        if (pageSize <=0){
            pageSize = 1000;
        }
        if (batchSize <= 0){
            batchSize = 500;
        }
        if(batchSize>pageSize){
            batchSize = pageSize;
        }
    }
}

/**
 * 这个判断时batchsize是攒够多少条sql然后一次性upsert给目标库-》清空
 * 如果一页只有5000行，batchsize=8000，永远攒不够
 * 为什么要拆分成两层，不再syncProperites一次写进去table是否为null
 * 因为报错信息，如过table的判空写在这紧凑构造器里，报错只会包IllegralStateException（table不能为空）
 * 还得回去看yml是否写漏，但在registry，他能告诉你已经配置了哪写表，排查路径更短
 * 原则是数值兜底放在绑定层，语义校验放在使用层，同一件事之校验一次，两处都判不算错，但会让错误到底谁负责变模糊
 *
 * 这里的pagesize = 1000 是在给构造器参数重新赋值 compact constructor允许这么写，赋值完会自动落到字段上
 * 这就是默认值+赋值兜底的省市写法，不需要@DefaultValue.
 */
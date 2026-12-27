package com.lzd.sync.web;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理接口，p0只有ping，用来验收双数据库源都通了
 */
@RestController
@RequestMapping("/api/sync")
public class SyncAdminController {
    private final JdbcTemplate sourceJdbc;
    private final JdbcTemplate targetJdbc;

    public SyncAdminController(@Qualifier("sourceJdbcTemplate")JdbcTemplate sourceJdbc,
                               @Qualifier("targetJdbcTemplete")JdbcTemplate targetJdbc) {
        this.sourceJdbc = sourceJdbc;
        this.targetJdbc = targetJdbc;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping(){
        Map<String, Object> result = new LinkedHashMap<>();
        /**
         * 为什么用LinkedHashMap而不是用Map.of:Map.of的迭代顺序是随机的
         * 每次刷新Json字段顺序都不一样，看起来像bug玄学，LinkedHahsmap保证的是put顺序输出，验收舒服
         *
         */
        result.put("app","sumc-engine");
        result.put("javaVersion",System.getProperty("java.version"));
        result.put("sourceDb",sourceJdbc.queryForObject("SELECT VERSION()",String.class));
        result.put("targetDb",targetJdbc.queryForObject("SELECT VERSION()",String.class));
        result.put("sourceOrderRows",countQuietly(sourceJdbc,"SELECT COUNT(*) FROM t_order"));
        result.put("targetOrderRows",countQuietly(targetJdbc,"SELECT COUNT(*) FROM t_order"));
        return result;
    }

    private long countQuietly(JdbcTemplate template,String sql){
       try{ Long l = template.queryForObject(sql, Long.class);
//        if(l==null){
//            return 0L;
//        }else{
//            return l;
//        }
        return l==null?0:l;
       }catch (Exception e){
           return -1;//这里吞异常返回-1是故意的，ping的职责是报健康状态，不该因为某张表还不存在就整个500
       }
    }

}

package com.xc.adapter.db;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 分页必须写死 DbType。达梦产品名常为 DM DBMS，自动探测会退化成内存分页。
 */
@Configuration
@MapperScan(basePackages = "com.xc", annotationClass = Mapper.class)
public class MybatisPlusConfig {

    @Value("${xc.db-type:dm}")
    private String dbType;

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(resolveDbType());
        pagination.setMaxLimit(1000L);
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }

    private DbType resolveDbType() {
        switch (dbType.toLowerCase()) {
            case "kb":
            case "kingbase":
            case "kingbasees":
                return DbType.KINGBASE_ES;
            case "mysql":
                return DbType.MYSQL;
            case "dm":
            default:
                return DbType.DM;
        }
    }
}

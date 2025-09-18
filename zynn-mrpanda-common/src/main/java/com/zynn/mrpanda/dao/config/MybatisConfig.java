package com.zynn.mrpanda.dao.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TableNameHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.DynamicTableNameInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.config.DevProfileCondition;
import com.zynn.mrpanda.common.interceptor.SqlCheckInterceptor;
import com.zynn.mrpanda.common.util.ThreadLocalDataHelper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: dingpengkai
 * @date: 2024/5/29 11:54
 */
@Configuration
@MapperScan(basePackages = "com.zynn.mrpanda.dao.mapper")
public class MybatisConfig {

    @Bean
    @Conditional(DevProfileCondition.class)
    public SqlCheckInterceptor sqlCheckInterceptor() {
        return new SqlCheckInterceptor();
    }

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        //动态表名拦截器
        DynamicTableNameInnerInterceptor dynamicTabNameInterceptor = new DynamicTableNameInnerInterceptor();
        Map<String, TableNameHandler> tableNameHandlerMap = new HashMap<>();
        //动态设置表名
        tableNameHandlerMap.put("file", (sql, tableName) -> {
            //文件表动态表名
            return ThreadLocalDataHelper.getData(IConsts.FILE_TABLE_NAME_KEY);
        });
        dynamicTabNameInterceptor.setTableNameHandlerMap(tableNameHandlerMap);
        interceptor.addInnerInterceptor(dynamicTabNameInterceptor);
        // 添加乐观锁拦截器
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        //分页拦截器
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

}

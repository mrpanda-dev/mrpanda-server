package com.zynn.mrpanda.common.config;

import cn.hutool.core.util.StrUtil;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * 测试 @Condition
 *
 * @author: dingpengkai (dingpengkai@shanshu.ai)
 * @date: 2021/03/29 14:09
 */
public class DevProfileCondition implements Condition {

	/**
	 * spring.profiles.active 环境判断
	 * @param conditionContext
	 * @param annotatedTypeMetadata
	 * @return
	 */
	@Override
	public boolean matches(ConditionContext conditionContext, AnnotatedTypeMetadata annotatedTypeMetadata) {
		return StrUtil.equalsAnyIgnoreCase(conditionContext.getEnvironment().getActiveProfiles()[0], "local");
	}

}

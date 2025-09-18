package com.zynn.mrpanda.service.config;

import com.zynn.mrpanda.common.enums.BizEnum;
import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author dingpengkai
 * @date 2024-07-18
 */
@Component
@ConfigurationProperties(prefix = "biz")
@Data
@ToString
public class BizProperties {

    private List<BizEnum> segment;

}

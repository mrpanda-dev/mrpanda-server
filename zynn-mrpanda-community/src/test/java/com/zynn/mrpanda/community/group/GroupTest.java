package com.zynn.mrpanda.community.group;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import com.zynn.mrpanda.community.CommunityApplication;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupSaveParam;
import com.zynn.mrpanda.service.CommtyGroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.HashSet;

/**
 * @Description:
 * @Author: XingWeiLei
 */
@SpringBootTest(classes = CommunityApplication.class)
@RunWith(SpringRunner.class)
public class GroupTest {

    @Resource
    private CommtyGroupService commtyGroupService;

    @BeforeEach
    public void setUp() {
        // 模拟用户登录，设置用户ID为15
        StpUtil.login(15L);
    }
    @Test
    public void buildGroup() {
        for (int i=1; i<=200; i++) {
            commtyGroupService.save(new CommtyGroupSaveParam("测试群2"+i, RandomUtil.randomInt(1,6),new HashSet<>()));
        }
    }

}

package com.zynn.mrpanda.community.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.vo.CommtySearchAddrBookUserVO;
import com.zynn.mrpanda.model.vo.CommtySearchUserVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.zynn.mrpanda.service.CommtyUserService;
import com.zynn.mrpanda.model.vo.CommtyUserVO;

/**
 * 用户相关接口
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/user")
public class CommtyUserController {

    @Autowired
    private CommtyUserService commtyUserService;


    /**
     * 查询社区聊天-个人信息表信息
     */
    @GetMapping("/extend")
    public R<CommtyUserVO> queryExtend() {
        return R.ok(commtyUserService.queryExtend(StpUtil.getLoginIdAsLong()));
    }

    /**
     * 包装获取个人信息(包括昵称、是否好友)
     */
    @GetMapping("/{accountId}/info")
    public R<CommtySearchUserVO> queryUserInfo(@PathVariable(value = "accountId") Long accountId) {
        return R.ok(commtyUserService.queryUserInfo(accountId));
    }

    /**
     * 根据手机号、邮箱查询用户信息
     */
    @GetMapping("/search/{account}")
    public R<Long> searchUserByAccount(@PathVariable(value = "account") String account) {
        return R.ok(commtyUserService.searchUserByAccount(account));
    }

    /**
     * 根据用户名查询用户好友、群信息
     */
    @PostMapping("/addrbook/search")
    public R<CommtySearchAddrBookUserVO> searchUserByName(@RequestBody String userName) {
        JSONObject jsonObject = JSONObject.parseObject(userName);
        if (ObjectUtil.isNull(jsonObject) || ObjectUtil.isEmpty(jsonObject.getString("searchName"))) {
            return R.ok(new CommtySearchAddrBookUserVO());
        }
        return R.ok(commtyUserService.searchUserByName(jsonObject.getString("searchName")));
    }





}

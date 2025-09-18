package com.zynn.mrpanda.api.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.service.task.strategy.ShareTaskCompletionSrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author caibq
 * @date 2025/8/11
 * @description:
 */
@Slf4j
@RestController
@RequestMapping("/twitter")
public class TwitterController {
    @Autowired
    private ShareTaskCompletionSrategy shareTaskCompletionSrategy;


    @SaIgnore
    @GetMapping("/callback")
    public void callback(@RequestParam("oauth_token") String oauthToken,
                              @RequestParam("oauth_verifier") String oauthVerifier, HttpServletResponse response){
        shareTaskCompletionSrategy.shareTwitterCallback(oauthToken, oauthVerifier,response);
    }


}

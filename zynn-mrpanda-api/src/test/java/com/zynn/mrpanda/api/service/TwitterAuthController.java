//package com.zynn.mrpanda.api.service;
//
//import cn.dev33.satoken.annotation.SaIgnore;
//import com.zynn.mrpanda.common.result.R;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.web.bind.annotation.*;
//import twitter4j.Twitter;
//import twitter4j.TwitterException;
//import twitter4j.TwitterFactory;
//import twitter4j.auth.AccessToken;
//import twitter4j.auth.RequestToken;
//
//import javax.annotation.Resource;
//import java.util.concurrent.TimeUnit;
//
//@Slf4j
//@RestController
//@RequestMapping("/twitter")
//public class TwitterAuthController {
//
//    @Value("${twitter4j.oauth.consumerKey}")
//    private String consumerKey;
//
//    @Value("${twitter4j.oauth.consumerSecret}")
//    private String consumerSecret;
//
//    @Value("${twitter.callbackUrl}")
//    private String callbackUrl;
//
//    @Resource
//    private RedisTemplate<String, Object> redisTemplate;
//
//    /**
//     * 1. 获取Twitter授权URL
//     * @param userId 用户ID
//     * @return 授权URL
//     */
//    @SaIgnore
//    @GetMapping("/authorize")
//    public R<String> authorize(@RequestParam String userId) {
//        log.info("=== 开始Twitter授权，用户ID: {} ===", userId);
//
//        try {
//            // 检查用户是否已经授权
//            String existingToken = (String) redisTemplate.opsForValue().get("twitter:accessToken:" + userId + ":token");
//            if (existingToken != null) {
//                log.info("用户{}已授权Twitter，无需重新授权", userId);
//                return R.ok("用户已授权，无需重新授权");
//            }
//
//            Twitter twitter = new TwitterFactory().getInstance();
//            twitter.setOAuthConsumer(consumerKey, consumerSecret);
//            RequestToken requestToken = twitter.getOAuthRequestToken(callbackUrl);
//
//            // 存储到Redis，设置过期时间
//            String redisKey = "twitter:requestToken:" + userId;
//            redisTemplate.opsForValue().set(redisKey + ":token", requestToken.getToken(), 10, TimeUnit.MINUTES);
//            redisTemplate.opsForValue().set(redisKey + ":secret", requestToken.getTokenSecret(), 10, TimeUnit.MINUTES);
//
//            // 同时存储userId和oauthToken的映射关系
//            redisTemplate.opsForValue().set("twitter:userId:" + requestToken.getToken(), userId, 10, TimeUnit.MINUTES);
//
//            log.info("Twitter授权URL生成成功，用户ID: {}, 授权URL: {}", userId, requestToken.getAuthorizationURL());
//            return R.ok(requestToken.getAuthorizationURL());
//
//        } catch (TwitterException e) {
//            log.error("生成Twitter授权URL失败，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
//            return R.error("生成授权URL失败：" + e.getMessage());
//        } catch (Exception e) {
//            log.error("Twitter授权异常，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
//            return R.error("授权异常：" + e.getMessage());
//        }
//    }
//
//    /**
//     * 2. 处理Twitter回调，获取AccessToken
//     * @param oauthToken OAuth Token
//     * @param oauthVerifier OAuth Verifier
//     * @return 授权结果
//     */
//    @SaIgnore
//    @GetMapping("/callback")
//    public R<String> callback(@RequestParam("oauth_token") String oauthToken,
//                              @RequestParam("oauth_verifier") String oauthVerifier) {
//        log.info("=== Twitter回调处理，oauthToken: {}, oauthVerifier: {} ===", oauthToken, oauthVerifier);
//
//        try {
//            // 先通过oauthToken找到userId
//            String userId = (String) redisTemplate.opsForValue().get("twitter:userId:" + oauthToken);
//            if (userId == null) {
//                log.error("找不到对应的用户信息，oauthToken: {}", oauthToken);
//                return R.error("授权失败：找不到对应的用户信息");
//            }
//
//            // 然后用userId获取requestToken信息
//            String requestTokenToken = (String) redisTemplate.opsForValue().get("twitter:requestToken:" + userId + ":token");
//            String requestTokenSecret = (String) redisTemplate.opsForValue().get("twitter:requestToken:" + userId + ":secret");
//
//            if (requestTokenToken == null || requestTokenSecret == null) {
//                log.error("requestToken信息不存在或已过期，用户ID: {}", userId);
//                return R.error("授权失败：requestToken信息不存在或已过期");
//            }
//
//            RequestToken requestToken = new RequestToken(requestTokenToken, requestTokenSecret);
//
//            Twitter twitter = new TwitterFactory().getInstance();
//            twitter.setOAuthConsumer(consumerKey, consumerSecret);
//            AccessToken accessToken = twitter.getOAuthAccessToken(requestToken, oauthVerifier);
//            // 存储AccessToken到Redis
//            redisTemplate.opsForValue().set("twitter:accessToken:" + userId + ":token", accessToken.getToken(), 24, TimeUnit.HOURS);
//            redisTemplate.opsForValue().set("twitter:accessToken:" + userId + ":secret", accessToken.getTokenSecret(), 24, TimeUnit.HOURS);
//
//            // 清理临时数据
//            redisTemplate.delete("twitter:requestToken:" + userId + ":token");
//            redisTemplate.delete("twitter:requestToken:" + userId + ":secret");
//            redisTemplate.delete("twitter:userId:" + oauthToken);
//
//            log.info("Twitter授权成功，用户ID: {}, accessToken: {}", userId, accessToken.getToken());
//            return R.ok("授权成功！accessToken: " + accessToken.getToken());
//
//        } catch (TwitterException e) {
//            log.error("Twitter授权失败，oauthToken: {}, 错误: {}", oauthToken, e.getMessage(), e);
//            return R.error("授权失败：" + e.getMessage());
//        } catch (Exception e) {
//            log.error("Twitter回调处理异常，oauthToken: {}, 错误: {}", oauthToken, e.getMessage(), e);
//            return R.error("回调处理异常：" + e.getMessage());
//        }
//    }
//
//    /**
//     * 3. 代表用户发推
//     * @param userId 用户ID
//     * @param content 推文内容
//     * @return 发推结果
//     */
//    @SaIgnore
//    @PostMapping("/tweet")
//    public R<String> tweet(@RequestParam String userId, @RequestParam String content) {
//        log.info("=== 开始发推，用户ID: {}, 内容: {} ===", userId, content);
//
//        try {
//            // 验证内容长度
//            if (content == null || content.trim().isEmpty()) {
//                return R.error("推文内容不能为空");
//            }
//            if (content.length() > 280) {
//                return R.error("推文内容不能超过280个字符");
//            }
//
//            // 从Redis获取AccessToken
//            String accessTokenString = (String) redisTemplate.opsForValue().get("twitter:accessToken:" + userId + ":token");
//            String accessTokenSecret = (String) redisTemplate.opsForValue().get("twitter:accessToken:" + userId + ":secret");
//
//            if (accessTokenString == null || accessTokenSecret == null) {
//                log.error("用户{}未授权Twitter或授权已过期", userId);
//                return R.error("用户未授权推特或授权已过期，请重新授权");
//            }
//
//            // 创建AccessToken对象
//            AccessToken accessToken = new AccessToken(accessTokenString, accessTokenSecret);
//
//            // 发推
//            Twitter twitter = new TwitterFactory().getInstance();
//            twitter.setOAuthConsumer(consumerKey, consumerSecret);
//            twitter.setOAuthAccessToken(accessToken);
//
//            twitter.updateStatus(content);
//
//            log.info("发推成功，用户ID: {}, 内容: {}", userId, content);
//            return R.ok("发推成功！");
//
//        } catch (TwitterException e) {
//            log.error("发推失败，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
//            return R.error("发推失败：" + e.getMessage());
//        } catch (Exception e) {
//            log.error("发推异常，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
//            return R.error("发推异常：" + e.getMessage());
//        }
//    }
//
//
//
//}

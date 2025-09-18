package com.zynn.mrpanda.service.task.strategy;

import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.event.UserTaskSuccessEvent;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.entity.Task;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import com.zynn.mrpanda.model.param.TaskParam;
import com.zynn.mrpanda.service.FileService;
import com.zynn.mrpanda.service.MerchantService;
import com.zynn.mrpanda.service.TaskService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import twitter4j.Twitter;
import twitter4j.TwitterFactory;
import twitter4j.auth.AccessToken;
import twitter4j.auth.RequestToken;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author caibq
 * @date 2025/8/1
 * @description: 分享任务
 */
@Slf4j
@Component
public class ShareTaskCompletionSrategy {

    @Value("${twitter4j.oauth.consumerKey}")
    private String consumerKey;

    @Value("${twitter4j.oauth.consumerSecret}")
    private String consumerSecret;

    @Value("${xxxxxxx}")
    private String callbackUrl;

    @Value("${huawei.obs.access-point:xxxxxxx}")
    private String obsAccessPoint;

    @Resource
    private TaskService taskService;

    @Resource
    private FileService fileService;

    @Resource
    private UnifiedAuthService unifiedAuthService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    private RestTemplate restTemplate = new RestTemplate();

    private static final String TWITTER_REQUEST_TOKEN_KEY = RedisConsts.TwitterEnum.TWITTER_REQUEST_TOKEN_KEY.getKey();
    private static final String TWITTER_AUTH_PARAM_KEY = RedisConsts.TwitterEnum.TWITTER_AUTH_PARAM_KEY.getKey();

//    "xxxxxxx/zynn-mrpanda/2025/06/19/834e7495e96644cbaa6de358126fd39cA2560.png"
    private static final String DEFAULT_IMAGE_URL = "xxxxxxx/zynn-mrpanda/2025/08/13/a3f2ba14ee441fea575cA20.png";


    // 存储文案的Map
    private static final Map<String, String> CONTENT_MAP = new HashMap<>();

    static {
        // 无任务ID时的自由发帖文案
        CONTENT_MAP.put("FREE_POST_zh_cn",
                "自由生长，无限放大！\n边玩边赚，让你的生活变得更精彩！");

        CONTENT_MAP.put("FREE_POST_zh_tw",
                "自由生長，無限放大！\n邊玩邊賺，讓你的生活變得更精彩！");

        CONTENT_MAP.put("FREE_POST_en",
                "Grow Free. Expand Boundlessly!\nPlay & Earn — Unlock Extraordinary Living!");

        // 有任务ID时的任务发帖文案（包含商家名称占位符）
        CONTENT_MAP.put("TASK_POST_zh_cn",
                "欢迎您来%s！各种有趣的任务玩法等您来探索哦~\n自由生长，无限放大！\n边玩边赚，让你的生活变得更精彩！");

        CONTENT_MAP.put("TASK_POST_zh_tw",
                "歡迎您來%s！各種有趣的任務玩法等您來探索哦~\n自由生長，無限放大！\n邊玩邊賺，讓你的生活變得更精彩！");

        CONTENT_MAP.put("TASK_POST_en",
                "Welcome to %s!\n" +
                        "Discover thrilling missions and gameplay features awaiting your exploration`Grow Free. Expand Boundlessly!\n" +
                        "Play & Earn — Unlock Extraordinary Living!");
    }



    /**
     * 分享到推特
     */
    public String shareToTwitter(TaskParam param, Long userId) {
        log.info("=== 开始Twitter授权，用户ID: {} ===", userId);

        try {
            Twitter twitter = new TwitterFactory().getInstance();
            twitter.setOAuthConsumer(consumerKey, consumerSecret);
            RequestToken requestToken = twitter.getOAuthRequestToken(callbackUrl);

            String oauthToken = requestToken.getToken();
            String oauthTokenSecret = requestToken.getTokenSecret();
            String redisKey = TWITTER_REQUEST_TOKEN_KEY+userId;

            redisTemplate.opsForValue().set(redisKey +  ":token", oauthToken, 10, TimeUnit.MINUTES);
            redisTemplate.opsForValue().set(redisKey +  ":secret", oauthTokenSecret, 10, TimeUnit.MINUTES);

            // 保存授权参数
            String key = TWITTER_AUTH_PARAM_KEY + oauthToken;
            Map<String, Object> map = new HashMap<>(2);
            map.put("userId", userId);
            map.put("taskId", param.getTaskId());
            map.put("language",   LocaleContextHolder.getLocale().toString());
            map.put("merchantId", param.getMerchantId());
            redisTemplate.opsForHash().putAll(key, map);
            redisTemplate.expire(key, 10, TimeUnit.MINUTES);


            log.info("Twitter授权URL生成成功，用户ID: {}, 授权URL: {}", userId, requestToken.getAuthorizationURL());
            return requestToken.getAuthorizationURL();

        } catch (Exception e) {
            log.error("Twitter授权异常，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
            throw AppException.ofInternal();
        }

    }


    /**
     * 分享到Instagram
     */
    public String shareToInstagram(TaskParam param, Long userId) {
        // 调用Instagram分享服务
        return "Instagram分享成功";
    }

    /***
     * 推特授权回调
     * @param oauthToken
     * @param oauthVerifier
     * @param httpServletResponse
     * @return
     */
    public void shareTwitterCallback(String oauthToken, String oauthVerifier, HttpServletResponse httpServletResponse){

        Map<Object, Object> entries = redisTemplate.opsForHash().entries(TWITTER_AUTH_PARAM_KEY + oauthToken);

        String userId = Optional.ofNullable(entries.get("userId"))
                .map(String::valueOf)
                .orElse(null);
        String merchantId = Optional.ofNullable(entries.get("merchantId"))
                .map(String::valueOf)
                .orElse(null);
        Long taskId = Optional.ofNullable(entries.get("taskId"))
                .map(String::valueOf)
                .map(Long::valueOf)
                .orElse(null);
        String language = Optional.ofNullable(entries.get("language"))
                .map(String::valueOf)
                .orElse(Locale.TRADITIONAL_CHINESE.getCountry());

        String requestTokenToken = (String) redisTemplate.opsForValue().get(TWITTER_REQUEST_TOKEN_KEY + userId + ":token");
        String requestTokenSecret = (String) redisTemplate.opsForValue().get(TWITTER_REQUEST_TOKEN_KEY + userId + ":secret");

        if (requestTokenToken != null && requestTokenSecret != null) {
            try {
                RequestToken requestToken = new RequestToken(requestTokenToken, requestTokenSecret);
                Twitter twitter = new TwitterFactory().getInstance();
                twitter.setOAuthConsumer(consumerKey, consumerSecret);
                AccessToken accessToken = twitter.getOAuthAccessToken(requestToken, oauthVerifier);
                String userAccessToken = accessToken.getToken();
                String userAccessTokenSecret = accessToken.getTokenSecret();


                redisTemplate.delete(TWITTER_REQUEST_TOKEN_KEY+ userId + ":token");
                redisTemplate.delete(TWITTER_REQUEST_TOKEN_KEY + userId + ":secret");
                redisTemplate.delete(TWITTER_AUTH_PARAM_KEY + oauthToken);


                // 1) 先上传图片（v1.1, OAuth1）
                List<String> mediaIds = new ArrayList<>();
                String fixedImageUrl;
                if (taskId==null){
                    fixedImageUrl = DEFAULT_IMAGE_URL;
                }else {
                    Task task = taskService.getById(taskId);
                    SimpleFileDTO coverFile = fileService.getSimpleFile(Long.valueOf(task.getTaskImages()));
                    fixedImageUrl= obsAccessPoint +"/"+ coverFile.getServerPath() ;
                }
                String mediaId = uploadImageWithOAuth1ForUser(fixedImageUrl, userAccessToken, userAccessTokenSecret);
                mediaIds.add(mediaId);

                // 2) v2 发帖（OAuth1 签名直调）
                String url = "https://api.x.com/2/tweets";

                String nonce = generateNonce();
                String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

                Map<String, String> oauthParams = new TreeMap<>();
                oauthParams.put("oauth_consumer_key", consumerKey);
                oauthParams.put("oauth_nonce", nonce);
                oauthParams.put("oauth_signature_method", "HMAC-SHA1");
                oauthParams.put("oauth_timestamp", timestamp);
                oauthParams.put("oauth_token", userAccessToken);
                oauthParams.put("oauth_version", "1.0");

                String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, userAccessTokenSecret);
                oauthParams.put("oauth_signature", signature);
                String authHeader = buildAuthorizationHeader(oauthParams);

                Map<String, Object> body = new HashMap<>();

                if (taskId ==null){
                    if (language.equals(Locale.TRADITIONAL_CHINESE.toString())) {
                        body.put("text",CONTENT_MAP.get("FREE_POST_zh_tw"));
                    } else if (language.equals(Locale.US.toString())) {
                        body.put("text",CONTENT_MAP.get("FREE_POST_en"));
                    } else {
                        body.put("text",CONTENT_MAP.get("FREE_POST_zh_cn"));
                    }
                }else {
                    Merchant merchant = unifiedAuthService.merchantByActive(Long.valueOf(merchantId));
                    if (language.equals(Locale.TRADITIONAL_CHINESE.toString())) {
                        body.put("text", String.format(CONTENT_MAP.get("TASK_POST_zh_tw"), merchant.getMerchantName()));
                    } else if (language.equals(Locale.US.toString())) {
                        body.put("text", String.format(CONTENT_MAP.get("TASK_POST_en"), merchant.getMerchantName()));
                    } else {
                        body.put("text", String.format(CONTENT_MAP.get("TASK_POST_zh_cn"), merchant.getMerchantName()));

                    }
                }
                Map<String, Object> media = new HashMap<>();
                media.put("media_ids", mediaIds);
                body.put("media", media);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", authHeader);

                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);
                ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Map.class);

                if ((response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) && response.getBody() != null) {
                    Map<?, ?> resp = response.getBody();
                    Object dataObj = resp.get("data");
                    if (dataObj instanceof Map) {
                        Object id = ((Map<?, ?>) dataObj).get("id");
                        if (id != null) {

                            if (taskId != null){
                                TaskParticipation taskParticipation = new TaskParticipation();
                                taskParticipation.setTaskId(taskId);
                                if (userId != null) {
                                    taskParticipation.setUserId(Long.valueOf(userId));
                                }
                                applicationEventPublisher.publishEvent(new UserTaskSuccessEvent(this, taskParticipation));
                                log.info("发推成功，用户ID: {}, 推文ID: {}", userId, id);
                                httpServletResponse.sendRedirect("https://h5.mrpandavip.com/pages/TaskDetail/index?taskId=" + taskId);
                            }else {
                                httpServletResponse.sendRedirect("https://h5.mrpandavip.com/pages/Share/index");
                            }

                        }

                    }
                }

            } catch (Exception e) {
                log.error("Twitter授权异常，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
            }

        }


    }
    /**
     * 生成OAuth 1.0a签名
     */
    private String generateOAuth1Signature(String method, String url, Map<String, String> params,
                                           String consumerSecret, String tokenSecret) throws Exception {
        // 1. 构建参数字符串
        StringBuilder paramString = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) {
                paramString.append("&");
            }
            paramString.append(percentEncode(entry.getKey()))
                    .append("=")
                    .append(percentEncode(entry.getValue()));
            first = false;
        }

        // 2. 构建签名基字符串
        String signatureBaseString = method.toUpperCase() + "&" +
                percentEncode(url) + "&" +
                percentEncode(paramString.toString());

        log.info("签名基字符串: {}", signatureBaseString);

        // 3. 构建签名密钥
        String signingKey = percentEncode(consumerSecret) + "&" +
                percentEncode(tokenSecret != null ? tokenSecret : "");

        // 4. 生成HMAC-SHA1签名
        Mac mac = Mac.getInstance("HmacSHA1");
        SecretKeySpec keySpec = new SecretKeySpec(signingKey.getBytes(StandardCharsets.UTF_8), "HmacSHA1");
        mac.init(keySpec);
        byte[] signature = mac.doFinal(signatureBaseString.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(signature);
    }

    /**
     * URL编码
     */
    private String percentEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8")
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
        } catch (Exception e) {
            return value;
        }
    }

    /**
     * 构建Authorization header
     */
    private String buildAuthorizationHeader(Map<String, String> oauthParams) {
        StringBuilder authHeader = new StringBuilder("OAuth ");
        boolean first = true;
        for (Map.Entry<String, String> entry : oauthParams.entrySet()) {
            if (!first) {
                authHeader.append(", ");
            }
            authHeader.append(entry.getKey()).append("=\"")
                    .append(percentEncode(entry.getValue()))
                    .append("\"");
            first = false;
        }
        return authHeader.toString();
    }

    /**
     * 生成随机nonce
     */
    private String generateNonce() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 从URL下载图片
     */
    private byte[] downloadImageFromUrl(String imageUrl) {
        try {
            log.info("开始下载图片: {}", imageUrl);

            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_OCTET_STREAM));

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<byte[]> response = restTemplate.exchange(
                    imageUrl,
                    HttpMethod.GET,
                    entity,
                    byte[].class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                log.info("图片下载成功，大小: {} bytes", response.getBody().length);
                return response.getBody();
            } else {
                log.error("图片下载失败，状态码: {}", response.getStatusCode());
                return null;
            }

        } catch (Exception e) {
            log.error("下载图片异常: {}", e.getMessage(), e);
            return null;
        }
    }



    /**
     * 使用OAuth 1.0a上传图片（指定用户 AccessToken/Secret）
     */
    private String uploadImageWithOAuth1ForUser(String imageUrl, String userAccessToken, String userAccessTokenSecret) {
        try {
            log.info("开始下载并上传图片(用户上下文)，URL: {}", imageUrl);
            byte[] imageBytes = downloadImageFromUrl(imageUrl);
            if (imageBytes == null || imageBytes.length == 0) {
                log.error("下载图片失败");
                return null;
            }
            if (imageBytes.length > 5 * 1024 * 1024) {
                log.error("图片大小超过5MB限制: {} bytes", imageBytes.length);
                return null;
            }
            return uploadBytesWithOAuth1ForUser(imageBytes, userAccessToken, userAccessTokenSecret);
        } catch (Exception e) {
            log.error("上传图片异常(用户上下文): {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 使用OAuth 1.0a签名上传图片（指定用户 AccessToken/Secret）
     */
    private String uploadBytesWithOAuth1ForUser(byte[] imageBytes, String userAccessToken, String userAccessTokenSecret) {
        try {
            String url = "https://upload.twitter.com/1.1/media/upload.json";
            log.info("使用OAuth 1.0a上传图片(用户上下文)，大小: {} bytes", imageBytes.length);

            String nonce = generateNonce();
            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

            Map<String, String> oauthParams = new TreeMap<>();
            oauthParams.put("oauth_consumer_key", consumerKey);
            oauthParams.put("oauth_nonce", nonce);
            oauthParams.put("oauth_signature_method", "HMAC-SHA1");
            oauthParams.put("oauth_timestamp", timestamp);
            oauthParams.put("oauth_token", userAccessToken);
            oauthParams.put("oauth_version", "1.0");

            String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, userAccessTokenSecret);
            oauthParams.put("oauth_signature", signature);
            String authHeader = buildAuthorizationHeader(oauthParams);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("Authorization", authHeader);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("media", new ByteArrayResource(imageBytes) {
                @Override
                public String getFilename() { return "image.png"; }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Object mediaIdObj = responseBody.get("media_id_string");
                if (mediaIdObj != null) {
                    log.info("OAuth1(用户)上传图片成功，媒体ID: {}", mediaIdObj.toString());
                    return mediaIdObj.toString();
                } else {
                    log.error("响应中没有找到media_id_string，完整响应: {}", responseBody);
                }
            } else {
                log.error("OAuth1(用户)上传失败，状态码: {}, 响应: {}", response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {
            log.error("OAuth1(用户)上传异常: {}", e.getMessage(), e);
        }
        return null;
    }

}

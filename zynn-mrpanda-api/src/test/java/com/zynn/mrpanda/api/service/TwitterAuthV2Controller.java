//package com.zynn.mrpanda.api.service;
//
//import cn.dev33.satoken.annotation.SaIgnore;
//import com.zynn.mrpanda.common.result.R;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.core.ParameterizedTypeReference;
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.http.*;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import java.security.MessageDigest;
//import java.security.SecureRandom;
//import javax.annotation.Resource;
//import javax.crypto.Mac;
//import javax.crypto.spec.SecretKeySpec;
//import java.net.URLEncoder;
//import java.nio.charset.StandardCharsets;
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//
//@Slf4j
//@RestController
//@RequestMapping("/twitterV2")
//public class TwitterAuthV2Controller {
//
//    @Value("${twitter.api.clientId}")
//    private String clientId;
//
//    @Value("${twitter.api.clientSecret}")
//    private String clientSecret;
//
//    @Value("${twitter.callbackUrl}")
//    private String callbackUrl;
//
//    @Value("${twitter.api.bearerToken}")
//    private String bearerToken;
//
//
//    @Value("${twitter4j.oauth.consumerKey}")
//    private String consumerKey;
//
//    @Value("${twitter4j.oauth.consumerSecret}")
//    private String consumerSecret;
//
//    @Value("${twitter4j.oauth.accessToken}")
//    private String oauthAccessToken;
//
//    @Value("${twitter4j.oauth.accessTokenSecret}")
//    private String oauthAccessTokenSecret;
//
//
//    @Resource
//    private RedisTemplate<String, Object> redisTemplate;
//
//    private RestTemplate restTemplate = new RestTemplate();
//
//    /**
//     * 1. 获取Twitter授权URL (改为 OAuth 1.0a 三方授权)
//     */
//    @SaIgnore
//    @GetMapping("/authorize")
//    public R<String> authorize(@RequestParam String userId) {
//        log.info("=== 开始Twitter授权(OAuth 1.0a)，用户ID: {} ===", userId);
//        try {
//            String url = "https://api.twitter.com/oauth/request_token";
//
//            String nonce = generateNonce();
//            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
//
//            // OAuth1 参数，包含回调地址
//            Map<String, String> oauthParams = new TreeMap<>();
//            oauthParams.put("oauth_callback", callbackUrl);
//            oauthParams.put("oauth_consumer_key", consumerKey);
//            oauthParams.put("oauth_nonce", nonce);
//            oauthParams.put("oauth_signature_method", "HMAC-SHA1");
//            oauthParams.put("oauth_timestamp", timestamp);
//            oauthParams.put("oauth_version", "1.0");
//
//            // 生成签名（无 tokenSecret）
//            String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, null);
//            oauthParams.put("oauth_signature", signature);
//
//            String authHeader = buildAuthorizationHeader(oauthParams);
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.set("Authorization", authHeader);
//            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//            HttpEntity<String> request = new HttpEntity<>("", headers);
//            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
//
//            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
//                Map<String, String> resp = parseQueryString(response.getBody());
//                String oauthToken = resp.get("oauth_token");
//                String oauthTokenSecret = resp.get("oauth_token_secret");
//                String callbackConfirmed = resp.get("oauth_callback_confirmed");
//
//                if (oauthToken == null || oauthTokenSecret == null || !"true".equalsIgnoreCase(callbackConfirmed)) {
//                    log.error("获取 request_token 失败，响应: {}", response.getBody());
//                    return R.error("授权失败：无法获取 request token");
//                }
//
//                // 暂存请求 token 与 userId，等待回调
//                redisTemplate.opsForValue().set("twitter:oauth1:requestTokenSecret:" + oauthToken, oauthTokenSecret, 10, TimeUnit.MINUTES);
//                redisTemplate.opsForValue().set("twitter:oauth1:user:" + oauthToken, userId, 10, TimeUnit.MINUTES);
//
//                String authUrl = "https://api.twitter.com/oauth/authorize?oauth_token=" + URLEncoder.encode(oauthToken, "UTF-8");
//                log.info("授权URL生成成功，用户ID: {}", userId);
//                return R.ok(authUrl);
//            } else {
//                log.error("请求 request_token 失败，状态码: {}, 响应: {}", response.getStatusCode(), response.getBody());
//                return R.error("授权失败：请求 request_token 失败");
//            }
//        } catch (Exception e) {
//            log.error("生成 OAuth 1.0a 授权URL失败，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
//            return R.error("生成授权URL失败：" + e.getMessage());
//        }
//    }
//
//    /**
//     * 2. 处理Twitter回调（改为 OAuth 1.0a），换取用户访问令牌
//     */
//    @SaIgnore
//    @GetMapping("/callback")
//    public R<String> callback(@RequestParam("oauth_token") String oauthToken,
//                              @RequestParam("oauth_verifier") String oauthVerifier) {
//        log.info("=== Twitter回调处理 (OAuth1)，oauth_token: {}, verifier: {} ===", oauthToken, oauthVerifier);
//        try {
//            // 取回授权阶段缓存的 userId 与 request token secret
//            String userId = (String) redisTemplate.opsForValue().get("twitter:oauth1:user:" + oauthToken);
//            String requestTokenSecret = (String) redisTemplate.opsForValue().get("twitter:oauth1:requestTokenSecret:" + oauthToken);
//            if (userId == null || requestTokenSecret == null) {
//                log.error("回调处理失败：无效或过期的 oauth_token");
//                return R.error("授权失败：无效的回调参数");
//            }
//
//            String url = "https://api.twitter.com/oauth/access_token";
//
//            String nonce = generateNonce();
//            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
//
//            Map<String, String> oauthParams = new TreeMap<>();
//            oauthParams.put("oauth_consumer_key", consumerKey);
//            oauthParams.put("oauth_nonce", nonce);
//            oauthParams.put("oauth_signature_method", "HMAC-SHA1");
//            oauthParams.put("oauth_timestamp", timestamp);
//            oauthParams.put("oauth_token", oauthToken);
//            oauthParams.put("oauth_verifier", oauthVerifier);
//            oauthParams.put("oauth_version", "1.0");
//
//            String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, requestTokenSecret);
//            oauthParams.put("oauth_signature", signature);
//
//            String authHeader = buildAuthorizationHeader(oauthParams);
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.set("Authorization", authHeader);
//            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//            HttpEntity<String> request = new HttpEntity<>("", headers);
//            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
//
//            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
//                Map<String, String> resp = parseQueryString(response.getBody());
//                String userAccessToken = resp.get("oauth_token");
//                String userAccessTokenSecret = resp.get("oauth_token_secret");
//
//                if (userAccessToken == null || userAccessTokenSecret == null) {
//                    log.error("获取 access_token 失败，响应: {}", response.getBody());
//                    return R.error("授权失败：无法获取用户访问令牌");
//                }
//
//                // 保存该用户的 OAuth1 访问令牌（可设置较长TTL或不设置TTL）
//                redisTemplate.opsForValue().set("twitter:oauth1:accessToken:" + userId, userAccessToken);
//                redisTemplate.opsForValue().set("twitter:oauth1:accessTokenSecret:" + userId, userAccessTokenSecret);
//
//                // 清理临时缓存
//                redisTemplate.delete("twitter:oauth1:user:" + oauthToken);
//                redisTemplate.delete("twitter:oauth1:requestTokenSecret:" + oauthToken);
//
//                log.info("Twitter OAuth1 授权成功，用户ID: {}", userId);
//                return R.ok("授权成功！");
//            } else {
//                log.error("请求 access_token 失败，状态码: {}, 响应: {}", response.getStatusCode(), response.getBody());
//                return R.error("授权失败：请求 access_token 失败");
//            }
//        } catch (Exception e) {
//            log.error("Twitter回调处理异常 (OAuth1)，错误: {}", e.getMessage(), e);
//            return R.error("回调处理异常：" + e.getMessage());
//        }
//    }
//
//    /**
//     * 3. 代表用户发推 (统一使用 OAuth1 用户上下文)
//     */
//    @SaIgnore
//    @PostMapping("/tweet")
//    public R<String> tweet(@RequestParam String userId, @RequestParam String content) {
//        log.info("=== 开始发推(用户代发 OAuth1)，用户ID: {}, 内容: {} ===", userId, content);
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
//            // 读取该用户的 OAuth1 访问令牌
//            String userAccessToken = (String) redisTemplate.opsForValue().get("twitter:oauth1:accessToken:" + userId);
//            String userAccessTokenSecret = (String) redisTemplate.opsForValue().get("twitter:oauth1:accessTokenSecret:" + userId);
//            if (userAccessToken == null || userAccessTokenSecret == null) {
//                log.error("用户{} 未完成 OAuth1 授权", userId);
//                return R.error("用户未授权推特，请先完成授权");
//            }
//
//            // 1) 先上传图片（v1.1, OAuth1）
//            List<String> mediaIds = new ArrayList<>();
//            String fixedImageUrl = "xxxxxxx/zynn-mrpanda/2025/06/19/834e7495e96644cbaa6de358126fd39cA2560.png";
//            String mediaId = uploadImageWithOAuth1ForUser(fixedImageUrl, userAccessToken, userAccessTokenSecret);
//            if (mediaId == null) {
//                return R.error("图片上传失败");
//            }
//            mediaIds.add(mediaId);
//
//            // 2) v2 发帖（OAuth1 签名直调）
//            String url = "https://api.x.com/2/tweets";
//
//            String nonce = generateNonce();
//            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
//
//            Map<String, String> oauthParams = new TreeMap<>();
//            oauthParams.put("oauth_consumer_key", consumerKey);
//            oauthParams.put("oauth_nonce", nonce);
//            oauthParams.put("oauth_signature_method", "HMAC-SHA1");
//            oauthParams.put("oauth_timestamp", timestamp);
//            oauthParams.put("oauth_token", userAccessToken);
//            oauthParams.put("oauth_version", "1.0");
//
//            String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, userAccessTokenSecret);
//            oauthParams.put("oauth_signature", signature);
//            String authHeader = buildAuthorizationHeader(oauthParams);
//
//            // JSON 请求体
//            Map<String, Object> body = new HashMap<>();
//            body.put("text", content);
//            Map<String, Object> media = new HashMap<>();
//            media.put("media_ids", mediaIds);
//            body.put("media", media);
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            headers.set("Authorization", authHeader);
//
//            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Map.class);
//
//            if ((response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) && response.getBody() != null) {
//                Map<?, ?> resp = response.getBody();
//                Object dataObj = resp.get("data");
//                if (dataObj instanceof Map) {
//                    Object id = ((Map<?, ?>) dataObj).get("id");
//                    if (id != null) {
//                        log.info("发推成功，用户ID: {}, 推文ID: {}", userId, id);
//                        return R.ok("发推成功！推文ID: " + id);
//                    }
//                }
//                log.error("发推响应数据异常: {}", resp);
//                return R.error("发推失败：响应数据异常");
//            } else {
//                log.error("发推失败，状态码: {}, 响应: {}", response.getStatusCode(), response.getBody());
//                if (response.getStatusCode() == HttpStatus.UNAUTHORIZED) {
//                    return R.error("发推失败：认证失败或凭证无效");
//                } else if (response.getStatusCode() == HttpStatus.FORBIDDEN) {
//                    return R.error("发推失败：权限不足或内容违规");
//                }
//                return R.error("发推失败");
//            }
//        } catch (Exception e) {
//            log.error("发推异常 (OAuth1 用户代发)，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
//            return R.error("发推异常：" + e.getMessage());
//        }
//    }
//
//    // =============  辅助方法  =============
//
//    /**
//     * 生成安全的 code verifier (PKCE)
//     */
//    private String generateCodeVerifier() {
//        SecureRandom random = new SecureRandom();
//        byte[] bytes = new byte[32];
//        random.nextBytes(bytes);
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
//    }
//
//    /**
//     * 生成 code challenge (PKCE)
//     */
//    private String generateCodeChallenge(String codeVerifier) {
//        try {
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hash = digest.digest(codeVerifier.getBytes(StandardCharsets.UTF_8));
//            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
//        } catch (Exception e) {
//            log.error("生成code challenge失败", e);
//            return null;
//        }
//    }
//
//    /**
//     * 使用授权码交换访问令牌
//     */
//    private String exchangeCodeForAccessToken(String code, String codeVerifier) {
//        try {
//            String url = "https://api.twitter.com/2/oauth2/token";
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//            // 设置Basic Auth
//            String auth = clientId + ":" + clientSecret;
//            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
//            headers.set("Authorization", "Basic " + encodedAuth);
//
//            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
//            body.add("grant_type", "authorization_code");
//            body.add("code", code);
//            body.add("redirect_uri", callbackUrl);
//            body.add("code_verifier", codeVerifier);
//
//            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
//
//            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
//
//            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
//                Map<String, Object> responseBody = response.getBody();
//                String accessToken = (String) responseBody.get("access_token");
//                log.info("成功获取访问令牌");
//                return accessToken;
//            } else {
//                log.error("获取访问令牌失败，状态码: {}", response.getStatusCode());
//                return null;
//            }
//        } catch (Exception e) {
//            log.error("交换访问令牌异常", e);
//            return null;
//        }
//    }
//
//    private String generateState(String userId) {
//        return userId + "_" + System.currentTimeMillis() + "_" + Math.random();
//    }
//
//    /**
//     * 上传固定图片到Twitter (使用OAuth 1.0a签名)
//     */
//    @SaIgnore
//    @GetMapping("/upload")
//    public R<String> uploadImageToTwitter() {
//        log.info("=== 开始上传固定图片到Twitter (OAuth 1.0a) ===");
//
//        try {
//            String fixedImageUrl = "xxxxxxx/zynn-mrpanda/2025/06/19/834e7495e96644cbaa6de358126fd39cA2560.png";
//            String mediaId = uploadImageWithOAuth1(fixedImageUrl);
//
//            if (mediaId != null) {
//                log.info("图片上传成功，媒体ID: {}", mediaId);
//                return R.ok("图片上传成功，媒体ID: " + mediaId);
//            } else {
//                return R.error("图片上传失败");
//            }
//
//        } catch (Exception e) {
//            log.error("上传图片到Twitter异常: {}", e.getMessage(), e);
//            return R.error("上传失败：" + e.getMessage());
//        }
//    }
//
//    /**
//     * 使用OAuth 1.0a上传图片
//     */
//    private String uploadImageWithOAuth1(String imageUrl) {
//        try {
//            log.info("开始下载并上传图片，URL: {}", imageUrl);
//
//            // 1. 下载图片
//            byte[] imageBytes = downloadImageFromUrl(imageUrl);
//            if (imageBytes == null || imageBytes.length == 0) {
//                log.error("下载图片失败");
//                return null;
//            }
//
//            log.info("图片下载成功，大小: {} bytes", imageBytes.length);
//
//            // 2. 验证图片大小
//            if (imageBytes.length > 5 * 1024 * 1024) {
//                log.error("图片大小超过5MB限制: {} bytes", imageBytes.length);
//                return null;
//            }
//
//            // 3. 使用OAuth 1.0a上传
//            return uploadBytesWithOAuth1(imageBytes);
//
//        } catch (Exception e) {
//            log.error("上传图片异常: {}", e.getMessage(), e);
//            return null;
//        }
//    }
//
//    /**
//     * 使用OAuth 1.0a签名上传图片
//     */
//    private String uploadBytesWithOAuth1(byte[] imageBytes) {
//        try {
//            String url = "https://upload.twitter.com/1.1/media/upload.json";
//
//            log.info("使用OAuth 1.0a上传图片，大小: {} bytes", imageBytes.length);
//
//            // 生成OAuth 1.0a参数
//            String nonce = generateNonce();
//            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
//
//            // OAuth参数
//            Map<String, String> oauthParams = new TreeMap<>();
//            oauthParams.put("oauth_consumer_key", consumerKey);
//            oauthParams.put("oauth_nonce", nonce);
//            oauthParams.put("oauth_signature_method", "HMAC-SHA1");
//            oauthParams.put("oauth_timestamp", timestamp);
//            oauthParams.put("oauth_token", oauthAccessToken);
//            oauthParams.put("oauth_version", "1.0");
//
//            // 生成签名
//            String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, oauthAccessTokenSecret);
//            oauthParams.put("oauth_signature", signature);
//
//            // 构建Authorization header
//            String authHeader = buildAuthorizationHeader(oauthParams);
//
//            // 构建请求
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//            headers.set("Authorization", authHeader);
//
//            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//            body.add("media", new ByteArrayResource(imageBytes) {
//                @Override
//                public String getFilename() {
//                    return "fixed_image.png";
//                }
//            });
//
//            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//
//            log.info("发送OAuth 1.0a请求，Authorization: {}", authHeader);
//
//            // 发送请求
//            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
//                    url,
//                    HttpMethod.POST,
//                    requestEntity,
//                    new ParameterizedTypeReference<Map<String, Object>>() {}
//            );
//
//            log.info("Twitter响应状态码: {}", response.getStatusCode());
//
//            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
//                Map<String, Object> responseBody = response.getBody();
//                log.info("Twitter响应内容: {}", responseBody);
//
//                Object mediaIdObj = responseBody.get("media_id_string");
//                if (mediaIdObj != null) {
//                    log.info("OAuth 1.0a上传图片成功，媒体ID: {}", mediaIdObj.toString());
//                    return mediaIdObj.toString();
//                } else {
//                    log.error("响应中没有找到media_id_string，完整响应: {}", responseBody);
//                }
//            } else {
//                log.error("OAuth 1.0a上传失败，状态码: {}, 响应: {}",
//                        response.getStatusCode(), response.getBody());
//            }
//
//        } catch (Exception e) {
//            log.error("OAuth 1.0a上传异常: {}", e.getMessage(), e);
//        }
//
//        return null;
//    }
//
//    /**
//     * 生成OAuth 1.0a签名
//     */
//    private String generateOAuth1Signature(String method, String url, Map<String, String> params,
//                                           String consumerSecret, String tokenSecret) throws Exception {
//        // 1. 构建参数字符串
//        StringBuilder paramString = new StringBuilder();
//        boolean first = true;
//        for (Map.Entry<String, String> entry : params.entrySet()) {
//            if (!first) {
//                paramString.append("&");
//            }
//            paramString.append(percentEncode(entry.getKey()))
//                    .append("=")
//                    .append(percentEncode(entry.getValue()));
//            first = false;
//        }
//
//        // 2. 构建签名基字符串
//        String signatureBaseString = method.toUpperCase() + "&" +
//                percentEncode(url) + "&" +
//                percentEncode(paramString.toString());
//
//        log.info("签名基字符串: {}", signatureBaseString);
//
//        // 3. 构建签名密钥
//        String signingKey = percentEncode(consumerSecret) + "&" +
//                percentEncode(tokenSecret != null ? tokenSecret : "");
//
//        // 4. 生成HMAC-SHA1签名
//        Mac mac = Mac.getInstance("HmacSHA1");
//        SecretKeySpec keySpec = new SecretKeySpec(signingKey.getBytes(StandardCharsets.UTF_8), "HmacSHA1");
//        mac.init(keySpec);
//        byte[] signature = mac.doFinal(signatureBaseString.getBytes(StandardCharsets.UTF_8));
//
//        return Base64.getEncoder().encodeToString(signature);
//    }
//
//    /**
//     * URL编码
//     */
//    private String percentEncode(String value) {
//        try {
//            return URLEncoder.encode(value, "UTF-8")
//                    .replace("+", "%20")
//                    .replace("*", "%2A")
//                    .replace("%7E", "~");
//        } catch (Exception e) {
//            return value;
//        }
//    }
//
//    /**
//     * 构建Authorization header
//     */
//    private String buildAuthorizationHeader(Map<String, String> oauthParams) {
//        StringBuilder authHeader = new StringBuilder("OAuth ");
//        boolean first = true;
//        for (Map.Entry<String, String> entry : oauthParams.entrySet()) {
//            if (!first) {
//                authHeader.append(", ");
//            }
//            authHeader.append(entry.getKey()).append("=\"")
//                    .append(percentEncode(entry.getValue()))
//                    .append("\"");
//            first = false;
//        }
//        return authHeader.toString();
//    }
//
//    /**
//     * 生成随机nonce
//     */
//    private String generateNonce() {
//        return UUID.randomUUID().toString().replace("-", "");
//    }
//
//    /**
//     * 从URL下载图片
//     */
//    private byte[] downloadImageFromUrl(String imageUrl) {
//        try {
//            log.info("开始下载图片: {}", imageUrl);
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setAccept(Arrays.asList(MediaType.APPLICATION_OCTET_STREAM));
//
//            HttpEntity<String> entity = new HttpEntity<>(headers);
//
//            ResponseEntity<byte[]> response = restTemplate.exchange(
//                    imageUrl,
//                    HttpMethod.GET,
//                    entity,
//                    byte[].class
//            );
//
//            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
//                log.info("图片下载成功，大小: {} bytes", response.getBody().length);
//                return response.getBody();
//            } else {
//                log.error("图片下载失败，状态码: {}", response.getStatusCode());
//                return null;
//            }
//
//        } catch (Exception e) {
//            log.error("下载图片异常: {}", e.getMessage(), e);
//            return null;
//        }
//    }
//
//    /**
//     * 解析 querystring 格式响应为 Map
//     */
//    private Map<String, String> parseQueryString(String qs) {
//        Map<String, String> map = new HashMap<>();
//        if (qs == null || qs.isEmpty()) {
//            return map;
//        }
//        String[] pairs = qs.split("&");
//        for (String pair : pairs) {
//            String[] kv = pair.split("=", 2);
//            if (kv.length == 2) {
//                try {
//                    map.put(kv[0], java.net.URLDecoder.decode(kv[1], "UTF-8"));
//                } catch (java.io.UnsupportedEncodingException e) {
//                    map.put(kv[0], kv[1]);
//                }
//            }
//        }
//        return map;
//    }
//
//    /**
//     * 使用OAuth 1.0a上传图片（指定用户 AccessToken/Secret）
//     */
//    private String uploadImageWithOAuth1ForUser(String imageUrl, String userAccessToken, String userAccessTokenSecret) {
//        try {
//            log.info("开始下载并上传图片(用户上下文)，URL: {}", imageUrl);
//            byte[] imageBytes = downloadImageFromUrl(imageUrl);
//            if (imageBytes == null || imageBytes.length == 0) {
//                log.error("下载图片失败");
//                return null;
//            }
//            if (imageBytes.length > 5 * 1024 * 1024) {
//                log.error("图片大小超过5MB限制: {} bytes", imageBytes.length);
//                return null;
//            }
//            return uploadBytesWithOAuth1ForUser(imageBytes, userAccessToken, userAccessTokenSecret);
//        } catch (Exception e) {
//            log.error("上传图片异常(用户上下文): {}", e.getMessage(), e);
//            return null;
//        }
//    }
//
//    /**
//     * 使用OAuth 1.0a签名上传图片（指定用户 AccessToken/Secret）
//     */
//    private String uploadBytesWithOAuth1ForUser(byte[] imageBytes, String userAccessToken, String userAccessTokenSecret) {
//        try {
//            String url = "https://upload.twitter.com/1.1/media/upload.json";
//            log.info("使用OAuth 1.0a上传图片(用户上下文)，大小: {} bytes", imageBytes.length);
//
//            String nonce = generateNonce();
//            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
//
//            Map<String, String> oauthParams = new TreeMap<>();
//            oauthParams.put("oauth_consumer_key", consumerKey);
//            oauthParams.put("oauth_nonce", nonce);
//            oauthParams.put("oauth_signature_method", "HMAC-SHA1");
//            oauthParams.put("oauth_timestamp", timestamp);
//            oauthParams.put("oauth_token", userAccessToken);
//            oauthParams.put("oauth_version", "1.0");
//
//            String signature = generateOAuth1Signature("POST", url, oauthParams, consumerSecret, userAccessTokenSecret);
//            oauthParams.put("oauth_signature", signature);
//            String authHeader = buildAuthorizationHeader(oauthParams);
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//            headers.set("Authorization", authHeader);
//
//            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//            body.add("media", new ByteArrayResource(imageBytes) {
//                @Override
//                public String getFilename() { return "image.png"; }
//            });
//
//            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//
//            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
//                    url,
//                    HttpMethod.POST,
//                    requestEntity,
//                    new ParameterizedTypeReference<Map<String, Object>>() {}
//            );
//
//            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
//                Map<String, Object> responseBody = response.getBody();
//                Object mediaIdObj = responseBody.get("media_id_string");
//                if (mediaIdObj != null) {
//                    log.info("OAuth1(用户)上传图片成功，媒体ID: {}", mediaIdObj.toString());
//                    return mediaIdObj.toString();
//                } else {
//                    log.error("响应中没有找到media_id_string，完整响应: {}", responseBody);
//                }
//            } else {
//                log.error("OAuth1(用户)上传失败，状态码: {}, 响应: {}", response.getStatusCode(), response.getBody());
//            }
//        } catch (Exception e) {
//            log.error("OAuth1(用户)上传异常: {}", e.getMessage(), e);
//        }
//        return null;
//    }
//
//
//
//
//
//}
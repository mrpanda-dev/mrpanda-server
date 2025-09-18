package com.zynn.mrpanda.common.config;

import cn.hutool.core.lang.Singleton;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

/**
 * @author dingpengkai
 * @date 2024-07-30
 */
@Configuration
public class OkHttpConfig {
    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.MINUTES)
                .readTimeout(60, TimeUnit.MINUTES)
                .writeTimeout(60, TimeUnit.MINUTES)
                .build();
    }

    /**
     * 单例创建一个 unsafeOkHttpClient （不校验 https 证书）
     *
     * @return
     */
    public static OkHttpClient unsafeOkHttpClient() {
        return Singleton.get("unsafeOkHttpClient", () -> {
            try {
                // 创建一个信任所有证书的 TrustManager
                final TrustManager[] trustAllCerts = new TrustManager[]{
                        new X509TrustManager() {
                            @Override
                            public void checkClientTrusted(X509Certificate[] chain, String authType) {
                            }

                            @Override
                            public void checkServerTrusted(X509Certificate[] chain, String authType) {
                            }

                            @Override
                            public X509Certificate[] getAcceptedIssuers() {
                                return new X509Certificate[0];
                            }
                        }
                };

                // 初始化 SSLContext
                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

                // 创建一个信任所有主机名的 HostnameVerifier
                HostnameVerifier allHostsValid = (hostname, session) -> true;

                return new OkHttpClient.Builder()
                        .sslSocketFactory(sslContext.getSocketFactory(), (X509TrustManager) trustAllCerts[0])
                        .hostnameVerifier(allHostsValid)
                        .hostnameVerifier((hostname, session) -> true)
                        .connectTimeout(60, TimeUnit.MINUTES)
                        .readTimeout(60, TimeUnit.MINUTES)
                        .writeTimeout(60, TimeUnit.MINUTES)
                        .build();
            } catch (NoSuchAlgorithmException | KeyManagementException e) {
                throw new RuntimeException(e);
            }
        });
    }
}

package com.campus.canteen.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * 微信API工具类
 */
@Slf4j
@Component
public class WeChatUtils {

    @Value("${wechat.mini-program.app-id}")
    private String appId;

    @Value("${wechat.mini-program.app-secret}")
    private String appSecret;

    @Value("${wechat.mini-program.test-mode:false}")
    private boolean testMode;

    private final WebClient webClient;

    public WeChatUtils() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }

    /**
     * 微信小程序登录，获取openid和session_key
     */
    public WeChatLoginResult login(String code) {
        // 测试模式：使用固定的测试数据
        if (testMode) {
            log.info("微信登录测试模式，code: {}", code);
            return new WeChatLoginResult(
                "test_openid_" + System.currentTimeMillis(),
                "test_session_key_" + System.currentTimeMillis(),
                "test_unionid_" + System.currentTimeMillis()
            );
        }

        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code
        );

        try {
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("微信登录响应: {}", response);

            JSONObject jsonObject = JSON.parseObject(response);
            
            if (jsonObject.containsKey("errcode")) {
                int errcode = jsonObject.getIntValue("errcode");
                String errmsg = jsonObject.getString("errmsg");
                log.error("微信登录失败，errcode: {}, errmsg: {}", errcode, errmsg);
                return null;
            }

            String openid = jsonObject.getString("openid");
            String sessionKey = jsonObject.getString("session_key");
            String unionid = jsonObject.getString("unionid");

            return new WeChatLoginResult(openid, sessionKey, unionid);
        } catch (Exception e) {
            log.error("微信登录异常: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 微信登录结果
     */
    public static class WeChatLoginResult {
        private String openid;
        private String sessionKey;
        private String unionid;

        public WeChatLoginResult(String openid, String sessionKey, String unionid) {
            this.openid = openid;
            this.sessionKey = sessionKey;
            this.unionid = unionid;
        }

        public String getOpenid() {
            return openid;
        }

        public String getSessionKey() {
            return sessionKey;
        }

        public String getUnionid() {
            return unionid;
        }
    }
}

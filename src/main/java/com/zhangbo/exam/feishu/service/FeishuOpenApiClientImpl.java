package com.zhangbo.exam.feishu.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.feishu.config.FeishuAuthProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class FeishuOpenApiClientImpl implements FeishuOpenApiClient {

    private final RestTemplate restTemplate;
    private final FeishuAuthProperties feishuAuthProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FeishuOpenApiClientImpl(RestTemplateBuilder restTemplateBuilder,
                                   FeishuAuthProperties feishuAuthProperties) {
        this.restTemplate = restTemplateBuilder.build();
        this.feishuAuthProperties = feishuAuthProperties;
    }

    @Override
    public FeishuAccessTokenInfo exchangeUserAccessToken(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(Map.of(
                "grant_type", "authorization_code",
                "client_id", feishuAuthProperties.getAppId(),
                "client_secret", feishuAuthProperties.getAppSecret(),
                "code", code
        ), headers);
        ResponseEntity<String> response = restTemplate.exchange(
                feishuAuthProperties.getTokenUrl(),
                HttpMethod.POST,
                requestEntity,
                String.class
        );
        try {
            JsonNode root = objectMapper.readTree(response.getBody());
            String token = root.path("data").path("access_token").asText(null);
            if (!StringUtils.hasText(token)) {
                token = root.path("user_access_token").asText(null);
            }
            if (!StringUtils.hasText(token)) {
                throw new BizException(ErrorCodeEnum.FEISHU_AUTH_FAILED);
            }
            return new FeishuAccessTokenInfo(token);
        } catch (Exception ex) {
            throw new BizException(ErrorCodeEnum.FEISHU_AUTH_FAILED);
        }
    }

    @Override
    public FeishuUserInfo getUserInfo(String userAccessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(userAccessToken);
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                feishuAuthProperties.getUserInfoUrl(),
                HttpMethod.GET,
                requestEntity,
                String.class
        );
        try {
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode dataNode = root.path("data");
            JsonNode userNode = dataNode.isObject() && dataNode.has("open_id") ? dataNode : dataNode.path("user");
            String openId = userNode.path("open_id").asText(null);
            if (!StringUtils.hasText(openId)) {
                throw new BizException(ErrorCodeEnum.FEISHU_USER_INFO_FAILED);
            }
            return new FeishuUserInfo(
                    openId,
                    userNode.path("user_id").asText(null),
                    userNode.path("union_id").asText(null),
                    userNode.path("tenant_key").asText(null),
                    userNode.path("name").asText(null),
                    userNode.path("employee_no").asText(null)
            );
        } catch (Exception ex) {
            throw new BizException(ErrorCodeEnum.FEISHU_USER_INFO_FAILED);
        }
    }

    @Override
    public FeishuCardSendResult sendExamCard(String receiveOpenId, String sessionCode, String paperName) {
        if (!StringUtils.hasText(receiveOpenId) || !StringUtils.hasText(sessionCode)) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        return new FeishuCardSendResult("msg_" + sessionCode + "_" + receiveOpenId);
    }
}

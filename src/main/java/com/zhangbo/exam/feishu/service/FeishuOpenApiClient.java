package com.zhangbo.exam.feishu.service;

public interface FeishuOpenApiClient {

    FeishuAccessTokenInfo exchangeUserAccessToken(String code);

    FeishuUserInfo getUserInfo(String userAccessToken);

    FeishuCardSendResult sendExamCard(String receiveOpenId, String sessionCode, String paperName);
}

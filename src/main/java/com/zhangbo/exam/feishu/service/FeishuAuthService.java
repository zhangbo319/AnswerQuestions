package com.zhangbo.exam.feishu.service;

import com.zhangbo.exam.app.vo.AccessCheckVo;
import com.zhangbo.exam.feishu.vo.FeishuCallbackVo;
import com.zhangbo.exam.feishu.vo.FeishuLoginUrlVo;

public interface FeishuAuthService {

    FeishuLoginUrlVo buildLoginUrl(String sessionCode, String redirectUri);

    FeishuCallbackVo callback(String code, String state);

    AccessCheckVo accessCheck(String sessionCode);
}

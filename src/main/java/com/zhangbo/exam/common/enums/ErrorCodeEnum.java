package com.zhangbo.exam.common.enums;

public enum ErrorCodeEnum {

    SUCCESS(0, "success"),
    SYSTEM_ERROR(10000, "系统异常"),
    PARAM_INVALID(10001, "参数校验失败"),
    ADMIN_AUTH_LOGIN_FAILED(11001, "后台登录失败"),
    ADMIN_AUTH_USER_DISABLED(11002, "后台用户已禁用"),
    ADMIN_AUTH_TOKEN_INVALID(11003, "后台登录态无效"),
    ADMIN_AUTH_UNAUTHORIZED(11004, "后台未登录或无权限"),
    ADMIN_USER_NOT_FOUND(11005, "后台用户不存在"),
    ADMIN_ROLE_NOT_FOUND(11006, "后台角色不存在"),
    ADMIN_MENU_NOT_FOUND(11007, "后台菜单不存在"),
    FEISHU_NOT_LOGIN(20001, "飞书未登录"),
    FEISHU_AUTH_FAILED(20002, "飞书授权失败"),
    FEISHU_USER_INFO_FAILED(20004, "飞书用户信息获取失败"),
    EXAM_SESSION_NOT_FOUND(30001, "考试不存在"),
    EXAM_SESSION_NOT_PUBLISHED(30002, "考试未发布"),
    EXAM_SESSION_CLOSED(30003, "考试已关闭"),
    EXAM_SESSION_H5_ENTRY_DISABLED(30004, "考试未开启H5入口"),
    EXAM_RECEIVER_NOT_MATCH(30005, "不在考试接收人范围内"),
    EXAM_SESSION_STATUS_INVALID(30006, "考试场次状态异常"),
    EXAM_SESSION_RECEIVER_NOT_FOUND(30007, "考试接收人不存在"),
    EXAM_SESSION_RECEIVER_STATUS_INVALID(30008, "考试接收人状态异常"),
    H5_MOBILE_DAILY_LIMIT_REACHED(30009, "同一手机号当天不可重复答同一场次"),
    QUESTION_BANK_NOT_FOUND(50001, "题库不存在"),
    EXAM_PAPER_NOT_FOUND(50002, "试卷不存在"),
    EXAM_PAPER_STATUS_INVALID(50003, "试卷状态异常"),
    IMPORT_JOB_NOT_FOUND(50004, "导入任务不存在"),
    IMPORT_JOB_STATUS_INVALID(50005, "导入任务状态异常"),
    IMPORT_JOB_RETRY_LIMIT_REACHED(50006, "导入任务已超过最大重试次数"),
    REPORT_EXPORT_JOB_NOT_FOUND(60004, "导出任务不存在"),
    REPORT_EXPORT_JOB_STATUS_INVALID(60005, "导出任务状态异常"),
    ANSWER_SHEET_NOT_FOUND(40001, "答卷不存在"),
    ANSWER_SHEET_STATUS_INVALID(40002, "答卷状态异常");

    private final int code;
    private final String msg;

    ErrorCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}

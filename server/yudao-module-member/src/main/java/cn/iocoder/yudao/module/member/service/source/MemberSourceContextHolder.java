package cn.iocoder.yudao.module.member.service.source;

/**
 * 注册/登录链路临时访客标识上下文（用于 MemberRegisteredEvent 监听器精确补关联注册前访问日志）
 */
public final class MemberSourceContextHolder {

    private static final ThreadLocal<String> VISITOR_ID = new ThreadLocal<>();

    private MemberSourceContextHolder() {
    }

    public static void setVisitorId(String visitorId) {
        if (visitorId != null && !visitorId.isBlank()) {
            VISITOR_ID.set(visitorId.trim());
        } else {
            VISITOR_ID.remove();
        }
    }

    public static String getVisitorId() {
        return VISITOR_ID.get();
    }

    public static void clear() {
        VISITOR_ID.remove();
    }

}

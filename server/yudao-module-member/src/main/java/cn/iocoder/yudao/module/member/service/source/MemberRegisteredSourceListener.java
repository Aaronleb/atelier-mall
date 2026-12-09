package cn.iocoder.yudao.module.member.service.source;

import cn.iocoder.yudao.module.member.event.MemberRegisteredEvent;
import cn.iocoder.yudao.module.member.service.productentry.ProductEntryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 监听 Wave 0 发布的 MemberRegisteredEvent，完成注册前来源上下文自动补关联（V2 FR-021 / FR-092）
 */
@Component
@Slf4j
public class MemberRegisteredSourceListener {

    @Resource
    private MemberSourceService memberSourceService;
    @Resource
    private ProductEntryService productEntryService;

    @EventListener
    public void onMemberRegistered(MemberRegisteredEvent event) {
        if (event == null || event.getUserId() == null) {
            return;
        }
        try {
            String visitorId = MemberSourceContextHolder.getVisitorId();
            memberSourceService.bindPreRegisterVisits(event.getUserId(), visitorId, event.getRegisterIp());
            productEntryService.recordRegisterByVisitorIfPresent(visitorId, event.getUserId());
        } catch (Exception ex) {
            // 来源补关联异常绝不阻断会员注册主流程
            log.warn("[onMemberRegistered] 补关联来源失败 userId={}", event.getUserId(), ex);
        }
    }

}

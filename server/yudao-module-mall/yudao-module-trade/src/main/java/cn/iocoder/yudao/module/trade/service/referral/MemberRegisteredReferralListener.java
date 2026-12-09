package cn.iocoder.yudao.module.trade.service.referral;

import cn.iocoder.yudao.module.member.event.MemberRegisteredEvent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 监听 Wave 0 会员注册事件，支持新客注册后自动补绑普通会员单层推荐关系（FR-070）
 */
@Component
@Slf4j
public class MemberRegisteredReferralListener {

    @Resource
    private TradeMemberReferralService tradeMemberReferralService;

    @EventListener
    public void onMemberRegistered(MemberRegisteredEvent event) {
        if (event == null || event.getUserId() == null) {
            return;
        }
        tradeMemberReferralService.tryAutoBindOnRegister(event.getUserId(), event.getMobile());
    }

}

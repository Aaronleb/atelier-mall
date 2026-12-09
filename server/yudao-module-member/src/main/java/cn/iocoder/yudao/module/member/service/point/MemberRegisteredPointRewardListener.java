package cn.iocoder.yudao.module.member.service.point;

import cn.iocoder.yudao.module.member.event.MemberRegisteredEvent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 会员注册完成后的积分奖励监听（FR-040）
 * <p>
 * 通过 MemberRegisteredEvent 解耦：后台配置 REGISTER 场景规则后，新会员注册即按规则幂等发放；
 * 未配置/停用规则时规则服务返回 false，不影响注册主流程。
 */
@Component
@Slf4j
public class MemberRegisteredPointRewardListener {

    @Resource
    private MemberPointRewardRuleService pointRewardRuleService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onMemberRegistered(MemberRegisteredEvent event) {
        if (event == null || event.getUserId() == null) {
            return;
        }
        try {
            pointRewardRuleService.grantRewardByScene(event.getUserId(), "REGISTER",
                    "register:" + event.getUserId());
        } catch (Exception ex) {
            // 奖励异常绝不阻断会员注册
            log.warn("[onMemberRegistered] 注册积分奖励失败 userId={}", event.getUserId(), ex);
        }
    }

}

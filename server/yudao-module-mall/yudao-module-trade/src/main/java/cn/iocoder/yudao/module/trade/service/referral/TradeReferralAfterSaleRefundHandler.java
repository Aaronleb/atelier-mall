package cn.iocoder.yudao.module.trade.service.referral;

import cn.iocoder.yudao.module.trade.service.aftersale.handler.AfterSaleRefundContext;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.TradeAfterSaleRefundHandler;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 普通会员单层推荐售后退款联动处理器（FR-072，实现 Wave 0 TradeAfterSaleRefundHandler）
 */
@Component
public class TradeReferralAfterSaleRefundHandler implements TradeAfterSaleRefundHandler {

    @Resource
    private TradeMemberReferralService tradeMemberReferralService;

    @Override
    public void onAfterSaleRefundSuccess(AfterSaleRefundContext context) {
        tradeMemberReferralService.handleAfterSaleRefund(context);
    }

}

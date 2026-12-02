package cn.iocoder.yudao.module.trade.job;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.module.trade.service.gift.TradeGiftService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 礼赠超时退款 Job
 *
 * 扫描「已支付但超过 N 天未填写收货地址」的礼赠订单，自动取消并全额退款。
 */
@Component
@Slf4j
public class TradeGiftTimeoutJob implements JobHandler {

    @Resource
    private TradeGiftService tradeGiftService;

    @Override
    public String execute(String param) {
        int count = tradeGiftService.timeoutGiftOrders();
        log.info("[execute][礼赠超时退款完成，共处理 {} 单]", count);
        return "礼赠超时退款 " + count + " 单";
    }

}

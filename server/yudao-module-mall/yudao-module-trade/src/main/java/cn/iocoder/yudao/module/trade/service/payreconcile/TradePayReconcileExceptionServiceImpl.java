package cn.iocoder.yudao.module.trade.service.payreconcile;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionHandleReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.payreconcile.TradePayReconcileExceptionDO;
import cn.iocoder.yudao.module.trade.dal.mysql.payreconcile.TradePayReconcileExceptionMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.trade.enums.ErrorCodeConstants.PAY_RECONCILE_EXCEPTION_NOT_FOUND;

/**
 * 支付对账异常 Service 实现类
 */
@Service
@Validated
@Slf4j
public class TradePayReconcileExceptionServiceImpl implements TradePayReconcileExceptionService {

    @Resource
    private TradePayReconcileExceptionMapper reconcileExceptionMapper;

    /**
     * 使用 REQUIRES_NEW 保证外层支付回调因金额不一致抛出异常回滚时，异常对账记录依然可靠入库。
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Long recordException(Long orderId, String orderNo, Long payOrderId, String exceptionType,
                                Integer orderPayPrice, Integer actualPayPrice, String detailMessage) {
        TradePayReconcileExceptionDO record = TradePayReconcileExceptionDO.builder()
                .orderId(orderId)
                .orderNo(orderNo != null ? orderNo : "")
                .payOrderId(payOrderId)
                .exceptionType(exceptionType)
                .orderPayPrice(orderPayPrice != null ? orderPayPrice : 0)
                .actualPayPrice(actualPayPrice != null ? actualPayPrice : 0)
                .handleStatus(TradePayReconcileExceptionDO.HANDLE_STATUS_PENDING)
                .detailMessage(detailMessage)
                .build();
        reconcileExceptionMapper.insert(record);
        log.warn("[recordException][落库支付对账异常 id({}) orderId({}) payOrderId({}) type({}) orderPrice({}) actualPrice({})]",
                record.getId(), orderId, payOrderId, exceptionType, orderPayPrice, actualPayPrice);
        return record.getId();
    }

    @Override
    public PageResult<TradePayReconcileExceptionDO> getExceptionPage(TradePayReconcileExceptionPageReqVO pageReqVO) {
        return reconcileExceptionMapper.selectPage(pageReqVO);
    }

    @Override
    public TradePayReconcileExceptionDO getException(Long id) {
        return reconcileExceptionMapper.selectById(id);
    }

    @Override
    public TradePayReconcileExceptionDO getLatestByOrderId(Long orderId) {
        return reconcileExceptionMapper.selectLatestByOrderId(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleException(Long adminUserId, TradePayReconcileExceptionHandleReqVO handleReqVO) {
        TradePayReconcileExceptionDO existing = reconcileExceptionMapper.selectById(handleReqVO.getId());
        if (existing == null) {
            throw exception(PAY_RECONCILE_EXCEPTION_NOT_FOUND);
        }
        reconcileExceptionMapper.updateById(new TradePayReconcileExceptionDO()
                .setId(existing.getId())
                .setHandleStatus(handleReqVO.getHandleStatus())
                .setHandleRemark(handleReqVO.getHandleRemark())
                .setHandlerUserId(adminUserId)
                .setHandleTime(LocalDateTime.now()));
    }

}

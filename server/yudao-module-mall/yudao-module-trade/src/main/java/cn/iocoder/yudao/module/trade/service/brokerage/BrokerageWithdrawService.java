package cn.iocoder.yudao.module.trade.service.brokerage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.withdraw.BrokerageWithdrawPageReqVO;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.withdraw.AppBrokerageWithdrawCreateReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.BrokerageWithdrawDO;
import cn.iocoder.yudao.module.trade.enums.brokerage.BrokerageWithdrawStatusEnum;
import cn.iocoder.yudao.module.trade.service.brokerage.bo.BrokerageWithdrawSummaryRespBO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * 佣金提现 Service 接口
 *
 * @author 芋道源码
 */
public interface BrokerageWithdrawService {

    /**
     * 【管理员】审核佣金提现
     *
     * @param id          佣金编号
     * @param status      审核状态
     * @param auditReason 驳回原因
     * @param userIp 操作 IP
     */
    void auditBrokerageWithdraw(Long id, BrokerageWithdrawStatusEnum status, String auditReason, String userIp);

    /**
     * 获得佣金提现
     *
     * @param id 编号
     * @return 佣金提现
     */
    BrokerageWithdrawDO getBrokerageWithdraw(Long id);

    /**
     * 获得佣金提现分页
     *
     * @param pageReqVO 分页查询
     * @return 佣金提现分页
     */
    PageResult<BrokerageWithdrawDO> getBrokerageWithdrawPage(BrokerageWithdrawPageReqVO pageReqVO);

    /**
     * 【会员】创建佣金提现
     *
     * @param userId      会员用户编号
     * @param createReqVO 创建信息
     * @return 佣金提现编号
     */
    Long createBrokerageWithdraw(Long userId, AppBrokerageWithdrawCreateReqVO createReqVO);

    /**
     * 【API】更新佣金提现的转账结果
     *
     * 目前用于支付回调，标记提现转账结果
     *
     * @param id 提现编号
     * @param payTransferId 转账订单编号
     */
    void updateBrokerageWithdrawTransferred(Long id, Long payTransferId);

    /**
     * 按照 userId，汇总每个用户的提现
     *
     * @param userIds 用户编号
     * @param status  提现状态
     * @return 用户提现汇总 List
     */
    List<BrokerageWithdrawSummaryRespBO> getWithdrawSummaryListByUserId(Collection<Long> userIds,
                                                                        Collection<BrokerageWithdrawStatusEnum> status);

    /**
     * 按照 userId，汇总每个用户的提现
     *
     * @param userIds 用户编号
     * @param status  提现状态
     * @return 用户提现汇总 Map
     */
    default Map<Long, BrokerageWithdrawSummaryRespBO> getWithdrawSummaryMapByUserId(Set<Long> userIds,
                                                                                    Collection<BrokerageWithdrawStatusEnum> status) {
        return convertMap(getWithdrawSummaryListByUserId(userIds, status), BrokerageWithdrawSummaryRespBO::getUserId);
    }

    /**
     * 【财务结算】确认提现打款成功（与审核权限分离，必须提供真实打款回执单号）
     */
    void settleBrokerageWithdrawSuccess(Long id, String settleBatchNo, String settleReceiptNo, String settler);

    /**
     * 【财务结算】记录提现打款失败，并按规则恢复团长余额
     */
    void settleBrokerageWithdrawFail(Long id, String settleBatchNo, String failReason, Boolean restoreBalance, String settler);

    /**
     * 【财务对账】查询待导出的提现结算列表（支持按批次号筛选）
     */
    List<BrokerageWithdrawDO> getBrokerageWithdrawExportList(BrokerageWithdrawPageReqVO pageReqVO);

    /**
     * 将整型提现状态映射为 V2 规范状态码：
     * AUDITING / APPROVED_WAIT_SETTLE / SETTLE_SUCCESS / REJECTED / SETTLE_FAILED
     */
    static String toV2StatusCode(Integer status) {
        if (BrokerageWithdrawStatusEnum.AUDITING.getStatus().equals(status)) {
            return "AUDITING";
        }
        if (BrokerageWithdrawStatusEnum.AUDIT_SUCCESS.getStatus().equals(status)) {
            return "APPROVED_WAIT_SETTLE";
        }
        if (BrokerageWithdrawStatusEnum.WITHDRAW_SUCCESS.getStatus().equals(status)) {
            return "SETTLE_SUCCESS";
        }
        if (BrokerageWithdrawStatusEnum.AUDIT_FAIL.getStatus().equals(status)) {
            return "REJECTED";
        }
        if (BrokerageWithdrawStatusEnum.WITHDRAW_FAIL.getStatus().equals(status)) {
            return "SETTLE_FAILED";
        }
        return "UNKNOWN";
    }

}

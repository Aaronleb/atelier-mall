package cn.iocoder.yudao.module.trade.service.invoice;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceIssueReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoicePageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceRejectReqVO;
import cn.iocoder.yudao.module.trade.controller.app.invoice.vo.AppTradeInvoiceCreateReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.invoice.TradeInvoiceDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.mysql.invoice.TradeInvoiceMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderMapper;
import cn.iocoder.yudao.module.trade.enums.invoice.TradeInvoiceStatusEnum;
import cn.iocoder.yudao.module.trade.enums.invoice.TradeInvoiceTypeEnum;
import cn.iocoder.yudao.module.trade.enums.order.TradeOrderStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 交易发票 Service 实现类
 */
@Service
@Validated
@Slf4j
public class TradeInvoiceServiceImpl implements TradeInvoiceService {

    @Resource
    private TradeInvoiceMapper tradeInvoiceMapper;
    @Resource
    private TradeOrderMapper tradeOrderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInvoice(Long userId, AppTradeInvoiceCreateReqVO reqVO) {
        // 1. 校验订单
        TradeOrderDO order = tradeOrderMapper.selectById(reqVO.getOrderId());
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw exception0(400, "订单不存在");
        }
        if (!Boolean.TRUE.equals(order.getPayStatus())) {
            throw exception0(400, "订单未支付，无法开票");
        }
        if (ObjUtil.notEqual(TradeOrderStatusEnum.UNDELIVERED.getStatus(), order.getStatus())
                && ObjUtil.notEqual(TradeOrderStatusEnum.DELIVERED.getStatus(), order.getStatus())
                && ObjUtil.notEqual(TradeOrderStatusEnum.COMPLETED.getStatus(), order.getStatus())) {
            throw exception0(400, "当前订单状态不支持开票");
        }
        // 2. 校验重复申请
        if (tradeInvoiceMapper.selectByOrderId(order.getId()) != null) {
            throw exception0(400, "该订单已申请过发票");
        }
        // 3. 企业发票必须填写税号
        if (Objects.equals(TradeInvoiceTypeEnum.COMPANY.getType(), reqVO.getType()) && StrUtil.isBlank(reqVO.getTaxNo())) {
            throw exception0(400, "企业发票请填写税号");
        }
        // 4. 保存
        TradeInvoiceDO invoice = TradeInvoiceDO.builder()
                .userId(userId).orderId(order.getId()).type(reqVO.getType())
                .title(reqVO.getTitle()).taxNo(reqVO.getTaxNo())
                .content(StrUtil.blankToDefault(reqVO.getContent(), "商品明细"))
                .amount(order.getPayPrice()).email(reqVO.getEmail()).mobile(reqVO.getMobile())
                .status(TradeInvoiceStatusEnum.WAIT.getStatus())
                .build();
        tradeInvoiceMapper.insert(invoice);
        return invoice.getId();
    }

    @Override
    public List<TradeInvoiceDO> getInvoiceList(Long userId) {
        return tradeInvoiceMapper.selectListByUserId(userId);
    }

    @Override
    public TradeInvoiceDO getInvoice(Long id, Long userId) {
        TradeInvoiceDO invoice = tradeInvoiceMapper.selectById(id);
        if (invoice == null || (userId != null && !Objects.equals(invoice.getUserId(), userId))) {
            throw exception0(400, "发票不存在");
        }
        return invoice;
    }

    @Override
    public PageResult<TradeInvoiceDO> getInvoicePage(TradeInvoicePageReqVO reqVO) {
        return tradeInvoiceMapper.selectPage(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void issueInvoice(TradeInvoiceIssueReqVO reqVO) {
        TradeInvoiceDO invoice = getInvoice(reqVO.getId(), null);
        if (ObjUtil.notEqual(TradeInvoiceStatusEnum.WAIT.getStatus(), invoice.getStatus())) {
            throw exception0(400, "该发票已处理，无法重复开票");
        }
        tradeInvoiceMapper.updateById(TradeInvoiceDO.builder().id(invoice.getId())
                .status(TradeInvoiceStatusEnum.ISSUED.getStatus())
                .fileUrl(reqVO.getFileUrl()).remark(reqVO.getRemark())
                .auditTime(LocalDateTime.now()).build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectInvoice(TradeInvoiceRejectReqVO reqVO) {
        TradeInvoiceDO invoice = getInvoice(reqVO.getId(), null);
        if (ObjUtil.notEqual(TradeInvoiceStatusEnum.WAIT.getStatus(), invoice.getStatus())) {
            throw exception0(400, "该发票已处理，无法重复处理");
        }
        tradeInvoiceMapper.updateById(TradeInvoiceDO.builder().id(invoice.getId())
                .status(TradeInvoiceStatusEnum.REJECTED.getStatus())
                .remark(reqVO.getRemark()).auditTime(LocalDateTime.now()).build());
    }

}

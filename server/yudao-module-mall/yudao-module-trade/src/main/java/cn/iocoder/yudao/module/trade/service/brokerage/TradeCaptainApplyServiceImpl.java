package cn.iocoder.yudao.module.trade.service.brokerage;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyAuditReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyLogRespVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyRespVO;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain.AppCaptainApplyReqVO;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain.AppCaptainApplyRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.BrokerageUserDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.TradeCaptainApplyDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.TradeCaptainApplyLogDO;
import cn.iocoder.yudao.module.trade.dal.mysql.brokerage.BrokerageUserMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.brokerage.TradeCaptainApplyLogMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.brokerage.TradeCaptainApplyMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.module.trade.enums.ErrorCodeConstants.*;

/**
 * 团长申请审核与身份隔离 Service 实现类（FR-080）
 */
@Service
@Validated
@Slf4j
public class TradeCaptainApplyServiceImpl implements TradeCaptainApplyService {

    public static final String CAPTAIN_POLICY_KEY = "oq015.captain.commission_policy";

    @Resource
    private TradeCaptainApplyMapper captainApplyMapper;
    @Resource
    private TradeCaptainApplyLogMapper captainApplyLogMapper;
    @Resource
    private BrokerageUserMapper brokerageUserMapper;
    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private MallRuleConfigService mallRuleConfigService;

    @Override
    public AppCaptainApplyRespVO getMyApply(Long userId) {
        TradeCaptainApplyDO apply = captainApplyMapper.selectByUserId(userId);
        AppCaptainApplyRespVO respVO = new AppCaptainApplyRespVO();
        if (apply == null) {
            respVO.setApplyStatus("UNAPPLIED");
            respVO.setStatusName("未申请");
        } else {
            BeanUtils.copyProperties(apply, respVO);
            respVO.setStatusName(getStatusName(apply.getApplyStatus()));
        }
        Map<String, Object> policy = getCaptainPolicy();
        respVO.setCommissionRatePercent(Convert.toInt(policy.get("commissionRatePercent"), 10));
        respVO.setMinWithdrawCent(Convert.toInt(policy.get("minWithdrawCent"), 100));
        respVO.setMaxWithdrawCent(Convert.toInt(policy.get("maxWithdrawCent"), 500000));
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApply(Long userId, AppCaptainApplyReqVO reqVO) {
        TradeCaptainApplyDO existing = captainApplyMapper.selectByUserId(userId);
        if (existing != null) {
            if (TradeCaptainApplyDO.STATUS_PENDING.equals(existing.getApplyStatus())
                    || TradeCaptainApplyDO.STATUS_APPROVED.equals(existing.getApplyStatus())) {
                throw exception(CAPTAIN_APPLY_DUPLICATE);
            }
            // 仅 REJECTED / DISABLED 允许重新提交申请
            String beforeStatus = existing.getApplyStatus();
            int oldVersion = existing.getVersion() != null ? existing.getVersion() : 0;
            TradeCaptainApplyDO updateObj = new TradeCaptainApplyDO()
                    .setApplyStatus(TradeCaptainApplyDO.STATUS_PENDING)
                    .setRealName(reqVO.getRealName())
                    .setContactInfo(reqVO.getContactInfo())
                    .setApplyReason(StrUtil.blankToDefault(reqVO.getApplyReason(), ""))
                    .setAgreementVersion(StrUtil.blankToDefault(reqVO.getAgreementVersion(), "V2.0"))
                    .setAuditReason("")
                    .setVersion(oldVersion + 1);
            int updated = captainApplyMapper.updateByIdAndVersion(existing.getId(), oldVersion, updateObj);
            if (updated == 0) {
                throw exception(CAPTAIN_AUDIT_CONFLICT);
            }
            recordLog(existing.getId(), userId, beforeStatus, TradeCaptainApplyDO.STATUS_PENDING,
                    "用户重新提交团长申请", "user:" + userId);
            return existing.getId();
        }

        TradeCaptainApplyDO apply = TradeCaptainApplyDO.builder()
                .userId(userId)
                .applyStatus(TradeCaptainApplyDO.STATUS_PENDING)
                .realName(reqVO.getRealName())
                .contactInfo(reqVO.getContactInfo())
                .applyReason(StrUtil.blankToDefault(reqVO.getApplyReason(), ""))
                .agreementVersion(StrUtil.blankToDefault(reqVO.getAgreementVersion(), "V2.0"))
                .auditReason("")
                .auditor("")
                .version(0)
                .build();
        captainApplyMapper.insert(apply);
        recordLog(apply.getId(), userId, "UNAPPLIED", TradeCaptainApplyDO.STATUS_PENDING,
                "提交团长申请", "user:" + userId);
        return apply.getId();
    }

    @Override
    public boolean isApprovedCaptain(Long userId) {
        if (userId == null) {
            return false;
        }
        TradeCaptainApplyDO apply = captainApplyMapper.selectByUserId(userId);
        return apply != null && TradeCaptainApplyDO.STATUS_APPROVED.equals(apply.getApplyStatus());
    }

    @Override
    public void validateApprovedCaptain(Long userId) {
        if (!isApprovedCaptain(userId)) {
            throw exception(CAPTAIN_NOT_APPROVED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApply(CaptainApplyAuditReqVO reqVO, String auditor) {
        TradeCaptainApplyDO apply = captainApplyMapper.selectById(reqVO.getId());
        if (apply == null) {
            throw exception(CAPTAIN_APPLY_NOT_EXISTS);
        }
        String targetStatus = StrUtil.trimToEmpty(reqVO.getTargetStatus()).toUpperCase();
        if (!TradeCaptainApplyDO.STATUS_APPROVED.equals(targetStatus)
                && !TradeCaptainApplyDO.STATUS_REJECTED.equals(targetStatus)
                && !TradeCaptainApplyDO.STATUS_DISABLED.equals(targetStatus)) {
            throw new IllegalArgumentException("不支持的目标状态：" + targetStatus);
        }

        int currentVersion = apply.getVersion() != null ? apply.getVersion() : 0;
        if (reqVO.getVersion() != null && !reqVO.getVersion().equals(currentVersion)) {
            throw exception(CAPTAIN_AUDIT_CONFLICT);
        }
        // 状态机防重复审核：PENDING 只能转为 APPROVED/REJECTED；已处理过再审同状态抛冲突
        if (targetStatus.equals(apply.getApplyStatus())) {
            throw exception(CAPTAIN_AUDIT_CONFLICT);
        }

        String beforeStatus = apply.getApplyStatus();
        String operator = StrUtil.blankToDefault(auditor, "admin");
        String reason = StrUtil.blankToDefault(reqVO.getAuditReason(), "");

        TradeCaptainApplyDO updateObj = new TradeCaptainApplyDO()
                .setApplyStatus(targetStatus)
                .setAuditReason(reason)
                .setAuditor(operator)
                .setAuditTime(LocalDateTime.now())
                .setVersion(currentVersion + 1);
        int updated = captainApplyMapper.updateByIdAndVersion(apply.getId(), currentVersion, updateObj);
        if (updated == 0) {
            throw exception(CAPTAIN_AUDIT_CONFLICT);
        }

        // 同步分销用户表推广资格（不改写历史已完成订单）
        syncBrokerageUserStatus(apply.getUserId(), TradeCaptainApplyDO.STATUS_APPROVED.equals(targetStatus));
        // 写入审核日志
        recordLog(apply.getId(), apply.getUserId(), beforeStatus, targetStatus, reason, operator);
    }

    private void syncBrokerageUserStatus(Long userId, boolean enabled) {
        BrokerageUserDO user = brokerageUserMapper.selectById(userId);
        if (user == null) {
            if (enabled) {
                BrokerageUserDO created = new BrokerageUserDO()
                        .setId(userId)
                        .setBrokerageEnabled(true)
                        .setBrokerageTime(LocalDateTime.now())
                        .setBrokeragePrice(0)
                        .setFrozenPrice(0);
                brokerageUserMapper.insert(created);
            }
            return;
        }
        if (enabled) {
            brokerageUserMapper.updateById(new BrokerageUserDO()
                    .setId(userId)
                    .setBrokerageEnabled(true)
                    .setBrokerageTime(LocalDateTime.now()));
        } else {
            brokerageUserMapper.updateEnabledFalseAndBrokerageTimeToNull(userId);
        }
    }

    @Override
    public PageResult<CaptainApplyRespVO> getAdminApplyPage(CaptainApplyPageReqVO reqVO) {
        PageResult<TradeCaptainApplyDO> pageResult = captainApplyMapper.selectPage(reqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        Set<Long> userIds = convertSet(pageResult.getList(), TradeCaptainApplyDO::getUserId);
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);
        List<CaptainApplyRespVO> list = pageResult.getList().stream().map(item -> {
            CaptainApplyRespVO vo = BeanUtils.toBean(item, CaptainApplyRespVO.class);
            vo.setStatusName(getStatusName(item.getApplyStatus()));
            MemberUserRespDTO user = userMap.get(item.getUserId());
            if (user != null) {
                vo.setUserNickname(user.getNickname());
                vo.setUserMobile(user.getMobile());
            }
            return vo;
        }).toList();
        return new PageResult<>(list, pageResult.getTotal());
    }

    @Override
    public List<CaptainApplyLogRespVO> getAdminApplyLogs(Long applyId) {
        List<TradeCaptainApplyLogDO> logs = captainApplyLogMapper.selectListByApplyId(applyId);
        return BeanUtils.toBean(logs, CaptainApplyLogRespVO.class);
    }

    private void recordLog(Long applyId, Long userId, String beforeStatus, String afterStatus,
                           String reason, String operator) {
        captainApplyLogMapper.insert(TradeCaptainApplyLogDO.builder()
                .applyId(applyId)
                .userId(userId)
                .beforeStatus(beforeStatus)
                .afterStatus(afterStatus)
                .reason(StrUtil.blankToDefault(reason, ""))
                .operator(operator)
                .build());
    }

    private Map<String, Object> getCaptainPolicy() {
        try {
            Map<String, Object> map = mallRuleConfigService.getRuleMap(CAPTAIN_POLICY_KEY);
            return map != null ? map : Collections.emptyMap();
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private String getStatusName(String status) {
        if (TradeCaptainApplyDO.STATUS_PENDING.equals(status)) {
            return "待审核";
        }
        if (TradeCaptainApplyDO.STATUS_APPROVED.equals(status)) {
            return "已通过";
        }
        if (TradeCaptainApplyDO.STATUS_REJECTED.equals(status)) {
            return "已驳回";
        }
        if (TradeCaptainApplyDO.STATUS_DISABLED.equals(status)) {
            return "已停用";
        }
        return "未申请";
    }

}

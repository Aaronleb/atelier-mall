package cn.iocoder.yudao.module.trade.service.brokerage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyAuditReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyLogRespVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyRespVO;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain.AppCaptainApplyReqVO;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain.AppCaptainApplyRespVO;

import java.util.List;

/**
 * 团长申请审核与身份隔离 Service（FR-080）
 */
public interface TradeCaptainApplyService {

    /**
     * 获取当前会员的团长申请状态与佣金政策说明
     */
    AppCaptainApplyRespVO getMyApply(Long userId);

    /**
     * 会员提交团长申请（防重复提交）
     */
    Long submitApply(Long userId, AppCaptainApplyReqVO reqVO);

    /**
     * 判断指定会员是否为有效 APPROVED（且未停用）团长
     */
    boolean isApprovedCaptain(Long userId);

    /**
     * 校验是否为有效 APPROVED 团长；非团长直接抛 CAPTAIN_NOT_APPROVED
     */
    void validateApprovedCaptain(Long userId);

    /**
     * 后台审核/停用/恢复团长申请（乐观锁 version 防并发重复审核，完整留痕）
     */
    void auditApply(CaptainApplyAuditReqVO reqVO, String auditor);

    /**
     * 后台分页查询团长申请
     */
    PageResult<CaptainApplyRespVO> getAdminApplyPage(CaptainApplyPageReqVO reqVO);

    /**
     * 后台查询某条申请的审核变更日志
     */
    List<CaptainApplyLogRespVO> getAdminApplyLogs(Long applyId);

}

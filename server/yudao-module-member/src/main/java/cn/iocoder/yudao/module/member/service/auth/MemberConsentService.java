package cn.iocoder.yudao.module.member.service.auth;

import cn.iocoder.yudao.module.member.dal.dataobject.auth.MemberConsentLogDO;

import java.util.List;

/**
 * 会员协议与合规同意留痕 Service（V2 FR-020）
 */
public interface MemberConsentService {

    /**
     * 记录用户确认的协议版本号、隐私政策版本与成年确认时间
     */
    MemberConsentLogDO recordConsent(Long userId, String agreementVersion, String privacyVersion,
                                     Boolean adultConfirmed, String consentScene,
                                     String ip, Integer terminal);

    /**
     * 获取会员最新一次协议同意记录
     */
    MemberConsentLogDO getLatestConsent(Long userId);

    /**
     * 获取会员协议同意历史
     */
    List<MemberConsentLogDO> getConsentList(Long userId);

}

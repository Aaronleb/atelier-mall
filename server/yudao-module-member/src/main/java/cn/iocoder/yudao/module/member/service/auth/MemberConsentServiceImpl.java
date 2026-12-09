package cn.iocoder.yudao.module.member.service.auth;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.member.dal.dataobject.auth.MemberConsentLogDO;
import cn.iocoder.yudao.module.member.dal.mysql.auth.MemberConsentLogMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员协议与合规同意留痕 Service 实现（V2 FR-020）
 */
@Service
@Slf4j
public class MemberConsentServiceImpl implements MemberConsentService {

    private static final String DEFAULT_VERSION = "V2.0";

    @Resource
    private MemberConsentLogMapper consentLogMapper;

    @Override
    public MemberConsentLogDO recordConsent(Long userId, String agreementVersion, String privacyVersion,
                                            Boolean adultConfirmed, String consentScene,
                                            String ip, Integer terminal) {
        if (userId == null) {
            return null;
        }
        MemberConsentLogDO record = MemberConsentLogDO.builder()
                .userId(userId)
                .agreementVersion(StrUtil.blankToDefault(agreementVersion, DEFAULT_VERSION))
                .privacyVersion(StrUtil.blankToDefault(privacyVersion, DEFAULT_VERSION))
                .adultConfirmed(Boolean.TRUE.equals(adultConfirmed))
                .consentScene(StrUtil.blankToDefault(consentScene, "MANUAL"))
                .consentTime(LocalDateTime.now())
                .ip(ip)
                .terminal(terminal)
                .build();
        consentLogMapper.insert(record);
        return record;
    }

    @Override
    public MemberConsentLogDO getLatestConsent(Long userId) {
        if (userId == null) {
            return null;
        }
        return consentLogMapper.selectLatestByUserId(userId);
    }

    @Override
    public List<MemberConsentLogDO> getConsentList(Long userId) {
        return consentLogMapper.selectListByUserId(userId);
    }

}

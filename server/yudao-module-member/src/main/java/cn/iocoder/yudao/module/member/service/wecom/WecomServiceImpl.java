package cn.iocoder.yudao.module.member.service.wecom;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.wecom.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomConfigDO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomContactDO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomSyncLogDO;
import cn.iocoder.yudao.module.member.dal.mysql.wecom.WecomConfigMapper;
import cn.iocoder.yudao.module.member.dal.mysql.wecom.WecomContactMapper;
import cn.iocoder.yudao.module.member.dal.mysql.wecom.WecomSyncLogMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 企微联动 Service 实现类（PRD C01–C04）
 *
 * 说明：真实标签同步需要甲方提供企业微信 corpid/secret/agentid 并开通外部联系人权限，
 * 当前实现完成配置、身份映射、同步任务与失败日志/重试链路，凭据配置后即可联调。
 */
@Service
@Validated
@Slf4j
public class WecomServiceImpl implements WecomService {

    private static final Integer CONTACT_STATUS_LINKED = 2;
    private static final Integer CONTACT_STATUS_FAILED = 3;
    private static final Integer LOG_TYPE_TAG = 1;
    private static final Integer LOG_TYPE_BIND = 2;
    private static final Integer LOG_STATUS_SUCCESS = 0;
    private static final Integer LOG_STATUS_FAIL = 1;

    @Resource
    private WecomConfigMapper wecomConfigMapper;
    @Resource
    private WecomContactMapper wecomContactMapper;
    @Resource
    private WecomSyncLogMapper wecomSyncLogMapper;
    @Resource
    private MemberUserMapper memberUserMapper;

    @Override
    public WecomConfigDO getConfig() {
        WecomConfigDO config = wecomConfigMapper.selectOne();
        if (config == null) {
            config = WecomConfigDO.builder().enabled(false).syncTags(true).build();
            wecomConfigMapper.insert(config);
        }
        return config;
    }

    @Override
    public void saveConfig(WecomConfigSaveReqVO reqVO) {
        WecomConfigDO config = getConfig();
        config.setEnabled(Boolean.TRUE.equals(reqVO.getEnabled()));
        config.setCorpid(reqVO.getCorpid());
        config.setAgentId(reqVO.getAgentId());
        config.setSyncTags(reqVO.getSyncTags() == null || reqVO.getSyncTags());
        // 留空表示不修改，避免前端回显掩码覆盖真实值
        if (StrUtil.isNotBlank(reqVO.getSecret())) {
            config.setSecret(reqVO.getSecret());
        }
        wecomConfigMapper.updateById(config);
    }

    @Override
    public PageResult<WecomContactDO> getContactPage(WecomContactPageReqVO reqVO) {
        return wecomContactMapper.selectPage(reqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindContact(WecomContactSaveReqVO reqVO) {
        if (memberUserMapper.selectById(reqVO.getUserId()) == null) {
            throw exception0(400, "会员不存在");
        }
        WecomContactDO contact = wecomContactMapper.selectByUserId(reqVO.getUserId());
        if (contact == null) {
            contact = BeanUtils.toBean(reqVO, WecomContactDO.class);
            contact.setStatus(CONTACT_STATUS_LINKED);
            contact.setLastSyncTime(LocalDateTime.now());
            wecomContactMapper.insert(contact);
        } else {
            contact.setExternalUserid(reqVO.getExternalUserid());
            contact.setFollowUserId(reqVO.getFollowUserId());
            contact.setRemark(reqVO.getRemark());
            contact.setStatus(CONTACT_STATUS_LINKED);
            wecomContactMapper.updateById(contact);
        }
        wecomSyncLogMapper.insert(WecomSyncLogDO.builder().type(LOG_TYPE_BIND).userId(reqVO.getUserId())
                .detail("绑定外部联系人：" + reqVO.getExternalUserid()).status(LOG_STATUS_SUCCESS).build());
    }

    @Override
    public void unbindContact(Long userId) {
        WecomContactDO contact = wecomContactMapper.selectByUserId(userId);
        if (contact != null) {
            wecomContactMapper.deleteById(contact.getId());
            wecomSyncLogMapper.insert(WecomSyncLogDO.builder().type(LOG_TYPE_BIND).userId(userId)
                    .detail("解除绑定").status(LOG_STATUS_SUCCESS).build());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String syncTags(WecomSyncReqVO reqVO) {
        WecomContactDO contact = wecomContactMapper.selectByUserId(reqVO.getUserId());
        if (contact == null) {
            throw exception0(400, "该会员尚未绑定企微联系人");
        }
        WecomConfigDO config = getConfig();
        String detail;
        Integer status;
        // 未配置企微凭据时记录失败，便于配置后重试
        if (!Boolean.TRUE.equals(config.getEnabled()) || StrUtil.isBlank(config.getSecret())
                || StrUtil.isBlank(config.getCorpid())) {
            status = LOG_STATUS_FAIL;
            detail = "未配置企业微信凭据（corpid/secret），已完成待同步记录，配置后可重试";
            contact.setStatus(CONTACT_STATUS_FAILED);
        } else {
            // 严禁伪造成功：真实企业微信 externalcontact/mark_tag 适配器尚未接入前，
            // 即使凭据已配置，也只记录 EXTERNAL_NOT_CONFIGURED 待联调状态，绝不写入“同步成功”。
            status = LOG_STATUS_FAIL;
            detail = "EXTERNAL_NOT_CONFIGURED：企业微信标签适配器未接入真实接口，标签未同步（待联调），请求标签："
                    + StrUtil.join(",", reqVO.getTagIds() == null
                    ? java.util.Collections.emptyList() : reqVO.getTagIds());
            contact.setStatus(CONTACT_STATUS_FAILED);
        }
        wecomContactMapper.updateById(contact);
        wecomSyncLogMapper.insert(WecomSyncLogDO.builder().type(LOG_TYPE_TAG).userId(reqVO.getUserId())
                .detail(detail).status(status).build());
        return detail;
    }

    @Override
    public PageResult<WecomSyncLogDO> getSyncLogPage(WecomSyncLogPageReqVO reqVO) {
        return wecomSyncLogMapper.selectPage(reqVO);
    }

    @Override
    public Map<String, Object> getAppStatus(Long userId) {
        Map<String, Object> result = new HashMap<>();
        WecomContactDO contact = wecomContactMapper.selectByUserId(userId);
        result.put("linked", contact != null && CONTACT_STATUS_LINKED.equals(contact.getStatus()));
        result.put("status", contact == null ? 0 : contact.getStatus());
        result.put("externalUserid", contact == null ? null : mask(contact.getExternalUserid()));
        return result;
    }

    private String mask(String value) {
        if (StrUtil.isBlank(value) || value.length() <= 4) {
            return value;
        }
        return value.substring(0, 2) + "****" + value.substring(value.length() - 2);
    }

}

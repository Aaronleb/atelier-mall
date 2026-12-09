package cn.iocoder.yudao.module.member.service.ruleconfig;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;
import cn.iocoder.yudao.module.member.dal.mysql.ruleconfig.MallRuleConfigMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.RULE_CONFIG_NOT_EXISTS;

/**
 * V2 规则配置中心 Service 实现
 */
@Slf4j
@Service
@Validated
public class MallRuleConfigServiceImpl implements MallRuleConfigService {

    @Resource
    private MallRuleConfigMapper mallRuleConfigMapper;

    @Override
    public MallRuleConfigDO getByKey(String ruleKey) {
        if (StrUtil.isBlank(ruleKey)) {
            return null;
        }
        return mallRuleConfigMapper.selectByRuleKey(ruleKey);
    }

    @Override
    public List<MallRuleConfigDO> getListByModule(String moduleName) {
        return mallRuleConfigMapper.selectListByModule(moduleName);
    }

    @Override
    public List<MallRuleConfigDO> getPublicList() {
        return mallRuleConfigMapper.selectPublicList();
    }

    @Override
    public boolean isFrozen(String ruleKey) {
        MallRuleConfigDO config = getByKey(ruleKey);
        return config != null && Boolean.TRUE.equals(config.getFrozen());
    }

    @Override
    public Map<String, Object> getRuleMap(String ruleKey) {
        MallRuleConfigDO config = getByKey(ruleKey);
        if (config == null || StrUtil.isBlank(config.getRuleValueJson())) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> map = JsonUtils.parseObject(config.getRuleValueJson(),
                    new TypeReference<Map<String, Object>>() {});
            return map != null ? map : Collections.emptyMap();
        } catch (Exception ex) {
            log.warn("[getRuleMap][ruleKey({}) JSON 解析失败: {}]", ruleKey, ex.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Long saveOrUpdateRule(MallRuleConfigDO rule) {
        MallRuleConfigDO existing = mallRuleConfigMapper.selectByRuleKey(rule.getRuleKey());
        if (existing == null) {
            if (rule.getVersion() == null) {
                rule.setVersion(1);
            }
            if (rule.getFrozen() == null) {
                rule.setFrozen(false);
            }
            if (rule.getPublicVisible() == null) {
                rule.setPublicVisible(false);
            }
            mallRuleConfigMapper.insert(rule);
            return rule.getId();
        }
        MallRuleConfigDO update = MallRuleConfigDO.builder()
                .id(existing.getId())
                .ruleKey(existing.getRuleKey())
                .oqCode(StrUtil.blankToDefault(rule.getOqCode(), existing.getOqCode()))
                .moduleName(StrUtil.blankToDefault(rule.getModuleName(), existing.getModuleName()))
                .ruleName(StrUtil.blankToDefault(rule.getRuleName(), existing.getRuleName()))
                .ruleValueJson(StrUtil.blankToDefault(rule.getRuleValueJson(), existing.getRuleValueJson()))
                .frozen(rule.getFrozen() != null ? rule.getFrozen() : existing.getFrozen())
                .publicVisible(rule.getPublicVisible() != null ? rule.getPublicVisible() : existing.getPublicVisible())
                .version((existing.getVersion() == null ? 1 : existing.getVersion()) + 1)
                .remark(rule.getRemark())
                .build();
        mallRuleConfigMapper.updateById(update);
        return existing.getId();
    }

    @Override
    public void updateFrozenStatus(String ruleKey, boolean frozen, String remark) {
        MallRuleConfigDO existing = mallRuleConfigMapper.selectByRuleKey(ruleKey);
        if (existing == null) {
            throw exception(RULE_CONFIG_NOT_EXISTS);
        }
        MallRuleConfigDO update = MallRuleConfigDO.builder()
                .id(existing.getId())
                .frozen(frozen)
                .version((existing.getVersion() == null ? 1 : existing.getVersion()) + 1)
                .remark(StrUtil.blankToDefault(remark, frozen ? "甲方已确认冻结" : "解除冻结"))
                .build();
        mallRuleConfigMapper.updateById(update);
    }

}

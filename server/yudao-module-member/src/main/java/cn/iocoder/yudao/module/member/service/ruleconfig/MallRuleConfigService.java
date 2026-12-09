package cn.iocoder.yudao.module.member.service.ruleconfig;

import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;

import java.util.List;
import java.util.Map;

/**
 * V2 规则配置中心 Service（Wave 0 冻结契约）
 * <p>
 * 供所有业务泳道读取 OQ 配置项及冻结状态，避免跨泳道重复建配置表。
 */
public interface MallRuleConfigService {

    /**
     * 按规则键获取规则配置
     */
    MallRuleConfigDO getByKey(String ruleKey);

    /**
     * 按模块列出全部规则配置
     */
    List<MallRuleConfigDO> getListByModule(String moduleName);

    /**
     * 获取前台可公开展示的规则说明列表
     */
    List<MallRuleConfigDO> getPublicList();

    /**
     * 判断某规则是否已被冻结确认
     */
    boolean isFrozen(String ruleKey);

    /**
     * 解析指定规则的 JSON 为 Map；规则不存在或非 JSON 时返回空 Map
     */
    Map<String, Object> getRuleMap(String ruleKey);

    /**
     * 后台创建或更新规则配置（版本号自增，留痕 remark）
     */
    Long saveOrUpdateRule(MallRuleConfigDO rule);

    /**
     * 后台切换规则冻结状态（用于甲方确认 OQ 后正式激活）
     */
    void updateFrozenStatus(String ruleKey, boolean frozen, String remark);

}

package cn.iocoder.yudao.module.member.dal.mysql.ruleconfig;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * V2 规则配置中心 Mapper
 */
@Mapper
public interface MallRuleConfigMapper extends BaseMapperX<MallRuleConfigDO> {

    default MallRuleConfigDO selectByRuleKey(String ruleKey) {
        return selectOne(MallRuleConfigDO::getRuleKey, ruleKey);
    }

    default List<MallRuleConfigDO> selectListByModule(String moduleName) {
        return selectList(new LambdaQueryWrapperX<MallRuleConfigDO>()
                .eqIfPresent(MallRuleConfigDO::getModuleName, moduleName)
                .orderByAsc(MallRuleConfigDO::getId));
    }

    default List<MallRuleConfigDO> selectPublicList() {
        return selectList(new LambdaQueryWrapperX<MallRuleConfigDO>()
                .eq(MallRuleConfigDO::getPublicVisible, true)
                .orderByAsc(MallRuleConfigDO::getId));
    }

}

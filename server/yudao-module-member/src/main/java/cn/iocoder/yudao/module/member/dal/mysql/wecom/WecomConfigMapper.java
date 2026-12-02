package cn.iocoder.yudao.module.member.dal.mysql.wecom;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomConfigDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WecomConfigMapper extends BaseMapperX<WecomConfigDO> {

    default WecomConfigDO selectOne() {
        return selectOne(new LambdaQueryWrapperX<WecomConfigDO>().last("LIMIT 1"));
    }

}

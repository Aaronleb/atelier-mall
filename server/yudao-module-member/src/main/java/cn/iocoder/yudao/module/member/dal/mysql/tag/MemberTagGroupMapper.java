package cn.iocoder.yudao.module.member.dal.mysql.tag;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagGroupDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberTagGroupMapper extends BaseMapperX<MemberTagGroupDO> {

    default List<MemberTagGroupDO> selectListAll() {
        return selectList(new LambdaQueryWrapperX<MemberTagGroupDO>()
                .orderByAsc(MemberTagGroupDO::getSort));
    }

}

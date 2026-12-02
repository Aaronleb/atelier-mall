package cn.iocoder.yudao.module.member.dal.mysql.source;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourcePageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberSourceMapper extends BaseMapperX<MemberSourceDO> {

    default MemberSourceDO selectByCode(String code) {
        return selectOne(MemberSourceDO::getCode, code);
    }

    default List<MemberSourceDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<MemberSourceDO>()
                .eq(MemberSourceDO::getStatus, status)
                .orderByAsc(MemberSourceDO::getSort));
    }

    default PageResult<MemberSourceDO> selectPage(MemberSourcePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MemberSourceDO>()
                .likeIfPresent(MemberSourceDO::getName, reqVO.getName())
                .eqIfPresent(MemberSourceDO::getType, reqVO.getType())
                .eqIfPresent(MemberSourceDO::getStatus, reqVO.getStatus())
                .orderByAsc(MemberSourceDO::getSort));
    }

}

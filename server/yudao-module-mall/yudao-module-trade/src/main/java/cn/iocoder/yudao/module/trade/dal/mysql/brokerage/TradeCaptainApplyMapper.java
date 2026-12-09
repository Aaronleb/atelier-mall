package cn.iocoder.yudao.module.trade.dal.mysql.brokerage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.TradeCaptainApplyDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradeCaptainApplyMapper extends BaseMapperX<TradeCaptainApplyDO> {

    default TradeCaptainApplyDO selectByUserId(Long userId) {
        return selectOne(TradeCaptainApplyDO::getUserId, userId);
    }

    default PageResult<TradeCaptainApplyDO> selectPage(CaptainApplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TradeCaptainApplyDO>()
                .eqIfPresent(TradeCaptainApplyDO::getUserId, reqVO.getUserId())
                .eqIfPresent(TradeCaptainApplyDO::getApplyStatus, reqVO.getApplyStatus())
                .likeIfPresent(TradeCaptainApplyDO::getRealName, reqVO.getRealName())
                .likeIfPresent(TradeCaptainApplyDO::getContactInfo, reqVO.getContactInfo())
                .betweenIfPresent(TradeCaptainApplyDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TradeCaptainApplyDO::getId));
    }

    /**
     * 基于乐观锁 version 原子更新审核状态，防并发重复审核
     */
    default int updateByIdAndVersion(Long id, Integer expectedVersion, TradeCaptainApplyDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<TradeCaptainApplyDO>()
                .eq(TradeCaptainApplyDO::getId, id)
                .eq(TradeCaptainApplyDO::getVersion, expectedVersion));
    }

}

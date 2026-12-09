package cn.iocoder.yudao.module.member.service.thirdpartysync;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo.MemberThirdPartySyncPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.thirdpartysync.MemberThirdPartySyncLogDO;

import java.util.List;
import java.util.Map;

/**
 * 第三方资料同步队列 Service（V2 FR-032）
 */
public interface MemberThirdPartySyncService {

    /**
     * 触发资料同步（绝不抛出阻断性异常）
     *
     * @param userId             会员编号
     * @param bizEvent           业务事件：PROFILE_SAVED / MANUAL_RESYNC
     * @param fieldVersion       当前字段版本
     * @param allowedFields      已授权且允许同步的字段映射（key -> value）
     * @param missingMappingKeys 开启同步但未配置映射键的字段标题列表
     * @return 同步日志记录（可能为空）
     */
    MemberThirdPartySyncLogDO enqueueProfileSync(Long userId, String bizEvent, Integer fieldVersion,
                                                 Map<String, Object> allowedFields, List<String> missingMappingKeys);

    /**
     * 授权人员手工重试单条可重试失败记录
     */
    MemberThirdPartySyncLogDO retrySync(Long logId);

    /**
     * 授权人员对指定会员发起手工补同步
     */
    MemberThirdPartySyncLogDO manualResyncUser(Long userId);

    /**
     * 分页查询同步日志
     */
    PageResult<MemberThirdPartySyncLogDO> getSyncLogPage(MemberThirdPartySyncPageReqVO reqVO);

}

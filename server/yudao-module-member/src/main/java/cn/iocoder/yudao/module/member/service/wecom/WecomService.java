package cn.iocoder.yudao.module.member.service.wecom;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.wecom.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomConfigDO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomContactDO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomSyncLogDO;

import java.util.Map;

/**
 * 企微联动 Service 接口（PRD C01–C04）
 */
public interface WecomService {

    WecomConfigDO getConfig();

    void saveConfig(WecomConfigSaveReqVO reqVO);

    PageResult<WecomContactDO> getContactPage(WecomContactPageReqVO reqVO);

    void bindContact(WecomContactSaveReqVO reqVO);

    void unbindContact(Long userId);

    /**
     * 同步会员标签到企微（未配置凭据时记录失败日志，便于重试）
     */
    String syncTags(WecomSyncReqVO reqVO);

    PageResult<WecomSyncLogDO> getSyncLogPage(WecomSyncLogPageReqVO reqVO);

    /**
     * App 端查询自己的企微关联状态
     */
    Map<String, Object> getAppStatus(Long userId);

}

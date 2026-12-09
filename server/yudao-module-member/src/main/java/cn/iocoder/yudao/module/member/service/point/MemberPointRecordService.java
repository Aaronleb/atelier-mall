package cn.iocoder.yudao.module.member.service.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.point.vo.recrod.MemberPointRecordPageReqVO;
import cn.iocoder.yudao.module.member.controller.app.point.vo.AppMemberPointRecordPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointDeficitLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointManualAdjustLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRecordDO;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;

import java.util.Map;

/**
 * 用户积分记录 Service 接口
 *
 * @author QingX
 */
public interface MemberPointRecordService {

    /**
     * 【管理员】获得积分记录分页
     *
     * @param pageReqVO 分页查询
     * @return 积分记录分页
     */
    PageResult<MemberPointRecordDO> getPointRecordPage(MemberPointRecordPageReqVO pageReqVO);

    /**
     * 【会员】获得积分记录分页
     *
     * @param userId    用户编号
     * @param pageReqVO 分页查询
     * @return 积分记录分页
     */
    PageResult<MemberPointRecordDO> getPointRecordPage(Long userId, AppMemberPointRecordPageReqVO pageReqVO);

    /**
     * 创建用户积分记录
     *
     * @param userId  用户ID
     * @param point   变动积分
     * @param bizType 业务类型
     * @param bizId   业务编号
     */
    void createPointRecord(Long userId, Integer point, MemberPointBizTypeEnum bizType, String bizId);

    /**
     * 幂等创建用户积分记录（按 userId + bizType + bizId 防重复，并联动积分周期预算）
     *
     * @param userId  用户ID
     * @param point   变动积分（正数增加，负数扣减）
     * @param bizType 业务类型
     * @param bizId   业务唯一标识
     * @return true 本次实际生效；false 已存在（幂等跳过）或被预算策略拦截
     */
    boolean createPointRecordIdempotent(Long userId, Integer point, MemberPointBizTypeEnum bizType, String bizId);

    /**
     * 幂等创建用户积分记录（支持自定义描述）
     */
    boolean createPointRecordIdempotent(Long userId, Integer point, MemberPointBizTypeEnum bizType,
                                        String bizId, String customDescription);

    /**
     * 幂等扣回积分并支持余额不足差额留痕（FR-052 退款奖励积分扣回专用）
     * <p>
     * 若当前可用余额小于应扣回积分，则将余额扣至 0 并写入 member_point_deficit_log 记录待补扣差额，
     * 确保 member_user.point 与 SUM(member_point_record.point) 严格一致。
     *
     * @return 本次实际扣回积分（0 表示已冲正过幂等跳过或当前余额本为 0）
     */
    int deductPointWithDeficitIdempotent(Long userId, Integer expectedDeductPoint,
                                         MemberPointBizTypeEnum bizType, String bizId,
                                         Long orderId, Long afterSaleId, String remark);

    /**
     * 管理员人工调整积分（强制原因、余额校验、严禁篡改历史流水、全量审计留痕）
     */
    MemberPointManualAdjustLogDO manualAdjustPoint(Long userId, Integer adjustPoint, String reason,
                                                   String voucherDesc, Long operatorId, String operatorName);

    /**
     * 人工调整审计日志分页
     */
    PageResult<MemberPointManualAdjustLogDO> getManualAdjustLogPage(PageParam pageParam, Long userId, Long operatorId);

    /**
     * 退款扣回差额日志分页
     */
    PageResult<MemberPointDeficitLogDO> getDeficitLogPage(PageParam pageParam, Long userId, Long orderId, Integer status);

    /**
     * 积分账户对账：核对 member_user.point 与 SUM(member_point_record.point)
     *
     * @param userId 可选，指定会员编号；为空则全量核对
     * @return 对账汇总与差异明细
     */
    Map<String, Object> reconcilePoints(Long userId);

}

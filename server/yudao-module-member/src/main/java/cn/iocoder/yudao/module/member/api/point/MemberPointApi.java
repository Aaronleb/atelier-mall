package cn.iocoder.yudao.module.member.api.point;

import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;

import jakarta.validation.constraints.Min;

/**
 * 用户积分的 API 接口
 *
 * @author owen
 */
public interface MemberPointApi {

    /**
     * 增加用户积分
     *
     * @param userId  用户编号
     * @param point   积分
     * @param bizType 业务类型 {@link MemberPointBizTypeEnum}
     * @param bizId   业务编号
     */
    void addPoint(Long userId, @Min(value = 1L, message = "积分必须是正数") Integer point,
                  Integer bizType, String bizId);

    /**
     * 减少用户积分
     *
     * @param userId  用户编号
     * @param point   积分
     * @param bizType 业务类型 {@link MemberPointBizTypeEnum}
     * @param bizId   业务编号
     */
    void reducePoint(Long userId, @Min(value = 1L, message = "积分必须是正数") Integer point,
                     Integer bizType, String bizId);

    /**
     * 幂等增加用户积分（按 userId + bizType + bizId 防重复发放）
     * <p>
     * Wave 0 冻结契约：默认委托 addPoint，Lane D 升级为唯一键幂等 + 预算校验实现。
     *
     * @param userId  用户编号
     * @param point   积分（正数）
     * @param bizType 业务类型 {@link MemberPointBizTypeEnum}
     * @param bizId   唯一业务幂等键
     * @return true 表示本次实际发放成功；false 表示已发放过（幂等跳过）或被预算策略拦截
     */
    default boolean addPointIdempotent(Long userId, @Min(value = 1L, message = "积分必须是正数") Integer point,
                                       Integer bizType, String bizId) {
        addPoint(userId, point, bizType, bizId);
        return true;
    }

    /**
     * 幂等扣减用户积分（用于退款冲正/奖励扣回，按 userId + bizType + bizId 只执行一次）
     *
     * @param userId  用户编号
     * @param point   扣减积分（正数）
     * @param bizType 业务类型 {@link MemberPointBizTypeEnum}
     * @param bizId   唯一业务幂等键
     * @return true 表示本次实际扣减完成；false 表示已冲正过（幂等跳过）
     */
    default boolean reducePointIdempotent(Long userId, @Min(value = 1L, message = "积分必须是正数") Integer point,
                                          Integer bizType, String bizId) {
        reducePoint(userId, point, bizType, bizId);
        return true;
    }

}

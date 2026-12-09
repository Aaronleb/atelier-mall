package cn.iocoder.yudao.module.member.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 会员注册完成事件（Wave 0 冻结契约）
 * <p>
 * 为什么发布领域事件：来源归因补关联（Lane C）与普通会员单层推荐绑定（Lane F）
 * 都需要在新会员注册成功时触发，解耦发布可避免多泳道直接修改 MemberUserServiceImpl。
 */
@Getter
public class MemberRegisteredEvent extends ApplicationEvent {

    private final Long userId;
    private final String mobile;
    private final String registerIp;
    private final Integer terminal;

    public MemberRegisteredEvent(Object source, Long userId, String mobile, String registerIp, Integer terminal) {
        super(source);
        this.userId = userId;
        this.mobile = mobile;
        this.registerIp = registerIp;
        this.terminal = terminal;
    }

}

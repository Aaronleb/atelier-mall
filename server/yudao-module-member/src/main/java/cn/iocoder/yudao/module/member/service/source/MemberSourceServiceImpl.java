package cn.iocoder.yudao.module.member.service.source;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourcePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.source.MemberSourceMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 客户来源 Service 实现类（PRD B01）
 */
@Service
@Validated
@Slf4j
public class MemberSourceServiceImpl implements MemberSourceService {

    private static final Integer SOURCE_TYPE_AUTO = 1;

    @Resource
    private MemberSourceMapper memberSourceMapper;
    @Resource
    private MemberUserMapper memberUserMapper;

    @Override
    public PageResult<MemberSourceDO> getSourcePage(MemberSourcePageReqVO reqVO) {
        return memberSourceMapper.selectPage(reqVO);
    }

    @Override
    public List<MemberSourceDO> getSourceList() {
        return memberSourceMapper.selectListByStatus(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSource(MemberSourceSaveReqVO reqVO) {
        MemberSourceDO source = buildSource(reqVO);
        if (StrUtil.isBlank(source.getCode())) {
            source.setCode("src-" + RandomUtil.randomString(8));
        }
        validateCodeUnique(null, source.getCode());
        memberSourceMapper.insert(source);
        return source.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSource(MemberSourceSaveReqVO reqVO) {
        if (reqVO.getId() == null || memberSourceMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "来源不存在");
        }
        MemberSourceDO source = buildSource(reqVO);
        source.setId(reqVO.getId());
        if (StrUtil.isNotBlank(source.getCode())) {
            validateCodeUnique(reqVO.getId(), source.getCode());
        }
        memberSourceMapper.updateById(source);
    }

    @Override
    public void deleteSource(Long id) {
        memberSourceMapper.deleteById(id);
    }

    @Override
    public List<MemberSourceDO> getEnabledSourceList() {
        return memberSourceMapper.selectListByStatus(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberSourceDO reportSource(Long userId, String code) {
        if (StrUtil.isBlank(code)) {
            throw exception0(400, "来源参数不能为空");
        }
        MemberSourceDO source = memberSourceMapper.selectByCode(code);
        if (source == null) {
            // 兼容直接传来源编号
            try {
                source = memberSourceMapper.selectById(Long.valueOf(code));
            } catch (NumberFormatException ignored) {
                // ignore
            }
        }
        if (source == null) {
            throw exception0(400, "来源不存在或已失效");
        }
        if (!Objects.equals(0, source.getStatus())) {
            throw exception0(400, "该来源已停用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (source.getStartTime() != null && now.isBefore(source.getStartTime())) {
            throw exception0(400, "活动尚未开始");
        }
        if (source.getEndTime() != null && now.isAfter(source.getEndTime())) {
            throw exception0(400, "活动已结束");
        }
        // 首次来源不覆盖
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw exception0(400, "用户不存在");
        }
        if (user.getSourceId() != null) {
            MemberSourceDO exists = memberSourceMapper.selectById(user.getSourceId());
            return exists != null ? exists : source;
        }
        memberUserMapper.updateById(MemberUserDO.builder().id(userId)
                .sourceId(source.getId()).sourceType(SOURCE_TYPE_AUTO).sourceScene(code).build());
        return source;
    }

    @Override
    public MemberSourceDO getUserSource(Long userId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null || user.getSourceId() == null) {
            return null;
        }
        return memberSourceMapper.selectById(user.getSourceId());
    }

    private MemberSourceDO buildSource(MemberSourceSaveReqVO reqVO) {
        return MemberSourceDO.builder()
                .name(reqVO.getName()).code(reqVO.getCode()).type(reqVO.getType())
                .description(reqVO.getDescription()).startTime(reqVO.getStartTime())
                .endTime(reqVO.getEndTime())
                .sort(reqVO.getSort() != null ? reqVO.getSort() : 0)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : 0)
                .build();
    }

    private void validateCodeUnique(Long id, String code) {
        MemberSourceDO source = memberSourceMapper.selectByCode(code);
        if (source != null && !Objects.equals(source.getId(), id)) {
            throw exception0(400, "专属码已存在");
        }
    }

}

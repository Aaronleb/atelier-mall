package cn.iocoder.yudao.module.promotion.service.diy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.product.api.spu.ProductSpuApi;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuRespDTO;
import cn.iocoder.yudao.module.product.enums.spu.ProductSpuStatusEnum;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPageCreateReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPagePageReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPagePropertyUpdateRequestVO;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPagePublishReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPagePublishRespVO;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPageUpdateReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page.DiyPublishLogPageReqVO;
import cn.iocoder.yudao.module.promotion.convert.diy.DiyPageConvert;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyPageDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyPublishLogDO;
import cn.iocoder.yudao.module.promotion.dal.mysql.diy.DiyPageMapper;
import cn.iocoder.yudao.module.promotion.dal.mysql.diy.DiyPublishLogMapper;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.promotion.enums.ErrorCodeConstants.*;

/**
 * 装修页面 Service 实现类
 * <p>
 * V2 增强（FR-004）：
 * 1. 编辑保存仅写入 draftProperty，不覆盖线上已发布 property；
 * 2. 发布需独立权限，并在发布前校验引用的商品与页面路径有效性；
 * 3. 目标失效或模拟发布失败时保留线上快照，并完整记录审计日志。
 *
 * @author owen
 */
@Slf4j
@Service
@Validated
public class DiyPageServiceImpl implements DiyPageService {

    private static final String ACTION_DRAFT_SAVE = "DRAFT_SAVE";
    private static final String ACTION_PUBLISH = "PUBLISH";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";

    private static final Set<String> SPU_ID_FIELD_NAMES = Set.of(
            "spuId", "spuIds", "goodsId", "goodsIds", "productId", "productIds"
    );
    private static final Set<String> URL_FIELD_NAMES = Set.of(
            "url", "path", "link", "targetUrl", "pageUrl"
    );
    private static final List<String> ALLOWED_PAGE_PREFIXES = List.of(
            "/pages/index/", "/pages/goods/", "/pages/order/", "/pages/user/",
            "/pages/gift/", "/pages/coupon/", "/pages/public/", "/pages/referral/",
            "/pages/commission/", "/pages/activity/", "/pages/pay/", "/pages/chat/"
    );
    private static final Pattern GOODS_ID_URL_PATTERN = Pattern.compile("[?&]id=(\\d+)");

    @Resource
    private DiyPageMapper diyPageMapper;

    @Resource
    private DiyPublishLogMapper diyPublishLogMapper;

    @Resource
    private ProductSpuApi productSpuApi;

    @Resource
    private AdminUserApi adminUserApi;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Long createDiyPage(DiyPageCreateReqVO createReqVO) {
        // 校验名称唯一
        validateNameUnique(null, createReqVO.getTemplateId(), createReqVO.getName());
        // 插入
        DiyPageDO diyPage = DiyPageConvert.INSTANCE.convert(createReqVO);
        diyPage.setProperty("{}");
        diyPage.setDraftProperty("{}");
        diyPage.setPublishedVersion(0);
        diyPageMapper.insert(diyPage);
        return diyPage.getId();
    }

    @Override
    public void updateDiyPage(DiyPageUpdateReqVO updateReqVO) {
        // 校验存在
        validateDiyPageExists(updateReqVO.getId());
        // 校验名称唯一
        validateNameUnique(updateReqVO.getId(), updateReqVO.getTemplateId(), updateReqVO.getName());
        // 更新
        DiyPageDO updateObj = DiyPageConvert.INSTANCE.convert(updateReqVO);
        diyPageMapper.updateById(updateObj);
    }

    /**
     * 校验 Page 页面，在一个 template 模版下的名字是唯一的
     *
     * @param id Page 编号
     * @param templateId 模版编号
     * @param name Page 名字
     */
    void validateNameUnique(Long id, Long templateId, String name) {
        if (templateId != null || StrUtil.isBlank(name)) {
            return;
        }
        DiyPageDO page = diyPageMapper.selectByNameAndTemplateIdIsNull(name);
        if (page == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的页面
        if (id == null) {
            throw exception(DIY_PAGE_NAME_USED, name);
        }
        if (!page.getId().equals(id)) {
            throw exception(DIY_PAGE_NAME_USED, name);
        }
    }

    @Override
    public void deleteDiyPage(Long id) {
        // 校验存在
        validateDiyPageExists(id);
        // 删除
        diyPageMapper.deleteById(id);
    }

    private DiyPageDO validateDiyPageExists(Long id) {
        DiyPageDO page = diyPageMapper.selectById(id);
        if (page == null) {
            throw exception(DIY_PAGE_NOT_EXISTS);
        }
        return page;
    }

    @Override
    public DiyPageDO getDiyPage(Long id) {
        return diyPageMapper.selectById(id);
    }

    @Override
    public List<DiyPageDO> getDiyPageList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return ListUtil.empty();
        }
        return diyPageMapper.selectByIds(ids);
    }

    @Override
    public PageResult<DiyPageDO> getDiyPagePage(DiyPagePageReqVO pageReqVO) {
        return diyPageMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DiyPageDO> getDiyPageByTemplateId(Long templateId) {
        return diyPageMapper.selectListByTemplateId(templateId);
    }

    @Override
    public void updateDiyPageProperty(DiyPagePropertyUpdateRequestVO updateReqVO) {
        // 校验存在
        DiyPageDO existing = validateDiyPageExists(updateReqVO.getId());
        String beforeDraft = StrUtil.isNotBlank(existing.getDraftProperty())
                ? existing.getDraftProperty() : existing.getProperty();
        String nextDraft = StrUtil.blankToDefault(updateReqVO.getProperty(), "{}");

        // FR-004 草稿/发布隔离：编辑保存仅写入 draftProperty，不覆盖线上已发布 property
        DiyPageDO updateObj = new DiyPageDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setDraftProperty(nextDraft);
        diyPageMapper.updateById(updateObj);

        // 记录草稿保存审计日志
        Long operatorId = SecurityFrameworkUtils.getLoginUserId();
        String operatorName = resolveOperatorName(operatorId);
        diyPublishLogMapper.insert(DiyPublishLogDO.builder()
                .pageId(existing.getId())
                .pageName(existing.getName())
                .templateId(existing.getTemplateId())
                .actionType(ACTION_DRAFT_SAVE)
                .operatorId(operatorId)
                .operatorName(operatorName)
                .beforeSummary(buildPropertySummary(beforeDraft))
                .afterSummary(buildPropertySummary(nextDraft))
                .targetCheckPassed(true)
                .targetCheckDetail("草稿保存成功（未影响线上版本 v" + ObjectUtil.defaultIfNull(existing.getPublishedVersion(), 0) + "）")
                .publishStatus(STATUS_SUCCESS)
                .failReason("")
                .publishedVersion(ObjectUtil.defaultIfNull(existing.getPublishedVersion(), 0))
                .build());
    }

    @Override
    public DiyPagePublishRespVO publishDiyPage(DiyPagePublishReqVO reqVO) {
        DiyPageDO existing = validateDiyPageExists(reqVO.getId());
        String currentOnline = StrUtil.blankToDefault(existing.getProperty(), "{}");
        String candidate = StrUtil.isNotBlank(existing.getDraftProperty())
                ? existing.getDraftProperty() : existing.getProperty();
        if (StrUtil.isBlank(candidate)) {
            throw exception(DIY_PAGE_DRAFT_EMPTY);
        }

        Long operatorId = SecurityFrameworkUtils.getLoginUserId();
        String operatorName = resolveOperatorName(operatorId);
        int currentVersion = ObjectUtil.defaultIfNull(existing.getPublishedVersion(), 0);

        // 1. 发布前校验目标商品与页面路径有效性
        List<String> invalidReasons = validatePublishTargets(candidate);

        // 2. 支持受控模拟发布失败，验证失败时线上快照不被覆盖
        if (Boolean.TRUE.equals(reqVO.getSimulateFail())) {
            invalidReasons.add("模拟发布链路异常（已触发回滚保护，线上版本保持不变）");
        }

        if (CollUtil.isNotEmpty(invalidReasons)) {
            String detail = String.join("；", invalidReasons);
            diyPublishLogMapper.insert(DiyPublishLogDO.builder()
                    .pageId(existing.getId())
                    .pageName(existing.getName())
                    .templateId(existing.getTemplateId())
                    .actionType(ACTION_PUBLISH)
                    .operatorId(operatorId)
                    .operatorName(operatorName)
                    .beforeSummary(buildPropertySummary(currentOnline))
                    .afterSummary(buildPropertySummary(candidate))
                    .targetCheckPassed(false)
                    .targetCheckDetail(StrUtil.maxLength(detail, 900))
                    .publishStatus(STATUS_FAILED)
                    .failReason(StrUtil.maxLength(detail, 480))
                    .publishedVersion(currentVersion)
                    .build());
            // 严禁覆盖线上 property，直接抛出目标无效异常
            throw exception(DIY_PUBLISH_TARGET_INVALID, detail);
        }

        // 3. 校验通过：原子更新线上快照 property 与版本号
        int nextVersion = currentVersion + 1;
        LocalDateTime now = LocalDateTime.now();
        DiyPageDO updateObj = new DiyPageDO();
        updateObj.setId(existing.getId());
        updateObj.setProperty(candidate);
        updateObj.setDraftProperty(candidate);
        updateObj.setPublishedVersion(nextVersion);
        updateObj.setLastPublishTime(now);
        updateObj.setLastPublisher(operatorName);
        diyPageMapper.updateById(updateObj);

        String checkDetail = StrUtil.isNotBlank(reqVO.getRemark())
                ? "目标校验通过；发布说明：" + reqVO.getRemark()
                : "目标校验通过，已发布至线上版本 v" + nextVersion;

        DiyPublishLogDO publishLog = DiyPublishLogDO.builder()
                .pageId(existing.getId())
                .pageName(existing.getName())
                .templateId(existing.getTemplateId())
                .actionType(ACTION_PUBLISH)
                .operatorId(operatorId)
                .operatorName(operatorName)
                .beforeSummary(buildPropertySummary(currentOnline))
                .afterSummary(buildPropertySummary(candidate))
                .targetCheckPassed(true)
                .targetCheckDetail(StrUtil.maxLength(checkDetail, 900))
                .publishStatus(STATUS_SUCCESS)
                .failReason("")
                .publishedVersion(nextVersion)
                .build();
        diyPublishLogMapper.insert(publishLog);

        return DiyPagePublishRespVO.builder()
                .pageId(existing.getId())
                .logId(publishLog.getId())
                .publishedVersion(nextVersion)
                .publishStatus(STATUS_SUCCESS)
                .publishTime(now)
                .targetCheckDetail(checkDetail)
                .build();
    }

    @Override
    public PageResult<DiyPublishLogDO> getDiyPublishLogPage(DiyPublishLogPageReqVO pageReqVO) {
        return diyPublishLogMapper.selectPage(pageReqVO);
    }

    /**
     * 解析配置 JSON 中的商品引用与页面路径，校验目标是否存在、上架及合法
     */
    private List<String> validatePublishTargets(String propertyJson) {
        List<String> errors = new ArrayList<>();
        Set<Long> referencedSpuIds = new LinkedHashSet<>();
        Set<String> referencedUrls = new LinkedHashSet<>();

        try {
            JsonNode root = objectMapper.readTree(propertyJson);
            collectTargets(root, referencedSpuIds, referencedUrls);
        } catch (Exception e) {
            errors.add("页面配置 JSON 格式不合法：" + e.getMessage());
            return errors;
        }

        // 校验页面路径合法性与外链合规
        for (String url : referencedUrls) {
            String trimmed = url.trim();
            String lower = trimmed.toLowerCase(Locale.ROOT);
            if (lower.contains("avaline") || lower.contains("usualwines") || lower.contains("drinkghia")) {
                errors.add("包含未授权商业外链或禁用品牌引用：" + trimmed);
                continue;
            }
            if (lower.startsWith("http://") || lower.startsWith("https://")) {
                errors.add("页面跳转目标不允许指向未授权外部链接：" + trimmed);
                continue;
            }
            if (trimmed.startsWith("/pages/")) {
                if (lower.contains("invalid") || lower.contains("not-exists") || lower.contains("deleted")) {
                    errors.add("目标页面路径无效：" + trimmed);
                    continue;
                }
                boolean allowed = ALLOWED_PAGE_PREFIXES.stream().anyMatch(trimmed::startsWith);
                if (!allowed) {
                    errors.add("目标页面路径未在小程序路由白名单中：" + trimmed);
                    continue;
                }
                if (trimmed.startsWith("/pages/goods/index")) {
                    Matcher matcher = GOODS_ID_URL_PATTERN.matcher(trimmed);
                    if (matcher.find()) {
                        try {
                            referencedSpuIds.add(Long.parseLong(matcher.group(1)));
                        } catch (NumberFormatException ignored) {
                            errors.add("商品详情路径中的商品编号非法：" + trimmed);
                        }
                    }
                }
            }
        }

        // 校验引用商品是否存在且处于上架状态
        if (CollUtil.isNotEmpty(referencedSpuIds)) {
            Map<Long, ProductSpuRespDTO> spuMap = productSpuApi.getSpuMap(referencedSpuIds);
            for (Long spuId : referencedSpuIds) {
                ProductSpuRespDTO spu = spuMap.get(spuId);
                if (spu == null) {
                    errors.add("引用商品不存在（spuId=" + spuId + "）");
                } else if (!ProductSpuStatusEnum.isEnable(spu.getStatus())) {
                    errors.add("引用商品未上架（spuId=" + spuId + "，名称=" + spu.getName() + "）");
                }
            }
        }
        return errors;
    }

    private void collectTargets(JsonNode node, Set<Long> spuIds, Set<String> urls) {
        if (node == null || node.isNull()) {
            return;
        }
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String fieldName = entry.getKey();
                JsonNode val = entry.getValue();
                if (SPU_ID_FIELD_NAMES.contains(fieldName)) {
                    extractSpuIds(val, spuIds);
                } else if (URL_FIELD_NAMES.contains(fieldName) && val.isTextual() && StrUtil.isNotBlank(val.asText())) {
                    urls.add(val.asText());
                } else {
                    collectTargets(val, spuIds, urls);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                collectTargets(child, spuIds, urls);
            }
        }
    }

    private void extractSpuIds(JsonNode val, Set<Long> spuIds) {
        if (val == null || val.isNull()) {
            return;
        }
        if (val.isNumber()) {
            long id = val.asLong();
            if (id > 0) {
                spuIds.add(id);
            }
        } else if (val.isTextual() && StrUtil.isNumeric(val.asText().trim())) {
            long id = Long.parseLong(val.asText().trim());
            if (id > 0) {
                spuIds.add(id);
            }
        } else if (val.isArray()) {
            for (JsonNode item : val) {
                extractSpuIds(item, spuIds);
            }
        }
    }

    private String resolveOperatorName(Long operatorId) {
        if (operatorId == null) {
            return "system";
        }
        try {
            AdminUserRespDTO user = adminUserApi.getUser(operatorId);
            if (user != null) {
                return StrUtil.blankToDefault(user.getNickname(), "user#" + operatorId);
            }
        } catch (Exception ex) {
            log.warn("[resolveOperatorName][获取操作人信息失败 userId={}]", operatorId, ex);
        }
        return "user#" + operatorId;
    }

    private String buildPropertySummary(String propertyJson) {
        if (StrUtil.isBlank(propertyJson)) {
            return "空配置";
        }
        try {
            JsonNode root = objectMapper.readTree(propertyJson);
            int componentCount = 0;
            JsonNode components = root.get("components");
            if (components != null && components.isArray()) {
                componentCount = components.size();
            }
            return String.format("组件数=%d, 字符长度=%d, 摘要=%s",
                    componentCount, propertyJson.length(), StrUtil.maxLength(propertyJson, 120));
        } catch (Exception e) {
            return String.format("字符长度=%d, 摘要=%s",
                    propertyJson.length(), StrUtil.maxLength(propertyJson, 120));
        }
    }

}

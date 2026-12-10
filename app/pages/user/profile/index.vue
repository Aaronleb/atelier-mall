<template>
  <s-layout title="完善资料">
    <view class="profile-page">
      <view class="hero">
        <view class="hero-title">自愿完善你的偏好资料</view>
        <view class="hero-sub">所有非必要资料均可跳过，不影响浏览、下单与支付；资料仅用于为您提供更合适的选酒与礼遇服务。</view>
        <view class="progress">
          <view class="progress-bar" :style="{ width: progress + '%' }" />
        </view>
        <view class="progress-text">已填写 {{ state.answeredCount }} / {{ state.questions.length }} 项</view>
      </view>

      <view v-if="state.loading" class="state-text">加载中...</view>
      <view v-else-if="!state.questions.length" class="state-text">当前暂无可填写的资料项</view>

      <view v-for="question in state.questions" :key="question.id" class="question-card">
        <view class="q-title">
          <text>{{ question.title }}</text>
          <view class="q-badges">
            <text class="q-tag" :class="question.required ? 'q-required' : 'q-optional'">
              {{ question.required ? '必填' : '选填' }}
            </text>
            <text class="q-tag">{{ question.type === 2 ? '多选' : '单选' }}</text>
          </view>
        </view>
        <view v-if="question.purpose" class="q-purpose">用途说明：{{ question.purpose }}</view>
        <view class="options">
          <view
            v-for="option in question.options"
            :key="option.id"
            class="option"
            :class="{ active: isSelected(question.id, option.id) }"
            @tap="onSelect(question, option)"
          >
            {{ option.label }}
          </view>
        </view>
      </view>

      <view v-if="state.saveError" class="error-banner">
        <view class="error-text">{{ state.saveError }}（已保留您本次勾选的内容，可直接重试）</view>
      </view>

      <button class="save-btn" :disabled="state.saving" @tap="onSave">
        {{ state.saving ? '保存中...' : (state.saveError ? '重试保存资料' : '保存资料') }}
      </button>
      <button class="skip-btn" :disabled="state.saving" @tap="onSkip">暂不填写，跳过</button>
      <view class="tips">您的原始资料可随时在个人中心修改，填写与否绝不影响正常购物。</view>
    </view>
  </s-layout>
</template>

<script setup>
  import { computed, reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import ProfileApi from '@/sheep/api/member/profile';

  const state = reactive({
    loading: true,
    saving: false,
    saveError: '',
    questions: [],
    answers: {},
    answeredCount: 0,
  });

  const progress = computed(() => {
    if (!state.questions.length) return 0;
    return Math.round((state.answeredCount / state.questions.length) * 100);
  });

  onShow(async () => {
    await load();
  });

  async function load() {
    state.loading = true;
    const res = await ProfileApi.getQuestionnaire();
    state.loading = false;
    if (res.code !== 0) {
      return;
    }
    state.questions = res.data.questions || [];
    const answers = {};
    for (const item of res.data.answers || []) {
      answers[item.questionId] = item.optionIds || [];
    }
    state.answers = answers;
    state.answeredCount = Number(res.data.answeredCount || 0);
  }

  function isSelected(questionId, optionId) {
    return (state.answers[questionId] || []).includes(optionId);
  }

  function onSelect(question, option) {
    state.saveError = '';
    const current = state.answers[question.id] || [];
    if (question.type === 2) {
      state.answers[question.id] = current.includes(option.id)
        ? current.filter((id) => id !== option.id)
        : [...current, option.id];
    } else {
      state.answers[question.id] = current.includes(option.id) && current.length === 1
        ? []
        : [option.id];
    }
    state.answeredCount = Object.values(state.answers).filter((ids) => ids.length > 0).length;
  }

  async function onSave() {
    const missingRequired = state.questions.find(
      (q) => q.required && !(state.answers[q.id] && state.answers[q.id].length > 0),
    );
    if (missingRequired) {
      sheep.$helper.toast('请先完成必填项：' + missingRequired.title);
      return;
    }
    const answers = Object.entries(state.answers)
      .filter(([, ids]) => ids.length > 0)
      .map(([questionId, optionIds]) => ({ questionId: Number(questionId), optionIds }));
    if (!answers.length) {
      sheep.$helper.toast('您暂未选择内容，也可点击“暂不填写，跳过”');
      return;
    }
    state.saving = true;
    state.saveError = '';
    try {
      const res = await ProfileApi.submitAnswers(answers);
      if (res && res.code === 0) {
        sheep.$helper.toast('资料已安全保存');
        await load();
      } else {
        // FR-030: 保存失败保留本次已填写的所有答案并提供重试
        state.saveError = (res && res.msg) || '保存失败，请稍后重试';
      }
    } catch (err) {
      state.saveError = (err && err.msg) || '网络异常，保存失败';
    } finally {
      state.saving = false;
    }
  }

  function onSkip() {
    const pages = getCurrentPages();
    if (pages.length > 1) {
      uni.navigateBack();
    } else {
      uni.switchTab({ url: '/pages/index/index' });
    }
  }
</script>

<style lang="scss" scoped>
  .profile-page {
    min-height: 100vh;
    padding: 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .hero {
    padding: 32rpx;
    border-radius: 20rpx;
    background: #16312b;
    color: #f7f4ee;

    .hero-title {
      font-size: 34rpx;
      font-weight: 600;
    }

    .hero-sub {
      margin-top: 10rpx;
      font-size: 23rpx;
      line-height: 1.6;
      color: rgba(247, 244, 238, 0.78);
    }

    .progress {
      height: 10rpx;
      margin-top: 24rpx;
      border-radius: 5rpx;
      background: rgba(255, 255, 255, 0.16);
      overflow: hidden;
    }

    .progress-bar {
      height: 100%;
      border-radius: 5rpx;
      background: #c9a227;
      transition: width 0.3s;
    }

    .progress-text {
      margin-top: 12rpx;
      font-size: 22rpx;
      color: #c9a227;
    }
  }

  .state-text {
    padding: 80rpx 0;
    text-align: center;
    color: var(--v2-text-muted, #786f66);
    font-size: 26rpx;
  }

  .question-card {
    margin-top: 20rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;
  }

  .q-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 30rpx;
    font-weight: 600;
    color: #16312b;
  }

  .q-badges {
    display: flex;
    align-items: center;
    gap: 8rpx;
  }

  .q-tag {
    padding: 2rpx 14rpx;
    border-radius: 12rpx;
    background: #f1ede4;
    font-size: 20rpx;
    font-weight: 400;
    color: #8a7b52;
  }

  .q-required {
    background: #fef2f2;
    color: #b91c1c;
  }

  .q-optional {
    background: #eef6f3;
    color: #16312b;
  }

  .q-purpose {
    margin-top: 10rpx;
    font-size: 22rpx;
    line-height: 1.5;
    color: #777;
  }

  .options {
    display: flex;
    flex-wrap: wrap;
    margin-top: 18rpx;
  }

  .option {
    margin: 0 16rpx 16rpx 0;
    padding: 14rpx 28rpx;
    border-radius: 30rpx;
    background: #f6f5f2;
    font-size: 26rpx;
    color: #555;

    &.active {
      background: #16312b;
      color: #f7f4ee;
    }
  }

  .error-banner {
    margin-top: 20rpx;
    padding: 20rpx 24rpx;
    border-radius: 14rpx;
    background: #fef2f2;

    .error-text {
      font-size: 24rpx;
      color: #b91c1c;
      line-height: 1.5;
    }
  }

  .save-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 32rpx;
    border-radius: 44rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 30rpx;
  }

  .skip-btn {
    height: 84rpx;
    line-height: 84rpx;
    margin-top: 16rpx;
    border-radius: 42rpx;
    background: transparent;
    border: 2rpx solid #16312b;
    color: #16312b;
    font-size: 28rpx;
  }

  .tips {
    margin-top: 18rpx;
    text-align: center;
    font-size: 22rpx;
    color: var(--v2-text-muted, #786f66);
  }
</style>

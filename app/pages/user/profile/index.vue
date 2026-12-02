<template>
  <s-layout title="完善资料">
    <view class="profile-page">
      <view class="hero">
        <view class="hero-title">完善你的偏好</view>
        <view class="hero-sub">让我们更懂你，为你推荐更合适的风味与礼遇</view>
        <view class="progress">
          <view class="progress-bar" :style="{ width: progress + '%' }" />
        </view>
        <view class="progress-text">已完成 {{ state.answeredCount }} / {{ state.questions.length }} 题</view>
      </view>

      <view v-if="state.loading" class="state-text">加载中...</view>

      <view v-for="question in state.questions" :key="question.id" class="question-card">
        <view class="q-title">
          <text>{{ question.title }}</text>
          <text class="q-tag">{{ question.type === 2 ? '多选' : '单选' }}</text>
        </view>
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

      <button class="save-btn" :disabled="state.saving" @tap="onSave">
        {{ state.saving ? '保存中...' : '保存资料' }}
      </button>
      <view class="tips">资料可随时修改，修改后会同步更新你的偏好标签。</view>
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
    const answers = Object.entries(state.answers)
      .filter(([, ids]) => ids.length > 0)
      .map(([questionId, optionIds]) => ({ questionId: Number(questionId), optionIds }));
    if (!answers.length) {
      sheep.$helper.toast('请至少选择一项');
      return;
    }
    state.saving = true;
    const res = await ProfileApi.submitAnswers(answers);
    state.saving = false;
    if (res.code === 0) {
      sheep.$helper.toast('资料已保存，偏好标签已更新');
      await load();
    } else {
      sheep.$helper.toast(res.msg || '保存失败');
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
      font-size: 24rpx;
      color: rgba(247, 244, 238, 0.72);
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
    color: #999;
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

  .q-tag {
    padding: 2rpx 14rpx;
    border-radius: 12rpx;
    background: #f1ede4;
    font-size: 20rpx;
    font-weight: 400;
    color: #8a7b52;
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

  .save-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 32rpx;
    border-radius: 44rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 30rpx;
  }

  .tips {
    margin-top: 18rpx;
    text-align: center;
    font-size: 22rpx;
    color: #999;
  }
</style>

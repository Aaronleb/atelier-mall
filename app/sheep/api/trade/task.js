import request from '@/sheep/request';

const TaskApi = {
  // 我的任务列表
  getTaskList: () => {
    return request({
      url: '/trade/task/list',
      method: 'GET',
      showLoading: true,
    });
  },
  // 领取任务奖励
  claimTask: (taskId) => {
    return request({
      url: '/trade/task/claim',
      method: 'POST',
      params: { taskId },
    });
  },
};

export default TaskApi;

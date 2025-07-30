/*
 * @LineStart: -------------------------------------------
 * @Copyright: © 2021, morewis. All rights reserved.
 * @LineEnd: ----------------------------------------------
 * @Mode Name: 甘特图API
 * @Author: 于翔
 * @Date: 2024-10-22 09:32:07
 * @Description: 甘特图API
 */
declare namespace sdk {
  namespace McGantt {
    interface ITask {
      start: string;
      end: string;
      name: string;
      id: string;
      progress: number;
      type: string;
      project: string;
      isDisabled: boolean;
      [key: string]: any;
    }
    export interface API {
      /**
       * @description 甘特图-获取选中任务
       */
      getSelectedTask: () => Partial<ITask> | null;
    }
  }
  interface McGanttField extends McGantt.API, BaseFieldNode {}
}

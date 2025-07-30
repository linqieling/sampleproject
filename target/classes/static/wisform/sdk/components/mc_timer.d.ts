/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: Definition for McTimer
 * @Author: 肖承钟
 * @Date: 2025-01-08 10:41:25
 * @Description: 定时器相关类型定义
 */

declare namespace sdk {
  namespace McTimer {
    export interface API {
      /**
       * @description 启动定时器
       **/
      start: () => void;
      /**
       * @description 停止定时器
       **/
      stop: () => void;
    }
  }
  interface McTimerField extends McTimer.API, FormFieldNode {}
}

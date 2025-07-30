/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: 模块名称
 * @Author: 肖承钟
 * @Date: 2024-08-29 16:00:42
 * @Description: IoT 控件相关类型定义
 */

declare namespace sdk {
  namespace McIoT {
    export interface API extends sdk.websocket.McIoTWebsocket {
      /**
       * @description IoT-建立连接并执行订阅
       **/
      connect: () => void;
    }
  }
  interface McIoTField extends McIoT.API, FormFieldNode {}
}

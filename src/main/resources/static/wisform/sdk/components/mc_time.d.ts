/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:28:10
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 时间选择
 */
declare namespace sdk {
  namespace McTime {
    export interface API {
      /**
       * @description 时间选择-设置时间值
       */
      setValue(value: any, meta?: any): void;
    }
  }
  interface McTimeField extends McTime.API, FormFieldNode {}
}

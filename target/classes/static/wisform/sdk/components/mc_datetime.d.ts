/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 16:38:38
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 16:02:49
 * @FilePath: \wis-form\types\components\mc_datetime.d.ts
 * @Description: 日期控件
 */
declare namespace sdk {
  namespace McDateTime {
    export interface API {
      /**
       * @description 日期控件-设置值
       */
      setValue(value: string | number | any, meta?: any): void;

      /**
       * @description 日期控件-修正因为缩放引起的弹出框位置偏移
       */
      fixPositionForTransform: (fixPosition: boolean) => void;
    }
  }
  interface McDateTimeField extends sdk.McDateTime.API, FormFieldNode {}
}

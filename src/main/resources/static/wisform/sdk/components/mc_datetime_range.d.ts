/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 09:12:53
 * @LastEditors: 王华珠 wanghuazhu@morewis.com
 * @LastEditTime: 2024-11-04 19:09:12
 * @FilePath: \wis-form\types\components\mc_datetime_range.d.ts
 * @Description: 时间区间
 */
declare namespace sdk {
  namespace McDateTimeRange {
    export interface API {
      /**
       * @description 日期区间控件-修正因为缩放引起的弹出框位置偏移
       */
      fixPositionForTransform: (fixPosition: boolean) => void;
    }
    interface McDateTimeRangeField extends FormFieldNode {}
  }
}

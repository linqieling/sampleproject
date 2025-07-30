/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 10:56:36
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 日期过滤组件
 */
declare namespace sdk {
  namespace McFilterDate {
    export interface API {
      /*
       *@description 日期过滤-设置值
       */
      setValue: (values: any, meta?: any) => void;

      /*
       *@description 日期过滤-获取值
       */
      getValue: () => any;
    }
  }
  interface McFilterDateField extends McFilterDate.API, DataFieldNode {}
}

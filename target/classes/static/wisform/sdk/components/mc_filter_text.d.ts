/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 11:01:32
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 文本过滤组件
 */
declare namespace sdk {
  namespace McFilterText {
    export interface API {
      /**
       *@description 文本过滤-获取组件值
       */
      getValue: () => any;
    }
  }
  interface McFilterTextField extends McFilterText.API, DataFieldNode {}
}

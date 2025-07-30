/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 11:01:26
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 下拉过滤组件
 */
declare namespace sdk {
  namespace McFilterSelect {
    export interface API {
      /**
       * @description 下拉过滤-设置数据源
       */
      setDataSource(dataSource: FieldDataSource): void;
    }
  }
  interface McFilterSelectField extends McFilterSelect.API, DataFieldNode {}
}

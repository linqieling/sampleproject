/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 10:57:41
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 标签过滤组件
 */
declare namespace sdk {
  namespace McFilterTag {
    export interface API {
      /**
       * @description 标签过滤-设置数据源
       */
      setDataSource(dataSource: FieldDataSource): void;
    }
  }
  interface McFilterTagField extends McFilterTag.API, DataFieldNode {}
}

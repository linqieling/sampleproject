/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:54:06
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 选择器
 */
declare namespace sdk {
  namespace selectField {
    export interface API {
      /**
       * @description 选择器-获取数据源
       */
      getDataSource: () => FieldDataSource;
      /**
       * @description 选择器-设置数据源
       */
      setDataSource: (dataSource: FieldDataSource) => void;
      /**
       * @description 选择器-获取选中的值
       */
      getLabelValue: () => any;
    }
  }
  interface selectFieldNode extends selectField.API, FormFieldNode {}
}

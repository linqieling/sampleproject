/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 16:15:16
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 15:59:21
 * @FilePath: \wis-form\types\components\mc_checkbox.d.ts
 * @Description: 复选组件
 */
declare namespace sdk {
  namespace McCheckbox {
    export interface API {
      /**
       * @description 复选框-获取绑定数据源
       */
      getDataSource: () => FieldDataSource;

      /**
       * @description 复选框-设置绑定数据源
       */
      setDataSource: (dataSource: FieldDataSource) => void;

      /**
       * @description 复选框-设置过滤条件
       */
      setFilterData: (data: IFilterData) => void;

      /**
       * @description 复选框-刷新数据
       */
      refreshData: () => Promise<void>;
    }
  }
  interface McCheckboxField extends McCheckbox.API, FormFieldNode {}
}

/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:27:30
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 树选择
 */

declare namespace sdk {
  namespace McTreeSelect {
    export interface API {
      /**
       * @description 树选择-获取数据源
       */
      getDataSource: () => FieldDataSource;

      /**
       * @description 树选择-设置数据源
       */
      setDataSource: (dataSource: FieldDataSource) => void;
    }
  }

  interface McTreeSelectField extends McTreeSelect.API, FormFieldNode {}
}

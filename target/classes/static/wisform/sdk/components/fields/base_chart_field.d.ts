/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 11:33:56
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 15:53:30
 * @FilePath: \wis-form\types\fields\base_table_field.ts
 * @Description: 图表基础api
 */
declare namespace sdk {
  namespace BaseChartField {
    export interface API {
      /**
       * @description 图表-设置无数据提示
       */
      setEmptyStyle: (params: {
        img?: string;
        description?: string;
        imgStyle?: CSSProperties;
        textStyle?: CSSProperties;
      }) => void;

      /**
       * @description 图表-清空无数据提示
       */
      removeEmptyStyle: () => void;

      /**
       * @description 图表-设置过滤条件
       */
      setFilterData: (data: IFilterData) => void;
    }
  }
  interface BaseChartFieldNode extends BaseChartField.API, VoidFieldNode {}
}

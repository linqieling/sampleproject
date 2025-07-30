/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 15:54:18
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 图表
 */
declare namespace sdk {
  namespace McCharts {
    export interface API {
      /**
       * @description 图表-刷新数据
       */
      refreshData: () => void;
    }
  }
  interface McChartsField extends McCharts.API, BaseChartFieldNode {}
}

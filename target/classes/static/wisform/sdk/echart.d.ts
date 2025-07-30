/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-05 08:58:01
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2025-01-16 11:30:05
 * @FilePath: \wis-form\types\echart.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace echarts {
  interface ECharts {
    setOption?: () => void;
    getDataSource?: () => any;
    updateTask?: (params: Partial<sdk.McGantt.ITask>) => void;
    getSelectedTask?: () => Partial<sdk.McGantt.ITask> | null;
    [key: string]: any;
  }
}

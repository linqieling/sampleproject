/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 11:13:34
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 左侧栏收缩组件
 */
declare namespace sdk {
  namespace McToggleCollapse {
    export interface API {
      /**切换搜索状态 */
      // toggleCollapse: (show: boolean) => void;
    }
  }
  interface McToggleCollapseField extends McToggleCollapse.API, FormFieldNode {}
}

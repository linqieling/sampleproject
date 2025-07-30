/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: Please set LastEditors
 * @LastEditTime: 2024-10-11 11:12:55
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  namespace McProgress {
    export interface ViewColor {
      /** @description 进度条的颜色 */
      strokeColor?: string;
      /** @description 未完成分段的颜色 */
      trailColor?: string;
    }

    export interface API {
      /**
       * @description 设置进度条查看时的颜色配置
       */
      setViewColor: (config?: ViewColor) => void;
    }
  }
  export interface McProgressField extends McProgress.API, FormFieldNode {}
}

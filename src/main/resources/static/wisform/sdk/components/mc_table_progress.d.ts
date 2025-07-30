/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 11:08:29
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:15:19
 * @FilePath: \wis-form\types\fields\textarea.d.ts
 * @Description:
 */
declare namespace sdk {
  namespace McTableProgress {
    export interface API {
      /**
       * @description 表格进度条-自定义进度条填充色
       */
      setCustomProgressColor: (color: string) => void;

      /**
       * @description 表格进度条-自定义进度条背景色（未完成的分段的颜色）
       */
      setCustomBackgroundColor: (color: string) => void;
    }
  }
  interface McTableProgressField extends McTableProgress.API, FormFieldNode {}
}

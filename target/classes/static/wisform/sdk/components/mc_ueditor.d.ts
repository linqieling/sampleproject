/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:26:55
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 富文本编辑器
 */
declare namespace sdk {
  namespace McUeditor {
    export interface API {
      /**
       * @description 富文本-设置值
       */
      setValue: (value: any) => any;
    }
  }
  interface McUeditorField extends McUeditor.API, FormFieldNode {}
}

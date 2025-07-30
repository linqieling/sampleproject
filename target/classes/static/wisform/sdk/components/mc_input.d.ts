/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-11-07 16:52:39
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 单行文本
 */
declare namespace sdk {
  namespace McInput {
    export interface API {
      /**
       * @description 单行文本-设置焦点
       **/
      setFocus: () => void;
    }
  }
  interface McInputField extends McInput.API, FormFieldNode {}
}

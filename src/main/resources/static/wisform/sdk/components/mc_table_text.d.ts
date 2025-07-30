/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 11:08:29
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:15:42
 * @FilePath: \wis-form\types\fields\textarea.d.ts
 * @Description: 表格文本
 */
declare namespace sdk {
  namespace McTableText {
    export interface API {
      /**
       * @description 表格文本-设置文本内容
       */
      setHtml: (html: string) => void;
    }
  }
  interface McTableTextField extends McTableText.API, FormFieldNode {}
}

/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-16 11:10:09
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 11:29:23
 * @FilePath: \wis-form\types\components\mc_label.d.ts
 * @Description:
 */
declare namespace sdk {
  namespace McLabel {
    export interface API {
      /**
       * @description 文本标签-设置HTML值
       **/
      setHtml: (html: string) => void;
    }
  }
  interface McLabelField extends McLabel.API, FormFieldNode {}
}

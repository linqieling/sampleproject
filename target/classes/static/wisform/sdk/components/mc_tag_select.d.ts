/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:28:12
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 标签选择
 */
declare namespace sdk {
  namespace McTagSelect {
    export interface API {
      /**
       * @description 标签选择-获取选项值
       */
      getSelectedOptions: () => any;

      /**
       * @description 标签选择-设置样式
       */
      setStyle: (index: number, style: CSSProperties) => void;
    }
  }
  interface McTagSelectField extends McTagSelect.API, FormFieldNode {}
}

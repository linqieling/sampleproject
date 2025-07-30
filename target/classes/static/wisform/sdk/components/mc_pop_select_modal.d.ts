/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:06:47
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 弹窗选择组件
 */
declare namespace sdk {
  namespace McPopSelectModal {
    export interface API {
      /**
       *@description 弹窗选择-获取当前选中的选项
       */
      getSelectedOptions: () => any;
    }
  }
  interface McPopSelectModalField extends McPopSelectModal.API, FormFieldNode {}
}

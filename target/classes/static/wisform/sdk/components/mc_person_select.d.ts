/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:06:21
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 人员选择器
 */
declare namespace sdk {
  namespace McPersonSelect {
    interface OptionItem {
      id: string;
      name: string;
      userLoginName: string;
    }
    export interface API {
      /**
       *@description 人员选择-获取当前选中的选项
       */
      getSelectedOptions: () => OptionItem[];
    }
  }
  interface McPersonSelectField extends McPersonSelect.API, FormFieldNode {}
}

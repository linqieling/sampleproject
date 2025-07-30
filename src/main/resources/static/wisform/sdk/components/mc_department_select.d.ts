/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 11:01:16
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 部门选择
 */
declare namespace sdk {
  namespace McDepartmentSelect {
    interface OptionItem {
      id: string;
      name: string;
    }
    interface API {
      /**
       * @description 部门选择-获取当前选中的选项
       */
      getSelectedOptions: () => OptionItem[];
    }
  }
  interface McDepartmentSelectField extends McDepartmentSelect.API, FormFieldNode {}
}

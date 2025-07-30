/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:29:16
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 开关
 */
declare namespace sdk {
  namespace McSwitch {
    export interface API {
      /**
       * @description 开关-获取值
       */
      getChecked: () => boolean;
      /**
       * @description 开关-设置值
       */
      setChecked: (checked: boolean) => void;
    }
  }
  interface McSwitchField extends McSwitch.API, FormFieldNode {}
}

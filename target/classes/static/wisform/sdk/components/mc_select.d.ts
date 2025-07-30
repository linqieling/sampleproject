/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:09:15
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 下拉控件
 */
declare namespace sdk {
  namespace McSelect {
    export interface API {
      /**
       * @description 下拉-设置下拉框样式
       */
      setDropdownStyle: (params: {
        dropdownStyle?: Record<string, any>;
        dropdownHoverBG?: string;
        dropdownHoverSelectedBG?: string;
      }) => void;

      /**
       * @description 下拉-修正因为缩放引起的弹出框位置偏移
       */
      fixPositionForTransform: (fixPosition: boolean) => void;
    }
  }
  interface McSelectField extends McSelect.API, selectFieldNode {}
}

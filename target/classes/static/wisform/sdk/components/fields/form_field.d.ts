/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-16 11:10:09
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 10:12:22
 * @FilePath: \wis-form\types\components\fields\form_field.d.ts
 * @Description: 表单
 */
declare namespace sdk {
  namespace FormField {
    export interface API {
      /**
       * @description 表单-设置必填
       */
      setRequired: (required: boolean) => void;

      /**
       * @description 表单-标题设置
       */
      setLabel: (label: string) => void;

      /**
       * @description 表单-设置节点标题
       */
      setTitle: (title: string) => void;

      /**
       * @description 表单-标题设置样式
       */
      setLabelStyle: (style: CSSProperties) => void;

      /**
       * @description 表单-设置验证器
       */
      setValidator: (option: { reg: RegExp; message: string }) => void;

      /**
       * @description 表单-设置提示文本
       */
      setPlaceholder: (placeholder: string) => void;

      /**
       * @description 表单-设置是否隐藏
       */
      setHidden: (hidden: boolean) => void;

      /**
       * @description 表单-设置是否显示
       */
      setVisible: (visible: boolean) => void;

      /**
       * @description 表单-获取UISchemaKey
       */
      getUiSchemaKey: () => string;

      /**
       * @description 表单-设置焦点
       */
      focus: () => void;

      /**
       * @description 表单-重置
       */
      reset: () => void;

      /**
       * @description 表单-设置节点错误信息
       */
      setSelfErrors: (messages: string | string[]) => void;
    }
  }
  interface FormFieldNode extends FormField.API, DataFieldNode {}
}

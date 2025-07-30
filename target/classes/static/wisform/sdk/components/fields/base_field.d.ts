/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-16 11:10:09
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:33:22
 * @FilePath: \wis-form\types\components\fields\base_field.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  interface BaseFieldNode {
    /**
     * @description 组件通用-设置组件属性
     */
    setComponentProps: (props: Record<string, any>) => void;

    /**
     * @description 组件通用-获取组件属性
     */
    getComponentProps: (key?: string) => any;

    /**
     * @description 组件通用-设置组件样式
     */
    setStyle: (props: Record<string, any>) => void;

    /**
     * @description 组件通用-获取组件标题
     */
    getTitle: () => any;

    /**
     * @description 组件通用-设置组件标题
     */
    setTitle: (title?: string) => void;

    /**
     * @description 组件通用-获取自定义数据
     */
    getData: () => any;

    /**
     * @description 组件通用-设置自定义数据
     */
    setData: (props: any) => void;

    /**
     * @description 组件通用-设置组件隐藏状态
     */
    setHidden: (hidden: boolean) => void;

    /**
     * @description 组件通用-设置组件置灰状态
     */
    setDisabled: (disabled: boolean) => void;

    /**
     * @description 组件通用-设置组件只读状态
     */
    setReadOnly: (readOnly: boolean) => void;

    /**
     * @description 组件通用-获取表单
     */
    getForm: () => any;

    /**
     * @description 组件通用-获取选中所有内容
     */
    selectContent: () => void;

    /**
     * @description 组件通用-获取权限编码
     */
    getFuncPermissionCode: () => any;
    /**
     * @description 组件通用-输入框聚焦时切换输入法为英文状态
     */
    setImeMode: (value: boolean) => void;
  }
}

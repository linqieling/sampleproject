/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-05 08:58:01
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-12-13 17:04:25
 * @FilePath: \wis-form\types\global.d.ts
 * @Description: window上的参数
 */
export {};

declare global {
  /**
   * @description 按钮-触发默认按钮事件
   */
  const onClick: sdk.AnyFunction;
  /**
   * @description 二开参数
   */
  const $e: sdk.FunctionParams;
  /**
   * @description 二开参数
   */
  const e: sdk.FunctionParams;

  const wisform: typeof wisform;
  /**
   * @description 导入脚本
   */
  const importScript: (src: string, onLoadCallback?: (ev?: any) => void, onErrorCallback?: (ev?: any) => void) => any;
  /**
   * @description 导入样式
   */
  const importStyle: (src: string, onLoadCallback?: (ev?: any) => void, onErrorCallback?: (ev?: any) => void) => any;
  /**
   * @description 设置页面的占位参数
   */
  const setPagePlaceholderParameters: sdk.Api['setPagePlaceholderParameters'];

  /**
   * @description 设置控件的占位参数
   */
  const setPlaceholderParameters: sdk.Api['setPlaceholderParameters'];

  /**
   * @description 获取页面的占位参数
   */
  const getPagePlaceholderParameters: sdk.Api['getPagePlaceholderParameters'];

  /**
   * @description 获取控件的占位参数
   */
  const getPlaceholderParameters: sdk.Api['getPlaceholderParameters'];
  /**
   * @description 甘特图删除
   */
  const onDeleteClick: () => void;
}

/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-16 17:26:14
 * @LastEditors: Please set LastEditors
 * @LastEditTime: 2024-12-16 19:21:16
 * @FilePath: \wis-form\types\components\fields\page_field.d.ts
 * @Description: 页面
 */
declare namespace sdk {
  namespace PageField {
    export interface API {
      /**
       * @description 页面-关闭页面
       */
      close?: () => void;

      /**
       * @description 页面-获取当前页面所在的菜单
       */
      getMenu: () => void;

      /**
       * @description 页面-设置页面标题
       */
      setPageTitle: (title: string) => void;

      /**
       * @description 页面-获取页面Id
       */
      getPageId: () => string;

      /**
       * @description 页面-获取页面实例Id
       */
      getPageInstanceId: () => string;

      /**
       * @description 页面-重新加载页面 一级页面才有刷新
       */
      reload?: () => void;

      /**
       * @description 页面-设置是否展示流程预览功能
       */
      setWorkflowPreviewVisible?: (value: boolean) => void;
    }
  }
  interface PageFieldNode extends PageField.API, ContainerFieldNode {}
}

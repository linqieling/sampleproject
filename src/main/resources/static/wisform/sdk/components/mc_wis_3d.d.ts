/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-10-18 13:57:10
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 3d模型
 */
declare namespace sdk {
  namespace McWis3DField {
    interface IWis3DPreviewParams {
      type: string;
      value: any;
      enable?: boolean;
    }
    export interface API {
      /**
       * @description 3d模型-清除资源地址
       */
      clearSrc: () => void;
      /**
       *@description 3d模型-配置资源地址
       */
      setSrc: (srcUrl: string) => void;
      /**
       *@description 3d模型-获取资源地址
       */
      getSrc: () => string;
      /**
       *@description 3d模型- 获取当前的iframe
       */
      getCurrentIframe: () => HTMLIFrameElement;
      /**
       *@description 3d模型- 透传3D模型配置数据
       */
      setParams: (params: IWis3DPreviewParams) => void;
      /**
       *@description 3d模型- 获取3D模型对外的事件透传
       */
      messageListener: (callback: any) => any;
    }
  }
  interface McWis3DField extends McUeditor.API, FormFieldNode {}
}

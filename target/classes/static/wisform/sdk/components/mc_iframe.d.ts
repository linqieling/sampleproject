/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 15:52:15
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: Iframe
 */
declare namespace sdk {
  namespace McIframe {
    export interface API {
      /**
       * @description Iframe-设置src
       */
      setSrc: (src: string) => void;

      /**
       * @description Iframe-获取src
       */
      getSrc: () => any;

      /**
       * @description Iframe-发送消息
       */
      sendMessage: (data: any) => void;
    }
  }
  interface McIframeField extends BaseFieldNode {}
}

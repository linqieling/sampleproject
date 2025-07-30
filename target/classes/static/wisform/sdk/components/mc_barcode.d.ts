/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 09:18:25
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 15:40:40
 * @FilePath: \wis-form\types\components\mc_barcode.d.ts
 * @Description: 条码
 */
declare namespace sdk {
  namespace McBarcode {
    export interface API {
      /**
       * @description 条码-获取条码配置
       */
      getConfig: () => any;
      /**
       * @description 条码-设置条码配置
       */
      setConfig: (params: any) => void;
      /**
       * @description 条码-重置条码配置
       */
      resetConfig: () => void;
    }
  }

  interface McBarcodeField extends McBarcode.API, BaseFieldNode {}
}

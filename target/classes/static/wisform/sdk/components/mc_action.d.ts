/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 黄世民
 * @LastEditTime: 2025-02-19 16:04:29
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 按钮
 */

declare namespace sdk {
  namespace McAction {
    export interface API {
      /**
       * @description 按钮-获取额外数据
       */
      getExtraData: () => any;
      /**
       * @description 按钮-设置额外数据
       */
      setExtraData: (extraData: Record<string, any>) => void;
      /**
       * @description 按钮-包含有确认的点击事件
       */
      clickWithConfirm: (params: {
        title: string;
        content: string;
        iconType?: 'delete' | 'confirm' | 'hint';
        onConfirm: (params?: any) => void;
      }) => void;
      /**
       * @description 按钮-设置可用/不可用
       */
      setDisabled: (bool: boolean) => void;
      /**
       * @description 按钮-设置显隐藏
       */
      setHidden: (bool: boolean) => void;

      /**
       * 按钮-启用电子签名
       * @description 按钮-启用电子签名
       * @param params 参数为一个对象，该对象需要一个callback函数的属性，签名完成之后会回调该callback函数
       * @returns 无
       */
      eSign: (params: {
        onSuccessCallback: () => Promise<void>;
        onCancelCallback: () => Promise<void>;
        onESignFailCallback: () => Promise<void>;
      }) => Promise<void>;
    }
  }
  interface McActionField extends McAction.API, BaseFieldNode {}
}

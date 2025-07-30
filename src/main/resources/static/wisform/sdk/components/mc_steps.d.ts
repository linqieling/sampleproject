/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:11:10
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 步骤条
 */

declare namespace sdk {
  namespace McSteps {
    interface API {
      /**
       * @description 步骤条-向上一步
       */
      back: () => void;

      /**
       * @description 步骤条-向下一步
       */
      next: () => void;

      /**
       * @description 步骤条-获取许可
       */
      getAllow: () => Promise<any>;
    }
  }
  interface McStepsField extends McSteps.API, BaseFieldNode {}
}

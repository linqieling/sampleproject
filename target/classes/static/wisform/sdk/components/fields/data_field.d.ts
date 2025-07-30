/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 10:34:23
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:32:38
 * @FilePath: \wis-form\types\fields\data_field.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  namespace DataField {
    export interface API {
      /**
       * @description 数据组件-设置值
       */
      setValue: (value: any, meta?: any) => void;

      /**
       * @description 数据组件-获取值
       */
      getValue: () => any;

      /**
       * @description 数据组件-触发校验
       */
      validate: () => any;

      /**
       * @description 数据组件-异步获取值
       */
      getAsyncValue: () => Promise<any>;
    }
  }

  interface DataFieldNode extends DataField.API, BaseFieldNode {}
}

/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-16 11:10:09
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:07:14
 * @FilePath: \wis-form\types\components\mc_radio.d.ts
 * @Description: 单选控件
 */
declare namespace sdk {
  namespace McRadio {
    export interface API {
      /**
       *@description 弹窗选择-获取数据源
       */

      getDataSource: () => FieldDataSource;

      /**
       *@description 弹窗选择-设置数据源
       */
      setDataSource: (dataSource: FieldDataSource) => void;
    }
  }
  interface McRadioField extends McRadio.API, FormFieldNode {}
}

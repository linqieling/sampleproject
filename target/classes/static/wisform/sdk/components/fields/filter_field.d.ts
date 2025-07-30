/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 10:34:23
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:37:11
 * @FilePath: \wis-form\types\fields\data_field.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  namespace FilterField {
    export interface API {
      /**
       * @description 筛选条件-设置过滤条件值
       */
      setValues: (values: any, strategy?: IFormMergeStrategy) => void;

      /**
       * @description 筛选条件-获取过滤条件值
       */
      getValues: () => any;

      /**
       * @description 筛选条件-重置过滤条件
       */
      reset: () => void;

      /**
       * @description 筛选条件-设置字段配置
       */
      setFieldsConfig: (config: any) => void;

      /**
       * @description 筛选条件-获取组织机构
       */
      setSelectOrgById: (id: string) => void;

      /**
       * @description 筛选条件-禁用/取消禁用组织机构选择
       */
      setOrgSelectUsable: (usable: boolean) => void;

      /**
       * @description 筛选条件-设置组织机构
       */
      getSelectedOrgInfo: () => any;
    }
  }

  interface FilterFieldNode extends BaseFieldNode {}
}

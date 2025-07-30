/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-13 15:26:26
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:13:50
 * @FilePath: \wis-form\types\fields\select_field.d.ts
 * @Description: 子表单
 */
declare namespace sdk {
  namespace McSubform {
    export interface API {
      /**
       * @description 子表单-获取记录
       */
      getValue: () => any;

      /**
       * @description 子表单-设置记录
       */
      setValue: (value: Record<string, any>[]) => void;

      /**
       * @description 子表单-追加一条记录
       */
      appendRecord: (record?: Record<string, any>) => void;

      /**
       * @description 子表单-追加多条记录
       */
      appendRecords: (records: Record<string, any>[]) => void;

      /**
       * @description 子表单-删除记录
       */
      removeRecord: (index: number) => void;
      /**复制子表单记录 */
      /**
       * @description 子表单-复制记录
       */
      copyRecord: (index: number) => void;

      /**
       * @description 子表单-清空记录
       */
      clearRecords: () => void;

      /**
       * @description 子表单-设置列配置
       */
      setColConfig: (config: Record<string, any>) => void;

      /**
       * @description 子表单-设置整行禁用
       */
      setRowsDisabledAtIndexs: (rowIndexs: number[]) => void;

      /**
       * @description 子表单-刷新子表单数据
       */
      refreshData: () => void;

      /**
       * @description 子表单-设置筛选过滤条件
       */
      setFilterData: (data: IFilterData) => void;

      /**
       * @description 子表单-删除选中记录
       */
      removeSelectedRecords: () => void;
    }
  }
  interface McSubformField extends McSubform.API, BaseTableFieldNode {}
}

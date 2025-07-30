/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 11:33:56
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-11-07 17:34:05
 * @FilePath: \wis-form\types\fields\base_table_field.ts
 * @Description: 表格基类
 */
declare namespace sdk {
  namespace BaseTableField {
    export interface API {
      /**
       * @description 表格-获取选中记录
       */
      getSelectedRows: () => any;
      /**
       * @description 表格-设置选中行
       */
      selectRowAtIndex: (rowIndex: number) => void;
      /**
       * @description 表格-取消选中行
       */
      deselectRowAtIndex: (rowIndex: number) => void;
      /**
       * @description 表格-设置选中多行
       */
      selectRowsAtIndexs: (rowIndexs: number[]) => void;
      /**
       * @description 表格-取消选中多行
       */
      deselectRowsAtIndexs: (rowIndexs: number[]) => void;
      /**
       * @description 表格-清除选中行
       */
      clearSelectedRows: (rowIndexes?: number[]) => void;
      /**
       * @description 表格-设置行可否被选择
       */
      setRowsSelectableAtIndexs: (selectable: boolean, rowIndexes: number[]) => void;
    }
  }
  interface BaseTableFieldNode extends BaseTableField.API, DataFieldNode {}
}

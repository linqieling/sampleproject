/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 13:42:12
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 10:09:16
 * @FilePath: \wis-form\types\fields\void_field.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  namespace McDataGrid {
    export interface API {
      /**
       * @description 表格-设置分页器
       */
      setPagination: (pag: any) => void;

      /**
       * @description 表格-获取分页器
       */
      getPagination: () => any;

      /**
       * @description 表格-设置描述信息
       */
      setDescription: (description: string) => void;

      /**
       * @description 表格-刷新数据
       */
      refreshData: (args?: { rowIndex?: number }) => void;

      /**
       * @description 表格-获取关联数据源
       */
      getRelativeDataSource: () => any;

      /**
       * @description 表格-获取关联数据模型
       */
      getRelativeDataModel: () => any;

      /**
       * @description 表格-获取表格列
       */
      getColumns: () => any;

      /**
       * @description 表格-绑定表格列
       */
      setColumns: (columns: any) => void;

      /**
       * @description 表格-设置列隐藏
       */
      setColumnsConfig: (columnsConfig: any) => void;

      /**
       * @description 表格-设置绑定数据
       */
      setValue(value: any, meta?: any): void;

      /**
       * @description 表格-获取绑定数据
       */
      getValue(): any[];

      /**
       * @description 表格-获取扁平化数据
       */
      getFlatValue(): any[];

      /**
       * @description 表格-异步获取数据
       */
      getAsyncValue(): Promise<any>;

      /**
       * @description 表格-获取筛选区块
       */
      getFilterNode: () => any;

      /**
       * @description 表格-设置过滤条件
       */
      setFilterData: (data: any) => any;

      /**
       * @description 表格-设置默认排序条件
       */
      setDefaultSortData: (data: any) => any;

      /**
       * @description 表格-设置根节点值
       */
      setRootNodeValue: (value: string) => void;

      /**
       * @description 表格-设置动态请求占位参数
       */
      setPlaceholderParameters: (params: Record<string, any>) => void;

      /**
       * @description 表格-禁用指定行快捷编辑功能
       */
      setQuickEditDisabledAtRows: (rowIndexs: number[]) => void;

      /**
       * @description 卡片-获取一条记录
       */
      getCardRecord: (event: MouseEvent) => any;

      /**
       * @description 卡片-设置分页器
       */
      setCardPagination: (pag: any) => any;

      /**
       * @description 卡片-获取分页器
       */
      getCardPagination(): { page: number; pageSize: number; total: number; disabled?: boolean };

      /**
       * @description 卡片-设置排序
       */
      setCardDefaultSortData: (data: any) => void;

      /**
       * @description 卡片-设置数据
       */
      setCardValue(value: any, meta?: any): void;

      /**
       * @description 卡片-获取数据
       */
      getCardValue(): any;

      /**
       * @description 卡片-异步获取数据
       */
      getCardAsyncValue(): Promise<any>;

      /**
       * @description 卡片-设置内部图片的tooltip
       */
      setCardImageTitle: (imgField: any, index: number, title: string) => void;
    }
  }
  interface TableFieldNode extends McDataGrid.API, BaseTableFieldNode {}
}

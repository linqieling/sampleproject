/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:27:53
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 穿梭框
 */
declare namespace sdk {
  namespace McTransfer {
    interface McDataNode {
      key: string;
      title?: string;
      children?: McDataNode[];
      [key: string]: any;
    }

    export interface API {
      /**
       * @description 穿梭框-获取数据源数据
       */
      getDataSource: () => McDataNode[];

      /**
       * @description 穿梭框-获取source面板展开节点的信息
       */
      getExpandedNodes: () => McDataNode[];

      /**
       * @description 穿梭框-获取source面板选中的值
       */
      getSelectKeys: () => string[];

      /**
       * @description 穿梭框-获取target面板数据
       */
      getTargetDataSource: () => McDataNode[];

      /**
       * @description 穿梭框-获取Target面板展开节点的信息
       */
      getTargetExpandedNodes: () => McDataNode[];

      /**
       * @description 穿梭框-获取target面板选中的值
       */
      getTargetSelectKeys: () => string[];

      /**
       * @description 穿梭框-刷新数据
       */
      refreshData: () => any;

      /**
       * @description 穿梭框-设置数据源
       */
      setDataSource: (data: McDataNode[]) => void;

      /**
       * @description 穿梭框-设置source面板选中的值
       */
      setSelectedKeys: (keys: string[]) => void;

      /**
       * @description 穿梭框-设置target面板选中的值
       */
      setTargetSelectKeys: (...argv: any[]) => void;
    }
  }
  interface McTransferField extends McTransfer.API, FormFieldNode {}
}

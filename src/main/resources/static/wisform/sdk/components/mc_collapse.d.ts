/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-15 11:32:04
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-21 16:02:14
 * @FilePath: \wis-form\types\components\mc_tab.d.ts
 * @Description: 折叠面板
 */
declare namespace sdk {
  namespace McCollapse {
    export type PanelKey = string;
    export type ContainerActiveKey = PanelKey | PanelKey[];

    export interface ContainerPanelModel<PanelProps extends Record<string, any> = Record<string, any>> {
      name: PanelKey;
      // defaultActive 折叠组件独有
      panelProps: { key: PanelKey; defaultActive?: boolean } & PanelProps;
      visible: boolean;
    }
    export type ContainerModel<PanelModel> = PanelModel[];
    export interface CollapsePanelModel<Props = Record<string, any>> extends ContainerPanelModel<Props> {}
    export type CollapseModel = CollapsePanelModel[];

    export interface API {
      /**
       * @description 折叠面板-获取折叠面板
       */
      getCollapses: () => McCollapse.CollapseModel;

      /**
       * @description 折叠面板-设置折叠面板
       */
      setCollapses: (collapses: McCollapse.CollapseModel) => void;

      /**
       * @description 折叠面板-获取激活的面板
       */
      getActivePanel: () => { index: number[]; key: string[] };

      /**
       * @description 折叠面板-激活指定面板
       */
      setActivePanel: (index: number | number[]) => void; // 设置激活的标签页

      /**
       * @description 折叠面板-面板显隐控制
       */
      setPanelVisible: (params?: {
        visibleIndexs?: number[]; // 显示项的 index
        visibleKeys?: string[]; // 显示项的 key
        invisibleIndexs?: number[]; // 隐藏项的 index
        invisibleKeys?: string[]; // 隐藏项的 key
      }) => void; // 控制 item 的显隐
    }
  }
  interface McCollapseField extends McCollapse.API, ContainerFieldNode {}
}

/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-15 11:32:04
 * @LastEditors: 王华珠 wanghuazhu@morewis.com
 * @LastEditTime: 2024-12-03 14:48:34
 * @FilePath: \wis-form\types\components\mc_tab.d.ts
 * @Description: 选项卡
 */
declare namespace sdk {
  namespace McTabs {
    export type PanelKey = string;

    export interface ContainerPanelModel<PanelProps extends Record<string, any> = Record<string, any>> {
      name: PanelKey;
      // defaultActive 折叠组件独有
      panelProps: { key: PanelKey; defaultActive?: boolean } & PanelProps;
      visible: boolean;
      title?: string;
    }

    export interface TabPaneModel<Props = Record<string, any>> extends ContainerPanelModel<Props> {}

    export type ContainerModel<PanelModel> = PanelModel[];

    export interface API {
      /**
       * @description 选项卡-获取标签页数据
       */
      getTabs: () => McTabs.ContainerModel<McTabs.TabPaneModel>;
      /**
       * @description 选项卡-设置标签页数据
       */
      setTabs: (tabs: McTabs.ContainerModel<McTabs.TabPaneModel>) => void;
      /**
       * @description 选项卡-获取当前激活的标签页
       */
      getActivePanel: () => { index: number; key: string };
      /**
       * @description 选项卡-设置激活的标签页
       */
      setActivePanel: (index: number) => void;
      /**
       * @description 选项卡-控制标签页的显隐
       */
      setPanelVisible: (params?: {
        visibleIndexs?: number[]; // 显示项的 index
        visibleKeys?: string[]; // 显示项的 key
        invisibleIndexs?: number[]; // 隐藏项的 index
        invisibleKeys?: string[]; // 隐藏项的 key
      }) => void;
    }
  }

  interface McTabsField extends McTabs.API, ContainerFieldNode {}
}

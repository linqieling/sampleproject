/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 13:59:48
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:05:37
 * @FilePath: \wis-form\types\components\mc_media_viewer.d.ts
 * @Description: 思维导图
 */
declare namespace sdk {
  namespace McMindMap {
    interface JMNode<Data extends Record<string, any> = Record<string, any>>
      extends TreeNode<{
        id: string;
        topic: string;
        data?: Data;
        direction?: Direction;
        expanded?: boolean;
        parent?: JMNode<Data>;
        // 非核心数据
        index: number;
        isroot: boolean;
        /** jsmind 内部数据，不做详细类型定义，目前没有用到 */
        _data: {
          view: Record<string, any>;
          layout: record<string, any>;
        };
      }> {}

    /** jsmind 实例，仅描述有使用到的 api，详见 jsmind 官方文档 */
    interface JMInstance {
      /** 显示思维导图 */
      show: (mind: NMindMap.DataSource) => void;
      /** 根据 id 获取节点 */
      get_node: (id: string) => JMNode;
      /** 获取根节点 */
      get_root: () => JMNode;
      /** 启用编辑 */
      enable_edit: () => void;
      /** 禁用编辑 */
      disable_edit: () => void;
      /** 设置背景色/前景色 */
      set_node_color: (node_id: string, bg_color: string, fg_color) => void;
      /** 设置字体 */
      set_node_font_style: (node_id: string, size: number, weight: string, style: string) => void;
      /** 设置背景图片 */
      set_node_background_image: (node_id: string, image: string, width: string, height: string) => void;
      /** 取消节点的选中 */
      select_clear: () => void;
      /** 重新计算容器宽度 */
      resize: () => void;
    }

    export namespace NMindMap {
      export type FormatType = 'node_tree' | 'node_array';

      export type Direction = 'left' | 'right';

      interface MetaData {
        name: string;
        author: string;
        version: string;
      }

      interface Core extends Pick<JMNode, 'id' | 'topic' | 'expanded' | 'direction' | 'data'> {}

      /** 接收的 node_tree 格式 */
      type CoreTreeData = TreeNode<MakePartial<Core, 'id'>>;

      interface DataSource {
        meta: MetaData;
        format: FormatType.NodeTree;
        data: TreeNode<Core>;
      }

      interface TooltipInfo {
        triggerId: string;
        triggerType?: any;
        formatData: string[];
      }

      interface Event {
        node: NMindMap.Core;
      }
    }

    export interface McMindMapNode extends NMindMap.Core {
      /** 获取根节点 */
      getRootNode: McMindMapExposeAPI['getRootNode'];
      /** 获取当前节点的父节点 */
      getParentNode: () => McMindMapNode;
      /** 获取当前节点的子节点 */
      getChildNodes: () => McMindMapNode[];
      /** 设置节点格式化数据 */
      setTooltipFormat: (params: Omit<NMindMap.TooltipInfo, 'triggerId'>) => void;
      /** 设置背景色/前景色 */
      setColor: (config: {
        bg_color: string; // 背景色
        fg_color: string; // 前景色
      }) => void;
      /** 设置字体 */
      setFont: (config: {
        size: number; // 字体大小
        weight: string; // 字体粗细
        style: string; // 字体样式
      }) => void;
      // 设置背景图片
      setBackgroundImage: (config: {
        image: string; // 背景图片地址
        width: string; // 图片宽
        height: string; // 图片高
      }) => void;
    }

    export interface API {
      /**
       *@description 思维导图-获取控件数据
       */
      getDataSource: () => NMindMap.CoreTreeData;

      /**
       *@description 思维导图-设置控件数据
       */
      setDataSource: (dataSource: NMindMap.CoreTreeData) => void;

      /**
       *@description 思维导图-设置节点格式化数据
       */
      setNodeTooltipFormat: (params: NMindMap.TooltipInfo) => void;

      /**
       *@description 思维导图-查找节点
       */
      findNodeBy: (params: { id: string }) => McMindMapNode;

      /**
       *@description 思维导图-获取根节点
       */
      getRootNode: () => McMindMapNode;
    }
  }

  interface McMindMapField extends McMindMap.API, FormFieldNode {}
}

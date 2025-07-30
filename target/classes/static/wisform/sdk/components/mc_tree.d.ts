declare namespace sdk {
  namespace McTree {
    export type McTreeNodePrimaryValue = string; // 节点的主键字段值类型
    // 原始的节点类型
    export type McTreeNode = {
      id: string;
      key: string;
      title: string;
      value: McTreeNodePrimaryValue;
      extValue?: Record<string, any>; // 字段较多无法定出更具体的类型
      orderValue?: number;
      parent: string;
      children?: McTreeNode[];
      icon?: React.ReactElement;
      isLeaf?: boolean;
    };
    export type McTreeData = McTreeNode[]; // 树数据类型
    export type INode = { parent: INode } & McTreeNode;
    // 二开获取到的节点类型
    export interface SecondaryMcTreeNode extends Omit<McTreeNode, 'children'> {
      iconUrl?: string;
      findParentNode?: () => SecondaryMcTreeNode;
      findChildNode?: () => SecondaryMcTreeNode[];
      getNodePath?: (targetKey: SecondaryMcTreeNode) => string[];
      children?: SecondaryMcTreeNode[];
    }
    export type SecondaryMcTreeData = SecondaryMcTreeNode[];

    export interface SettingFormThrowValue {
      // 数据源配置
      dataSource?: {
        /** 预查询表 */
        ormModelId?: string;
        /** 取值字段 */
        valueOrmColumnId?: string;
        /** 显示字段 */
        showOrmColumnId?: string;
        /** 显示字段2 */
        showOrmColumnId2?: string;
        /** 上级字段 */
        parentOrmColumnId?: string;
        /** 是否关联组织机构 */
        relatedDataAuth?: boolean;
        /** 图标字段 */
        iconColumnId?: string;
        /** 属性字段 */
        propertyColumnId?: string;
        /** 显示字段组合方式 */
        showFieldType?: string;
        /** 排序字段 */
        sortOrmColumnId: string;
        /**支持子节点筛选 */
        enableChildNodeFilter: boolean;
        /**跟节点值 */
        rootUpId: string;
        /**数据默认加载 默认是*/
        isDefaultLoad: boolean;
      };
      children?: React.ReactElement;
      style: CSSProperties & { autoMatch: boolean; nodeMargin: string };
      /** 父子级联 */
      cascade: boolean;
      dataType: string;
      disabled: boolean;
      documentElementId: string;
      formFieldKey: string;
      iconPosition: 'left' | 'right';
      memorized: boolean;
      multiple: boolean;
      required: boolean;
      /** 选择方式，true 表示单选框 */
      selectRadio: boolean;
      showSearch: boolean;
      showTooltip: boolean;
      /**  数据管理 */
      dataOper?: boolean;
      value: Array<string> | string;
      /** 点击节点 */
      onClick: AnyFunction;
      /** 加载数据完成 */
      onLoad: AnyFunction;
      /** 节点展开/折叠 */
      onTreeExpand: AnyFunction;
      /** 节点被选中 */
      onSelect: AnyFunction;
      /**默认张开层级 */
      defaultOpenDepth: number;
      /**是否开启异步加载数据 */
      async: boolean;
      //二开设置过滤条件
      customFilterData: IFilterParams;
    }

    export interface McTreeFetchOptions {
      params: Record<string, any>; //query参数
      data: Record<string, any>; // 目前内部暂无调用时传递 data 的场景，仅为二开预留，故定义为泛用的对象类型
    }

    export interface McTreeProps extends SettingFormThrowValue {}

    export interface API {
      /** 刷新数据 */
      refreshData: (
        params?: McTree.McTreeFetchOptions['params'],
        data?: McTree.McTreeFetchOptions['data'],
      ) => Promise<McTree.McTreeData>;

      /**
       * @description 树区域-获取当前所有选中节点
       */
      getSelectedNodes: () => McTree.SecondaryMcTreeNode[];

      /**
       * @description 树区域- 设置选中节点
       */
      setSelectedNodes: (PrimaryKeyValues: McTree.McTreeNodePrimaryValue[]) => void;

      /**
       * @description 树区域-获取当前所有已展开节点
       */
      getExpandedNodes: () => McTree.SecondaryMcTreeNode[];

      /**
       * @description 树区域-设置已展开节点
       */
      setExpandedNodes?: (PrimaryKeyValues: McTree.McTreeNodePrimaryValue[]) => void;

      /**
       * @description 树区域-获取当前所有已加载数据的节点（开启异步加载时才有效）
       */
      getLoadedNodes: () => McTree.SecondaryMcTreeNode[];

      /**
       * @description 树区域-获取树数据
       */
      getTreeData: () => McTree.SecondaryMcTreeData;

      /**
       * @description 树区域-自定义树数据
       */
      setTreeData: (data: McTree.McTreeData) => any;

      /**
       * @description 树区域-根据节点key查找对应的节点数据
       */
      findNode: (PrimaryKeyValues: McTree.McTreeNodePrimaryValue) => McTree.SecondaryMcTreeNode;

      /**
       * @description 树区域-设置查找值
       */
      setSearchValue: (searchValue: string) => Promise<McTree.McTreeData>;

      /**
       * @description 树区域-设置过滤条件
       */
      setFilterData: (params: IFilterData) => void;

      /**
       * @description 树区域-设置根节点值
       */
      setRootUpId: (rootUpId: string) => Promise<McTree.McTreeData>;

      /**
       * @description 树区域-设置选中行的样式
       */
      setSelectedRowStyle: (style: CSSProperties) => void;

      /**
       * @description 树区域-获取节点路径
       */
      getNodePath?: (targetKey: SecondaryMcTreeNode) => string[];
    }
  }
  interface McTreeField extends McTree.API, FormFieldNode {}
}

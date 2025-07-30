/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-15 11:32:04
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 08:59:52
 * @FilePath: \wis-form\types\components\mc_tab.d.ts
 * @Description: 循环组件
 */
declare namespace sdk {
  namespace McLoop {
    export interface API {
      /**
       * @description 循环组件-自定义查询条件
       */
      setFilterData: (data: IFilterData) => void;

      /**
       * @description 循环组件-刷新数据
       */
      refreshData: () => void;

      /**
       * @description 循环组件-点击卡片内部按钮获取卡片记录
       */
      getRecord: (event: MouseEvent) => any;

      /**
       * @description 循环组件-获取value
       */
      getValue: () => any;

      /**
       * @description 循环组件-获取路径
       */
      getIndexByPath: (path: string) => any;

      /**
       * @description 循环组件-设置卡片样式
       */
      setCardStyle: (index: number, style: CSSProperties) => void;

      /**
       * @description 循环组件-设置多个卡片样式
       */
      setCardsStyle: (indexArray: number[], style: CSSProperties) => void;

      /**
       * @description 循环组件-设置禁用卡片的样式
       */
      setCardsDisabledStyle: (indexArray: number[], style: CSSProperties) => void;

      /**
       * @description 循环组件-设置卡片禁用状态
       */
      setCardsDisabled: (indexArray: number[]) => void;

      /**
       * @description 循环组件-设置加载卡片的个数
       */
      setLoopCount: (count: number) => void;

      /**
       * @description 循环组件-代理卡片内部组件的点击事件
       */
      proxyClick: (proxyDocumentELements: string[]) => void;

      /**
       * @description 循环组件-设置参数
       */
      setPlaceholderParameters: (params: Record<string, any>) => void;

      /**
       * @description 循环组件-设置循环组件数据
       */
      setRecords: (records: any[]) => void;
    }
  }
  interface McLoopField extends McLoop.API, BaseFieldNode {}
}

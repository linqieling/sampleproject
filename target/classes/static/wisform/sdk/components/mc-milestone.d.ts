/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:26:48
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 里程碑
 */
declare namespace sdk {
  namespace McMileStone {
    export type ProgressType = { percent: number } | { time: number | string } | { completeItemIndex: number };
    export type ProgressItem = { label: string; value: string | number };
    export interface API {
      /**
       * @description 里程碑-获取进度
       */
      getProgress: () => ProgressType;
      /**
       * @description 里程碑-获取数据源
       */
      getItems: () => Array<ProgressItem>;
      /**
       * @description 里程碑-设置进度
       */
      setProgress: (progress: ProgressType) => void;
      /**
       * @description 里程碑-设置数据源
       */
      setItems: (items: Array<ProgressItem>) => void;
    }
  }

  interface McMileStoneField extends McMileStone.API, BaseFieldNode {}
}

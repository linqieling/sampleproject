/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-15 11:32:04
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 09:08:14
 * @FilePath: \wis-form\types\components\mc_tab.d.ts
 * @Description: 滚动列表
 */
declare namespace sdk {
  namespace McScrollableList {
    export interface API {
      /**
       *@description 滚动列表-设置内容区域的高度
       */
      setScrollHeight: (scrollHeight: number) => void;
    }
  }
  interface McScrollableListField extends McScrollableList.API, VoidFieldNode {}
}

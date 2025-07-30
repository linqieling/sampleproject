/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-15 11:32:04
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 11:31:10
 * @FilePath: \wis-form\types\components\mc_tab.d.ts
 * @Description: 循环容器组件
 */
declare namespace sdk {
  namespace McLoopContainer {
    export interface API {
      /**
       * @description 循环容器-刷新数据
       */
      refreshRecords: () => void;

      /**
       * @description 循环容器-获取当前记录
       */
      getRecord: (event: MouseEvent) => any;

      /**
       * @description 循环容器-更新某条记录
       */
      updateRecord: (index: number, record: any, callMounted = true) => any;
      /**
       * @description 循环容器-设置循环容器循环记录
       */
      setRecords: (records: any[], callMounted = true) => void;

      /**
       * @description 循环容器-获取当前循环容器所有记录
       */
      getRecords: () => any;

      /**
       * @description 循环容器-获取当前循环容器值
       */
      getValues: () => any;

      /**
       * @description 循环容器-删除传入索引的记录
       */
      deleteRecord: (index: number, callMounted = false) => void;

      /**
       * @description 循环容器-添加一条记录
       */
      addRecord: (record: any, callMounted = true) => void;

      /**
       * @description 循环容器-追加多条记录
       */
      addRecords: (records: any, callMounted = true) => void;
    }
  }
  interface McLoopContainerField extends McLoopContainer.API, BaseFieldNode {}
}

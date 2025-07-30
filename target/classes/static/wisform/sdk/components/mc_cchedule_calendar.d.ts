/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 09:18:25
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-26 11:07:16
 * @FilePath: \wis-form\types\components\mc_barcode.d.ts
 * @Description: 排程
 */
declare namespace sdk {
  namespace McScheduleCalendar {
    export interface API {
      /**
       *@description 排程-设置排程数据
       */
      setOption(options: any): void;

      /**
       *@description 排程-获取排程参数
       */
      getOption(): any;

      /**
       *@description 排程-获取排程实例
       */
      getCalendarInstance(): any;

      /**
       *@description 排程-设置事件
       */
      setEvents(events: any): void;

      /**
       *@description 排程-返回事件列表
       */
      getEvents(): any;

      /**
       *@description 排程-获取指定日期的事件(月模式下)
       */
      getEventsByDate(date: string): any;

      /**
       *@description 排程-添加单个事件，id需要唯一，否则会覆盖
       */
      addEvent(event: any): void;

      /**
       *@description 排程-更新单个事件
       */
      updateEvent(event: any): void;

      /**
       *@description 排程-删除单个事件
       */
      deleteEvent(id: any): void;

      /**
       *@description 排程-返回单个事件
       */
      getEvent(id: any): any;
    }
  }

  interface McScheduleCalendarField extends McScheduleCalendar.API, VoidFieldNode {}
}

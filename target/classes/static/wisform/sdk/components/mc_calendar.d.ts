/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 09:18:25
 * @LastEditors: 王华珠 wanghuazhu@morewis.com
 * @LastEditTime: 2025-01-09 15:05:53
 * @FilePath: \wis-form\types\components\mc_barcode.d.ts
 * @Description: 日历
 */
declare namespace sdk {
  namespace McCalendar {
    interface IOptions {
      timePeriod: {
        // 日历时间
        year: number; // 年份
        month: number; // 月份
      };
      events: [];
    }

    export interface API {
      /**
       * @description  日历-设置配置
       */
      setOption(options: IOptions): void;
      /**
       * @description  日历-获取配置
       */
      getOption(): any;
      /**
       * @description  日历-获取卡片模式当前选中日期
       */
      getCardSelectedDate():
        | {
            year: number; // 年份
            month: number; // 月份
            day: number; // 日
          }
        | undefined;
    }
  }

  interface McCalendarField extends McCalendar.API, BaseFieldNode {}
}

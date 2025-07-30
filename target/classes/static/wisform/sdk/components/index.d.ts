/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: Please set LastEditors
 * @LastEditTime: 2025-01-08 10:44:14
 * @FilePath: \wis-form\types\components\index.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  type FieldDataSource = import('@formily/core').FieldDataSource;
  type CSSProperties = Record<string.any>;

  interface IFilterData {
    and?: any[];
    or?: any[];
  }

  interface ComponentApi
    extends McInputField,
      McLabelField,
      McNumberField,
      McSelectField,
      McTextAreaField,
      McRadioField,
      McCheckboxField,
      McDateTimeField,
      McTimeField,
      McActionField,
      McUploadField,
      McUploadImageField,
      McImageDisplayField,
      McSwitchField,
      McDepartmentSelectField,
      McPersonSelectField,
      McColorSelectField,
      McDateTimeRangeField,
      McBarcodeField,
      McPopSelectModalField,
      McCascaderSelectField,
      McTreeField,
      McUeditorField,
      McGroupSelectField,
      McSubformField,
      McPopularOperationField,
      McMediaViewerField,
      McTransferField,
      McMileStoneField,
      McClockField,
      McMindMapField,
      McDataGridField,
      McTabsField,
      McCollapseField,
      McCustomCardField,
      McLoopContainerField,
      McScrollableListField,
      McLoopField,
      McCurrencySymbolField,
      McCurrencyField,
      McMediaViewer,
      McPasswordField,
      McProgressField,
      McTagSelectField,
      McTreeSelectField,
      McX6FlowField,
      McMileStoneField,
      McStepsField,
      McIframeField,
      McCalendarField,
      McScheduleCalendarField,
      McToggleCollapseField,
      McTableTextField,
      McTableProgressField,
      McIoTField,
      McFilterDateField,
      McFilterTextField,
      McFilterTagField,
      McFilterSelectField,
      PageFieldNode,
      FilterFieldNode,
      McWis3DField,
      McGanttField,
      McTimerField {}

  interface FieldNode extends ComponentApi {
    // field: { [key: string]: any } & import('@formily/core').GeneralField;

    /**
     * @description 弹窗|人员|部门选择-获取当前选中的值
     */
    getSelectedOptions: () => any[];

    /**
     * @description 数据源控件-获取控件数据
     */
    getDataSource: () => any;

    /**
     * @description 数据源控件-设置控件数据
     */
    setDataSource: (dataSource: any) => void;

    /**
     * @description 数据源控件-刷新数据
     */
    refreshData: (...argv: any[]) => any;

    /**
     * @description 折叠器|tab面板-获取当前激活的标签页
     */
    getActivePanel: () => { index: number; key: string };

    /**
     * @description 折叠器|tab面板-设置激活的标签页
     */
    setActivePanel: (index: number | number[]) => void;
    /**
     * @description 日期|日期区间|下拉选择-修正因为缩放引起的弹出框位置偏移
     */
    fixPositionForTransform: (fixPosition: boolean) => void;
    /**
     * @description 循环容器|循环组件-获取行数据
     */
    getRecord: (event: MouseEvent) => any;

    /**
     * @description 循环容器|循环组件-设置数据
     */
    setRecords: (...argv: any[]) => void;

    /**
     * @description 数据源控件-设置过滤条件
     */
    setFilterData: (data: IFilterData) => void;

    /**
     * @description 通用-获取数据
     */
    getValue: () => any;

    /**
     * @description 通用-设置数据
     */
    setValue: (...argv: any[]) => any;

    /**
     * @description 穿梭框|树区域-获取当前所有已展开节点
     */
    getExpandedNodes: () => any[];

    /**
     * @description 日历|排程-设置选项
     */
    setOption(...argv: any[]): void;

    /**
     * @description 日历|排程-获取选项
     */
    getOption(): any;

    /**扩展属性，防止漏掉的api被错误诊断 */
    [key: string]: any;
  }
}

import React, { useCallback, useState, useEffect, useRef } from 'react';
import { MCFormItem, MCInput, MCSelect, MCButton, MCAgGrid } from '@mc/oper';
import mcUtil, { mcModalUtils, api } from '@mc/utils';
import { Form } from 'antd';
import '@mcWebCore/src/bussStyle/mcCommonPage/MCCommonPage.less';

const MCCommonPage = (props: any) => {
  const { mcCommonListSetVal, mcCommonListCancelVal, mcCommonListClearVal, commonClassId, commonPageId, store, modalSize } = props;
  const [columnDefs, setColumnDefs] = useState([]);//表头数据

  const [formInstance] = Form.useForm();//表单实例

  const [gridData, setGridData] = useState<any>({});//表格数据（包括分页数据、表头数据）

  const [isFirstLoad, setIsFirstLoad] = useState(true);//是否第一次加载
  const [isLoading, setIsLoading] = useState(false);//是否加载中（表格用）
  const [submitFlag, setSubmitFlag] = useState(false); //true:正在请求中  false:还未执行查询请求 解决多次快速点击后产生多次请求
  const [mcPageId, setMcPageId] = useState(mcUtil.randomWord()); //页面唯一标识
  /**
   * 获取表格数据
   */
  const getGridData = (page?: any) => {
    if (submitFlag) {
      return;
    }
    mcModalUtils.showLoading('.mc-common-page' + mcPageId, { key: commonPageId + mcPageId });
    setSubmitFlag(true);
    const pageSearch = formInstance.getFieldsValue(true);
    console.log('查询条件数据', pageSearch);
    setIsLoading(true);
    mcUtil
        .request({
          apixkey: api.exeCommonTableFunc,
          payload: {
            pageSearch,
            page: {
              currentPage: page?.currentPage || gridData?.page?.currentPage || 1,
              pageRecord: page?.pageRecord || gridData?.page?.pageRecord || 20,
            },
            classId: commonClassId
          },
          requestOptions: { params: { classId: commonClassId } }
        })
        .then((response: any) => {
          setSubmitFlag(false);
          mcModalUtils.closeModal(
              commonPageId + mcPageId,
              mcModalUtils.MC_MODAL_TYPE_LOADING,
          );
          setIsLoading(false);
          if (response?.code === '200') {
            const data: any = response?.data || {};
            if (isFirstLoad) {
              setIsFirstLoad(false);
              //设置表头数据
              if (data?.title) {
                let titleList: any[] = data?.title;
                // 设置鼠标悬停显示title
                titleList.forEach((item)=>{
                  Object.assign(item,{ tooltipValueGetter: (params) => params.value });
                });
                setColumnDefs(titleList);
              }
            }
            if (data?.page) {
              const gridPageData = {
                page: {
                  ...data?.page,
                  currentPage: data?.page?.currentPage || gridData?.page?.currentPage || 1,
                  pageRecord: data?.page?.pageRecord || gridData?.page?.pageRecord || 20,
                }
              };
              setGridData(gridPageData);
            }
          }
        })
        .catch((error: any) => {
          console.log(error);
          setSubmitFlag(false);
          setIsLoading(false);
          mcModalUtils.closeModal(
              commonPageId + mcPageId,
              mcModalUtils.MC_MODAL_TYPE_LOADING,
          );
        });
  };

  useEffect(() => {
    getGridData();
  }, []);

  /**
   * 查询
   */
  const onSearch = useCallback((values: any) => {
    getGridData();
  }, []);
  /**
   * 分页改变事件
   */
  const paginationChanged = useCallback((page: any) => {
    getGridData(page);
  }, []);

  const [agGridInstance, setAgGridInstance] = useState<any>(null);//表格实例
  /**
   * 存储表格实例
   */
  const getMCInstance = useCallback((instance: any) => {
    setAgGridInstance(instance);
  }, [setAgGridInstance]);

  /**
   * 提交
   */
  const handleSubmit = useCallback(() => {
    if (agGridInstance) {
      const selectedDatas = agGridInstance?.getSelectedRows();
      console.log('选中数据', selectedDatas);
      let value = '', valueShow = '';
      if (Array.isArray(selectedDatas) && selectedDatas?.length > 0) {
        for (let i = 0; i < selectedDatas.length; i += 1) {
          if (selectedDatas[i]?.MODEL_CODE?.length > 0) {
            if (value.length > 0) {
              value += ',';
              valueShow += ',';
            }
            value += selectedDatas[i]?.MODEL_CODE;
            valueShow += selectedDatas[i]?.MODEL_CODE;
          }
        }
      }
      console.log('value-valueShow', value, valueShow);
      if (typeof mcCommonListSetVal === 'function') {
        //value-保存的值     valueShow-显示的值     selectedDatas-选中的数据集合
        mcCommonListSetVal(value, valueShow, selectedDatas);
      }
    }
  }, [agGridInstance]);

  /**
   * 关闭
   */
  const handleClose = useCallback(() => {
    console.log('handleClose-关闭');
    if (typeof mcCommonListCancelVal === 'function') {
      mcCommonListCancelVal();
    }
  }, []);

  /**
   * 重置
   */
  const handleClear = useCallback(() => {
    formInstance.resetFields();
    formInstance.submit();
  }, [formInstance]);

  /**
   * 查询
   */
  const handleSearch = useCallback(() => {
    console.log('handleSearch-查询');
    formInstance.submit();
  }, [formInstance]);

  const [searchContainerHeight, setSearchContainerHeight] = useState(0);//搜索区域元素高度
  const searchFormContainer = useRef(null);//搜索区域元素

  /**
   * 计算表格高度
   */
  const refreshTableHeight = useCallback(() => {
    if (searchFormContainer && searchFormContainer.current) {
      const container: any = searchFormContainer?.current;
      if (container?.offsetHeight && container.offsetHeight !== searchContainerHeight) {
        setSearchContainerHeight(container.offsetHeight);
      }
    }
  }, [searchFormContainer, searchContainerHeight, setSearchContainerHeight]);

  /**
   * 监听窗口大小变化，计算表格高度
   */
  useEffect(() => {
    refreshTableHeight();
  }, [refreshTableHeight, modalSize]);

  /**
   * 表格双击事件
   */
  const handleRowDoubleClicked = useCallback((params: any) => {
    if (params?.data) {
      if (typeof mcCommonListSetVal === 'function') {
        mcCommonListSetVal(params?.data?.MODEL_CODE, params?.data.MODEL_CODE, [{ ...params?.data || {} }]);
      }
    }
  }, []);

  return <div className={'mc-common-page-container mc-common-page' + mcPageId}>
    <div className={'mc-common-page-operation-container'}>
      <MCButton onClick={handleSubmit}>提交</MCButton>
      <MCButton onClick={handleClose}>关闭</MCButton>
      <MCButton onClick={handleClear}>重置</MCButton>
      <MCButton onClick={handleSearch}>查询</MCButton>
    </div>
    <div className={'mc-common-page-list-container'}>
      <div className={'mc-common-page-search-container'} ref={searchFormContainer}>
        <Form className={'mc-common-page-search-form'} layout='inline' onFinish={onSearch} form={formInstance}>
          <MCFormItem label='输入框' name='input'>
            <MCInput />
          </MCFormItem>
          <MCFormItem label='下拉框' name='select'>
            <MCSelect options={[
              { value: '1', label: '测试一' },
              { value: '2', label: '测试二' },
              { value: '3', label: '测试三' }
            ]} />
          </MCFormItem>
        </Form>
      </div>
      <div className={'mc-common-page-table-container'} style={{ height: `calc(100% - ${searchContainerHeight+20}px)` }}>
        <MCAgGrid {...{ isLoading, columnDefs, rowSelection: 'single', paginationChanged, gridData, resetWidthOnResized: true, getMCInstance, rowDoubleClicked: handleRowDoubleClicked, store }} />
      </div>
    </div>
  </div>;
};
export default MCCommonPage;
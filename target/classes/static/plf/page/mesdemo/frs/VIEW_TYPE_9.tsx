/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.viewName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-视图模型-查看-#{view.viewName}# 的视图源码进行编辑
 */

import React from 'react';
import { MCComponentsFrame } from '@mc/oper';
import { MCExtendViewPage } from '@mc/page';
import { Form, Button } from 'antd';
import mcUtil, { MCLang } from '@mc/utils';

//表单id
const formId = #{view.formId}#;

//视图id
const viewId = #{view.viewId}#;

class ExtendViewPage extends MCExtendViewPage {
  constructor(props: any) {
    super(props);
    this.state = super.mcMergeState({
      formId, //表单id
      viewId //视图id
    });
  }

  // 需要更新的props的key值集合
  shouldUpdatedProps = [];

  /* 初始化加载 */
  mcComponentDidMount = () => {
    const { dataId } = this.state;
    //获取后台表单模型配置以及数据
    super.mcGetFormUiData(dataId);
  };

  /* 比对更新 */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcComponentDidUpdate(prevProps: any, prevState: any) {}

  /* 组件卸载 */
  mcComponentWillUnmount() {}

  /**
   * 获取表单模型配置数据成功回调
   * @param response 后台返回的数据
   */
  getFormUiDataSuccess = (response: any) => {
    //获取已有的表单模型配置
    const { viewFormList: viewFormListState, viewFormInstances: viewFormInstancesState } = this.state;

    //初始化表单模型配置以及数据并返回
    const { viewFormList, viewFormInstances } = super.mcInitFormUiData(response);

    //设置表单模型配置与表单实例
    this.setState({
      viewFormList: [...viewFormListState, ...viewFormList],
      viewFormInstances: { ...viewFormInstancesState, ...viewFormInstances }
    });

    //表单数据回填
    super.mcSetFormData(viewFormList);
  };

  /**
   * 获取表单模型配置数据失败回调
   * @param error 错误信息
   */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  getFormUiDataFailed = (error: any) => {};

  /**
   * 取消按钮回调事件
   */
  cancel = () => {
    //关闭弹窗
    super.mcCloseViewModal();
  };

  /* 操作区域内容（功能按钮） */
  getOperationContent = () => {
    return (
      <>
        <Button className={'view-page-operation-btn'} key='cancel' onClick={this.cancel}>
          <MCLang value='关闭' />
        </Button>
      </>
    );
  };

  /* 表单字段渲染 */
  mcGetExtendViewPageContent() {
    const { viewFormInstances, formId, formItemCol } = this.state;
    return (
      <div
        className={`mc-form-container ${
          formItemCol && typeof formItemCol === 'number'
            ? `mc-form-container-col${formItemCol}`
            : 'mc-form-container-lg'
        }`}
      >
        {formId &&
          formId.length > 0 /* 判断表单id是否存在 */ &&
          super.mcIsFormExist(formId) /* 判断表单信息是否存在 */ && (
            <Form ref={viewFormInstances[formId]} layout={'horizontal'} name='control-ref'>
              {/* 可使用getMCComponentPro方法获取后台控件配置传入MCComponentsFrame
            getMCComponentPro(formId: string, colNo: string, componentFramePro: ComponentFramePro)方法说明
            获取指定字段的后台表单配置;传入表单id和字段列名，componentFramePro为自定义属性
            ComponentFramePro属性说明：（自定义控件框架属性，与后台返回的表单模型配置（除了是否显示配置，扩展查看页面所有字段始终显示）数据进行合并）
            mcUiData: 控件信息，详细属性见说明文档mcOper-MCComponentsFrame中的MCUiData说明
            getComponentReactInstance: 获取控件组件实例方法。(instance: ReactInstance) => void  传入的方法将会接收到控件组件实例。
            component: 自定义控件组件
            isFormItem: 是否表单组件
            componentState: 对应的控件组件属性配置，详见mcOper-对应控件组件属性
            formItemState: 表单组件属性配置，详见mcOper-MCFormItem组件属性
            示例如下：
            <MCComponentsFrame {...super.getMCComponentPro(formId,'name',
            {
              mcUiData:{
                isI18n:'0',  // 显示文本是否多语言翻译
                titleName:'姓名'  // 标题
              },
              componentState:{
                style: // 控件样式
                {
                  color:'#ff6400'
                }
              }
            })} /> */}
              #{view.formColList}#
            </Form>
          )}
      </div>
    );
  }
}

export default ExtendViewPage;

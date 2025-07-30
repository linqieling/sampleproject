/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.viewName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-视图模型-新增-#{view.viewName}# 的视图源码进行编辑
 */
import React from 'react';
import { Form, Button } from 'antd';
import { MCComponentsFrame } from '@mc/oper';
import { MCExtendAddPage } from '@mc/page';
import mcUtil, { MCLang } from '@mc/utils';

//表单id
const formId = #{view.formId}#;

//视图id
const viewId = #{view.viewId}#;

class ExtendAddPage extends MCExtendAddPage {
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
    //获取后台表单模型配置
    super.mcGetFormUiData();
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
    const { addFormList: addFormListState, addFormInstances: addFormInstancesState } = this.state;

    //初始化表单模型配置并返回
    const { addFormList, addFormInstances } = super.mcInitFormUiData(response);

    //设置表单模型配置与表单实例
    this.setState({
      addFormList: [...addFormListState, ...addFormList],
      addFormInstances: { ...addFormInstancesState, ...addFormInstances }
    });

    //查看历史记录表头数据组装
    super.mcSetLogColumnDefs(addFormList);
  };

  /**
   * 获取表单模型配置数据失败回调
   * @param error 错误信息
   */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  getFormUiDataFailed = (error: any) => {};

  /* 保存 */
  save = async () => {
    //校验数据
    const result = await super.mcValidData();
    //获取数据
    const data = super.mcGetFormData();
    //提交数据
    if (result) {
      //判断是否可提交（是否有数据、是否重复点击提交按钮）
      if (super.mcIsSubmitValid(data)) {
        //保存记忆值
        super.mcSaveConfig();
        //显示加载中弹层
        super.mcShowLoading();
        //修改是否提交状态
        this.isSubmit = true;
        //去除左右空格
        const resultData = super.mcClearDataBlank(data);
        //提交数据到后台
        super.mcSubmit(resultData);
      }
    }
  };

  /* 保存并退出 */
  saveAndExit = async () => {
    //校验数据
    const result = await super.mcValidData();
    //获取数据
    const data = super.mcGetFormData();
    //提交数据，保存成功后退出
    if (result) {
      //判断是否可提交（是否有数据、是否重复点击提交按钮）
      if (super.mcIsSubmitValid(data)) {
        //保存记忆值
        super.mcSaveConfig();
        //显示加载中弹层
        super.mcShowLoading();
        //修改是否提交状态
        this.isSubmit = true;
        //去除左右空格
        const resultData = super.mcClearDataBlank(data);
        //提交数据到后台
        super.mcSubmit(resultData, true); //第二个参数true，表示保存成功后退出
      }
    }
  };

  /**
   * 保存成功回调
   * @param response 接口返回信息
   * @param data 保存的数据
   * @param isExit 是否退出
   */
  submitSuccess = (response: any, data: any, isExit?: boolean) => {
    //修改是否提交状态
    this.isSubmit = false;
    //关闭加载中弹层
    super.mcCloseLoading();
    if (response && response.code && response.code === '200') {
      //弹出提示框
      super.mcShowBottomInfoModal('success', response?.msg);
      //父级保存成功回调，如操作功能中传递的回调，下拉框创建并编辑功能传递的回调
      super.mcSaveSuccess(data);
      if (isExit) {
        //退出
        this.cancel();
      } else {
        //连续编辑清空操作
        super.mcClearFieldsData(data);
      }
      //查看日志功能处理
      super.mcHandleShowSaveLog(data, isExit);
    } else {
      //弹出提示框
      super.mcShowBottomInfoModal('error', response?.msg);
    }
  };

  /**
   * 保存失败回调
   * @param errInfo 保存失败信息
   */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  submitFailed = (errInfo: any) => {
    //修改是否提交状态
    this.isSubmit = false;
    //关闭加载中弹层
    super.mcCloseLoading();
    //弹出提示框
    super.mcShowBottomInfoModal('error', mcUtil.mcGetLang('保存失败'));
  };

  /**
   * 取消按钮回调
   */
  cancel = () => {
    //关闭弹窗
    super.mcCloseAddModal();
  };

  /**
   * 点击 查看日志 按钮
   */
  showLog = () => {
    //打开弹窗
    super.mcOpenModal();
  };

  /* 操作区域内容（功能按钮） */
  getOperationContent = () => {
    const { isShowSaveBtn } = this.state;
    const { isAddConfig /* 是否新增配置，如下拉框的创建并编辑，此时无法连续新增 */ } = this.props;
    return (
      <>
        {!isAddConfig && (
          <Button className={'add-page-operation-btn'} key='add' type='primary' onClick={this.save}>
            <MCLang value='保存' />
          </Button>
        )}
        <Button className={'add-page-operation-btn'} key='addAndExit' type='primary' onClick={this.saveAndExit}>
          <MCLang value='保存并退出' />
        </Button>
        <Button
          className={'add-page-operation-btn'}
          style={{ marginRight: isShowSaveBtn ? '10px' : '0px' }}
          key='cancel'
          onClick={this.cancel}
        >
          <MCLang value='取消' />
        </Button>
        {isShowSaveBtn && (
          <Button className={'add-page-operation-btn'} key='log' onClick={this.showLog}>
            <MCLang value='查看日志' />
          </Button>
        )}
      </>
    );
  };

  /* 表单字段渲染 */
  mcGetExtendAddPageContent() {
    const { addFormInstances, formId, formItemCol } = this.state;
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
            <Form ref={addFormInstances[formId]} layout={'horizontal'} name='control-ref'>
              {/* 可使用getMCComponentPro方法获取后台控件配置传入MCComponentsFrame
            getMCComponentPro(formId: string, colNo: string, componentFramePro: ComponentFramePro)方法说明
            获取指定字段的后台表单配置;传入表单id和字段列名，componentFramePro为自定义属性
            ComponentFramePro属性说明：（自定义控件框架属性，与后台返回的表单模型配置（除了是否显示配置）数据进行合并）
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
                isAddEdit:'0',  // 新增页面是否可编辑
                valNull:'1',  // 空值验证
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

export default ExtendAddPage;

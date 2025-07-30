/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.viewName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-视图模型-修改-#{view.viewName}# 的视图源码进行编辑
 */
import React from 'react';
import { MCComponentsFrame } from '@mc/oper';
import { MCExtendEditPage } from '@mc/page';
import mcUtil,{MCLang} from '@mc/utils';
import { Form,Button } from 'antd';

//表单id
const formId = #{view.formId}#;

//视图id
const viewId = #{view.viewId}#;


class ExtendEditPage extends MCExtendEditPage {
  constructor(props: any) {
    super(props);
    this.state = super.mcMergeState({
      formId, //表单id
      viewId, //视图id
    });
  }

  // 需要更新的props的key值集合
  shouldUpdatedProps = [];

  /* 初始化加载 */
  mcComponentDidMount=()=>{
    const { dataId } = this.state;
    //获取后台表单模型配置以及数据
    super.mcGetFormUiData(dataId);
  }
  
  /* 比对更新 */
  mcComponentDidUpdate(prevProps: any,prevState: any){

  }
  
  /* 组件卸载 */
  mcComponentWillUnmount(){

  }

  /**
   * 获取表单模型配置数据成功回调
   * @param response 后台返回的数据
   */
  getFormUiDataSuccess=(response: any)=>{
    //获取已有的表单模型配置
    const {editFormList: editFormListState,editFormInstances: editFormInstancesState} = this.state;

    //初始化表单模型配置以及数据并返回
    const {editFormList,editFormInstances} = super.mcInitFormUiData(response);

    //设置表单模型配置与表单实例
    this.setState({
      editFormList:[...editFormListState,...editFormList],
      editFormInstances:{...editFormInstancesState,...editFormInstances},
    });

    //表单数据回填
    super.mcSetFormData(editFormList);
  }

  /**
   * 获取表单模型配置数据失败回调
   * @param error 错误信息
   */
  getFormUiDataFailed=(error: any)=>{

  }

  /* 保存 */
  save = async () => {
    //校验数据
    const result = await super.mcValidData();
    //获取数据
    const data = super.mcGetFormData();
    //提交数据
    if(result){
      //判断是否可提交（是否有数据、是否重复点击提交按钮）
      if (super.mcIsSubmitValid(data)) {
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

  /**
   * 保存成功回调
   * @param response 接口返回信息
   * @param data 保存的数据
   */
  submitSuccess=(response: any,data: any)=>{
    //修改是否提交状态
    this.isSubmit = false;
    //关闭加载中弹层
    super.mcCloseLoading();
    if (response && response.code && response.code === '200') {
      //弹出提示框
      super.mcShowBottomInfoModal('success',response?.msg);
      //父级保存成功回调，如操作功能中传递的回调
      super.mcSaveSuccess(data);
      //退出
      this.cancel();
    }else{
      //弹出提示框
      super.mcShowBottomInfoModal('error',response?.msg);
    }
  }

  /**
   * 保存失败回调
   * @param errInfo 保存失败信息
   */
  submitFailed=(errInfo: any)=>{
    this.isSubmit = false;//修改是否提交状态
    //关闭加载中弹层
    super.mcCloseLoading();
    //弹出提示框
    super.mcShowBottomInfoModal('error', mcUtil.mcGetLang('保存失败'));
  }

  /**
   * 取消按钮回调事件
   */
  cancel = () => {
    //关闭弹窗
    super.mcCloseEditModal();
  };

  /* 操作区域内容（功能按钮） */
  getOperationContent = () => {
    return (
      <>
        <Button
          className={'edit-page-operation-btn'}
          key="edit"
          type="primary"
          onClick={this.save}
        >
          <MCLang value='保存' />
        </Button>
        <Button 
          className={'edit-page-operation-btn'} 
          key="cancel" 
          onClick={this.cancel}>
          <MCLang value='取消' />
        </Button>
      </>
    );
  };

  /* 表单字段渲染 */
  mcGetExtendEditPageContent() {
    const { editFormInstances, formId,formItemCol } = this.state;
    return (
      <div className={`mc-form-container ${
        formItemCol && typeof formItemCol === 'number'
          ? `mc-form-container-col${formItemCol}`
          : 'mc-form-container-lg'
      }`}>
        {formId && formId.length > 0 /* 判断表单id是否存在 */
        && super.mcIsFormExist(formId) /* 判断表单信息是否存在 */
        && (
          <Form
            ref={editFormInstances[formId]}
            layout={'horizontal'}
            name="control-ref"
          >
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
                isEdit:'0',  // 修改页面是否可编辑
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

export default ExtendEditPage;


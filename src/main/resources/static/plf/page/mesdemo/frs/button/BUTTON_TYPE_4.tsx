/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.funcName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-视图模型-操作功能-#{view.funcName}# 的视图源码进行编辑
 */
import React, { CSSProperties } from 'react';
import { OperatorBtn } from '@mc/block';
import { QuestionCircleOutlined } from '@ant-design/icons';
import { Button } from 'antd';

class DefinedFrameIns extends OperatorBtn.DefinedFrame {
  constructor(props: any) {
    super(props);
    this.state = super.mcMergeState({});
  }

  /* 生命周期-初始化加载 */
  mcComponentDidMount() {
    // console.log(this.state,'this.state')
  }

  /* 生命周期-更新方法 */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcComponentDidUpdate(prevProps: any, prevState: any) { }

  /* 生命周期-卸载方法 */
  mcComponentWillUnmount() { }

  /* 弹出框保存成功回调 */
  saveSuccess = () => {
    // 点击查询
    super.mcSubmitSearch();
  };

  /* 帮助按钮点击 */
  clickHelp = () => {
    super.mcClickHelp(); // 调用父类帮助方法
  };

  /*设置弹出框标题*/
  showHelpTitleDom = (name: string) => {
    return (
      <div>
        {name}
        {/*弹出框标题*/}
        <QuestionCircleOutlined
          style={{ float: 'right', marginRight: '5px', marginTop: '6px', color: '#707070' } as CSSProperties}
          onClick={this.clickHelp}
        />
      </div>
    );
  };

  /*获取自定义接口请求处理*/
  getBtnExeFunc = async () => {
    const params = {
      payload: {} // 提交请求的参数
    };
    /**
     * @description: 修改自定义请求的参数
     */
    super.mcGetExeFunc(params);
  };

  /**
   * @description: 接收getExeFunc 执行后的数据
   * @param {any} data 自定义执行getExeFunc 方法返回的数据data
   */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcExeFunc(data: any) {
    // todo 你的操作
  }

  /** 设置弹出框内容属性 */
  // getContentModalProps = () => ({});

  /*自定义按钮点击*/
  clickEventFn = () => {
    const { isShowHelp, actName } = this.props;
    // 执行自定义请求接口
    this.getBtnExeFunc();
    const titleDom = isShowHelp === 'Y' ? this.showHelpTitleDom(actName) : actName;
    super.mcShowModal({
      title: titleDom
    });
  };

  render() {
    const {
      actName, // 按钮名称(外部传入)
      componentProps
    } = this.props;
    return (
      <Button
        onClick={this.clickEventFn} // 按钮点击
        {...componentProps}
      >
        {actName}
      </Button>
    );
  }
}

export default DefinedFrameIns;

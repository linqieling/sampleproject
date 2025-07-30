/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.funcName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-视图模型-操作功能-#{view.funcName}# 的视图源码进行编辑
 */

import React from 'react';
import { OperatorBtn } from '@mc/block';
import { Button } from 'antd';

class HelpFrameIns extends OperatorBtn.HelpFrame {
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
  mcComponentDidUpdate(prevProps: any, prevState: any) {}

  /* 生命周期-卸载方法 */
  mcComponentWillUnmount() {}

  // 显示弹出框
  clickEventFn = () => {
    super.mcClickHelp(); //调用父类的帮助事件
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

export default HelpFrameIns;

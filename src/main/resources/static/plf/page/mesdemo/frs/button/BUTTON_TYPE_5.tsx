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

class AddFrameIns extends OperatorBtn.AddFrame {
  constructor(props: any) {
    super(props);
    this.state = super.mcMergeState({});
  }

  /* 生命周期-初始化加载 */
  mcComponentDidMount() { }

  /* 生命周期-更新方法 */
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcComponentDidUpdate(prevProps: any, prevState: any) { }

  /* 生命周期-卸载方法 */
  mcComponentWillUnmount() { }

  /* 设置弹出框内容属性,会覆盖 mcGetContentModalProps*/
  getContentModalProps = () => ({});

  /* 弹出框保存成功回调 */
  saveSuccess = () => {
    // 点击查询
    super.mcSubmitSearch();
  };

  /* 帮助按钮点击 */
  clickHelp = () => {
    // 调用父类帮助方法
    super.mcClickHelp();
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

  /*新增按钮点击*/
  clickEventFn = () => {
    const { isShowHelp, actName } = this.props;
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

export default AddFrameIns;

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
import { MCLang } from '@mc/utils';

class ImportFrameIns extends OperatorBtn.ImportFrame {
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

  /* 设置弹出框内容属性,会覆盖 mcGetContentModalProps*/
  // getContentModalProps = () => {};

  /*设置弹出框标题*/
  showHelpTitleDom = () => {
    const { store } = this.props;
    return (
      <div>
        {<MCLang value='导入Excel电子文档' allLangs={store?.allLangs} type='platform' />}
        <QuestionCircleOutlined
          style={{ float: 'right', marginRight: '5px', marginTop: '6px', color: '#707070' } as CSSProperties}
          onClick={this.clickMcHelp}
        />
      </div>
    );
  };

  /* 帮助按钮点击 */
  clickHelp = () => {
    super.mcClickHelp(); // 调用父类帮助方法
  };

  /* 点击导入事件 */
  clickEventFn = () => {
    const { isShowHelp, store } = this.props;
    // 显示弹出框
    const titleDom =
      isShowHelp === 'Y' ? (
        this.showHelpTitleDom()
      ) : (
          <MCLang value='导入Excel电子文档' allLangs={store?.allLangs} type='platform' />
        );
    super.mcShowModal({
      title: titleDom,
      width: 720,
      height: 547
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

export default ImportFrameIns;

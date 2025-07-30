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

class ExtendExtendModifyIns extends OperatorBtn.ExtendModifyFrame {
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

  // 点击显示修改弹出框
  clickEventFn = async (e: any) => {
    const { actName, isShowHelp } = this.props;
    // 设置弹出框属性后执行
    const resMcModifyBtnHandClickData = await super.mcModifyBtnHandClick(e);
    if (resMcModifyBtnHandClickData) {
      /**
       * resMcModifyBtnHandClickData 返回数据类型
       * loginDataAuthId, // 当前登录的组织机构id
       * showTableType, // true为列表，false为卡片
       * _selectedData,// 当前选择的表格或者卡片列表数据
       * authFlag, // 只有选中当行且有权限为 true 否则为 false
       * */
      super.mcShowModal({
        title: isShowHelp === 'Y' ? this.showHelpTitleDom(actName) : actName
      });
    }
  };

  // react 渲染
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

export default ExtendExtendModifyIns;

/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.viewName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-视图模型-查询列表-#{view.viewName}# 的视图源码进行编辑
 */

import React from 'react';
import { MCList } from '@mc/page';
import mcUtil from '@mc/utils';
import { MCLayout, MCButton, MCAgGrid, MCModal as ModalFrame } from '@mc/oper';
import {
  Search as SearchFrame,
  Operator,
  Card as CardFrameCom,
  Do,
  Group,
  Switch,
  Tool,
  Help,
  Organization
} from '@mc/block';
import { Col, Row } from 'antd';
import { DoubleRightOutlined } from '@ant-design/icons';

class ListFrameInstance extends MCList {
  constructor(props: { [proName: string]: unknown }) {
    super(props);
    this.state = {
      ...this.state,
      // 表单id
      formId: #{view.formId}#,
      submitData: {
        ...this.state.submitData,
        // 视图id
        exeid: #{view.viewId}#
      }
    };
  }

  // 初始化完成后执行的初始化，componentDidMount
  mcComponentDidMount() {
    // 操作功能初始化
    this.mcInitFunc();

    // 初始化查询条件,检查历史记录等数据
    this.mcInitTemplateList();

    // 获取表头数据
    this.mcGetColumnsData(headerGridData => {
      // headerGridData是表头数据(备注：json的具体结构可以查阅文档mcOper->MCAgGird，或者查看state中的columnsData)
      // 设置表头数据
      this.setState({
        columnsData: headerGridData || {}
      });
    });
  }

  // 判断是否更新
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcShouldComponentUpdate(nextProps: any, nextState: any) {}

  // 比对更新
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcComponentDidUpdate(prevProps: any, prevState: any) {}

  // 组件卸载
  mcComponentWillUnmount() {}

  // 设置查询条件的值  例如: this.setConditionVal({colName: 'editUser', pageSearchValue:'123'});
  setConditionVal({ colName, pageSearchValue }: { colName?: string; pageSearchValue?: any }) {
    super.setConditionVal({ colName, pageSearchValue });
  }

  // 获取查询条件的值 例如: const val = this.getConditionVal('editUser')
  getConditionVal(colName: string) {
    return super.getConditionVal(colName);
  }

  // 获取操作功能按钮实例 例如: const addIns = this.getFuncInsById('d787xxx')
  getFuncInsById(funcId: string) {
    super.getFuncInsById(funcId);
  }

  // 执行查询按钮请求
  mcRunSubmitHttp = () => {
    // 设置自定义配置扩展查询条件参数,结构是 [{colName: '列名', pageSearchCom: '连接符', pageSearchValue: '值'}, ...]查询的时候会以参数形式带到后台查询
    this.mcSetExtSearch([]);
    // 备注：若需获取查询条件的值，可以通过state中的pageSearch根据id来获取[{id: '查询条件id', pageSearchCom: '=', pageSearchValue: '查询条件值'}]
    // 查询

    this.mcSearchRequest(gridData => {
      // gridData是表格数据(备注：json的具体结构可以查阅文档mcOper->MCAgGird，或者查看state中的gridData)
      // 查询后设置表格数据渲染
      this.setState({
        gridData
      });
    });
  };

  // 查询条件区域属性
  getSearchFrameComProp() {
    return super.getSearchFrameComProp();
  }

  // 弹窗组件属性
  getModalComProp() {
    return super.getModalComProp();
  }

  // 弹窗内容组件属性
  getModalContentPro() {
    return super.getModalContentPro();
  }

  /* 自定义类相关-----------开始----------- */
  // 获取到自定义类的数据data后回调执行该方法，该方法逻辑是用户自定义，注意方法名字固定
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcExeFunc = (data: unknown) => {
    // ...
  };

  // 设置state中的extraData {key: value}
  // this.setExtraState({})

  // 获取state中的extraData
  // this.getExtraState(key)

  // 自定义视图类执行的api和参数，可配置，参数格式参考ts的类型，不配置的话走默认
  mcSetDefClassConfig(): { apixkey: { url?: string; method?: string }; payload: { [proName: string]: unknown } } {
    return super.mcSetDefClassConfig();
  }
  /* 自定义类相关-----------结束----------- */

  // 表格数据显示区域
  mcGetMultiTableFrame() {
    // subFormCount含有子表数量、childTableProps子表数据内容
    const { subFormCount, childTableProps } = this.state;
    const _childTableList: JSX.Element[] = []; // 临时存储子表的数组

    if (subFormCount && window.parseInt(subFormCount) > 0) {
      // 含有子表，主子表的显示形式
      Object.getOwnPropertyNames(childTableProps).forEach(key => {
        _childTableList.push(<MCAgGrid key={key} {...this.getChildTableFrameComProp(key)} />); //存储所有子表的数组
      });

      return (
        <MCLayout {...this.getLayoutPro()}>
          <MCAgGrid {...this.getTableFrameComProp()} />
          {_childTableList}
        </MCLayout>
      );
    }
    // 只含有主表
    return (
      <MCLayout {...this.getLayoutPro()}>
        <MCAgGrid {...this.getTableFrameComProp()} />
      </MCLayout>
    );
  }

  // 主子表布局, 设置MCLayout组件的布局属性
  getLayoutPro() {
    return super.getLayoutPro();
  }

  // 主表格组件的属性
  getTableFrameComProp() {
    return super.getTableFrameComProp();
  }

  // 子表表格组件的属性
  getChildTableFrameComProp(formId: string) {
    return super.getChildTableFrameComProp(formId);
  }

  render() {
    const ModalContent = this.getModalContent(); //弹窗内容
    const { store, showTable, searchModel } = this.state;

    return (
      <div className='mc-list-module'>
        {/* 操作功能区域 */}
        <Operator ref={'operatorDom'}>
          <Row justify='space-between'>
            <Col>
              {/*组织机构区域*/}
              <Organization {...this.getOrgFrameProp()} />
            </Col>
            <Col>
              {/*操作功能区域*/}
              <Do {...this.getDoFrameProp()} />

              {/*分组区域*/}
              <Group {...this.getGroupFrameProp()} />

              {/*切换区域*/}
              <Switch {...this.getSwitchFrameProp()} />

              {/*筛选区域*/}
              <Tool {...this.getToolsFrameProp()} />

              {/*帮助区域 */}
              <Help {...this.getHelpFrameProp()} />
            </Col>
          </Row>
        </Operator>

        {/* 查询条件区域 */}
        <SearchFrame {...this.getSearchFrameComProp()} ref={'searchDom'}>
          <MCButton onClick={this.mcSubmitHttp} type='primary'>
            {mcUtil.mcGetLang('搜索', store?.allLangs)}
          </MCButton>
          <MCButton onClick={this.mcSaveHistory} style={{ margin: '0 10px' }}>
            {mcUtil.mcGetLang('保存', store?.allLangs)}
          </MCButton>
          <MCButton onClick={this.onReset}>{mcUtil.mcGetLang('重置', store?.allLangs)}</MCButton>
          {/* 查询条件展开按钮 */}
          {!!searchModel && (
            <DoubleRightOutlined
              onClick={() => {
                this.mcQueryMore();
              }}
              className='list-search-btns-more'
              rotate={this.state.btnRotate}
            />
          )}
        </SearchFrame>

        {/* 数据列表/卡片区域 */}
        {showTable ? this.mcGetMultiTableFrame() : <CardFrameCom {...this.getCardFrameComProp()} />}

        {/* 公用弹窗 */}
        <ModalFrame {...this.getModalComProp()}>
          <ModalContent {...this.getModalContentPro()} />
        </ModalFrame>
      </div>
    );
  }
}

export default ListFrameInstance;

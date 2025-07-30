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
import { MCLang } from '@mc/utils';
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

//表单id
const formId = #{view.formId}#;

//视图id
const viewId = #{view.viewId}#;

class ListFrameInstance extends MCList {
  constructor(props: { [proName: string]: unknown }) {
    super(props);
    this.state = super.mcMergeState({
      formId, //表单id
      submitData: {
        // 视图id
        exeid: viewId
      }
    });
  }

  // 初始化完成后执行的初始化，componentDidMount
  mcComponentDidMount() {
    // 操作功能初始化
    super.mcInitFunc();

    // 初始化查询条件,检查历史记录等数据
    super.mcInitTemplateList();

    // 获取表头数据
    super.mcGetColumnsData(headerGridData => {
      // headerGridData是表头数据(备注：json的具体结构可以查阅文档mcOper->MCAgGird，或者查看state中的columnsData)
      // 设置表头数据
      this.setState({
        columnsData: headerGridData || {}
      });
    });
  }

  // 判断是否更新，接收新增的需要触发更新的props，默认的需要更新的参数已经父级处理，参阅文档
  shouldUpdatedProps = [];

  // 比对更新
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  mcComponentDidUpdate(prevProps: any, prevState: any) {}

  // 组件卸载
  mcComponentWillUnmount() {}

  // 设置查询条件的值  例如: this.setConditionVal({colName: 'editUser', pageSearchValue:'123'});
  mcSetConditionVal({ colName, pageSearchValue }: { colName?: string; pageSearchValue?: any }) {
    super.mcSetConditionVal({ colName, pageSearchValue });
  }

  // 获取查询条件的值 例如: const val = this.getConditionVal('editUser')
  mcGetConditionVal(colName: string) {
    return super.mcGetConditionVal(colName);
  }

  // 获取操作功能按钮实例 例如: const addIns = this.getFuncInsById('d787xxx')
  mcGetFuncInsById(funcId: string) {
    super.mcGetFuncInsById(funcId);
  }

  // 执行查询按钮请求
  mcRunSubmitHttp = () => {
    // 设置自定义配置扩展查询条件参数,结构是 [{colNo: '列名', searchCom: '连接符', searchValue: '值'}, ...]查询的时候会以参数形式带到后台查询
    super.mcSetExtSearch([]);
    // 备注：若需获取查询条件的值，可以通过state中的pageSearch根据id来获取[{id: '查询条件id', pageSearchCom: '=', pageSearchValue: '查询条件值'}]

    // 查询步骤
    // 第一步：组件记忆
    super.mcSaveConfig();
    // 第二步: 取消卡片选中
    super.mcClearCardSelected();
    // 第三步：执行核心查询逻辑
    // 备注：mcSearchRequest的参数对象 {apixkey: url地址, payload: 参数} 该参数是request的请求的标准参数，可以参考文档request的参数进行传递覆盖
    super.mcSearchRequest({}, gridData => {
      // gridData是表格数据(备注：json的具体结构可以查阅文档mcOper->MCAgGird，或者查看state中的gridData)
      // 第四步： 结果，查询后设置表格数据渲染
      this.setState({
        gridData
      });
      // 第五步：结果，设置为非第一次请求
      super.mcSetFirstLoad();
    });
  };

  // 查询条件区域属性
  mcGetSearchFrameComProp() {
    return super.mcGetSearchFrameComProp();
  }

  // 弹窗组件属性
  mcGetModalComProp() {
    return super.mcGetModalComProp();
  }

  // 弹窗内容组件属性
  mcGetModalContentPro() {
    return super.mcGetModalContentPro();
  }

  // 卡片组件属性
  mcGetCardFrameComProp() {
    return super.mcGetCardFrameComProp();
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
  mcSetDefClassConfig(): { apixkey: { url?: string; method?: string }; payload: Record<string, unknown> } {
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
        _childTableList.push(<MCAgGrid key={key} {...super.mcGetChildTableFrameComProp(key)} />); //存储所有子表的数组
      });

      return (
        <MCLayout {...this.mcGetLayoutPro()}>
          <MCAgGrid {...this.mcGetTableFrameComProp()} />
          {_childTableList}
        </MCLayout>
      );
    }
    // 只含有主表
    return (
      <MCLayout {...this.mcGetLayoutPro()}>
        <MCAgGrid {...this.mcGetTableFrameComProp()} />
      </MCLayout>
    );
  }

  // 主子表布局, 设置MCLayout组件的布局属性
  mcGetLayoutPro() {
    return super.mcGetLayoutPro();
  }

  // 主表格组件的属性
  mcGetTableFrameComProp() {
    return super.mcGetTableFrameComProp();
  }

  // 子表表格组件的属性
  mcGetChildTableFrameComProp(formId: string) {
    return super.mcGetChildTableFrameComProp(formId);
  }

  render() {
    const ModalContent = this.mcGetModalContent(); //弹窗内容
    const { store, showTable, searchModel, btnRotate } = this.state;

    return (
      <div className='mc-list-module'>
        {/* 操作功能区域 */}
        <Operator ref={'operatorDom'}>
          <Row justify='space-between'>
            <Col>
              {/*组织机构区域*/}
              <Organization {...super.mcGetOrgFrameProp()} />
            </Col>
            <Col>
              {/*操作功能区域*/}
              <Do {...super.mcGetDoFrameProp()} />

              {/*分组区域*/}
              <Group {...super.mcGetGroupFrameProp()} />

              {/*切换区域*/}
              <Switch {...super.mcGetSwitchFrameProp()} />

              {/*筛选区域*/}
              <Tool {...super.mcGetToolsFrameProp()} />

              {/*帮助区域 */}
              <Help {...super.mcGetHelpFrameProp()} />
            </Col>
          </Row>
        </Operator>

        {/* 查询条件区域 */}
        <SearchFrame {...this.mcGetSearchFrameComProp()} ref={'searchDom'}>
          <MCButton onClick={() => super.mcSubmitHttp()} type='primary'>
            <MCLang value='搜索' type='platform' allLangs={store?.allLangs} />
          </MCButton>
          <MCButton onClick={() => super.mcOnReset()} className='search-middle-btn'>
            <MCLang value='重置' type='platform' allLangs={store?.allLangs} />
          </MCButton>
          <MCButton onClick={() => super.mcSaveHistory()}>
            <MCLang value='方案管理' type='platform' allLangs={store?.allLangs} />
          </MCButton>

          {/* 查询条件展开按钮 */}
          {!!searchModel && (
            <DoubleRightOutlined
              onClick={() => {
                this.mcQueryMore();
              }}
              className='list-search-btns-more'
              rotate={btnRotate}
            />
          )}
        </SearchFrame>

        {/* 数据列表/卡片区域 */}
        {showTable ? this.mcGetMultiTableFrame() : <CardFrameCom {...this.mcGetCardFrameComProp()} />}

        {/* 公用弹窗 */}
        <ModalFrame {...this.mcGetModalComProp()}>
          <ModalContent {...this.mcGetModalContentPro()} />
        </ModalFrame>
      </div>
    );
  }
}

export default ListFrameInstance;

/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: #{view.cardTempName}#
 * @Author: morewis
 * @Date: 2021-12-07 13:38:13
 * @Description: 可在后台管理系统-应用开发平台-卡片模版-卡片模版管理-#{view.cardTempName}# 编辑按钮进行编辑
 */
import React from 'react';
import { CardItem } from '@mc/block';
import mcUtil from '@mc/utils';
class TemplateCard extends CardItem {
  constructor(props: any) {
    super(props);
    /**
     * @description: 卡片模版属性
     * @param {any} mcCardItem 每个卡片信息
     * @param {any} mcCardClick 卡片默认点击事件
     * @param {any} columnsData 卡片的表头信息
     * @param {any} mcCardtitle 卡片字段名称对象集合，使用mcCardtitle.key
     * @param {any} mcSelectedClassName 卡片是否选中的样式类名
     * @param {any} store 数据库信息，包含多语言、数据字典、用户信息、组织机构信息等
     * @param {any} popupContainerInstance 卡片容器实例
     * @author: morewis
     */
    this.state = {
      title: mcUtil.mcGetLang('名称这是一个名称标题', props.store?.allLangs) //静态字段值
    };
  }

  cardEvent = () => {
    //卡片默认点击事件
    this.props.mcCardClick(this.props.mcCardItem);
  };

  render() {
    const { title } = this.state;
    //mcSelectedClassName：卡片是否选中的样式类名,columnsData:卡片的表头信息,mcCardItem:每个卡片信息,store: 数据库信息，包含多语言、数据字典、用户信息、组织机构信息等,popupContainerInstance:卡片容器元素
    const { mcSelectedClassName, columnsData, mcCardItem, store, popupContainerInstance } = this.props;
    //渲染动态字段值组件
    const CardComponents = super.mcCardComponents();
    return (
      <div className={`card-tmp card-tmp2 ${mcSelectedClassName}`} onClick={this.cardEvent}>
        <div className='card-tmp-left'>
          <h3 className='card-tmp-tit'>{title}</h3>
          <div className='card-tmp-con'>
            <CardComponents
              name='name1'
              columnsData={columnsData}
              mcCardItem={mcCardItem}
              store={store}
              popupContainerInstance={popupContainerInstance}
            />
          </div>
          <div className='card-tmp-con'>
            <CardComponents
              name='name2'
              columnsData={columnsData}
              mcCardItem={mcCardItem}
              store={store}
              popupContainerInstance={popupContainerInstance}
            />
          </div>
        </div>
        <div className='card-tmp-right'>
          <div className='card-tmp-time'>
            <CardComponents
              name='createTime'
              columnsData={columnsData}
              mcCardItem={mcCardItem}
              store={store}
              popupContainerInstance={popupContainerInstance}
            />
          </div>
          <a className='card-tmp-del'></a>
        </div>
      </div>
    );
  }
}

export default TemplateCard;

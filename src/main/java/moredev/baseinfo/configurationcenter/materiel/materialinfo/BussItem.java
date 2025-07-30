package moredev.baseinfo.configurationcenter.materiel.materialinfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.service.CoItemService;

public class BussItem {

	public Map<String, Object> saveItemInfo(List<CoItem> coItemList, List<CoItemExtend> coItemExendList) {
		// TODO Auto-generated method stub
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<Object> resList = new ArrayList<Object>();
		//存储返回校验后返回值
		List<Object> tReList = new ArrayList<Object>();
		CoItem coItem;
		int count = 0;
		CoItemExtend coItemExtend;
		try {
			for(int i = 0; i < coItemList.size(); i++) {
				count = i + 1;
				try {
					CoItem tempCoItem = coItemList.get(i);
					CoItemExtend tempCoItemExtend = coItemExendList.get(i);
					CoItemService coItemService = new CoItemService();
					if(tempCoItemExtend.getIsLcr() == null) {
						tempCoItemExtend.setIsLcr("N");
					}
					coItemService.compareParam(tempCoItemExtend);
					tReList = BussItem.checkInfo(tempCoItem,tempCoItemExtend,count);
					if(!tReList.isEmpty()) {
						resList.add(tReList);
						continue;
					}
					coItem = this.getCoItemInfo(tempCoItem.getItemCode(), tempCoItem.getDataAuth());
					if (null!=coItem) {
						tempCoItem.setId(coItem.getId());
						tempCoItem.setEditTime(DateKit.currentTime());
						ServiceFacade.getDaoSupport().update(tempCoItem);
					}else {
						tempCoItem.setId(IdKit.simpleUUID());
						tempCoItem.setCreateTime(DateKit.currentTime());
						ServiceFacade.getDaoSupport().insert(tempCoItem);
					}		
					coItemExtend = this.getCoItemExtendInfo(tempCoItem.getId(), tempCoItemExtend.getDataAuth());
					if (null!=coItemExtend) {
						tempCoItemExtend.setId(coItemExtend.getId());
						tempCoItemExtend.setEditTime(DateKit.currentTime());
						ServiceFacade.getDaoSupport().update(tempCoItemExtend);
					}else {
						tempCoItemExtend.setId(IdKit.simpleUUID());
						tempCoItemExtend.setCreateTime(DateKit.currentTime());
						tempCoItemExtend.setItemId(tempCoItem.getId());
						ServiceFacade.getDaoSupport().insert(tempCoItemExtend);
						
					}
					resList.add(ServiceFacade.getMessageSource().getProText("SUCCESS: 第%s行数据添加成功","default_module",count));
				} catch (Exception e) {
					resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行数据更新失败","default_module",count));
				}
		}
			resMap.put("type", "1");
			resMap.put("msg", resList);
		}catch (Exception e) {
			// TODO: handle exception
			resMap.put("type", "2");
			resMap.put("msg", ServiceFacade.getMessageSource().getProText("FALSE: 更新失败", "default_module"));
		}
		return resMap;
	}

	/**  
	* @Description: 校验erp传参是否正确
	* @param @param tempCoItem
	* @param @param tempCoItemExtend    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2022年11月24日 
	*/  
	private static List<Object> checkInfo(CoItem tempCoItem, CoItemExtend tempCoItemExtend,int count) {
		// TODO Auto-generated method stub
		List<Object> resList = new ArrayList<Object>();
		if (StrKit.isBlank(tempCoItem.getDataAuth())) {
			resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空","default_module",count));
			return resList;
		}
		if (StrKit.isBlank(tempCoItem.getItemCode())) {
			resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号为空","default_module",count));
			return resList;
		}
		if(StrKit.isBlank(tempCoItemExtend.getItemAttr())) {
			resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行生产分类为空","default_module",count));
			return resList;
		}
		if("1".equals(tempCoItemExtend.getItemAttr())) {
			if(StrKit.isBlank(tempCoItemExtend.getAbcType())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行ABC类为空","default_module",count));
				return resList;
			}
			if(!StrKit.isBlank(tempCoItemExtend.getItemModel())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行当生产分类为原料时，机型不能有值","default_module",count));
				return resList;
			}
		}
		if("2".equals(tempCoItemExtend.getItemAttr())) {
			if(!StrKit.isBlank(tempCoItemExtend.getAbcType())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行当生产分类为成品时，ABC类不能有值","default_module",count));
				return resList;
			}
			if(StrKit.isBlank(tempCoItemExtend.getItemModel())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行机型为空","default_module",count));
				return resList;
			}
		}
		if("Y".equals(tempCoItemExtend.getIsPcb())) {
			if(tempCoItemExtend.getPcbExposeTime() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行pcb暴露时长为空","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getPcbExposeWarn() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行pcb暴露提醒时长为空","default_module",count));
				return resList;
			}
		}
		if("N".equals(tempCoItemExtend.getIsPcb())) {
			if(tempCoItemExtend.getPcbExposeTime() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择pcb物料时，pcb暴露时长不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getPcbExposeWarn() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择pcb物料时，pcb暴露提醒时长不能有值","default_module",count));
				return resList;
			}
		}
		if("Y".equals(tempCoItemExtend.getIsMsd())) {
			if(StrKit.isBlank(tempCoItemExtend.getMsdLevel())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行湿敏等级为","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getThickness() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行厚度为空","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getWidth() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行宽度为空","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLength() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行长度为空","default_module",count));
				return resList;
			}
		}
		if("N".equals(tempCoItemExtend.getIsMsd())) {
			if(!StrKit.isBlank(tempCoItemExtend.getMsdLevel())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择MSD管控时，湿敏等级不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getThickness() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择MSD管控时，厚度不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getWidth() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择MSD管控时，宽度不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLength() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择MSD管控时，长度不能有值","default_module",count));
				return resList;
			}
		}
		if("Y".equals(tempCoItemExtend.getIsLcr())) {
			if(StrKit.isBlank(tempCoItemExtend.getLcrUnit())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行LCR测试单位为空","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLcrMin() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行LCR下限值为空","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLcrMax() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行LCR上限值为空","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLcrStand() == null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行LCR标准值为空","default_module",count));
				return resList;
			}
		}
		if("N".equals(tempCoItemExtend.getIsLcr())) {
			if(!StrKit.isBlank(tempCoItemExtend.getLcrUnit())) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择LCR测试，LCR测试单位不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLcrMin() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择LCR测试，LCR下限值不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLcrMax() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择LCR测试，LCR上限值不能有值","default_module",count));
				return resList;
			}
			if(tempCoItemExtend.getLcrStand() != null) {
				resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择LCR测试，LCR标准值不能有值","default_module",count));
				return resList;
			}
		}
		return resList;
	}

	private CoItemExtend getCoItemExtendInfo(String itemId, String dataAuth) {
		// TODO Auto-generated method stub
		return ServiceFacade.getDaoSupport().queryForBean("SELECT ID FROM T_CO_ITEM_EXTEND WHERE DATA_AUTH = ? AND ITEM_ID =?", new Object[] {dataAuth,itemId},CoItemExtend.class);
	}

	private CoItem getCoItemInfo(String itemCode, String dataAuth) {
		// TODO Auto-generated method stub
		return ServiceFacade.getDaoSupport().queryForBean("SELECT ID FROM T_CO_ITEM WHERE DATA_AUTH = ? AND ITEM_CODE =?", new Object[] {dataAuth,itemCode},CoItem.class);
	}
	 /**
     * @Description: 获取物料生产分类
     * @Param: itemCodeId 物料Id
     * @Param: dataAuth 组织机构
     * @Author: zqh
     * @ChangeLog: 2020-9-28 zqh 创建方法
     * 
     */
	public static List<Map<String, Object>> getItemAttr(String itemCodeId, String dataAuth) {
      //  String sql = "select item_attr from T_CO_ITEM  where DATA_AUTH= ? AND ITEM_CODE = ? ";
		String sql =" SELECT T2.ITEM_ATTR FROM T_CO_ITEM  T1 LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID = T2.ITEM_ID  WHERE T1.ID = ? AND T1.DATA_AUTH = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {itemCodeId, dataAuth });
        return list;
    }

}

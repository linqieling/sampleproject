package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureItemDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureMaintainItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcItem;

/**
 * @Description:制具信息相关服务类
 * @version 1.0
 * @author hqj
 * @date 2022年11月29日 上午8:58:26
 */
public class FixtureItemService {

	/**
	 * 
	 * @Description: 制具保养项目数据校验 （唯一性检验、关键数据 行重复校验）
	 * @author hqj
	 * @date 2022年11月29日 上午9:20:49
	 * @param maintainItemsList
	 * @param userPrincipal
	 */
	public void maintainItemDataValidate(List<FixtureMaintainItem> maintainItemsList, UserPrincipal userPrincipal) {
		FixtureItemDao fixtureItemDao = new FixtureItemDao();
		List<String> maintainItemCodeList = new ArrayList<String>();
		for (FixtureMaintainItem fixtureMaintainItem : maintainItemsList) {
			String maintainItemCode = fixtureMaintainItem.getMaintainItemCode();
			String maintainItemId = fixtureMaintainItem.getId();
			// 判断行数据是否存在重复
			if (!maintainItemCodeList.contains(maintainItemCode)) {
				// 对字段进行非空校验 防止修改时传入后端的是删除对象，无对应值
				if (StrKit.isNotBlank(maintainItemCode)) {
					maintainItemCodeList.add(maintainItemCode);
					// 判断行数据的 maintainItemCode与数据库是否存在重复
//					if (fixtureItemDao.countMaintainItemByCode(maintainItemId, maintainItemCode,
//							userPrincipal.getDataAuth()) > 0) {
//						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//								ServiceFacade.getMessageSource().getProText("存在与历史数据相同的制具保养项目", "default_module"));
//					}

//					if (fixtureItemDao.countMaintainItemByCodeNew(maintainItemId, maintainItemCode,
//							userPrincipal.getDataAuth()) > 0) {
//						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//								ServiceFacade.getMessageSource().getProText("存在与历史数据相同的制具保养项目", "default_module"));
//					}
				}
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("行数据中存在相同的制具保养项目", "mes_info"));
			}
		}
	}
	
	public void maintainItemDataValidateUpdate(List<FixtureMaintainItem> maintainItemsList, UserPrincipal userPrincipal) {
		FixtureItemDao fixtureItemDao = new FixtureItemDao();
		List<String> maintainItemCodeList = new ArrayList<String>();
		for (FixtureMaintainItem fixtureMaintainItem : maintainItemsList) {
			String maintainItemCode = fixtureMaintainItem.getMaintainItemCode();
			String maintainItemId = fixtureMaintainItem.getId();
			// 判断行数据是否存在重复
			if (!maintainItemCodeList.contains(maintainItemCode)) {
				// 对字段进行非空校验 防止修改时传入后端的是删除对象，无对应值
				if (StrKit.isNotBlank(maintainItemCode)) {
					maintainItemCodeList.add(maintainItemCode);
					// 判断行数据的 maintainItemCode与数据库是否存在重复
//					if (fixtureItemDao.countMaintainItemByCode(maintainItemId, maintainItemCode,
//							userPrincipal.getDataAuth()) > 0) {
//						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//								ServiceFacade.getMessageSource().getProText("存在与历史数据相同的制具保养项目", "default_module"));
//					}

//					if (fixtureItemDao.countMaintainItemByCodeUpdate(maintainItemId, maintainItemCode,
//							userPrincipal.getDataAuth()) > 0) {
//						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//								ServiceFacade.getMessageSource().getProText("存在与历史数据相同的制具保养项目", "default_module"));
//					}
				}
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("行数据中存在相同的制具保养项目", "mes_info"));
			}
		}
	}
	
	/**
	 * 
	 * @Description: 判断制具单据是否唯一
	 * @author LZQ
	 * @date 2023年06月29日
	 * @param maintainItemsList
	 * @param userPrincipal
	 */
	public void checkItemCodeIdUpdate(List<UpdateForm> formList) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String idString = "";
		String itemCodeId = "";
		for(DynamicColValue dynamicColValue : formList.get(0).getValues()) {
			if (dynamicColValue.getFieldName().toString().equals("itemCodeId")) {
				itemCodeId = dynamicColValue.getValue().toString().replace("[", "").replace("]","");
			}
			if (dynamicColValue.getFieldName().toString().equals("id") ) {
				idString = dynamicColValue.getValue().toString();
			}
			
		}
		String checkItemSqlString = " select Count(0) from T_FIXTURE_ITEM WHERE ID != ? AND ITEM_CODE_ID = ? ";
		int count = daoSupport.queryForInt(checkItemSqlString,new Object[] {idString , itemCodeId });
		if(count>0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("已存在该制具物料料号，请重新选择！", "mes_info"));
		}
		
	}
	public void checkItemCodeIdInsert(List<InsertForm> formList) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		for(DynamicColValue dynamicColValue : formList.get(0).getValues()) {
			if (dynamicColValue.getFieldName().toString().equals("itemCodeId")) {
				String checkItemSqlString = " select Count(1) from T_FIXTURE_ITEM WHERE ITEM_CODE_ID = ? ";
				int count = daoSupport.queryForInt(checkItemSqlString,new Object[] {dynamicColValue.getValue().toString()});
				if(count>0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("已存在该制具物料料号，请重新选择！", "mes_info"));
				}
			}
		}
	}
	
	public void checkItemCodeIdInsertNew(String itemCodeId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String checkItemSqlString = " select Count(1) from T_FIXTURE_ITEM WHERE ITEM_CODE_ID = ? and DATA_AUTH = ?";
		int count = daoSupport.queryForInt(checkItemSqlString, new Object[] { itemCodeId,dataAuth});
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("已存在该制具物料料号，请重新选择！", "mes_info"));
		}

	}
	
	

	/**
	 * 
	 * @Description:制具检测项目数据校验 （关键数据 行重复校验）
	 * @author hqj
	 * @date 2022年11月29日 上午9:30:19
	 * @param maintainItemsList
	 * @param userPrincipal
	 */
	public void qcItemDataValidate(List<FixtureQcItem> qcItems, UserPrincipal userPrincipal) {
		List<String> testItemCodeList = new ArrayList<String>();
		for (FixtureQcItem fixtureQcItem : qcItems) {
			String testItemCode = fixtureQcItem.getTestItemCode();
			if (testItemCodeList.contains(testItemCode)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("行数据中存在相同的制具检验项目", "mes_info"));
			} else {
				// 对字段进行非空校验 防止修改时传入后端的是删除对象，无对应值
				if (StrKit.isNotBlank(testItemCode)) {
					testItemCodeList.add(testItemCode);
				}
			}
		}
	}

	public FixtureItem getFixtureItemByItemCodeId(String itemCodeId) {
		FixtureItemDao fixtureItemDao = new FixtureItemDao();
		return fixtureItemDao.getFixtureItemByItemCodeId(itemCodeId);
	}

}

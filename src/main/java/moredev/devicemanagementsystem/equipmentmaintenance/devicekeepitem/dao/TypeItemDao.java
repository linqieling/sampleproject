package moredev.devicemanagementsystem.equipmentmaintenance.devicekeepitem.dao;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.devicemanagementsystem.equipmentmaintenance.devicekeepitem.model.entity.CoDeviceItemVo;
import moredev.devicemanagementsystem.equipmentmaintenance.model.entity.CoDeviceItem;

public class TypeItemDao {
	
	public static List<CoDeviceItem> queryCoDeviceItemByTypeZero(String type, String dataAuth) {		
	    String selectSql = "SELECT CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, "
	    		+ "CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO, "
	    		+ "CDI_NUMBER, CDI_PLAN_TIME FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND CDI_ITEM_TYPE = '0' " +
				"GROUP BY CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, " +
				"CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, " +
				"CDI_MEMO, CDI_NUMBER, CDI_PLAN_TIME" ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { type, dataAuth } , CoDeviceItem.class);
		return coDeviceItems;
	}
	public static List<CoDeviceItem> queryCoDeviceItemByTypeOne(String type, String dataAuth) {		
	    String selectSql = "SELECT CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, "
	    		+ "CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO, "
	    		+ "CDI_NUMBER, CDI_PLAN_TIME FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND CDI_ITEM_TYPE = '1' " +
				"GROUP BY CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, " +
				"CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, " +
				"CDI_MEMO, CDI_NUMBER, CDI_PLAN_TIME" ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { type, dataAuth } , CoDeviceItem.class);
		return coDeviceItems;
	}
	public static List<CoDeviceItem> queryCoDeviceItemByTypeTwo(String type, String dataAuth) {		
	    String selectSql = "SELECT CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, "
	    		+ "CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO, "
	    		+ "CDI_NUMBER, CDI_PLAN_TIME FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND CDI_ITEM_TYPE = '2' " +
				"GROUP BY CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, " +
				"CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, " +
				"CDI_MEMO, CDI_NUMBER, CDI_PLAN_TIME" ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { type, dataAuth } , CoDeviceItem.class);
		return coDeviceItems;
	}
	public static List<CoDeviceItem> queryCoDeviceItemByTypeThree(String type, String dataAuth) {		
	    String selectSql = "SELECT CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, "
	    		+ "CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO, "
	    		+ "CDI_NUMBER, CDI_PLAN_TIME FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND CDI_ITEM_TYPE = '3' " +
				"GROUP BY CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, " +
				"CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, " +
				"CDI_MEMO, CDI_NUMBER, CDI_PLAN_TIME" ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { type, dataAuth } , CoDeviceItem.class);
		return coDeviceItems;
	}
	public static List<CoDeviceItem> queryCoDeviceItemByTypeFour(String type, String dataAuth) {		
	    String selectSql = "SELECT CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, "
	    		+ "CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO, "
	    		+ "CDI_NUMBER, CDI_PLAN_TIME FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND CDI_ITEM_TYPE = '4' " +
				"GROUP BY CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, " +
				"CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, " +
				"CDI_MEMO, CDI_NUMBER, CDI_PLAN_TIME" ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { type, dataAuth } , CoDeviceItem.class);
		return coDeviceItems;
	}
	public static List<CoDeviceItem> queryCoDeviceItemByTypeFive(String type, String dataAuth) {		
	    String selectSql = "SELECT CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, "
	    		+ "CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO, "
	    		+ "CDI_NUMBER, CDI_PLAN_TIME FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND CDI_ITEM_TYPE = '5' " +
				"GROUP BY CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE, CDI_ITEM_CLASS, CDI_ITEM_CODE, " +
				"CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD, CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, " +
				"CDI_MEMO, CDI_NUMBER, CDI_PLAN_TIME" ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { type, dataAuth } , CoDeviceItem.class);
		return coDeviceItems;
	}
	
	public static void delCoDeviceItemByType(String type, String dataAuth) {
		String selectSql = "DELETE FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL( selectSql , type, dataAuth);
	}
	
	public static void delCoDeviceItemByDeviceTypeAndItemType(String deviceType, String dataAuth, String itemType) {
		String selectSql = "DELETE FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_TYPE = ? AND T.DATA_AUTH = ? AND T.CDI_ITEM_TYPE = ? ";
		ServiceFacade.getDaoSupport().executeSQL( selectSql , deviceType, dataAuth, itemType);
	}
	
	public static void addCoDeviceItemByType(List<CoDeviceItem> coDeviceItems) {
		 ServiceFacade.getDaoSupport().insert(coDeviceItems.toArray());
	}
	
	public static List<CoDevice> getAllDeviceIdByType(String stype, String dataAuth) {
		IWrapper<CoDevice> wrapper = WrapperBuilder.create(CoDevice.class).eq(CoDevice::getDeviceType, stype).eq(CoDevice::getDataAuth, dataAuth);
		return ServiceFacade.getDaoSupport().queryForBeanList(wrapper);
	}

	public static void delCoDeviceItemByDeviceId(String deviceId, String dataAuth) {
		String selectSql = "DELETE FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_ID = ? AND T.DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL( selectSql , deviceId, dataAuth);
	}
		
	public static CoDeviceItemVo queryCoDeviceItemByDeviceId(String deviceId, String dataAuth) {
		CoDeviceItemVo coDeviceItemVo = new CoDeviceItemVo();
		String selectSql = "SELECT * FROM T_CO_DEVICE_ITEM T WHERE T.CDI_DEVICE_ID = ? AND T.DATA_AUTH = ? " ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<CoDeviceItem> listOne = new ArrayList<>();
		List<CoDeviceItem> listTwo = new ArrayList<>();
		List<CoDeviceItem> listThree = new ArrayList<>();
		List<CoDeviceItem> listFive = new ArrayList<>();
		List<CoDeviceItem> coDeviceItems = daoSupport.queryForBeanList(selectSql, new Object[] { deviceId, dataAuth } , CoDeviceItem.class);
		for (CoDeviceItem coDeviceItem : coDeviceItems) {
			switch (coDeviceItem.getCdiItemType()) {
				case "1":
					listOne.add(coDeviceItem);
					break;
				case "2":
					listTwo.add(coDeviceItem);
					break;
				case "3":
					listThree.add(coDeviceItem);
					break;
				case "5":
					listFive.add(coDeviceItem);
					break;
				default:
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("获取设备项目维护信息错误", "default_module"));
			}
		}
		coDeviceItemVo.setDetailListOne(listOne);
		coDeviceItemVo.setDetailListTwo(listTwo);
		coDeviceItemVo.setDetailListThree(listThree);
		coDeviceItemVo.setDetailListFive(listFive);
		return coDeviceItemVo;
	}

	public static void insertBatchCoDeviceItem(ArrayList<Object[]> objectList) {
		String sql = "INSERT INTO T_CO_DEVICE_ITEM (\n" +
				"    ID, DEPT_ID, CREATE_USER, CREATE_TIME, DATA_AUTH,\n" +
				"    CDI_ACTUAL_VALUE, CDI_CYCLE, CDI_CYCLE_TYPE, CDI_DEVICEPART, CDI_DEVICE_TYPE,\n" +
				"    CDI_ITEM_CLASS, CDI_ITEM_CODE, CDI_ITEM_DES, CDI_ITEM_MAXVALUE, CDI_ITEM_METHOD,\n" +
				"    CDI_ITEM_MINVALUE, CDI_ITEM_NAME, CDI_ITEM_TYPE, CDI_ITEM_UNIT, CDI_MEMO,\n" +
				"    CDI_NUMBER, CDI_PLAN_TIME, DATA_VERSION, CDI_DEVICE_ID\n" +
				") VALUES (\n" +
				"    ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?\n" +
				") ";
		ServiceFacade.getDaoSupport().executeBatch( sql , objectList);
	}

	public static void updateCoDeviceItemList(List<CoDeviceItem> addCoDeviceItemList) {
		ServiceFacade.getDaoSupport().update(addCoDeviceItemList.toArray());
	}
}

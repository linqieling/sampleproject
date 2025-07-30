package com.more.mes.base.qm.testitem.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.samplemod.QmTestItemTemplate;
import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.base.qm.testitem.config.vo.QmTestItemSettingSubVo;
import com.more.mes.base.qm.testitem.config.vo.ItemNameAndItemSpecVo;




/**  
* @ClassName: BussTestItemConfig  
* @Description: TODO(这里用一句话描述这个类的作用)  
* @author chs
* @date 2022年9月28日  
*    
*/  
public class BussTestItemConfig {
	
	/**
	 * 
	 * @Description:获取物料名和规格
	 * @author chs
	 * @date 2022年9月27日 下午5:57:09
	 * @param materiaCode
	 * @param dataAuth
	 * @return
	 */

	public static ItemNameAndItemSpecVo getMateriaNameAndItemSpec(String materiaCode, String dataAuth) {
		String selectSql = "SELECT T.ITEM_SPEC,T.ITEM_NAME  FROM  T_CO_ITEM T  WHERE T.ID =? AND t.DATA_AUTH =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBean(selectSql, new Object[] { materiaCode, dataAuth },
				ItemNameAndItemSpecVo.class);
	}
	
	/**  
	* @Title: getTestModel  
	* @Description: 获取检验模板的下拉框
	* @param @param testStep
	* @param @param dataAuth
	* @param @return    参数  
	* @return QmTestItemTemplate    返回类型  
	* @throws  
	*/  
	public static List<SelectorDataSourceVo> getTestModel(String testStep, String dataAuth) {
		String selectSql = "SELECT T.TEMPLATE_NAME AS LABEL,T.ID AS VALUE  FROM  T_QM_TEST_ITEM_TEMPLATE T  WHERE T.TEST_STEP =? AND t.DATA_AUTH =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBeanList(selectSql, new Object[] { testStep, dataAuth },  SelectorDataSourceVo.class);
	}

	
	
	/**  
	* @Title: getTestConfigDetail  
	* @Description: 根据检验模板名称获得检验项目详细表 
	* @param @param testModelId
	* @param @param dataAuth
	* @param @return    参数  
	* @return List<QmTestItemSettingSub>    返回类型  
	* @throws  
	*/  
	public static List<QmTestItemSettingSubVo> getSampleModInfo(String testModelId) {		
	       String selectSql = "SELECT T1.TEST_STEP, T1.TEST_ITEM_SN,T1.TEST_ITEM_NAME,T1.TEST_ITEM_TYPE,T1.TEST_RANGE,T1.MAX_VALUE,T1.MIN_VALUE,T1.TEST_UNIT AS UNIT,T1.TEST_DEVICE_TYPE,T1.TEST_ORDER,\r\n" + 
	          		"T1.TEST_WAY,T1.TEST_CONTENT    FROM T_QM_TEST_ITEM T1\r\n" + 
	          		"LEFT JOIN T_QM_TEST_ITEM_TEMPLATE_SUB T2 ON T1.ID = T2.ITEM_ID\r\n" + 
	          		"LEFT JOIN T_QM_TEST_ITEM_TEMPLATE T3 ON T2.TEMPLATE_ID = T3.ID\r\n" + 
	          		//"INNER JOIN T_CO_DEVICE_TYPE T4 ON T4.DEVICE_TYPE=T1.TEST_DEVICE_TYPE AND T4.DATA_AUTH=T1.DATA_AUTH\r\n" + 
	          		//"LEFT JOIN SY_DICT_VAL T5 ON T1.TEST_ITEM_TYPE = T5.CODE AND T5.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" + 
	          		//"INNER JOIN SY_DICT_VAL T6 ON T1.TEST_WAY = T6.CODE AND T6.DICT_CODE = 'TEST_WAY'\r\n" + 
	          		//"LEFT JOIN SY_DICT_VAL T7 ON T1.TEST_UNIT = T7.CODE AND T7.DICT_CODE = 'TEST_UNIT' " +
	          		"WHERE T3.ID = ? " ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<QmTestItemSettingSubVo> qmTestItemSettingSubs = daoSupport.queryForBeanList(selectSql, new Object[] { testModelId},QmTestItemSettingSubVo.class);
		return qmTestItemSettingSubs;
	}

	/**  
	* @Title: checkTestItemConfig  
	* @Description: 获取检验项目设置信息，校验是否重复
	* @param @param qmTestItemSetting
	* @param @return    参数  
	* @return Map    返回类型  
	* @throws  
	*/  
	public static Map checkTestItemConfig(QmTestItemSetting qmTestItemSetting,String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = new HashMap<String, Object>(16);
		String sql = " select  ID  FROM  T_QM_TEST_ITEM_SETTING where  SETTING_TYPE = ? AND TEST_STEP = ? AND DATA_AUTH = ? ";
		String testStep = qmTestItemSetting.getTestStep();
		String setType = qmTestItemSetting.getSettingType();
		String itemCodeId = qmTestItemSetting.getItemCodeId();
		String itemGenre = qmTestItemSetting.getItemGenre();
		String custCode = qmTestItemSetting.getCustId();
		String supCode = qmTestItemSetting.getSupplierId();
		String itemModel = qmTestItemSetting.getItemModel();
		String groupCode = qmTestItemSetting.getGroupCode();
		String id = qmTestItemSetting.getId();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		if(StrKit.isBlank(id)) {
			if("0".equals(setType)) {
				sql += "AND ITEM_CODE_ID = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemCodeId });
			}else if("1".equals(setType)) {
	            sql += "AND ITEM_GENRE = ? ";
				map = daoSupport.queryForMap(sql, new Object[] { setType,testStep,dataAuth,itemGenre});
			}else if("2".equals(setType)) {
				sql += "AND ITEM_CODE_ID = ?  AND  SUPPLIER_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemCodeId, supCode});
			}else if("3".equals(setType)) {
				sql += "AND ITEM_GENRE = ?  AND  SUPPLIER_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemGenre, supCode});
			}else if("4".equals(setType)) {
	             sql += "AND ITEM_CODE_ID = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemCodeId });
			}else if("5".equals(setType)) {
				sql += "AND ITEM_MODEL = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemModel });
			}else if("6".equals(setType)) {
				sql += "AND ITEM_CODE_ID = ?  AND  CUST_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemCodeId,custCode });
			}else if("7".equals(setType)) {
				sql += "AND ITEM_MODEL = ?  AND  CUST_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemModel,custCode });
			}else if("8".equals(setType)) {
				if(groupCode == null) {
					sql += "AND ITEM_CODE_ID = ?  ";
					map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemCodeId });
				}else {
					sql += "AND ITEM_CODE_ID = ?  AND  GROUP_CODE = ?";
					map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemCodeId,groupCode });
				}
			}else if("9".equals(setType)) {
                if(groupCode == null) {
                	sql += "AND ITEM_MODEL = ?  ";
                	map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemModel });
				}else {
					sql += "AND ITEM_MODEL = ?  AND  GROUP_CODE = ?";
					map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,itemModel,groupCode });
				}
		    }
		}else {
			sql += "AND ID != ? ";
            if("0".equals(setType)) {
				sql += "AND ITEM_CODE_ID = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemCodeId });
			}else if("1".equals(setType)) {
	            sql += "AND ITEM_GENRE = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemGenre});
			}else if("2".equals(setType)) {
				sql += "AND ITEM_CODE_ID = ?  AND  SUPPLIER_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemCodeId, supCode});
			}else if("3".equals(setType)) {
				sql += "AND ITEM_GENRE = ?  AND  SUPPLIER_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemGenre, supCode});
			}else if("4".equals(setType)) {
	             sql += "AND ITEM_CODE_ID = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemCodeId });
			}else if("5".equals(setType)) {
				sql += "AND ITEM_MODEL = ? ";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemModel });
			}else if("6".equals(setType)) {
				sql += "AND ITEM_CODE_ID = ?  AND  CUST_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemCodeId,custCode });
			}else if("7".equals(setType)) {
				sql += "AND ITEM_MODEL = ?  AND  CUST_ID = ?";
				map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemModel,custCode });
			}else if("8".equals(setType)) {
                 if(groupCode == null) {
					sql += "AND ITEM_CODE_ID = ?  ";
					map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemCodeId });
				}else {
					sql += "AND ITEM_CODE_ID = ?  AND  GROUP_CODE = ?";
					map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemCodeId,groupCode });
				}
			}else if("9".equals(setType)) {
                 if(groupCode == null) {
                	sql += "AND ITEM_MODEL = ?  ";
                	map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemModel });
				}else {
					sql += "AND ITEM_MODEL = ?  AND  GROUP_CODE = ?";
					map = daoSupport.queryForMap(sql, new Object[] {setType,testStep,dataAuth,id,itemModel,groupCode });
				}
		    }
		}
		return map;
	}
 }

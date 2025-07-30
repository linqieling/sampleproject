
package com.more.mes.scm;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.ArrayKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.CommonMethod;
import com.more.mes.common.Uncompress;
import com.more.mes.util.desutils.sign.secure.HttpUtil;
import com.more.mes.util.desutils.sign.secure.encrypt.DESUtil;

import moredev.common.cls.scm.ScmSyncUtil;

/**
 * @Title 定时同步物料信息
 * @ClassName: ItemScmSync
 * @Description: 定时同步物料信息
 * @author wangxiang
 * @date 2022-11-01 16:23:56
 */
public class ItemScmSync implements Job {
	//魔法值常量
	private static String CODE = "code";
	private static int NUM_200 = 200;
	private static String CODE_0002 = "0002";
	
	private Logger logging = LoggerFactory.getLogger(ItemScmSync.class);
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		service();
	}

	public void service() {
		// 任务开始时间
		ScmLog log = new ScmLog();
		Date startTime = new Date();
		log.setId(IdKit.fastSimpleUUID());
		log.setCreateTime(startTime);
		log.setClassName(this.getClass().getName());

		String sql = " SELECT T.DATA_AUTH FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='G011' AND T.VR_VALUE='1' ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql);
		if (list != null & !list.isEmpty()) {
			for (int index = 0; index < list.size(); index++) {
				try {
					// MCConstants.N2_DATA_AUTH;
					String n2DataAuth = list.get(index).get("DATA_AUTH").toString();
					Map<String, String> paramMap = new HashMap<String, String>(1);
					// 接口模块名称
					paramMap.put("model", "material");
					// 接口方法名称
					paramMap.put("method", "material");
					// 获取SCM的url
					String url = CommonMethod.getScmURL("material", "material", n2DataAuth);
					Map params = new HashMap(1);
					Map itemMap = new HashMap(1);
					Map resultMap = new HashMap(1);
					List<Object> dataList = new ArrayList<Object>();
					// 获取需要同步的物料信息
					sql = " SELECT T.ITEM_CODE AS ITEM_CODE, " + "     T.ITEM_NAME," + "     T.ITEM_SPEC," + "     T1.ITEM_ATTR,"
							+ "     T1.ITEM_SOURCE," + "     '' SINGLE_PRICE," + "     T1.MIN_PACK," + "     T1.UNIT,"
							+ "     T1.ITEM_GENRE," + "     T1.MIN_STOCK," + "     T.MEMO" + " FROM T_CO_ITEM T"
							+ " LEFT JOIN T_CO_ITEM_EXTEND  T1 ON T.ID =T1.ITEM_ID " + " WHERE T.DATA_AUTH = ? "
							+ " AND  coalesce(T1.IS_SYNC_ML, 'N') ='N'  ";
//							+ "AND T.id = '8efb9b33f0b3437980b2653b99057003'";

					List<Map<String, Object>> itemList = ServiceFacade.getDaoSupport().queryForMapList(sql,
							new Object[] { n2DataAuth });
					if (!itemList.isEmpty()) {
						for (int i = 0; i < itemList.size(); i++) {
							//构造Item项
							Map<String, Object> dataMap = generateItem(n2DataAuth, itemList.get(i));
							dataList.add(dataMap);
						}
					} else {
						continue;
					}
					//数据同步至标签系统
					dataSync(n2DataAuth, dataList, url);

				} catch (Exception e) {
					logging.error(e.getMessage());
					Date endTime = new Date();
					log.setEndTime(endTime);
					log.setId(IdKit.fastSimpleUUID());
					log.setContent(e.getMessage());
					log.setTookTime(new BigDecimal(endTime.getTime() - startTime.getTime()));
					ServiceFacade.getDaoSupport().insert(log);
					continue;
				}
			}

		}
		Date endTime = new Date();
		log.setEndTime(endTime);
		log.setContent("执行批量同步物料信息成功");
		log.setTookTime(new BigDecimal(endTime.getTime() - startTime.getTime()));
		ServiceFacade.getDaoSupport().insert(log);
	}
	
	/**
	 * 生成Item项
	 * @param n2DataAuth
	 * @param item
	 * @return
	 */
	private Map<String, Object> generateItem(String n2DataAuth, Map<String, Object> item) {
		
		//n2-》标签打印协同系统     产品分类数据字典的映射关系
		Map<String,String> productTypeMap = new HashMap<>(5);
		//原料-》原材料
		productTypeMap.put("1","0");
		//成品-》成品
		productTypeMap.put("2","2");
		//半成品-》半成品
		productTypeMap.put("3","1");
		//辅料-》生产辅料
		productTypeMap.put("4","3");
		//组件-》其他
		productTypeMap.put("5","7");
		
		Map<String, Object> dataMap = new HashMap(1);
		dataMap.put("dataAuth", n2DataAuth);
		dataMap.put("supplementaryUnit", "");
		dataMap.put("exchangeRate", "");
		if(null != item) {
			dataMap.put("materialName", item.get("ITEM_NAME"));
			dataMap.put("materialCode", item.get("ITEM_CODE"));
			dataMap.put("materialSpec", item.get("ITEM_SPEC"));
			dataMap.put("source", "0");
			dataMap.put("price", item.get("SINGLE_PRICE"));
			dataMap.put("minPackage", item.get("MIN_PACK"));
			dataMap.put("measurementUnit", item.get("UNIT"));
			dataMap.put("materialGroup", item.get("ITEM_GENRE"));
			dataMap.put("safeStore", item.get("MIN_STOCK"));
			dataMap.put("memo", item.get("MEMO"));
			dataMap.put("customizationCode", item.get("CUSTOMIZATION_CODE"));
			dataMap.put("customizationName", item.get("CUSTOMIZATION_NAME"));
		
			dataMap.put("productType", "");
			Object itemAttr = item.get("ITEM_ATTR");
			if(null != itemAttr) {
				String productType = productTypeMap.get(itemAttr.toString());
				if(StrKit.isNotBlank(productType)) {
					dataMap.put("productType", productType);
				}
			}
		}
		return dataMap;
	}
	
	/**
	 * 数据同步
	 * @param n2DataAuth
	 * @param dataList
	 * @param url
	 * @throws Exception
	 */
	private void dataSync(String n2DataAuth, List<Object> dataList, String url) throws Exception {
		
		try {
			Map params = new HashMap(1);
			Map itemMap = new HashMap(1);
			Map resultMap = new HashMap(1);
			
			itemMap.put("list", dataList);
			itemMap.put("enterpriseCode", ScmSyncUtil.getScmEnterpriseCode(n2DataAuth));
			String bodyString = JsonKit.toJson(itemMap);
			String encryString = DESUtil.encrptString(bodyString, ScmSyncUtil.getScmAppKey(n2DataAuth));
			String t = DESUtil.decryptString(encryString, "e1eae52372984826811b766e4e424e4b");
			String s = "";
			String zip = Uncompress.compress(encryString);
			HttpUtil util = new HttpUtil();
			resultMap.put("body", zip);
			JSONObject obj = new JSONObject(resultMap);
			JSONObject result1 = util.sendDataToScm(url, obj);
			if(result1 == null) {
				return ;
			}
			boolean flag = (boolean) result1.get("success");
			if (flag) {
				JSONObject objectResult = (JSONObject) result1.get("res");
				String updateSql = "";
				// 全部新增成功
				if (objectResult.get(CODE).equals(NUM_200)) {
					updateSql = "update T_CO_ITEM_EXTEND set IS_SYNC_ML ='Y' WHERE DATA_AUTH = ?";
					ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] { n2DataAuth });
					// 部分成功
				} else if (objectResult.get(CODE).equals(CODE_0002)) {
					String okResult = result1.get("list").toString();
					String[] updateResult = okResult.split(",");
					updateSql = "update T_CO_ITEM_EXTEND SET IS_SYNC_ML ='Y' WHERE DATA_AUTH = ? and ITEM_CODE in ("
							+ ArrayKit.join(updateResult, "','") + ")" + "and CUSTOMIZATION_CODE in ("
							+ ArrayKit.join(updateResult, "','") + ")";
					ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] { n2DataAuth });
				}
			}
		}catch(Exception e) {
			throw e;
		}
		

	}
	
	
	
}

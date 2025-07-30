
package moredev.common.cls;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.openxml4j.opc.internal.FileHelper;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.print.PrintHelper;

public class BussTemplate{
	
	private static DaoSupport daoSupport=ServiceFacade.getDaoSupport();
	
	/**
	 * @Description:获取标签模板数据
	 * @Param: delId 模板id
	 * @Return: temMap 标签模板数据
	 * @Author: lcb
	 * @ChangeLog: 2022年10月18日 lcb 创建方法
	 */
	public static Map getTemplateInfo(String delId) {

		String templateSql = "SELECT T.ID,T.LABEL_NAME,T.SAMPLE_MAP FROM T_CO_LABEL_TEMPLATE T WHERE T.ID = ? ";
		Map temMap = daoSupport.queryForMap(templateSql, new Object[] { delId });
		return temMap;
	}
	
	/**
	 * @Description: 获取打印数据
	 * @Param:labelId 标签模板ID
	 * @Param:itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Author: wzy
	 * @ChangeLog: 2020-3-9 wzy 创建方法 getLabelDetailInfo 
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static Map<String, Object> getLabelDetailInfo(String labelId,String itemSn, String dataAuth,String addType,String name) {
		PdaPrintHelper helper = new PdaPrintHelper();
		Map<String, Object> Map;
		if (addType.equals("1") || addType.equals("4")) {
			Map = helper.getLabelDetailInfo(labelId, itemSn, dataAuth,name);
		} else {
			Map = helper.getLabelDetailInfo(labelId);
		}
		return Map;
	}

	/**
	 * @Description: 获取打印数据
	 * @Param:labelId 标签模板ID
	 * @Param:itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Map<String, Object> getLabelType(String labelId) {
		 String sql = "SELECT ID,DOC_FLAG, LABEL_NAME, LABELCSS,LABEL_MD5,LABEL_TYPE FROM t_co_label_template "
		 		+ "WHERE ID = ?";
	        return daoSupport.queryForMap(sql, new Object[]{labelId});
	}
	
	/**
	 * @Description: 获取打印数据
	 * @Param:labelId 标签模板ID
	 * @Param:itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Map<String, Object> getLabelDetailInfo(String labelId,String itemSn, String dataAuth,String addType,ModelRequestContext context) {
		PrintHelper helper = new PrintHelper();
		Map<String, Object> Map;
		if (addType.equals("1") || addType.equals("4")) {
			Map = helper.getLabelDetailInfo(labelId, itemSn, dataAuth,context);
		} else {
			Map = helper.getLabelDetailInfo(labelId,context);
		}
		return Map;
	}
	
	
	/**
	 * @Description:获取摩尔模板数据源
	 * @Param: templateId 模板id
	 * @Return: itemAlias 数据项列名
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Map<String, Object>> getMoreSourceByScm(String templateId,String dataAuth) {
		String templateSql = "SELECT T.ID, T.COLUMN_NAME,T1.DATA_ITEMS_NAME,T.COLUMN_ALIAS,T.SOURCE_NAME,"
				+ "T.SQL_TEXT,T1.DATA_ITEMS_ALIAS FROM T_CO_LABEL_MORESOURCE T "
				+ "LEFT JOIN t_co_label_data_items T1 ON T.TEMPLATE_ID=T1.TEMPLATE_ID AND T.ITEM_ALIAS=T1.DATA_ITEMS_ALIAS "
				+ " and T.DATA_AUTH = T1.DATA_AUTH WHERE T.TEMPLATE_ID = ? and T.DATA_AUTH = ?";
		return daoSupport.queryForMapList(templateSql, new Object[] {templateId,dataAuth});
	}
	
	/**
	 * @Description: 获取打印数据-子集数据源信息
	 * @Param:labelId 标签模板ID
	 * @Param:columnAlias 数据项列名
	 * @Param: dataAuth 组织机构
	 * @Return: sqlText sql语句
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Map<String, Object>> getSubLabelInfo(String labelId, String sqlText, String value,String columnAlias, String dataAuth) {
		PrintHelper helper = new PrintHelper();

		List<Map<String, Object>> mDataList = new ArrayList<Map<String, Object>>();
		// 子集数据源映射关系
		List<Map<String, Object>> mDataMapList = getLabelDataMap(labelId,columnAlias,dataAuth);
		List<Map<String, Object>> mResultList = helper.getLabelResultData(sqlText, value, dataAuth);
		if (mResultList != null && mResultList.size() > 0) {
			mResultList.forEach(mResult -> {
				Map<String, Object> mMap = new HashMap<String, Object>();
				mDataMapList.forEach(mData -> {
					mMap.put(mData.get("SOURCE_NAME").toString(), mResult.get(mData.get("COLUMN_NAME")));
				});
				mDataList.add(mMap);
			});
		}
		return mDataList;
	}
	
	/**
	 * @Description: 获取模板字段和数据库字段映射关系
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Map<String, Object>> getLabelDataMap(String labelId,String columnAlias,String dataAuth) {
		String sql = "select a.TEMPLATE_ID,SOURCE_NAME,a.column_name,a.item_alias,b.data_items_name from T_CO_LABEL_MORESOURCE a "
				+ "join t_co_label_data_items b ON a.TEMPLATE_ID=b.TEMPLATE_ID AND a.ITEM_ALIAS=b.DATA_ITEMS_ALIAS "
				+ " and a.DATA_AUTH = b.DATA_AUTH where a.TEMPLATE_ID =:labelId and a.DATA_AUTH =:dataAuth";
		Map<String, Object> whereMap=new HashMap<String, Object>();
		whereMap.put("labelId", labelId);
		whereMap.put("dataAuth", dataAuth);
		if (StringUtils.isNotBlank(columnAlias)) {
			sql+=" AND A.ITEM_ALIAS=:columnAlias ";
			whereMap.put("columnAlias", columnAlias);
		}
		return daoSupport.queryForMapList(sql,whereMap);
	}

	/**  
	* @Description: 获取模板   
	* @param @param docType
	* @param @param dataAuth
	* @param @return    参数  
	* @return Map<String,Object>    返回类型  
	* @author chs
	* @date 2023年5月11日 
	*/  
	public static Map<String, Object> getTemplateByName(String docType, String dataAuth) {
		String sql1 = " SELECT ID,SAMPLE_MAP FROM T_CO_LABEL_TEMPLATE WHERE LABEL_NAME=? and DATA_AUTH = ?";
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql1, new Object[] { docType, dataAuth});
		return map;
	}

	/**  
	* @Description: 解析sql语句
	* @param @param sqlText
	* @param @return    参数  
	* @return List<Object>    返回类型  
	* @author chs
	* @date 2023年5月11日 
	*/  
	public static List<Object> getItemAlias(String labelSql) {
		List<Object> list = new ArrayList<Object>();
		labelSql = labelSql.trim();
		labelSql = labelSql.toUpperCase();
		labelSql = labelSql.replaceAll("\\s{1,}", " ");
		labelSql = labelSql.replaceAll(";", "");
		labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
		String tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");

		// 2020- 11-26 zqh
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
		if (dbtype.equals("pg")) {
			labelSql = "SELECT * FROM (" + labelSql + ")  as t limit 1";
		} else {
			labelSql = "SELECT * FROM (" + labelSql + ") WHERE ROWNUM=1";
		}
		// wzy 2021-1-23 表中没有数据时也可以查出字段
		List<Map<String, Object>> mList = ServiceFacade.getDaoSupport().queryForMapList(labelSql);
		if (null != mList && mList.size() > 0) {
			for (Map<String, Object> map2 : mList) {
				for (String key : map2.keySet()) {
					if (key.equals("filedName")) {
						list.add(StrKit.toString(map2.get(key)));
					}
				}
			}
		}
		return list;
	}
	
}

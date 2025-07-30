
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemTestValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IPad iqc 根据SN获取检验项目
 * @author 李长斌
 * 2024-10-11
 */
public class IqcDetailForItemListImpl implements IHttpService<Object> {
	
	private static final Logger logger = LoggerFactory.getLogger(IqcDetailForItemListImpl.class);
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 检验单号
		String docNo = context.getRequest().getParameter("docNo");
		// 检验单ID号
		String docId = context.getRequest().getParameter("docId");
		// itemSn
		String itemSn = context.getRequest().getParameter("itemSn");
		//检验阶别	
		String testStep = context.getRequest().getParameter("testStep");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}
		if (StrKit.equals("1",testStep)) {
			int checkSampleFlag = checkSampleFlag(dataAuth);
			if (checkSampleFlag >0) {
				int checkItemSnSampleFlag = checkItemSnSampleFlag(docId,dataAuth,itemSn);
				if (checkItemSnSampleFlag <= 0) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("物料SN未抽样", "pda_info"));
				}
			}
			
		}
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		//获取检验项目类型
		List<Map<String, Object>> itemTypeList = getMidItemType(docId, dataAuth);
		map.put("itemTypeList", itemTypeList);
		//获取检验项目类型信息
		List<Map<String, Object>> itemTypeInfoList = getMidItemQtyInfo(docId,itemSn, dataAuth);
		
		for (int i = 0; i < itemTypeInfoList.size(); i++) {
			//前端需要唯一ID 所以需要生成,chek_id当作原始ID来用
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = itemTypeInfoList.get(i);
			itemMap.put("ID", id);
		}
		ArrayList<String> imageList=new ArrayList<String>();
		
		if (itemTypeInfoList!=null && itemTypeInfoList.size()>0) {
			try {
				JSONArray jsonArray = new JSONArray(itemTypeInfoList);
				for (int i = 0; i < jsonArray.length(); i++) {
					//不良名称集合
					ArrayList<String> errorCodeNameList=new ArrayList<String>();
					JSONObject json = jsonArray.getJSONObject(i);
					
					String imgListString = json.optString("IMG_LIST","");
					if (!imgListString.equals("[]") && !imgListString.equals("")) {
//						json=[{\"fileName\":\"arrow(3).png\",\"savePath\":\"upload\",\"fileId\":\"78d330e38bde48468464417f17b83b10\",\"savePathName\":\"buss/comp/upload/78d330e38bde48468464417f17b83b10.png\"},{\"fileName\":\"arrow-close(1).png\",\"savePath\":\"upload\",\"fileId\":\"494879676c674a5db01f3c9610eeaa17\",\"savePathName\":\"buss/comp/upload/494879676c674a5db01f3c9610eeaa17.png\"}]
						
						//图片真实字符串 PC端存完是"[]"格式; wispda存完是[]格式
						String realImgListString = imgListString;
						if (imgListString.startsWith("\"[") && imgListString.endsWith("]\"")) {
							realImgListString = imgListString.substring(1,imgListString.length()-1);
						}
						
						String realImgListString2= realImgListString.replaceAll("\\\\", "");
						
//						ArrayList<Map<String, Object>> imgList=new Gson().fromJson(realImgListString, new  TypeToken<ArrayList<Map<String, Object>>>(){}.getType());
						JSONArray imgArray = new JSONArray(realImgListString2);
						if (imgArray!=null && imgArray.length()>0) {
							JSONObject imgJson = imgArray.getJSONObject(0);
							String urlListString =imgJson.optString("savePathName","");// imgMap.get("url") == null ? "" : imgMap.get("url").toString();
							imageList.add(urlListString);
						}
						json.put("IMAGES", imageList);
					}
					
					String errorCodeString =json.optString("ERROR_CODE_LIST","");
					if (!StrKit.isAllEmpty(errorCodeString)) {
						DataBaseUtils baseUtils = new DataBaseUtils();
						List<Map<String, Object>> errorCodeList=baseUtils.getErrorCodeNameList(errorCodeString,dataAuth);
						if (errorCodeList!=null && errorCodeList.size()>0) {
							for (int j = 0; j < errorCodeList.size(); j++) {
								Map<String, Object> errorNameMap=errorCodeList.get(j);
								String errorNameString = errorNameMap.get("ERROR_NAME") == null ? "" : errorNameMap.get("ERROR_NAME").toString();
								errorCodeNameList.add(errorNameString);
							}
						}
					}
					json.put("ERROR_NAME_LIST", errorCodeNameList);
					
					String itemId = StrKit.toString(json.optString("ITEM_ID",""));
					IWrapper<QmInspectItemTestValue> qIWrapper = WrapperBuilder.create(QmInspectItemTestValue.class);
					qIWrapper.eq(QmInspectItemTestValue::getDataAuth, dataAuth)
					.eq(QmInspectItemTestValue::getDocId, docId)
					.eq(QmInspectItemTestValue::getItemId, itemId);
					List<QmInspectItemTestValue> qmInspectItemTestValues = daoSupport.queryForBeanList(qIWrapper);
					if (qmInspectItemTestValues.size() >0) {
						String testValues = qmInspectItemTestValues.stream()
					            .map(QmInspectItemTestValue::getTestValue) 
					            .collect(Collectors.joining(", ")); 
						json.put("TEST_VALUE", testValues);
					}else {
						json.put("TEST_VALUE", "");
					}
				}
				logger.error("jsonarray="+jsonArray.toList());
				map.put("insItem",jsonArray.toList() );
//				itemTypeInfoList.clear();
//				itemTypeInfoList.addAll((Collection<? extends Map<String, Object>>) jsonArray.toList());
//				resultList=jsonArray.toList();
//				logger.error("jsonarray=",jsonArray.toString());
			} catch (Exception e) {
				logger.error("数据异常",e.getMessage());
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("数据异常"));
			}
		}
		logger.error("itemTypeInfoList="+new Gson().toJson(itemTypeInfoList));
//		if (resultArray ==null) {
//			map.put("insItem", "[]");
//		}else {
//			map.put("insItem", resultArray.toString());
//		}
		
//		获取样本信息
		List<Map<String, Object>> samList = getParentInfo(docNo,itemSn, dataAuth);
		Map<String, Object> itemMap=new HashMap<String, Object>();
		if (samList!=null && samList.size()>0) {
			itemMap=samList.get(0);
		}
		map.put("itemSnList", itemMap);
//		
//		map.put("contents", list);
//		
		
		logger.error("map="+new Gson().toJson(Result.success(map)));
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	  * 获取IPAD检验单详情
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getIPadCheckDocDetail(String docNo,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		
		sqlStr.append(
				" SELECT DISTINCT\n" + 
				"	TQII.DOC_NO,--检验单号\n" + 
				"	T1.ITEM_CODE,--物料料号\n" + 
				"	T1.ITEM_NAME,--物料名称\n" + 
				"	T1.ITEM_SPEC,--物料规格\n" + 
				"	T2.SUPPLIER_NAME,--供应商\n" + 
				"	TQII.SEND_QTY,--送检数量\n" + 
				"	TQII.PLAN_QTY,--应抽数量\n" + 
				"	TQII.REAL_QTY,--实抽数量\n" + 
				"	TQII.ERROR_QTY,--不良数量\n" + 
				"	T3.LOSS_QTY--损耗数量\n" + 
				"	,T4.TEST_STEP,\n" + 
				"	T5.VALUE AS TEST_STEP_NAME \n" + 
				"FROM\n" + 
				"	T_QM_INSPECT_INFO TQII\n" + 
				"	LEFT JOIN T_CO_ITEM T1 ON T1.ID=TQII.ITEM_CODE_ID\n" + 
				"	LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID=TQII.SUPPLIER_ID\n" + 
				"	LEFT JOIN T_QM_INSPECT_PARENT_INFO T3 ON T3.DOC_ID=TQII.ID\n" + 
				" LEFT JOIN T_QM_INSPECT_INFO T4 ON T3.DOC_ID=T4.ID\n" + 
				"	LEFT JOIN SY_DICT_VAL T5 ON T4.TEST_STEP = T5.CODE AND T5.DICT_CODE = 'TEST_STEP'\n"+
				"WHERE\n" + 
				"	TQII.DOC_NO = :DOC_NO \n" + 
				"	AND TQII.DATA_AUTH = :DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		params.put("DOC_NO", docNo);
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取IPAD检验单样本信息
	 * 
	 * @param docNo    检验单号
	 * @param itemSn  itemSn
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getParentInfo(String docNo,String itemSn,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		StringBuffer sqlStr = new StringBuffer();
		
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
        	sqlStr.append(" SELECT  row_number() over() as ROWNUM , ");
        } else {
        	sqlStr.append(" SELECT ROWNUM, ");
        }
        Map<String, String> map = MapKit.newHashMap();
        sqlStr.append("  T.ID,\n" + 
        		"	T.ITEM_SN,\n" + 
        		"	T.ITEM_QTY,\n" + 
        		"	T.TEST_QTY,\n" + 
        		"	T.LOSS_QTY,\n" + 
        		"	T.ERROR_QTY,\n" + 
        		"	T.TEST_RESULT,\n" + 
        		"	T1.VALUE AS TRESULT,\n" + 
        		"	T2.NAME AS TEST_USER,\n" + 
        		"	TO_CHAR( T.TEST_TIME, 'YYYY-MM-DD HH24:MI:SS' ) AS TEST_TIME,\n" + 
        		"	T.MEMO,\n" + 
        		"	T3.VR_VALUE,\n" + 
        		"	T.SAMPLING_FLAG,\n" + 
        		"	T.SAMPLING_QTY \n" + 
        		"FROM\n" + 
        		"	T_QM_INSPECT_PARENT_INFO T\n" + 
        		"	LEFT JOIN SY_DICT_VAL T1 ON T.TEST_RESULT = T1.CODE \n" + 
        		"	AND T1.DICT_CODE = 'TEST_RESULT'\n" + 
        		"	LEFT JOIN SY_USER T2 ON T2.ID = T.TEST_USER\n" + 
        		"	LEFT JOIN T_SYS_PARAMETER_INI T3 ON 1 = 1 \n" + 
        		"	AND T3.VR_CLASS = 'QM007' \n" + 
        		"	AND T.DATA_AUTH = T3.DATA_AUTH LEFT JOIN T_QM_INSPECT_INFO T4 ON T.DOC_ID=T4.ID\n"
        		+ "WHERE\n" + 
        		"	T4.DOC_NO=:DOC_NO\n" + 
        		"	AND T.DATA_AUTH =:DATA_AUTH AND T.ITEM_SN=:ITEM_SN");
        map.put("DOC_NO", docNo);
        map.put("DATA_AUTH", dataAuth);
        map.put("ITEM_SN", itemSn);
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sqlStr.toString(), map);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取检验项目类型信息
	 * 
	 * @param docId    检验单号ID
	 * @param itemSn SN
	 */
	public List<Map<String, Object>> getMidItemQtyInfo(String docId,String itemSn,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "";
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = "SELECT  row_number() over() as rownum , \r\n" +
                    "		T.ID AS CHECK_ID,	T.ID, T8.TEST_QTY, T8.ERROR_QTY, T8.TEST_VALUE, T8.ERROR_CODE_LIST, T8.IMG_LIST, T8.ERROR_CODE_NUM_LIST,   T.TEST_ITEM_SN,        T.TEST_ITEM_TYPE,\r\n" +
                    "					    T8.TEST_RESULT,T9.VALUE AS TEST_RESULT_NAME,   T1.VALUE AS ITEM_TYPE_NAME,        T.TEST_ITEM_NAME,        T.TEST_RANGE,\r\n" +
                    "					       T2.VALUE AS RANGE,        T.TEST_UNIT,        T3.VALUE AS UNIT,\r\n" +
                    "					       T.MAX_VALUE,        T.MIN_VALUE,        T.TEST_WAY,\r\n" +
                    "					       T4.VALUE AS WAY,        COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\r\n" +
                    "					       T.TEST_ORDER,        T8.TEST_DEVICE,  (SELECT T1.DEVICE_NAME FROM T_CO_DEVICE T1 WHERE T1.DEVICE_SN=T8.TEST_DEVICE AND T1.DATA_AUTH=T.DATA_AUTH ) DEVICE_NAME,\r\n" +
                    "					       T5.PLAN_QTY, coalesce((SELECT SUM(TC1.TEST_QTY) FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" +
                    "								WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN AND TC1.DATA_AUTH=T.DATA_AUTH AND TC1.DOC_ID=T.DOC_ID),0) REAL_QTY,\r\n" +
                    "					       T6.UPLOADFILE_FLAG,T6.TEST_DEVICE_TYPE, T8.MEMO,T8.ID ITEM_ID    FROM T_QM_INSPECT_MID_ITEM_INFO T  \r\n" +
                    "								 \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T1 ON T.TEST_ITEM_TYPE = T1.CODE  AND T1.DICT_CODE = 'TEST_ITEM_TYPE' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE  AND T2.DICT_CODE = 'TEST_RANGE' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = T.TEST_WAY AND T4.DICT_CODE = 'TEST_WAY' \r\n" +
                    "					  LEFT JOIN (SELECT *              FROM (SELECT TA1.ERROR_LEVEL,\r\n" +
                    "					                          TA1.PLAN_QTY,                           TA1.REAL_QTY,\r\n" +
                    "					                          TA1.DOC_ID,                           TA1.DATA_AUTH,\r\n" +
                    "					                          TA1.TEST_ITEM_TYPE,\r\n" +
                    "					                          ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\r\n" +
                    "					                     FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" +
                    "					                    WHERE TA1.DOC_ID = ? AND TA1.DATA_AUTH = ? ) TA\r\n" +
                    "					            WHERE TA.RN <= 1) T5  ON T5.DOC_ID = T.DOC_ID  AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE  AND T5.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "					  LEFT JOIN T_QM_TEST_ITEM T6  ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN AND T6.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "					  LEFT JOIN T_QM_INSPECT_PARENT_INFO T7 ON T.DOC_ID = T7.DOC_ID  AND T7.DATA_AUTH = T.DATA_AUTH " +
                    "                    LEFT JOIN T_QM_INSPECT_ITEM_INFO T8 ON T7.DOC_ID = T8.DOC_ID AND T8.TEST_ITEM_SN = T.TEST_ITEM_SN  AND T8.DATA_AUTH = T.DATA_AUTH\r\n " +
                    "					 AND T7.ITEM_SN = T8.ITEM_SN "+
                    " LEFT JOIN SY_DICT_VAL T9  ON T8.TEST_RESULT = T9.CODE AND T9.DICT_CODE='TEST_RESULT' \n"+
                     "WHERE T.DOC_ID = ?     AND T.DATA_AUTH =? ";
        } else { 
            sql = "SELECT  ROWNUM,\r\n" +
                    "      T.ID AS CHECK_ID, T.ID,T8.TEST_QTY,T8.ERROR_QTY,T8.TEST_VALUE,T8.ERROR_CODE_LIST,T8.IMG_LIST, T8.ERROR_CODE_NUM_LIST,\r\n" +
                    "      T8.TEST_RESULT,T9.VALUE AS TEST_RESULT_NAME, T.TEST_ITEM_SN,\r\n" +
                    "       T.TEST_ITEM_TYPE,\r\n" +
                    "       T1.VALUE AS ITEM_TYPE_NAME,\r\n" +
                    "       T.TEST_ITEM_NAME,\r\n" +
                    "       T.TEST_RANGE,\r\n" +
                    "       T2.VALUE AS RANGE,\r\n" +
                    "       T.TEST_UNIT,\r\n" +
                    "       T3.VALUE AS UNIT,\r\n" +
                    "       T.MAX_VALUE,\r\n" +
                    "       T.MIN_VALUE,\r\n" +
                    "       T.TEST_WAY,\r\n" +
                    "       T4.VALUE AS WAY,\r\n" +
                    "       COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\r\n" +
                    "       T.TEST_ORDER,\r\n" +
                    "       T8.TEST_DEVICE,\r\n" +
                    "       (SELECT T1.DEVICE_NAME FROM T_CO_DEVICE T1 WHERE T1.DEVICE_SN=T8.TEST_DEVICE AND T1.DATA_AUTH=T.DATA_AUTH ) DEVICE_NAME,\r\n" +
                    "       T5.PLAN_QTY,\r\n" +
                    "       NVL((SELECT SUM(TC1.TEST_QTY)\r\n" +
                    "             FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" +
                    "            WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN\r\n" +
                    "              AND TC1.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "              AND TC1.DOC_ID = T.DOC_ID),\r\n" +
                    "           0) REAL_QTY,\r\n" +
                    "       T6.UPLOADFILE_FLAG,T6.TEST_DEVICE_TYPE,\r\n" +
                    "		T8.MEMO,T8.ID ITEM_ID " +
                    "  FROM T_QM_INSPECT_MID_ITEM_INFO T\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T1\r\n" +
                    "    ON T.TEST_ITEM_TYPE = T1.CODE\r\n" +
                    "   AND T1.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T2\r\n" +
                    "    ON T2.CODE = T.TEST_RANGE\r\n" +
                    "   AND T2.DICT_CODE = 'TEST_RANGE'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T3\r\n" +
                    "    ON T3.CODE = T.TEST_UNIT\r\n" +
                    "   AND T3.DICT_CODE = 'TEST_UNIT'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                    "    ON T4.CODE = T.TEST_WAY\r\n" +
                    "   AND T4.DICT_CODE = 'TEST_WAY'\r\n" +
                    "  LEFT JOIN (SELECT *\r\n" +
                    "               FROM (SELECT TA1.ERROR_LEVEL,\r\n" +
                    "                            TA1.PLAN_QTY,\r\n" +
                    "                            TA1.REAL_QTY,\r\n" +
                    "                            TA1.DOC_ID,\r\n" +
                    "                            TA1.DATA_AUTH,\r\n" +
                    "                            TA1.TEST_ITEM_TYPE,\r\n" +
                    "                            ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\r\n" +
                    "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" +
                    "                      WHERE TA1.DOC_ID = ?\r\n" +
                    "                        AND TA1.DATA_AUTH = ?) TA\r\n" +
                    "              WHERE TA.RN <= 1) T5\r\n" +
                    "    ON T5.DOC_ID = T.DOC_ID\r\n" +
                    "   AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE\r\n" +
                    "   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM T6\r\n" +
                    "    ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN\r\n" +
                    "   AND T6.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_INSPECT_PARENT_INFO T7 \r\n" +
                    "    ON T.DOC_ID = T7.DOC_ID \r\n" +
                    "  AND T7.DATA_AUTH = T.DATA_AUTH \r\n" +
                    " LEFT JOIN T_QM_INSPECT_ITEM_INFO T8 \r\n" +
                    " ON T7.DOC_ID = T8.DOC_ID AND T8.TEST_ITEM_SN = T.TEST_ITEM_SN  AND T8.DATA_AUTH = T.DATA_AUTH  AND T7.ITEM_SN = T8.ITEM_SN\r\n" +
                    " LEFT JOIN SY_DICT_VAL T9  ON T8.TEST_RESULT = T9.CODE AND T9.DICT_CODE='TEST_RESULT' \n"+
                    " WHERE T.DOC_ID = ? \r\n" +
                    "   AND T.DATA_AUTH = ? ";
        }
        //2024.4.19 hesh 修复bug37593
        List<Map<String, Object>> list = null;
        if (!StrKit.isEmpty(itemSn)) {
            sql += " AND T7.ITEM_SN = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docId, dataAuth, docId, dataAuth, itemSn});
        } else {
            sql += " AND T7.ITEM_SN = (SELECT item_sn FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? \r\n" +
                    "   ORDER by create_time asc FETCH FIRST 1 ROWS only) ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docId, dataAuth, docId, dataAuth, docId});
        }
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取检验项目类型
	 * 
	 * @param docId    检验单号ID
	 * @param itemSn SN
	 */
	public List<Map<String, Object>> getMidItemType(String docId,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		 String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
	        String tagSql2 = " SELECT ROWNUM ";
	        if (dbtype.equals("pg")) {
	            tagSql2 = " SELECT  row_number() over() as ROWNUM  ";
	        } else {
	            tagSql2 = " SELECT ROWNUM  ";
	        }
	        tagSql2 = tagSql2 + ",B.* FROM ( SELECT distinct T1.TEST_ITEM_TYPE ITEM_TYPE, G.VALUE AS ITEM_TYPE_NAME"
	                + "			  FROM T_QM_INSPECT_MID_ITEM_INFO T1" + "			  LEFT JOIN SY_DICT_VAL G"
	                + "			    ON T1.TEST_ITEM_TYPE = G.CODE" + "			   AND G.DICT_CODE = 'TEST_ITEM_TYPE'"
	                + "			 WHERE T1.DOC_ID = ?" + "			   AND T1.DATA_AUTH = ?"
	                + "			 ORDER BY T1.TEST_ITEM_TYPE) B";
	        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(tagSql2,
	                new Object[]{docId, dataAuth});
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	   /**
     * @Description: 获取检验项目中间表信息 以及应抽数已抽数
     * @Param: docNo 检验单号
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2022-10-13 yy 创建方法
     */
    public static List<Map<String, Object>> getMidItemQtyInfo2(String docNo, String dataAuth, String itemSn) {
        String sql = "";
        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
            sql = "SELECT  row_number() over() as rownum , \r\n" +
                    "			T.ID,        T.TEST_ITEM_SN,        T.TEST_ITEM_TYPE,\r\n" +
                    "					       T1.VALUE AS ITEM_TYPE_NAME,        T.TEST_ITEM_NAME,        T.TEST_RANGE,\r\n" +
                    "					       T2.VALUE AS RANGE,        T.TEST_UNIT,        T3.VALUE AS UNIT,\r\n" +
                    "					       T.MAX_VALUE,        T.MIN_VALUE,        T.TEST_WAY,\r\n" +
                    "					       T4.VALUE AS WAY,        COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\r\n" +
                    "					       T.TEST_ORDER,        T8.TEST_DEVICE,  (SELECT T1.DEVICE_NAME FROM T_CO_DEVICE T1 WHERE T1.DEVICE_SN=T8.TEST_DEVICE AND T1.DATA_AUTH=T.DATA_AUTH ) DEVICE_NAME,\r\n" +
                    "					       T5.PLAN_QTY, coalesce((SELECT SUM(TC1.TEST_QTY) FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" +
                    "								WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN AND TC1.DATA_AUTH=T.DATA_AUTH AND TC1.DOC_ID=T.DOC_ID),0) REAL_QTY,\r\n" +
                    "					       T6.UPLOADFILE_FLAG,T6.TEST_DEVICE_TYPE, T8.MEMO    FROM T_QM_INSPECT_MID_ITEM_INFO T  \r\n" +
                    "								 \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T1 ON T.TEST_ITEM_TYPE = T1.CODE  AND T1.DICT_CODE = 'TEST_ITEM_TYPE' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE  AND T2.DICT_CODE = 'TEST_RANGE' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' \r\n" +
                    "					  LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = T.TEST_WAY AND T4.DICT_CODE = 'TEST_WAY' \r\n" +
                    "					  LEFT JOIN (SELECT *              FROM (SELECT TA1.ERROR_LEVEL,\r\n" +
                    "					                          TA1.PLAN_QTY,                           TA1.REAL_QTY,\r\n" +
                    "					                          TA1.DOC_ID,                           TA1.DATA_AUTH,\r\n" +
                    "					                          TA1.TEST_ITEM_TYPE,\r\n" +
                    "					                          ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\r\n" +
                    "					                     FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" +
                    "					                    WHERE TA1.DOC_ID = ? AND TA1.DATA_AUTH = ? ) TA\r\n" +
                    "					            WHERE TA.RN <= 1) T5  ON T5.DOC_ID = T.DOC_ID  AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE  AND T5.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "					  LEFT JOIN T_QM_TEST_ITEM T6  ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN AND T6.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "					  LEFT JOIN T_QM_INSPECT_PARENT_INFO T7 ON T.DOC_ID = T7.DOC_ID  AND T7.DATA_AUTH = T.DATA_AUTH " +
                    "                    LEFT JOIN T_QM_INSPECT_ITEM_INFO T8 ON T7.DOC_ID = T8.DOC_ID AND T8.TEST_ITEM_SN = T.TEST_ITEM_SN  AND T8.DATA_AUTH = T.DATA_AUTH\r\n " +
                    "					 AND T7.ITEM_SN = T8.ITEM_SN WHERE T.DOC_ID = ?     AND T.DATA_AUTH =? ";
        } else { 
            sql = "SELECT ROWNUM,\r\n" +
                    "       T.ID,\r\n" +
                    "       T.TEST_ITEM_SN,\r\n" +
                    "       T.TEST_ITEM_TYPE,\r\n" +
                    "       T1.VALUE AS ITEM_TYPE_NAME,\r\n" +
                    "       T.TEST_ITEM_NAME,\r\n" +
                    "       T.TEST_RANGE,\r\n" +
                    "       T2.VALUE AS RANGE,\r\n" +
                    "       T.TEST_UNIT,\r\n" +
                    "       T3.VALUE AS UNIT,\r\n" +
                    "       T.MAX_VALUE,\r\n" +
                    "       T.MIN_VALUE,\r\n" +
                    "       T.TEST_WAY,\r\n" +
                    "       T4.VALUE AS WAY,\r\n" +
                    "       COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\r\n" +
                    "       T.TEST_ORDER,\r\n" +
                    "       T8.TEST_DEVICE,\r\n" +
                    "       (SELECT T1.DEVICE_NAME FROM T_CO_DEVICE T1 WHERE T1.DEVICE_SN=T8.TEST_DEVICE AND T1.DATA_AUTH=T.DATA_AUTH ) DEVICE_NAME,\r\n" +
                    "       T5.PLAN_QTY,\r\n" +
                    "       NVL((SELECT SUM(TC1.TEST_QTY)\r\n" +
                    "             FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" +
                    "            WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN\r\n" +
                    "              AND TC1.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "              AND TC1.DOC_ID = T.DOC_ID),\r\n" +
                    "           0) REAL_QTY,\r\n" +
                    "       T6.UPLOADFILE_FLAG,T6.TEST_DEVICE_TYPE,\r\n" +
                    "		T8.MEMO " +
                    "  FROM T_QM_INSPECT_MID_ITEM_INFO T\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T1\r\n" +
                    "    ON T.TEST_ITEM_TYPE = T1.CODE\r\n" +
                    "   AND T1.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T2\r\n" +
                    "    ON T2.CODE = T.TEST_RANGE\r\n" +
                    "   AND T2.DICT_CODE = 'TEST_RANGE'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T3\r\n" +
                    "    ON T3.CODE = T.TEST_UNIT\r\n" +
                    "   AND T3.DICT_CODE = 'TEST_UNIT'\r\n" +
                    "  LEFT JOIN SY_DICT_VAL T4\r\n" +
                    "    ON T4.CODE = T.TEST_WAY\r\n" +
                    "   AND T4.DICT_CODE = 'TEST_WAY'\r\n" +
                    "  LEFT JOIN (SELECT *\r\n" +
                    "               FROM (SELECT TA1.ERROR_LEVEL,\r\n" +
                    "                            TA1.PLAN_QTY,\r\n" +
                    "                            TA1.REAL_QTY,\r\n" +
                    "                            TA1.DOC_ID,\r\n" +
                    "                            TA1.DATA_AUTH,\r\n" +
                    "                            TA1.TEST_ITEM_TYPE,\r\n" +
                    "                            ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\r\n" +
                    "                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" +
                    "                      WHERE TA1.DOC_ID = ?\r\n" +
                    "                        AND TA1.DATA_AUTH = ?) TA\r\n" +
                    "              WHERE TA.RN <= 1) T5\r\n" +
                    "    ON T5.DOC_ID = T.DOC_ID\r\n" +
                    "   AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE\r\n" +
                    "   AND T5.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_TEST_ITEM T6\r\n" +
                    "    ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN\r\n" +
                    "   AND T6.DATA_AUTH = T.DATA_AUTH\r\n" +
                    "  LEFT JOIN T_QM_INSPECT_PARENT_INFO T7 \r\n" +
                    "    ON T.DOC_ID = T7.DOC_ID \r\n" +
                    "  AND T7.DATA_AUTH = T.DATA_AUTH \r\n" +
                    " LEFT JOIN T_QM_INSPECT_ITEM_INFO T8 \r\n" +
                    " ON T7.DOC_ID = T8.DOC_ID AND T8.TEST_ITEM_SN = T.TEST_ITEM_SN  AND T8.DATA_AUTH = T.DATA_AUTH \r\n" +
                    " AND T7.ITEM_SN = T8.ITEM_SN WHERE T.DOC_ID = ? \r\n" +
                    "   AND T.DATA_AUTH = ? ";
        }
        //2024.4.19 hesh 修复bug37593
        List<Map<String, Object>> list = null;
        if (!StrKit.isEmpty(itemSn)) {
            sql += " AND T7.ITEM_SN = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth, docNo, dataAuth, itemSn});
        } else {
            sql += " AND T7.ITEM_SN = (SELECT item_sn FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? \r\n" +
                    "   ORDER by create_time asc FETCH FIRST 1 ROWS only) ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql,
                    new Object[]{docNo, dataAuth, docNo, dataAuth, docNo});
        }
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }
    
    /**
     * 当前sn是否已经抽样
     * @param docId
     * @param dataAuth
     * @param itemSn
     * @return
     */
    public static int checkItemSnSampleFlag(String docId, String dataAuth, String itemSn) {
        String sql = "SELECT COUNT(1) FROM T_QM_INSPECT_PARENT_INFO T WHERE T.DOC_ID = ? AND T.DATA_AUTH = ? AND T.ITEM_SN = ? AND T.SAMPLING_FLAG='Y'";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docId, dataAuth, itemSn});
        return count;
    }
    

    /**
     * 校验是否进行抽样
     * @param dataAuth
     * @return
     */
    public static int checkSampleFlag(String dataAuth) {
        String sql = "SELECT COUNT(1) FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS = 'QM007' AND T.DATA_AUTH = ? AND T.VR_VALUE = '1'";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{dataAuth});
        return count;
    }
}
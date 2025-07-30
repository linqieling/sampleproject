
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 获取检验项目详情列表
 * @author 李长斌
 * 2024-10-09
 */
public class InsItemDetailImpl implements IHttpService<Object> {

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
				
		// 检验单号ID
		String docId = context.getRequest().getParameter("docId");
		// 检验项目类型
		String itemType = context.getRequest().getParameter("itemType");
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		List<Map<String, Object>> list = getInsItemDetailList(docId,itemType, dataAuth);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		
		// 表头结果集合
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		Map<String, String> headTitleMap = new LinkedHashMap<String, String>();
		headTitleMap.put("TEST_STEP_NAME", "检验阶别");
				headTitleMap.put("TEST_ITEM_TYPE_NAME", "项目类型");
				headTitleMap.put("SAMPLE_SCHEME", "抽样标准");
				headTitleMap.put("PLAN_NAME", "抽样方案名称");
				headTitleMap.put("TEST_LEVEL", "检验水平");
				headTitleMap.put("TEST_GRADE", "水平等级");
				headTitleMap.put("AQL_VALUE", "AQL值");
				headTitleMap.put("MIN_AQL", "轻微AQL");
				headTitleMap.put("MAJ_AQL", "严重AQL");
				headTitleMap.put("CRI_AQL", "致命AQL");
				
//				Set<String> keys = headTitleMap.keySet();
//				for (String key : keys) {
//					headTitleMap.put(key, source.getProText(key, "pda_info"));
//				}
				resultMap.put("title", headTitleMap);
				
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		map.put("contents", list);
		map.put("contentmap", resultMap);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	  * 获取检验项目详情列表
	 * 
	 * @param docId    检验单号ID
	 * @param itemType    检验项目类型
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getInsItemDetailList(String docId,String itemType,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT DISTINCT T.ID,\n" + 
				"T2.VALUE AS TEST_STEP_NAME,--检验阶别\n" + 
				"T3.VALUE AS TEST_ITEM_TYPE_NAME,--项目类型\n" + 
				"T4.VALUE AS SAMPLE_SCHEME,--抽样标准\n" + 
				"T5.PLAN_NAME,--抽样方案名称\n" + 
				"T6.VALUE AS TEST_LEVEL,--检验水平\n" + 
				"T7.VALUE AS TEST_GRADE,--水平等级\n" + 
				"T.AQL_VALUE,--AQL值\n" + 
				"T.MIN_AQL,--轻微AQL\n" + 
				"T.MAJ_AQL,--严重AQL\n" + 
				"T.CRI_AQL --致命AQL\n" + 
				"FROM T_QM_SAMPLE_TYPE T  \n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON  T2.DICT_CODE='TEST_STEP' AND T2.CODE = T.TEST_STEP\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='TEST_ITEM_TYPE' AND T.TEST_ITEM_TYPE = T3.CODE\n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='SAMPLE_SCHEME' AND T.SAMPLE_SCHEME = T4.CODE\n" + 
				"LEFT JOIN T_QM_SAMPLING_PLAN T5 ON T.PLAN_ID=T5.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE='TEST_LEVEL' AND T.TEST_LEVEL = T6.CODE\n" + 
				"LEFT JOIN SY_DICT_VAL T7 ON T7.DICT_CODE='TEST_GRADE' AND T.TEST_GRADE = T7.CODE\n" + 
				"LEFT JOIN T_QM_INSPECT_SCHEME_INFO T8 ON T8.PLAN_ID=T.PLAN_ID \n" + 
				"WHERE T8.DOC_ID=:DOC_ID AND T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		params.put("DOC_ID", docId);
		if (!StrKit.isAllEmpty(itemType)) {
			sqlStr.append("  AND T.TEST_ITEM_TYPE=:TEST_ITEM_TYPE");
		}
		params.put("TEST_ITEM_TYPE", itemType);
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
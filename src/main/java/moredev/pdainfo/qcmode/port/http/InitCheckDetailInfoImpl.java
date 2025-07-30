
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 首检检验单详情
 * @author 李长斌
 * 2024-09-29
 */
public class InitCheckDetailInfoImpl implements IHttpService<Object> {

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
		
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getInitCheckDetailInfo(docNo, dataAuth, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		//首检检验单检验方案列表
		List<Map<String, Object>> schemeInfoList = getSchemeInfo(docNo, dataAuth,queryPager);
		map.put("planNameList", schemeInfoList);
		//首检检验单检验抽检产品列表
		List<Map<String, Object>> checkInfoList = getCheckInfo(docNo, dataAuth,queryPager);
		map.put("sampleInfoList", checkInfoList);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	 * 获取首检检验单详情
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getInitCheckDetailInfo(String docNo,String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,\n" + 
				"T.DOC_NO,--检验单号\n" + 
				"T7.AREA_NAME,--线体名称\n" + 
				"T.ITEM_MODEL,--机型\n" + 
				"T.MO_NUMBER,--在线制令单\n" + 
				"T8.ITEM_CODE,--产品料号\n" + 
				"T3.GROUP_NAME,--抽检工序\n" + 
				"TO_CHAR(T.CHECK_TIME,'YYYY-MM-DD HH24:mi:ss') AS CHECK_TIME,--审核时间 TO_CHAR(T.QC_END_TIME,'YYYY-MM-DD HH24:mi:ss') AS QC_END_TIME,\n" + 
				"T1.NAME AS CHECK_USER_NAME,--审核人\n" + 
				"T4.VALUE AS TEST_RESULT_NAME,--检验结果\n" + 
				"T5.VALUE AS WORK_CLASS_NAME,--班别\n" + 
				"T2.VALUE AS DOC_STATUS,--状态\n" + 
				"T.IS_STOP,--停线标志\n" + 
				"T6.NAME AS RELIEVE_USER_NAME,--解除停线人员\n" + 
				"TO_CHAR(T.RELIEVE_TIME,'YYYY-MM-DD HH24:mi:ss') AS RELIEVE_TIME, --解除停线时间\n" + 
				"T.RELIEVE_MEMO--解除停线原因\n" +
				" FROM  T_QM_FAI_DOC_INFO T\n" + 
				"LEFT JOIN SY_USER T1 ON T.CHECK_USER = T1.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE='FAI_STATUS_TYPE' AND T2.CODE=T.DOC_STATUS\n" + 
				"LEFT JOIN T_CO_GROUP T3 ON T3.ID = T.QC_GROUP \n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON  T4.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T4.CODE\n" + 
				"LEFT JOIN SY_DICT_VAL T5 ON  T5.DICT_CODE='CALW_GROUP' AND T.WORK_CLASS = T5.CODE\n" + 
				"LEFT JOIN SY_USER T6 ON T.RELIEVE_USER = T6.ID\n" + 
				"LEFT JOIN T_CO_AREA T7 ON T.AREA_ID = T7.ID\n" + 
				"LEFT JOIN T_CO_ITEM T8 ON T.ITEM_CODE_ID = T8.ID \n ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		sqlStr.append("AND T.DOC_NO=:DOC_NO   ");
		params.put("DOC_NO", docNo);
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	

	/**
	 * 获取首检检验单检验方案
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getSchemeInfo(String docNo,String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T.DATA_AUTH,\n" + 
				"T1.SCHEME_NAME,--方案名称\n" + 
				"T2.VALUE AS PRODUCT_STEP_NAME,--生产阶别\n" + 
				"T4.GROUP_NAME AS QC_GROUP,--抽检工序\n" + 
				"T5.VALUE AS PRODUCT_SIDE,--生产面别\n" + 
				"T1.QC_QTY,--抽检数量\n" + 
				"T3.GROUP_NAME,--维修回流工序\n" + 
				"T1.IS_VALID,--有效标志\n" + 
				"T1.TRRIG_SHIFT--每班触发标志\n" + 
				"FROM  T_QM_FAI_DOC_INFO T\n" + 
				"LEFT JOIN T_QM_FAI_SCHEME T1 ON T.SCHEME_ID = T1.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE='PRODUCT_STEP' AND T2.CODE=T1.PRODUCT_STEP\n" + 
				"LEFT JOIN T_CO_GROUP T3 ON T3.ID = T1.REPAIRE_REFLOW_GROUP \n" + 
				"LEFT JOIN T_CO_GROUP T4 ON T4.ID = T1.QC_GROUP \n" + 
				"LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='PRODUCT_SIDE' AND T5.CODE=T1.PRODUCT_SIDE ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		sqlStr.append("AND T.DOC_NO=:DOC_NO   ");
		params.put("DOC_NO", docNo);
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取首检检验单抽检产品
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getCheckInfo(String docNo,String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T.DATA_AUTH,\n" + 
				"T.PRO_SN,--产品SN\n" + 
				"T2.ITEM_CODE,--产品料号\n" + 
				"T2.ITEM_NAME,--产品名称\n" + 
				"T2.ITEM_SPEC,--产品规格\n" + 
				"T5.MODEL_VER,--产品版本\n" + 
				"T.MO_NUMBER,--制令单\n" + 
				"TO_CHAR(T.QC_TIME,'YYYY-MM-DD HH24:mi:ss') AS QC_TIME,--抽检时间\n" + 
				"TO_CHAR(T.TEST_TIME,'YYYY-MM-DD HH24:mi:ss') AS TEST_TIME,--检验时间\n" + 
				"T3.VALUE AS TEST_RESULT_NAME--检验结果\n" + 
				"FROM  T_QM_FAI_SN_INFO T\n" + 
				"LEFT JOIN T_QM_FAI_DOC_INFO T1 ON T.DOC_ID = T1.ID\n" + 
				"LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID =T2.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON  T3.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T3.CODE\n" + 
				"LEFT JOIN T_WIP_TRACKING T4 ON  T4.PRO_SN=T.PRO_SN\n" + 
				"LEFT JOIN T_CO_BOM T5 ON  T4.MODEL_CODE_ID=T5.ID ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		sqlStr.append("AND T1.DOC_NO=:DOC_NO   ");
		params.put("DOC_NO", docNo);
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
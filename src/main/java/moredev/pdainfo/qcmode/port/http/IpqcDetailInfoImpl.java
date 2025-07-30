
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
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
  * 获取IPQC检验详情
 * @author 李长斌
 * 2024-09-30
 */
public class IpqcDetailInfoImpl implements IHttpService<Object> {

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

		List<Map<String, Object>> list = getIpqcDetailInfo(docNo, dataAuth, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		//IPQC检验详情列表
		List<Map<String, Object>> detailInfoList = getDetailInfoList(docNo, dataAuth,queryPager);
		map.put("detailInfoList", detailInfoList);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	 * 获取IPQC检验详情
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getIpqcDetailInfo(String docNo,String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T.DATA_AUTH,\n" + 
				"T.DOC_NO,--检验单号\n" + 
				"T.AREA_SN,--巡检区域\n" + 
				"T3.ITEM_CODE,--产品料号\n" + 
				"T3.ITEM_NAME,--产品名称\n" + 
				"T2.MODEL_VER,--产品版本\n" + 
				"T1.VALUE AS STATUS,--单据状态\n" + 
				"T4.VALUE AS TEST_RESULT_NAME,--检验结果\n" + 
				"T5.NAME AS CREATE_USER,--创建人\n" + 
				"TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:mi:ss') AS CREATE_TIME,--创建时间\n" + 
				"T6.NAME AS EDIT_USER,--修改人\n" + 
				"TO_CHAR(T.EDIT_TIME,'YYYY-MM-DD HH24:mi:ss') AS EDIT_TIME,--修改时间\n" + 
				"T7.NAME AS CHECK_USER,--检验人\n" + 
				"TO_CHAR(T.CHECK_TIME,'YYYY-MM-DD HH24:mi:ss') AS CHECK_TIME,--检验时间\n" + 
				"T8.NAME AS AUDIT_USER,--审核人\n" + 
				"TO_CHAR(T.AUDIT_TIME,'YYYY-MM-DD HH24:mi:ss') AS AUDIT_TIME,--审核时间\n" + 
				"T.REASON,--产生原因\n" + 
				"T.SHORT_ACTION,--短期对策\n" + 
				"T.LONG_ACTION,--长期对策\n" + 
				"T.AUDIT_MEMO --审核意见\n" +
				"FROM  T_QM_IPQC_DOC T\n" + 
				"LEFT JOIN SY_DICT_VAL T1 ON T1.DICT_CODE='DOC_STATUS' AND T1.CODE=T.STATUS\n" + 
				"LEFT JOIN T_CO_BOM T2 ON  T.MODEL_CODE_ID=T2.ID\n" + 
				"LEFT JOIN T_CO_ITEM T3 ON  T2.ITEM_CODE_ID=T3.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON  T4.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T4.CODE\n" + 
				"LEFT JOIN SY_USER T5 ON T.CREATE_USER = T5.ID\n" + 
				"LEFT JOIN SY_USER T6 ON T.EDIT_USER = T6.ID\n" + 
				"LEFT JOIN SY_USER T7 ON T.CHECK_USER = T7.ID\n" + 
				"LEFT JOIN SY_USER T8 ON T.AUDIT_USER = T8.ID ");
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
	 * 获取检验详情列表
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getDetailInfoList(String docNo,String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT \n" + 
				"T2.IPQC_ITEM_CODE,--项目代码\n" + 
				"T2.IPQC_ITEM_NAME,--项目名称\n" + 
				"T2.TEST_RANGE,--值域\n" + 
				"T2.MAX_VALUE,--上限/固定值\n" + 
				"T2.MIN_VALUE,--下限值\n" + 
				"T2.IPQC_ITEM_TYPE,--项目类型\n" + 
				"T2.TEST_CONTENT,--检验内容\n" + 
				"T.ACTUAL_VALUE,--实际值\n" + 
				"T1.VALUE AS TEST_RESULT_NAME,--检验结果\n" + 
				"T.REMARK--备注\n" + 
				"FROM T_QM_IPQC_DOC_ITEM T\n" + 
				"LEFT JOIN SY_DICT_VAL T1 ON  T1.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T1.CODE\n" + 
				"LEFT JOIN T_QM_IPQC_ITEM T2 ON  T.TEST_ITEM_ID=T2.ID ");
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
}
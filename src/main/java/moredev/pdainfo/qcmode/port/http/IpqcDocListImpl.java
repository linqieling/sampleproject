
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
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
 * 获取巡检检验列表数据
 * @author 李长斌
 * 2024-10-31
 */
public class IpqcDocListImpl implements IHttpService<Object> {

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
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
				
		// 检验单号/料号/工单号
		String docNo = context.getRequest().getParameter("queryParam");
		// 单据状态
		String docStatus = context.getRequest().getParameter("status");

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

		List<Map<String, Object>> list = getIpqcDocList(docNo, docStatus, dataAuth, queryPager);
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		DataBaseUtils dBaseUtils = new DataBaseUtils();
		
		//单据状态列表
		List<Map<String, Object>> statusList = dBaseUtils.getDictList("IPQC_DOC_STATUS");
		map.put("statusList", statusList);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		CommonMethod.addPostLog(userId, dataAuth, url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	 * 获取检验列表
	 * 
	 * 
	 * @param docNo 检验单号
	 * @param docStatus 检验单状态
	 * @return
	 */
	private List<Map<String, Object>> getIpqcDocList(String docNo,String docStatus, String dataAuth,PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"	SELECT T.ID,T.DATA_AUTH,\n" + 
				"T.DOC_NO,--检验单号\n" + 
				"T.TEST_RESULT,--检验结果\n" + 
				"T2.VALUE AS TEST_RESULT_NAME,--检验结果名称\n" + 
				"T.STATUS,--单据状态\n" + 
				"T1.VALUE AS STATUS_NAME,--单据状态名称\n" + 
				"T4.ITEM_CODE,--产品料号\n" + 
				"T4.ITEM_NAME,--产品名称\n" + 
				"T4.ITEM_SPEC,--产品规格\n" + 
				"T3.MODEL_VER,--产品版本\n" + 
				"TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd HH24:mi:ss') AS CREATE_TIME ,--创建时间\n" + 
				"T6.AREA_NAME AS AREA_SN ,--巡检区域\n" + 
				"T.IPQC_LEVEL,--严重等级,详情用\n" + 
				"T5.VALUE AS IPQC_LEVEL_NAME,--严重等级名称,详情用\n" + 
				"T.REASON,--产生原因,详情用\n" + 
				"T.SHORT_ACTION,--短期对策,详情用\n" + 
				"T.LONG_ACTION,--长期对策,详情用\n" + 
				"T.AUDIT_MEMO--审核意见,详情用 \n" +
				"FROM T_QM_IPQC_DOC T\n" + 
				"LEFT JOIN SY_DICT_VAL T1 ON T1.DICT_CODE='FAI_STATUS_TYPE' AND T1.CODE=T.STATUS\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON  T2.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T2.CODE\n" + 
				"LEFT JOIN T_CO_BOM T3 ON  T.MODEL_CODE_ID=T3.ID\n" + 
				"LEFT JOIN T_CO_ITEM T4 ON  T3.ITEM_CODE_ID=T4.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='IPQC_LEVEL' AND T5.CODE=T.IPQC_LEVEL\n" + 
				"LEFT JOIN T_CO_AREA T6 ON T6.DATA_AUTH=T.DATA_AUTH AND T6.AREA_SN =T.AREA_SN  \n" + 
				"WHERE T.DATA_AUTH=:DATA_AUTH \n");
		params.put("DATA_AUTH", dataAuth);
		if (!StrKit.isEmpty(docNo)) {
			sqlStr.append("AND (T.DOC_NO LIKE '%' || :DOC_NO || '%'  OR T4.ITEM_CODE LIKE '%' || :DOC_NO || '%' )\n");
			params.put("DOC_NO", docNo);
		}
		
		if (!StrKit.isEmpty(docStatus)) {
			sqlStr.append("AND T.STATUS=:STATUS");
			params.put("STATUS", docStatus);
		}
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}

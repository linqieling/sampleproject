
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
  * 巡检对料记录列表
 * @author 李长斌
 * 2024-09-11
 */
public class InspeRecordImpl implements IHttpService<Object> {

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
				
		// 制令单
		String moNumber = context.getRequest().getParameter("moNumber");
		// 线别
		String areaSn = context.getRequest().getParameter("areaSn");
		// 巡检状态
		String patrolStatus = context.getRequest().getParameter("patrolStatus");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");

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

		List<Map<String, Object>> list = getInspeRecordList(moNumber, areaSn, patrolStatus, itemSn, dataAuth, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	  * 获取巡检对料记录列表
	 * 
	 * @param moNumber    制令单
	 * @param areaSn 线别
	 * @param patrolStatus  巡检状态
	 * @param itemSn   物料SN
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getInspeRecordList(String moNumber, String areaSn, String patrolStatus, String itemSn,
			String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T.MO_NUMBER,T2.AREA_NAME,T.STATUS,T.ITEM_SN,T3.ITEM_CODE,T3.ITEM_NAME , ");
		sqlStr.append(
				" T3.ITEM_SPEC,T.DEVICE_SEQ,T.TABLE_NO,T.LOADPOINT,T.TASK_EMP,TO_CHAR(T.TASK_TIME,'yyyy-MM-dd HH24:mi:ss') TASK_TIME , T.IPSE_RES  ");
		sqlStr.append(" FROM  T_QC_INSPE_LOG T  ");
		sqlStr.append(" LEFT JOIN T_CO_AREA T2 ON T2.ID=T.AREA_ID  ");
		sqlStr.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotEmpty(moNumber)) {
			sqlStr.append(" AND T.MO_NUMBER LIKE '%' || :MO_NUMBER || '%' ");
			params.put("MO_NUMBER", moNumber);
		}
		if (StrKit.isNotEmpty(areaSn)) {
			sqlStr.append(" AND T2.AREA_SN =:AREA_SN  ");
			params.put("AREA_SN", areaSn);
		}
		if (StrKit.isNotEmpty(patrolStatus)) {
			sqlStr.append(" AND T.STATUS=:STATUS  ");
			params.put("STATUS", patrolStatus);
		}
		if (StrKit.isNotEmpty(itemSn)) {
			sqlStr.append(" AND T.ITEM_SN LIKE  '%' || :ITEM_SN || '%' ");
			params.put("ITEM_SN", itemSn);
		}
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
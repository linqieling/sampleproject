
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 原材料标签打印-获取采购入库单列表
 * @author 李长斌
 * 2025-03-17
 */
public class ReceiveDocListImpl implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(ReceiveDocListImpl.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		
		String requestInfo=CommonMethod.paramsString(context.getRequest());
//		logger.error("采购入库单列表进来参数:"+requestInfo);
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}

		List<Map<String, Object>> list = getDocList(dataAuth) ;
//		logger.error("DocList查询结果:"+new Gson().toJson(list));
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	 * 获取采购入库单列表
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getDocList(String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sqlStr = new StringBuffer();
			sqlStr.append(
					"SELECT t.ID,T.DOC_NO,T.DOC_STATUS from T_WMS_RECEIVE_DOC t WHERE t.DOC_STATUS in('1','2')  and t.DOC_TYPE='DJ02'  ");

			sqlStr.append(" AND T.DATA_AUTH=:DATA_AUTH  ");
			sqlStr.append(" ORDER BY T.CREATE_TIME DESC ");
			List<Map<String, Object>> list = null;
			params.put("DATA_AUTH", dataAuth);
			list = daoSupport.queryForMapList(sqlStr.toString(),params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}
}
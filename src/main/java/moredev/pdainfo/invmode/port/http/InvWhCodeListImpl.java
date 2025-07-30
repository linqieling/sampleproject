
package moredev.pdainfo.invmode.port.http;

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

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 盘点作业详情根据单据号获取仓库列表
 * @author 李长斌
 * 2024-09-03
 */
public class InvWhCodeListImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request=context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		//单据号
		String docNo = context.getRequest().getParameter("docNo");

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}
		
		List<Map<String, Object>> list = getWhCodeList(docNo,dataAuth);
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	  * 获取仓库列表
	 * @param docNo 单据号
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getWhCodeList(String docNo,String dataAuth) {
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append("SELECT DISTINCT T.AREA_SN,T.AREA_NAME,T.ID,T.CREATE_TIME  ");
		sqlStr.append(" FROM T_WMS_AREA T  ");
		sqlStr.append(" LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T1.WH_ID = T.ID  ");
		sqlStr.append(" LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_ID = T2.ID  ");
		sqlStr.append(" WHERE T.DATA_AUTH=?  ");
		sqlStr.append(" AND T.AREA_TYPE='1'  ");
		sqlStr.append(" AND T2.DOC_NO = ?  ");
		sqlStr.append(" ORDER BY T.CREATE_TIME ,T.ID,T.AREA_SN,T.AREA_NAME DESC ");
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString(), new Object[] { dataAuth,docNo });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}

package moredev.pdainfo.docmode.port.http;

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

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 获取单据作业中的仓库列表
 * @author 李长斌
 * 2025-02-17
 */
public class DocWhCodeListImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request=context.getRequest();
      
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		//单据号
		String docNo= context.getRequest().getParameter("docNo");
		//单据类型
		String docType= context.getRequest().getParameter("docType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}
		
		List<Map<String, Object>> list = getWhCodeList(docType,dataAuth,docNo);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	  * 获取仓库列表
	 * @param docType 单据类型
	 * @param dataAuth 组织机构
	 * @param docNo 单据号
	 * @return
	 */
	public List<Map<String, Object>> getWhCodeList(String docType,String dataAuth,String docNo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>();
		
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(" SELECT T.AREA_SN,T.AREA_NAME FROM T_WMS_AREA T \n"); 
		sqlStr.append(" WHERE T.DATA_AUTH =:DATA_AUTH  AND T.AREA_TYPE = '1' \n");
		
		if (docType.toUpperCase().equals("DJ02") || docType.toUpperCase().equals("DJ04") 
				|| docType.toUpperCase().equals("DJ05") || docType.toUpperCase().equals("DJ06") ) {
			sqlStr.append("	AND T.ID IN ( SELECT T1.WH_ID FROM t_wms_receive_item T1 \n" + 
					"LEFT JOIN t_wms_receive_doc T2 ON T2.ID=T1.receive_doc_id\n" + 
					"WHERE T2.DOC_NO =:DOC_NO ) \n");
		}
		
		else if (docType.toUpperCase().equals("DJ11") || docType.toUpperCase().equals("DJ12") 
				|| docType.toUpperCase().equals("DJ13") || docType.toUpperCase().equals("DJ14") ) {
			sqlStr.append("	AND T.ID IN ( SELECT T1.WH_ID FROM T_WMS_OUTSTOCK_ITEM T1 WHERE T1.DOC_NO =:DOC_NO ) \n");
		}
		//dj15要单独查过
		else if (docType.toUpperCase().equals("DJ15") ) {
			sqlStr.append("	AND T.ID IN ( SELECT T1.IN_WH_ID AS WH_ID \n" + 
					" FROM T_WMS_ALLOT_ITEM T1 \n" + 
					" LEFT JOIN T_WMS_ALLOT_DOC T2 ON T1.DOC_ID=T2.ID\n" + 
					" WHERE T2.DOC_NO =:DOC_NO\n" + 
					" UNION\n" + 
					" SELECT T1.OUT_WH_ID AS WH_ID\n" + 
					" FROM T_WMS_ALLOT_ITEM T1\n" + 
					" LEFT JOIN T_WMS_ALLOT_DOC T2 ON T1.DOC_ID=T2.ID\n" + 
					" WHERE T2.DOC_NO =:DOC_NO ) \n");
		}
		
		else if (docType.toUpperCase().equals("DJ18") ) {
			sqlStr.append("	AND T.ID IN ( SELECT T1.WH_ID FROM T_WMS_SCRAP_DOC T1 WHERE T1.DOC_NO =:DOC_NO ) \n");
		}
		
		else if (docType.toUpperCase().equals("DJ25") ) {
			sqlStr.append("	AND T.ID IN ( SELECT T1.WH_ID FROM t_qm_recheck_detail T1 WHERE T1.DOC_NO =:DOC_NO ) \n");
		}
		
//		//完工制令单 显示全部仓库
//		else if (docType.toUpperCase().equals("DJ21")) {
//		}
		sqlStr.append(" ORDER BY T.CREATE_TIME\n");
		
		params.put("DATA_AUTH", dataAuth);
		params.put("DOC_NO", docNo);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

}

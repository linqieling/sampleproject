
package moredev.pdainfo.commonmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 * 获取指令列表
 * 
 * @author lcb
 * @Date 2022年10月17日
 */
public class Command implements IHttpService<Object> {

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
		// 仓库
		String whCode = context.getRequest().getParameter("whCode");
		// 单据类型
		String docType = context.getRequest().getParameter("docType");
		//新增来源类型 1 库内作业 ; 3 单据作业 为避免与原先冲突 将2单据作业变为3
		String cmdType=context.getRequest().getParameter("cmdType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		
		
		if (StrKit.isEmpty(cmdType)) {
			cmdType = "2";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}
		
		if (StrKit.isEmpty(whCode) && StrKit.isEmpty(docType)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("仓库和单据类型不能同时为空",languageType));
		}
		List<Map<String, Object>> list;
		DataBaseUtils dbUtil = new DataBaseUtils();
		if (cmdType.equals("1")) {
			list= dbUtil.getRollWorkCommandList(whCode, name, dataAuth);
		}else if (cmdType.equals("3")){
			list= getCommandList(whCode,docType, name, dataAuth);
		}
		else {
			list= dbUtil.getCommandList(whCode,docType, name, dataAuth);
		}
		 
		//此方法也可以去重
//		LinkedHashSet<Map<String, Object>> setList=new LinkedHashSet<Map<String,Object>>(list);
//		List<Map<String, Object>> newList=new ArrayList<Map<String, Object>>(setList); 
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	 * 获取仓库指令列表
	 * 
	 * @param whCode    仓库
	 * @param docType   单据类型
	 * @param loginName
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getCommandList(String whCode, String docType, String loginName, String dataAuth) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		StringBuffer sqlStr = new StringBuffer();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		
			sqlStr.append("SELECT DISTINCT B.TCL_CODE,B.TCL_NAME  ");
			sqlStr.append(" FROM T_WMS_DOC_COMMAND A   ");
			sqlStr.append(" JOIN T_COMMAND_LIST B ON A.COMMAND_SN=B.TCL_CODE  ");
			sqlStr.append(
					"  JOIN T_CO_JOB_CMDLIST T3 ON B.TCL_CODE = T3.CMJ_TCL_CODE  AND A.COMMAND_SET = T3.CMJ_TCS_CODE ");
			sqlStr.append(" JOIN T_CO_JOB T2  ON T3.JOB_ID = T2.ID   JOIN T_CO_USER_JOB T1  ON T1.JOB_ID = T2.ID  ");
			sqlStr.append(" JOIN SY_USER T0 ON T1.USER_ID = T0.ID  ");
			sqlStr.append("  WHERE A.TYPE_SN = ?  AND T0.LOGIN_NAME = ? ");
			sqlStr.append("  AND A.DATA_AUTH = ?   AND B.TCL_CLASSIFY <>'MSD'  ");
			list = daoSupport.queryForMapList(sqlStr.toString(), new Object[] { docType, loginName, dataAuth });
			
			if (list==null || list.size()==0) {
				StringBuffer sqlStr2 = new StringBuffer();
				sqlStr2.append("SELECT DISTINCT A.TCL_CODE,B.TCL_NAME  ");
				sqlStr2.append(" FROM T_COMMAND_SET_DETAIL A   ");
				sqlStr2.append(" JOIN T_COMMAND_LIST B ON A.TCL_CODE=B.TCL_CODE  ");
				sqlStr2.append(" JOIN T_WMS_AREA C ON A.TCS_CODE=C.RELATE_ORDERSET ");
				sqlStr2.append(" JOIN T_CO_JOB_CMDLIST T3 ON B.TCL_CODE = T3.CMJ_TCL_CODE  ");
				sqlStr2.append(" JOIN T_CO_JOB T2  ON T3.JOB_ID = T2.ID   ");
				sqlStr2.append(" JOIN T_CO_USER_JOB T1  ON T1.JOB_ID = T2.ID ");
				sqlStr2.append(" JOIN SY_USER T0 ON T1.USER_ID = T0.ID   ");
				sqlStr2.append("  WHERE  C.AREA_SN= ?  AND T0.LOGIN_NAME = ?  ");
				sqlStr2.append("  AND C.DATA_AUTH = ? ");
				list = daoSupport.queryForMapList(sqlStr2.toString(), new Object[] { whCode, loginName, dataAuth });
			}
			
			
		if (list==null){
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
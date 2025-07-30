
package moredev.pdainfo.patchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 贴片作业--根据线体获取工作中心
 * @author 李长斌
 * 2023-11-15
 */
public class GetPatchWorkStation implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		HttpServletRequest request = context.getRequest();
		
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String areaSn = context.getRequest().getParameter("areaSn");
		String loginName = context.getRequest().getParameter("name");
		String areaId = context.getRequest().getParameter("areaId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		String requestInfo=CommonMethod.paramsString(request,logging);
		try {
			if (StrKit.isEmpty(languageType)) {
				languageType = "zh_CN";
			}
//			String requestInfo=CommonMethod.paramsString(request,logging);
			List<Map<String, Object>> list = getWorkStation(loginName, dataAuth, "2", areaId);
			List<Map<String, Object>> dictList = dataBaseUtils.getDict("TRACK_TYPE");// 获取模板分类数据字典的值
			Map<String, Object> mapDictList = new HashMap<String, Object>();
			mapDictList.put("dict", dictList);
			map.put("contents", list);
			map.put("contentmap", mapDictList);     
			CommonMethod.addLogForPost(url, ip, port, requestInfo,
					new Gson().toJson(Result.success(map)), request);
			return Result.success(map);
		} catch (Exception e) {
			logging.error("========贴片作业===获取工作中心异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("========贴片作业===获取工作中心异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取工作中心失败", languageType)+(e.getMessage()==null ? "" : e.getMessage()));
		}
	}
	
	/**
	 * 根据线体获取工作中心信息
	 * @param loginName
	 * @param dataAuth
	 * @param areaType 区域类型
	 * @param areaSn
	 * @return
	 */
	public List<Map<String, Object>> getWorkStation(String loginName, String dataAuth, String areaType, String areaId) {
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> list1 = new ArrayList<Map<String, Object>>();
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, String> params2 = new HashMap<String, String>();
		Map<String, String> params3 = new HashMap<String, String>();
		StringBuffer sql = new StringBuffer();
		StringBuffer sql1 = new StringBuffer();
		Map<String, String> params1 = new HashMap<String, String>();
		if (StrKit.isNotBlank(areaId)) {
			sql1.append("SELECT T1.VALUE AS LABEL_SORT_VAL,T.AREA_SN AS VALUE, T.AREA_NAME AS NAME FROM T_CO_AREA T "); 
			sql1.append("LEFT JOIN SY_DICT_VAL T1 ON T.TRACK_TYPE=T1.CODE AND T1.DICT_CODE='TRACK_TYPE' ");
			sql1.append("WHERE T.DATA_AUTH=:DATA_AUTH AND T.AREA_TYPE=:AREA_TYPE AND  T.IS_VALID='Y' ");
			params1.put("DATA_AUTH", dataAuth);
			params1.put("AREA_TYPE", areaType);
			sql1.append("AND T.PARENT_ID=:PARENT_ID ORDER BY T.AREA_SN ");
			params1.put("PARENT_ID", areaId);
		if (StrKit.isNotBlank(sql1.toString())) {
			list1 = ServiceFacade.getDaoSupport().queryForMapList(sql1.toString(), params1); 
		}
		
		logging.error("list1的sql:"+sql1.toString());
		logging.error("list1的参数:"+new Gson().toJson(params1));
		logging.error("list1的结果:"+new Gson().toJson(list1));
		for(int i=0;i<list1.size();i++) {
			List<Map<String, Object>> list2 = new ArrayList<Map<String, Object>>();
			List<Map<String, Object>> list3 = new ArrayList<Map<String, Object>>();
			StringBuffer sql2 = new StringBuffer();
			StringBuffer sql3 = new StringBuffer();

			//通过工作中心SN查询是否存在人员配置
				sql2.append("SELECT T.ID FROM T_CO_USER_WORK T ");
				sql2.append("INNER JOIN T_CO_USER_COMPETENCE T2 ON T2.ID = T.COMPETENCE_ID AND T2.DATA_AUTH = T.DATA_AUTH AND T2.PERMISSION_TYPE = '1' ");
				sql2.append(" WHERE T.WORK_CODE = :WORK_CODE ");
				sql2.append("AND T.DATA_AUTH =:DATA_AUTH ");
				params2.put("WORK_CODE",list1.get(i).get("VALUE")+"");
				params2.put("DATA_AUTH",dataAuth);
			
			if (StrKit.isNotBlank(sql2.toString())) {
				list2 = ServiceFacade.getDaoSupport().queryForMapList(sql2.toString(), params2);
			}
			logging.error("list2的sql:"+sql2.toString());
			logging.error("list2的参数:"+new Gson().toJson(params2));
			logging.error("list2的结果:"+new Gson().toJson(list2));
					sql3.append("SELECT T1.VALUE AS LABEL_SORT_VAL,T.AREA_SN AS VALUE, T.AREA_NAME AS NAME FROM T_CO_AREA T "); 
					sql3.append("LEFT JOIN SY_DICT_VAL T1 ON T.TRACK_TYPE=T1.CODE AND T1.DICT_CODE='TRACK_TYPE' ");
					if(list2 != null && list2.size()>0) {
						sql3.append("INNER JOIN T_CO_USER_WORK  T2 ON T2.WORK_CODE = T.AREA_SN AND T2.DATA_AUTH = T.DATA_AUTH ");
						sql3.append("INNER JOIN T_CO_USER_COMPETENCE T3 ON T3.ID = T2.COMPETENCE_ID AND T3.DATA_AUTH = T.DATA_AUTH AND T3.PERMISSION_TYPE = '1' ");
						sql3.append("INNER JOIN SY_USER T4 ON T4.ID = T3.USER_ID ");
					}
					sql3.append("WHERE T.DATA_AUTH=:DATA_AUTH AND T.AREA_TYPE =:AREA_TYPE  AND T.GROUP_CODE IN ( SELECT GROUP_CODE FROM T_CO_GROUP WHERE GROUP_TYPE='6') ");
					params3.put("DATA_AUTH", dataAuth);
					params3.put("AREA_TYPE", areaType);
					if(list2 != null && list2.size()>0) {
						sql3.append("AND T4.LOGIN_NAME = :LOGIN_NAME ");
						params3.put("LOGIN_NAME", loginName);
					}
					sql3.append("AND T.AREA_SN=:AREA_SN ORDER BY T.AREA_SN ");
					params3.put("AREA_SN", list1.get(i).get("VALUE")+"");
			if (StrKit.isNotBlank(sql3.toString())) {
				list3 = ServiceFacade.getDaoSupport().queryForMapList(sql3.toString(), params3);
			}
			logging.error("list3的sql:"+sql3.toString());
			logging.error("list3的参数:"+new Gson().toJson(params3));
			logging.error("list3的结果:"+new Gson().toJson(list3));
			if(list3!=null && list3.size()>0) {
				list.addAll(list3);
			}
			
		}
		logging.error("list最终的结果",new Gson().toJson(list));
		}else {
			List<Map<String, Object>> list3 = new ArrayList<Map<String, Object>>();
			StringBuffer sql3 = new StringBuffer();
			sql3.append("SELECT T1.VALUE AS LABEL_SORT_VAL,T.AREA_SN AS VALUE, T.AREA_NAME AS NAME FROM T_CO_AREA T "); 
			sql3.append("LEFT JOIN SY_DICT_VAL T1 ON T.TRACK_TYPE=T1.CODE AND T1.DICT_CODE='TRACK_TYPE' ");
				sql3.append("INNER JOIN T_CO_USER_WORK  T2 ON T2.WORK_CODE = T.AREA_SN AND T2.DATA_AUTH = T.DATA_AUTH ");
				sql3.append("INNER JOIN T_CO_USER_COMPETENCE T3 ON T3.ID = T2.COMPETENCE_ID AND T3.DATA_AUTH = T.DATA_AUTH AND T3.PERMISSION_TYPE = '1' ");
				sql3.append("INNER JOIN SY_USER T4 ON T4.ID = T3.USER_ID ");
			sql3.append("WHERE T.DATA_AUTH=:DATA_AUTH AND T.AREA_TYPE =:AREA_TYPE  AND T.GROUP_CODE IN ( SELECT GROUP_CODE FROM T_CO_GROUP WHERE GROUP_TYPE='6') ");
			params3.put("DATA_AUTH", dataAuth);
			params3.put("AREA_TYPE", areaType);
				sql3.append("AND T4.LOGIN_NAME = :LOGIN_NAME ");
				params3.put("LOGIN_NAME", loginName);
			sql3.append(" ORDER BY T.AREA_SN ");
	if (StrKit.isNotBlank(sql3.toString())) {
		list3 = ServiceFacade.getDaoSupport().queryForMapList(sql3.toString(), params3);
	}
	logging.error("list3的sql:"+sql3.toString());
	logging.error("list3的参数:"+new Gson().toJson(params3));
	logging.error("list3的结果:"+new Gson().toJson(list3));
	if(list3!=null && list3.size()>0) {
		list.addAll(list3);
	}
		}
			
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
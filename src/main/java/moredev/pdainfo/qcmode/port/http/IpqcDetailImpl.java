
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 获取IPQC检验单详情
 * @author 李长斌
 * 2024-10-31
 */
public class IpqcDetailImpl implements IHttpService<Object> {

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
				
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		HashMap<String, Object> map = new HashMap<String, Object>(16);
		DataBaseUtils utils = new DataBaseUtils();
		//获取样本信息
		List<Map<String, Object>> levelList = utils.getDictList("IPQC_LEVEL");
		map.put("levelList", levelList);
		//获取检验项目类型信息
		List<Map<String, Object>> itemTypeInfoList = getMidItemQtyInfo(docNo, dataAuth);
		map.put("insItem", itemTypeInfoList);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	  * 获取检验项目类型信息
	 * 
	 * @param docNo    检验单号
	 * @param dataAuth
	 */
	public List<Map<String, Object>> getMidItemQtyInfo(String docNo,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "";
            sql = "SELECT T.ID,T.DATA_AUTH,T.DOC_NO,T.IPQC_DOC_ID,T.TEST_ITEM_ID,\n" + 
            		"T.TEST_ITEM_NAME,--项目名称  IPQC巡检检验项目\n" + 
            		"T.TEST_ITEM_CODE,--项目代码\n" + 
            		"T.TEST_ITEM_MAX_VALUE AS MAX_VALUE,--上限值/固定值 IPQC巡检检验项目\n" + 
            		"T.TEST_ITEM_MIN_VALUE AS MIN_VALUE,--下限值 IPQC巡检检验项目\n" + 
            		"T.TEST_RESULT,--检验结果\n" + 
            		"T1.VALUE AS TEST_RESULT_NAME,--检验结果名称\n" + 
            		"T.REMARK,--备注\n" + 
            		"T.TEST_ITEM_TYPE,\n" + 
            		"T3.VALUE AS ITEM_TYPE_NAME,\n" + 
            		"T.TEST_ITEM_RANGE,--值域\n" + 
            		"T4.VALUE AS RANGE_NAME,--值域名称\n" + 
            		"T.ACTUAL_VALUE--实际值\n" + 
            		"FROM T_QM_IPQC_DOC_ITEM T\n" + 
            		"LEFT JOIN SY_DICT_VAL T1 ON  T1.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T1.CODE\n" + 
            		"LEFT JOIN SY_DICT_VAL T3 ON  T3.DICT_CODE='IPQC_ITEM_TYPE' AND T.TEST_ITEM_TYPE = T3.CODE\n" + 
            		"LEFT JOIN SY_DICT_VAL T4 ON  T4.DICT_CODE='TEST_RANGE' AND T.TEST_ITEM_RANGE = T4.CODE\n" + 
            		"WHERE T.DOC_NO=:DOC_NO AND T.DATA_AUTH=:DATA_AUTH ";
        Map<String, String> params = new HashMap<String, String>(16);
        params.put("DATA_AUTH", dataAuth);
        params.put("DOC_NO", docNo);
        List<Map<String, Object>> list = null;
        list = daoSupport.queryForMapList(sql, params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}
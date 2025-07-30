
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 工序过站详情
 * @author 李长斌
 * 2024-06-14
 */
public class ProcessPassDetail implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source=ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 工序
		String groupCode = context.getRequest().getParameter("groupCode");
		// sn
		String proSn = context.getRequest().getParameter("proSn");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getProcessPassDetailList(proSn,groupCode,dataAuth,queryPager) ;
		if (list==null || list.size()==0) {
			return Result.fail(ResponseCode.BAD_REQUEST,"列表无数据");
		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	  * 获取工序过站详情列表
	 * 
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getProcessPassDetailList(String proSn, String groupCode,String dataAuth, PagingUtils queryPager) {
		
			List<Map<String, Object>> list = null;
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sql = new StringBuffer();
			sql.append(
					" SELECT \n" + 
					" T.PRO_SN, --产品SN\n" + 
					" T.ERROR_FLAG,--品质状态  0正常  1不良  2维修  3报废\n" + 
					" T1.VALUE AS ERROR_FLAG_NAME,--品质状态名称\n" + 
					" T.PRO_QTY,--产品数量\n" + 
					" T.NG_QTY,--不良数量\n" + 
					" T.SCRAP_QTY,--报废数量\n" + 
					" T.PRO_LOT,--生产批次\n" + 
					" T2.NAME,--作业员\n" + 
					" TO_CHAR(T.IN_TIME,'YYYY-MM-DD HH:mm:ss') AS IN_TIME,--过站时间\n" + 
					" T.ROUTE_END--流程结束（Y、N）\n" + 
					"  FROM  T_WIP_TRACKING T \n" + 
					" LEFT JOIN SY_DICT_VAL T1 ON T1.DICT_CODE='ERROR_FLAG' AND T1.CODE=T.ERROR_FLAG\n" + 
					" 	LEFT JOIN SY_USER T2 ON T2.ID =  T.CREATE_USER\n" + 
					" WHERE \n" + 
					" T.GROUP_CODE=:GROUP_CODE\n" + 
					" AND T.DATA_AUTH= :DATA_AUTH ");
				
				params.put("DATA_AUTH", dataAuth);
				params.put("GROUP_CODE", groupCode);
				 if (!StrKit.isEmpty(proSn)) {
			        sql.append("  AND T.PRO_SN=:PRO_SN\r\n");
			        params.put("PRO_SN", proSn);
				}
				queryPager.setSql(sql.toString());
				queryPager.setParaMap(params);
				list = queryPager.queryInfoList();
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}

}

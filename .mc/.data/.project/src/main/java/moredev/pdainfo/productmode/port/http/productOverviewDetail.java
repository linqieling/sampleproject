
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 车间生产概况详情
 * @author 李长斌
 * 2024-06-12
 */
public class productOverviewDetail implements IHttpService<Object> {
	
	private static final Logger logger = LoggerFactory.getLogger(productOverviewDetail.class);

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
		// 创建时间
		String createTime = context.getRequest().getParameter("createTime");
		// 车间ID
		String areaId = context.getRequest().getParameter("areaId");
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

//		SimpleDateFormat sdf= new SimpleDateFormat("yyyy/mm/dd");
//		try {
//			Calendar calendar = Calendar.getInstance();
//			Date endDate =sdf.parse(createTime);
//			calendar.setTime(endDate);
//			// 将日期增加一天
//	        calendar.add(Calendar.DATE, 1);
//	        // 获取增加一天后的日期
//	        Date nextDay = calendar.getTime();
//	        createTime = sdf.format(endDate);
//		} catch (ParseException e) {
////			e.printStackTrace();
//			logger.error("解析异常"+e.getMessage());
//		}
		List<Map<String, Object>> list = getProductOverviewDetail(areaId,createTime,dataAuth,queryPager) ;
//		if (list==null || list.size()==0) {
//			return Result.fail(ResponseCode.BAD_REQUEST,"列表无数据");
//		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
//		logger.error("返回:"+new Gson().toJson(map));
		return Result.success(map);
	}
	
	/**
	  * 获取车间生产概况详情
	 * 
	 * @param areaId  车间ID
	 * @param createTime  创建时间
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getProductOverviewDetail(String areaId, String createTime, String dataAuth, PagingUtils queryPager) {
		
			List<Map<String, Object>> list = null;
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sqlStr = new StringBuffer();
			sqlStr.append(
					"	SELECT T.MO_NUMBER, --制令单\n" + 
					"				T1.PROJECT_NO,--工单\n" + 
					"				T3.ITEM_CODE MODEL_CODE,--产品料号\n" + 
					"				T2.MODEL_VER,--产品版本\n" + 
					"				T3.ITEM_NAME,--产品名称\n" + 
					"				T3.ITEM_SPEC,--产品规格\n" + 
					"				T.PRODUCT_SIDE,--生产面别\n" + 
					"				T4.VALUE AS PRODUCT_SIDE_NAME,--生产面别名称\n" + 
					"				TO_CHAR( T.ACTUAL_START_TIME, 'yyyy-MM-dd HH:mi:ss' ) ACTUAL_START_TIME,\n" + 
					"				TO_CHAR( T.CREATE_TIME, 'yyyy-MM-dd HH:mi:ss' ) CREATE_TIME \n" + 
					"				FROM\n" + 
					"				(\n" + 
					"				SELECT\n" + 
					"				TWD.DATA_AUTH,\n" + 
					"				TWD.MO_NUMBER \n" + 
					"				FROM\n" + 
					"				T_WIP_DETAIL TWD\n" + 
					"				INNER JOIN T_CO_AREA CA1 ON CA1.ID = TWD.WORK_STATIONID\n" + 
					"				INNER JOIN T_CO_AREA CA2 ON CA2.ID = CA1.PARENT_ID \n" + 
					"				WHERE \n" + 
					"				TO_CHAR(TWD.CREATE_TIME, 'yyyy/MM/dd') = :CREATE_TIME\n" + 
					"				AND  \n" + 
					"				CA2.PARENT_ID = :AREA_ID--车间ID\n" + 
					"				GROUP BY\n" + 
					"				TWD.DATA_AUTH,\n" + 
					"				TWD.MO_NUMBER \n" + 
					"				) T0\n" + 
					"				INNER JOIN T_PM_MO_BASE T ON T0.MO_NUMBER = T.MO_NUMBER \n" + 
					"				AND T0.DATA_AUTH = T.DATA_AUTH\n" + 
					"				LEFT JOIN T_PM_PROJECT_BASE T1 ON T.PROJECT_ID = T1.ID \n" + 
					"				AND T.DATA_AUTH = T1.DATA_AUTH\n" + 
					"				LEFT JOIN T_CO_BOM T2 ON T.MODEL_CODE_ID = T2.ID \n" + 
					"				LEFT JOIN T_CO_ITEM T3 ON T2.ITEM_CODE_ID = T3.ID\n" + 
					"				LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='PRODUCT_SIDE' AND T.PRODUCT_SIDE=T4.CODE\n" +
					" 				WHERE T.DATA_AUTH =:DATA_AUTH\n");
			
				params.put("CREATE_TIME", createTime);
				params.put("DATA_AUTH", dataAuth);
				params.put("AREA_ID", areaId);

			queryPager.setSql(sqlStr.toString());
			queryPager.setParaMap(params);
//			logger.error("sql："+sqlStr.toString());
//			logger.error("sql参数："+new Gson().toJson(params));
			list = queryPager.queryInfoList();
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
//			logger.error("sql结果："+new Gson().toJson(list));
			return list;
	}
}
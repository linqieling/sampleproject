package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.PagingUtils;
import moredev.datacenter.production.service.ProductRealTimeInfoService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
  * 生产实时信息列表
 * @author 李长斌
 * 2024-06-13
 */
public class ProductRealTimeList implements IHttpService<Object> {

	private static final Logger log = LoggerFactory.getLogger(ProductRealTimeInfoService.class);
	 
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source=ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
//		// 当前IP 添加日志时用
//		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 工单号
		String projectNo = context.getRequest().getParameter("projectNo");
		// 制令单号
		String moNumber = context.getRequest().getParameter("moNumber");
		// 线体ID
		String areaId = context.getRequest().getParameter("areaId");
		// 产品SN
		String projectSn = context.getRequest().getParameter("projectSn");
		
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
		
		if (StrKit.isEmpty(projectNo) && StrKit.isEmpty(moNumber) && StrKit.isEmpty(areaId) && StrKit.isEmpty(projectSn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("列表无数据", "pda_info"));
		}
		
		//projectNo，areaId，moNumber三个条件都不填
		List<Map<String, Object>> moNumberList= new ArrayList<Map<String,Object>>();
		if ((StrKit.isEmpty(projectNo) && StrKit.isEmpty(moNumber) && StrKit.isEmpty(areaId))) {
			moNumberList=getMoNumberBySn(moNumber,projectSn,dataAuth);
			if (moNumberList.size() == 0) {
				return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("该产品SN无对应制令单", "pda_info"));
			}
			
			//制令单为空 取列表中的制令单
			if (StrKit.isEmpty(moNumber)) {
				moNumber = moNumberList.get(0).get("MO_NUMBER").toString() ;
			}
		}else {
			//先通过projectNo，areaId，moNumber去查制令单
			List<Map<String, Object>> tempList=new ArrayList<Map<String,Object>>();
			tempList = getMoNumber(projectNo,areaId,moNumber,dataAuth);
			if (tempList.size() == 0) {
				return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("列表无数据", "pda_info"));
			}
			//制令单为空 取列表中的制令单
			if (StrKit.isEmpty(moNumber)) {
				moNumber = tempList.get(0).get("MO_NUMBER").toString() ;
			}
		}
		
		List<Map<String, Object>> list = new ArrayList<>();
		//返回list
		List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
	        try {
	        	if ((projectSn != null) && !projectSn.equals("")) {
	   			 list = getTrackingSnMsg(projectSn, "", dataAuth);
	            } else {
	           	 list = getMoMsg(moNumber, dataAuth);
	            }
	        	
	            if (list == null || list.size() <= 0) {
	                return Result.fail(ResponseCode.BAD_REQUEST, "列表无数据");
	            }
//
	            for (Map<String, Object> groupMap : list) {
	                Map<String, Object> resMap = new HashMap<String, Object>();
	                // 制令单号
	                resMap.put("MO_NUMBER", moNumber);
	                // 工序
	                resMap.put("GROUP_CODE", groupMap.get("GROUP_CODE")); 
	                // 工序名称
	                resMap.put("GROUP_NAME", groupMap.get("GROUP_NAME")); 
	                // 工序顺序
	                resMap.put("GROUP_SEQ", groupMap.get("GROUP_SEQ")); 
	                resMap.put("NAME", groupMap.get("NAME")); 
	                // 判断是否为返工制令单的投入工序
	                int rwCount = getReworkFlagMsg(moNumber, StrKit.toString(groupMap.get("GROUP_CODE")), dataAuth);
	                if (rwCount != 0) {
	                    resMap.put("RW_FLAG", "Y");
	                } else {
	                    resMap.put("RW_FLAG", "N");
	                }
	                // 根据制令单\工序id获取工序在制的数量
	                List<Map<String, Object>> WipData = getGroupWipQtyMsg(moNumber,
	                        StrKit.toString(groupMap.get("GROUP_CODE")),
	                        StrKit.toInt(StrKit.toString(groupMap.get("GROUP_SEQ")), 0),
	                        dataAuth);
	                if (WipData != null && WipData.size() > 0) {
	                    resMap.put("WIP_NUM", WipData.get(0).get("WIP_NUM")); // WIP数量
	                } else {
	                    resMap.put("WIP_NUM", 0); // WIP数量
	                }
	                List<Map<String, Object>> sticData = getGroupQtyMsg(moNumber, StrKit.toString(groupMap.get("GROUP_ID")), dataAuth);
	                if (sticData != null && sticData.size() > 0) {
	                    resMap.put("PASSNUM", sticData.get(0).get("PASSNUM"));// 过站数量
	                    resMap.put("T_OK_PCS", sticData.get(0).get("T_OK_PCS"));// 二次过站数量
	                    resMap.put("NG_PCS", sticData.get(0).get("NG_PCS"));// 一次不良数量
	                    resMap.put("T_NG_PCS", sticData.get(0).get("T_NG_PCS"));// 二次不良数量
	                    resMap.put("SCRAP_QTY", sticData.get(0).get("SCRAP_QTY"));// 报废数量
	                } else {
	                    resMap.put("PASSNUM", 0);// 过站数量
	                    resMap.put("T_OK_PCS", 0);// 二次过站数量
	                    resMap.put("NG_PCS", 0);// 一次不良数量
	                    resMap.put("T_NG_PCS", 0);// 二次不良数量
	                    resMap.put("SCRAP_QTY", 0);// 报废数量
	                }
	                resMap.put("GROUP_TYPE", groupMap.get("GROUP_TYPE"));
	                resMap.put("DATA_AUTH", groupMap.get("DATA_AUTH"));
	                resList.add(resMap);
	            }
	            return Result.success(source.getProText("获取成功", "default_module"),resList);
	        } catch (Exception ex) {
	            log.error("【ProductRealTimeList】查询失败，失败原因：" + ex.getMessage(), ex);
	            return Result.fail(source.getProText("获取失败", "default_module") + ":" + ex.getMessage());
	        }
	}
	
	/**
	  * 查制令单
	 * @param projectNo 工单号
	 * @param areaId 线体SN
	 * @param moNumber 制令单号
	 * @param dataAuth 组织机构
	 * @return
	 */
	private List<Map<String, Object>> getMoNumber(String projectNo, String areaId, String moNumber,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		   Map<String, String> paramsMap = new HashMap<String, String>();
	       StringBuffer sb=new StringBuffer();
	       sb.append( "SELECT\n" + 
	       		"	T.ID,\n" + 
	       		"	'N' QUERY_FLAG,\n" + 
	       		"	'' QUERY_SN,\n" + 
	       		"	T.DATA_AUTH,\n" + 
	       		"	T6.NAME AS DATA_AUTH_NAME,\n" + 
	       		"	T.MO_NUMBER,\n" + 
	       		"	T.MO_NUMBER MO_NUMBER1,\n" + 
	       		"	T.STATUS,\n" + 
	       		"	T2.MODEL_VER,\n" + 
	       		"	T5.CUSTOMER,\n" + 
	       		"        T5.ID AS CUSTOMER_ID,\n" + 
	       		"	T.MODEL_CODE_ID,\n" + 
	       		"	T7.ITEM_CODE,\n" + 
	       		"	T3.AREA_NAME AREA_SN,\n" + 
	       		"	B.VALUE,--加工面\n" + 
	       		"	T.PRODUCT_SIDE,--加工面\n" + 
	       		"	T.PLAN_QTY,\n" + 
	       		"	T.INPUT_QTY,\n" + 
	       		"	T.OUTPUT_QTY,\n" + 
	       		"	T.SCRAP_QTY,\n" + 
	       		"	T.CREATE_TIME,\n" + 
	       		"        T.PLAN_START_TIME,\n" + 
	       		"	T.ACTUAL_START_TIME,\n" + 
	       		"	T1.PLAN_QTY PRODUCT_COUNT,\n" + 
	       		"	T7.ITEM_NAME,\n" + 
	       		"	T7.ITEM_SPEC,\n" + 
	       		"	T1.PROJECT_NO PROJECT_NO1,\n" + 
	       		"	T1.SALES_NO,\n" + 
	       		"	'1' PRODUCT_SEQ \n" + 
	       		"FROM\n" + 
	       		"	T_PM_MO_BASE T\n" + 
	       		"	LEFT JOIN T_PM_PROJECT_BASE T1 ON T.PROJECT_ID = T1.ID \n" + 
	       		"	LEFT JOIN T_CO_BOM T2 ON T.MODEL_CODE_ID = T2.ID \n" + 
	       		"	LEFT JOIN T_CO_AREA T3 ON T.AREA_ID = T3.ID \n" + 
	       		"	LEFT JOIN SY_DICT_VAL B ON B.CODE = T.PRODUCT_SIDE \n" + 
	       		"	AND B.DICT_CODE = 'PRODUCT_SIDE'\n" + 
	       		"	LEFT JOIN T_CO_CUSTOMER T5 ON T1.CUST_ID = T5.ID\n" + 
	       		"	LEFT JOIN SY_DEPT T6 ON T.DATA_AUTH = T6.ID\n" + 
	       		"	LEFT JOIN T_CO_ITEM T7 ON T2.ITEM_CODE_ID = T7.ID \n" + 
	       		"WHERE  T.DATA_AUTH = :DATA_AUTH\r\n ");
	       paramsMap.put("DATA_AUTH", dataAuth);
	       
	       if (!StrKit.isEmpty(projectNo)) {
		       	sb.append("   AND T1.PROJECT_NO =:PROJECT_NO\r\n");
		       	paramsMap.put("PROJECT_NO", projectNo);
			}
	       
	       if (!StrKit.isEmpty(areaId)) {
		       	sb.append(" AND T3.ID =:AREA_SN\r\n");
		       	paramsMap.put("AREA_SN", areaId);
			}
	       
	       if (!StrKit.isEmpty(moNumber)) {
		       	sb.append(" AND T.MO_NUMBER=:MO_NUMBER\r\n");
		       	paramsMap.put("MO_NUMBER", moNumber);
			}
	       return daoSupport.queryForMapList(sb.toString(), paramsMap);
	}

	/**
	 * 根据SN查制令单号
	 * @param projectSn
	 * @param dataAuth
	 */
	private List<Map<String, Object>>  getMoNumberBySn(String moNumber,String projectSn, String dataAuth) {
	   DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	   Map<String, String> paramsMap = new HashMap<String, String>();
       StringBuffer sb=new StringBuffer();
       sb.append( "SELECT T.MO_NUMBER,T.PRO_SN,T.GROUP_CODE FROM T_WIP_TRACKING T\n" + 
       		"WHERE T.PRO_SN = :PRO_SN   AND T.DATA_AUTH = :DATA_AUTH\r\n ");
       paramsMap.put("PRO_SN", projectSn);
       paramsMap.put("DATA_AUTH", dataAuth);
       if (!StrKit.isEmpty(moNumber)) {
       	sb.append("   AND T.MO_NUMBER =:MO_NUMBER\r\n");
       	paramsMap.put("MO_NUMBER", moNumber);
		}
       return daoSupport.queryForMapList(sb.toString(), paramsMap);
	}

	/**
	  * 根据制令单号获取工序
	 * @param moNumber
	 * @param dataAuth
	 * @return
	 */
	private List<Map<String, Object>> getMoMsg(String moNumber, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		 Map<String, String> paramsMap = new HashMap<String, String>();
        StringBuffer sb=new StringBuffer();
        sb.append( "SELECT T2.GROUP_CODE,T5.NAME,\r\n" +
                "    T4.project_no, t.AREA_ID,  T2.ID GROUP_ID,\r\n" +
                "       T3.GROUP_NAME,\r\n" +
                "       T2.GROUP_SEQ,\r\n" +
                "       T1.TECHNICS_NAME,\r\n" +
                "       T.TECH_ID,\r\n" +
                "       T.MO_NUMBER,\r\n" +
                "       T.DATA_AUTH,\r\n" +
                "       T3.GROUP_TYPE\r\n" +
                "  FROM T_PM_MO_BASE T\r\n" +
                "  LEFT JOIN T_CO_TECHNICS T1\r\n" +
                "    ON T.TECH_ID = T1.ID\r\n" +
                "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2\r\n" +
                "    ON T1.ID = T2.TECH_ID\r\n" +
                "  LEFT JOIN T_CO_GROUP T3\r\n" +
                "    ON T2.GROUP_ID = T3.ID\r\n" +
                "  LEFT JOIN T_PM_PROJECT_BASE T4 ON t.PROJECT_ID=T4.ID \r\n" +
                "  	LEFT JOIN SY_USER T5 ON T5.ID =  T.CREATE_USER \r\n" +
                " WHERE T.DATA_AUTH = :DATA_AUTH\r\n ");
        if (!StrKit.isEmpty(moNumber)) {
        	sb.append("   AND t.MO_NUMBER =:MO_NUMBER\r\n");
        	paramsMap.put("MO_NUMBER", moNumber);
		}
        sb.append(" ORDER BY T2.GROUP_REAL_SEQ\r\n") ;
        paramsMap.put("DATA_AUTH", dataAuth);
        return daoSupport.queryForMapList(sb.toString(), paramsMap);
	}

	 /**
	  * 
	  * @param itemSn
	  * @param whereSql
	  * @param dataAuth
	  * @return
	  */
    public List<Map<String, Object>> getTrackingSnMsg(String itemSn, String whereSql, String dataAuth) {
    	 DaoSupport daoSupport = ServiceFacade.getDaoSupport();
         // ZTF_TODO:2023/9/7 去除组织机构
         // 获取组织机构
//         UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//         String dataAuth = userPrincipal.getDataAuth();
         Map<String, String> paramsMap = new HashMap<String, String>();
         paramsMap.put("itemSn", itemSn);
         paramsMap.put("dataAuth", dataAuth);
         String sql = "SELECT ROUTE_END,\r\n" +
                     "       T.ID,\r\n" +
                     "       T.DATA_AUTH,\r\n" +
                     "       T.MO_NUMBER,\r\n" +
                     "       T.GROUP_CODE,\r\n" +
                     "       T3.GROUP_NAME,\r\n" +
                     "       T.GROUP_SEQ,\r\n" +
                     "       T2.AREA_NAME AREA_SN,\r\n" +
                     "       T.PRO_SN ITEM_SN,\r\n" +
                     "       T.PRO_QTY ITEM_QTY,\r\n" +
                     "       COALESCE(T.NG_QTY, 0) AS NG_QTY,\r\n" +
                     "       T.SCRAP_QTY SCRAP_NUM,\r\n" +
                     "       T.IN_TIME,\r\n" +
                     "       T.PRO_LOT,\r\n" +
                     "       T.ERROR_FLAG,\r\n" +
                     "       A.NAME EMP_NAME,\r\n" +
                     "       T3.GROUP_TYPE\r\n" +
                     "  FROM T_WIP_TRACKING T\r\n" +
                     "  LEFT JOIN SY_USER A\r\n" +
                     "    ON (A.LOGIN_NAME = T.OPERATOR OR A.ID = T.OPERATOR)\r\n" +
                     "  LEFT JOIN T_CO_AREA T1\r\n" +
                     "    ON T.WORK_STATIONID = T1.ID\r\n" +
                     "   AND T.DATA_AUTH = T1.DATA_AUTH\r\n" +
                     "  LEFT JOIN T_CO_AREA T2\r\n" +
                     "    ON T1.PARENT_SN = T2.AREA_SN\r\n" +
                     "   AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" +
                     "  LEFT JOIN T_CO_GROUP T3\r\n" +
                     "    ON T.GROUP_CODE = T3.GROUP_CODE\r\n" +
                     "   AND T.DATA_AUTH = T3.DATA_AUTH\r\n" +
                     " WHERE 1 = 1\r\n"
                     + "   AND T.PRO_SN=:itemSn AND T.DATA_AUTH=:dataAuth \r\n" + whereSql;
         return daoSupport.queryForMapList(sql, paramsMap);
    }
    
    /**
     * @Description: 生产实时信息--该制令单是否为返工制令单
     * @Param: moNumber 制令单
     * @Param: groupCode 工序
     * @Param: dataAuth 组织机构
     */
    public static int getReworkFlagMsg(String moNumber, String groupCode, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT COUNT(1) NUM  FROM T_PM_REWORK_INFO T WHERE T.MO_NUMBER =?   AND T.REWORK_GROUP = ?  AND T.DATA_AUTH =?  ";
        return daoSupport.queryForInt(sql, new Object[]{moNumber, groupCode, dataAuth});
    }
    
    /**
     * @Description: 生产实时信息--根据制令单\工序id获取工序在制的数量
     * @Param: moNumber 制令单
     * @Param: groupId 工序ID
     * @Param: groupSeq 工序顺序
     * @Param: dataAuth 组织机构
     */
    public static List<Map<String, Object>> getGroupWipQtyMsg(String moNumber, String groupId, Integer groupSeq, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT COALESCE(SUM(PRO_QTY), 0) WIP_NUM\r\n" +
                "  FROM T_WIP_TRACKING B\r\n" +
                " WHERE B.MO_NUMBER = ?\r\n" +
                "   AND B.GROUP_CODE = ?\r\n" +
                "   AND B.GROUP_SEQ = ?\r\n" +
                "   AND B.DATA_AUTH = ?";
        return daoSupport.queryForMapList(sql, new Object[]{moNumber, groupId, groupSeq, dataAuth});
    }
    
    /**
     * @Description: 生产实时信息--根据制令单\工序id获取各个工序的数量
     * @Param: moNumber 制令单
     * @Param: groupId 工序ID
     * @Param: dataAuth 组织机构
     */
    public static List<Map<String, Object>> getGroupQtyMsg(String moNumber, String groupId, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = " SELECT \r\n" + 
        		" CASE \r\n" + 
        		"   WHEN COALESCE(SUM(T.OK_QTY + T.NG_QTY), 0) > 0 \r\n" + 
        		"   THEN COALESCE(SUM(T.OK_QTY + T.NG_QTY), 0) \r\n" + 
        		" ELSE COALESCE(SUM(T.NG_QTY), 0) END  PASSNUM,\r\n" + 
        		"                               COALESCE(SUM(T.OK_QTY_2), 0) T_OK_PCS,\r\n" + 
        		"                               COALESCE(SUM(T.NG_QTY), 0) NG_PCS,\r\n" + 
        		"                               COALESCE(SUM(T.NG_QTY_2), 0) T_NG_PCS,\r\n" + 
        		"                               COALESCE(SUM(T.SCRAP_QTY), 0) SCRAP_QTY\r\n" + 
        		"                          FROM T_MID_GROUP_STATISTIC T \r\n" +
                "         WHERE T.MO_NUMBER = ?\r\n" +
                "           AND T.GROUP_ID = ?\r\n" +
                "           AND T.DATA_AUTH = ? ";
        return daoSupport.queryForMapList(sql, new Object[] { moNumber, groupId, dataAuth });
    }
}
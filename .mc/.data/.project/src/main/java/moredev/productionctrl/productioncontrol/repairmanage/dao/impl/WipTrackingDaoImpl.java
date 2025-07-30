package moredev.productionctrl.productioncontrol.repairmanage.dao.impl;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.productionctrl.productioncontrol.repairmanage.dao.WipTrackingDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: WipTrackingDaoImpl //类名
 * @Description: 产品在制表Dao实现类 //描述
 * @Authour: fxy
 * @Data: 2023/4/7 9:48
 */
@Repository
public class WipTrackingDaoImpl extends BaseDaoImpl<WipTracking> implements WipTrackingDao {
    /*
     * @description:产品追溯--产品SN信息
     * @param proSn
     * @param dataAuth
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: fxy
     * @time: 2023/4/7 9:57
     */ 
    @Override
    public List<Map<String, Object>> getProSnMsg(String proSn, String dataAuth) {
        String sql =    "  SELECT T1.PRO_SN, G.GROUP_NAME WT_NEXT_GROUP,     T1.MO_NUMBER,T9.PROJECT_NO,\n" +
                        "  T1.MODEL_CODE,T8.AREA_NAME, \n" +
                        "  T1.PRO_QTY,   T1.PRO_LOT,   F.VALUE AS PRODUCT_SIDE,B.VALUE AS SN_TYPE,   T5.CUSTOMER, \n" +
                        "  T1.GROUP_CODE,H.GROUP_NAME,    T2.NAME as USERNAME,\n" +
                        "  TO_CHAR(T1.IN_TIME,'yyyy-MM-dd hh24:mi:ss') as IN_TIME,    T1.NG_QTY,   T1.SCRAP_QTY, \n" +
                        "  CASE WHEN T1.ROUTE_END='N' THEN '未结束' else '结束' END WT_FINISH_FLAG,    C.VALUE as SC_END,  \n" +
                        "  T4.AREA_NAME as WORK_STATION,   T6.TECHNICS_NAME,    D.VALUE as IS_SCRAP, \n" +
                        "  E.VALUE as IS_REWORK,    T6.ID    FROM T_WIP_TRACKING T1 \n" +
                        "  LEFT JOIN SY_USER T2 ON (T2.LOGIN_NAME = T1.OPERATOR OR T2.ID = T1.OPERATOR) \n" +
                        "  LEFT JOIN T_CO_AREA T4 ON T4.ID = T1.WORK_STATIONID   \n" +
                        "  LEFT JOIN T_CO_AREA T8 ON T8.ID = T4.PARENT_ID    \n" +
                        "  LEFT JOIN T_CO_CUSTOMER T5 ON T5.CUST_CODE = T1.CUST_CODE AND T1.DATA_AUTH=T5.DATA_AUTH  \n" +
                        "  LEFT JOIN T_CO_TECHNICS T6 ON T6.ID =T1.TECH_ID AND T1.DATA_AUTH=T6.DATA_AUTH \n" +
                        "  LEFT JOIN T_PM_MO_BASE T7 ON T1.MO_NUMBER = T7.MO_NUMBER AND T1.DATA_AUTH=T7.DATA_AUTH  \n" +
                        "  LEFT JOIN T_PM_PROJECT_BASE T9 ON t7.PROJECT_ID = T9 .ID AND T9.DATA_AUTH = T7.DATA_AUTH \n" +
                        "  LEFT JOIN SY_DICT_VAL B ON B.CODE = T1.SN_TYPE AND B.DICT_CODE = 'SN_TYPE' \n" +
                        "  LEFT JOIN SY_DICT_VAL C ON C.CODE = T1.SC_END AND C.DICT_CODE = 'YOrN'  \n" +
                        "  LEFT JOIN SY_DICT_VAL D ON D.CODE = T1.IS_SCRAP AND D.DICT_CODE = 'YOrN' \n" +
                        "  LEFT JOIN SY_DICT_VAL E ON E.CODE = T1.IS_REWORK AND E.DICT_CODE = 'YOrN' \n" +
                        "  LEFT JOIN SY_DICT_VAL F ON F.CODE = T7.PRODUCT_SIDE AND F.DICT_CODE = 'PRODUCT_SIDE' \n" +
                        "  LEFT JOIN T_CO_GROUP  G ON T1.NEXT_GROUP_CODE = G.GROUP_CODE  AND T1.DATA_AUTH = G.DATA_AUTH \n" +
                        "  LEFT JOIN T_CO_GROUP  H ON T1.GROUP_CODE = H.GROUP_CODE  AND T1.DATA_AUTH = H.DATA_AUTH \n" +
                        "  WHERE 1=1 AND T1.PRO_SN =:productSn  AND T1.DATA_AUTH =:dataAuth ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("productSn",proSn);
        paramMap.put("dataAuth",dataAuth);
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql,paramMap);
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }


    /*
     * @description:产品追溯--产品SN基础信息
     * @param proSn
     * @param dataAuth
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: gjx
     * @time: 2024/2/4 15:12
     */
    @Override
    public List<Map<String, Object>> getBaseProSnMsg(String proSn, String dataAuth) {
        String sql =    "SELECT\r\n" + 
        		"	T1.PRO_SN AS 产品SN,\r\n" + 
        		"	G.GROUP_NAME  AS 回流工序,\r\n" + 
        		"	T1.MO_NUMBER AS 制令单号,\r\n" + 
        		"	T9.PROJECT_NO AS 工单号,\r\n" + 
        		"	T1.MODEL_CODE AS 产品料号,\r\n" + 
        		"	T8.AREA_NAME AS 线别,\r\n" + 
        		"	T1.PRO_QTY AS 数量,\r\n" + 
        		"	T1.PRO_LOT AS 生产批号,\r\n" + 
        		"	F.VALUE AS 生产面别,\r\n" + 
        		"	B.VALUE AS SN类型,\r\n" + 
        		"	T5.CUSTOMER AS 客户,\r\n" + 
        		"	T1.GROUP_CODE AS 工序编码,\r\n" +
        		"	H.GROUP_NAME AS 工序名称,\r\n" +  
        		"	T2.NAME AS 操作员,\r\n" + 
        		"	TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd hh24:mi:ss') AS 过站时间,\r\n" + 
        		"	T1.NG_QTY AS 不良数,\r\n" + 
        		"	T1.SCRAP_QTY AS 报废数,\r\n" + 
        		"	CASE\r\n" + 
        		"		WHEN T1.ROUTE_END = 'N' THEN '未结束'\r\n" + 
        		"		ELSE '结束'\r\n" + 
        		"	END AS 流程结束,\r\n" + 
        		"	C.VALUE AS 单面产出,\r\n" + 
        		"	T4.AREA_NAME AS 工作中心,\r\n" + 
        		"	T6.TECHNICS_NAME AS 工艺名称,\r\n" + 
        		"	D.VALUE AS 报废标志,\r\n" + 
        		"	E.VALUE AS 返工标志\r\n" + 
        		"FROM\r\n" + 
        		"	T_WIP_TRACKING T1\r\n" + 
        		"LEFT JOIN SY_USER T2 ON\r\n" + 
        		"	(T2.LOGIN_NAME = T1.OPERATOR\r\n" + 
        		"		OR T2.ID = T1.OPERATOR)\r\n" + 
        		"LEFT JOIN T_CO_AREA T4 ON\r\n" + 
        		"	T4.ID = T1.WORK_STATIONID\r\n" + 
        		"LEFT JOIN T_CO_AREA T8 ON\r\n" + 
        		"	T8.ID = T4.PARENT_ID\r\n" + 
        		"LEFT JOIN T_CO_CUSTOMER T5 ON\r\n" + 
        		"	T5.CUST_CODE = T1.CUST_CODE\r\n" + 
        		"	AND T1.DATA_AUTH = T5.DATA_AUTH\r\n" + 
        		"LEFT JOIN T_CO_TECHNICS T6 ON\r\n" + 
        		"	T6.ID = T1.TECH_ID\r\n" + 
        		"	AND T1.DATA_AUTH = T6.DATA_AUTH\r\n" + 
        		"LEFT JOIN T_PM_MO_BASE T7 ON\r\n" + 
        		"	T1.MO_NUMBER = T7.MO_NUMBER\r\n" + 
        		"	AND T1.DATA_AUTH = T7.DATA_AUTH\r\n" + 
        		"LEFT JOIN T_PM_PROJECT_BASE T9 ON\r\n" + 
        		"	t7.PROJECT_ID = T9 .ID\r\n" + 
        		"	AND T9.DATA_AUTH = T7.DATA_AUTH\r\n" + 
        		"LEFT JOIN SY_DICT_VAL B ON\r\n" + 
        		"	B.CODE = T1.SN_TYPE\r\n" + 
        		"	AND B.DICT_CODE = 'SN_TYPE'\r\n" + 
        		"LEFT JOIN SY_DICT_VAL C ON\r\n" + 
        		"	C.CODE = T1.SC_END\r\n" + 
        		"	AND C.DICT_CODE = 'YOrN'\r\n" + 
        		"LEFT JOIN SY_DICT_VAL D ON\r\n" + 
        		"	D.CODE = T1.IS_SCRAP\r\n" + 
        		"	AND D.DICT_CODE = 'YOrN'\r\n" + 
        		"LEFT JOIN SY_DICT_VAL E ON\r\n" + 
        		"	E.CODE = T1.IS_REWORK\r\n" + 
        		"	AND E.DICT_CODE = 'YOrN'\r\n" + 
        		"LEFT JOIN SY_DICT_VAL F ON\r\n" + 
        		"	F.CODE = T7.PRODUCT_SIDE\r\n" + 
        		"	AND F.DICT_CODE = 'PRODUCT_SIDE'\r\n" + 
        		"LEFT JOIN T_CO_GROUP G ON\r\n" + 
        		"	T1.NEXT_GROUP_CODE = G.GROUP_CODE\r\n" + 
        		"	AND T1.DATA_AUTH = G.DATA_AUTH\r\n" + 
        		"LEFT JOIN T_CO_GROUP H ON\r\n" + 
        		"	T1.GROUP_CODE = H.GROUP_CODE\r\n" + 
        		"	AND T1.DATA_AUTH = H.DATA_AUTH\r\n" + 
        		"WHERE\r\n" + 
        		"	1 = 1\r\n" + 
        		"	AND T1.PRO_SN = :productSn\r\n" + 
        		"	AND T1.DATA_AUTH = :dataAuth";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("productSn",proSn);
        paramMap.put("dataAuth",dataAuth);
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }


    /*
     * @description:产品追溯--产品批次信息
     * @param proSn
     * @param dataAuth
     * @return: java.util.List<java.util.Map<java.lang.String,java.lang.Object>>
     * @author: gjx
     * @time: 2024/2/4 15:37
     */
	@Override
	public List<Map<String, Object>> getProLotMsg(String proSn, String dataAuth) {
		String sql =    "SELECT\r\n" + 
				"	T1.PRO_SN AS 产品SN,\r\n" + 
				"	T1.MO_NUMBER AS 制令单号\r\n" + 
				"FROM\r\n" + 
				"	T_WIP_TRACKING T1\r\n" + 
				"WHERE\r\n" + 
				"	1 = 1\r\n" + 
				"	AND T1.PRO_SN = :productSn\r\n" + 
				"	AND T1.DATA_AUTH = :dataAuth";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("productSn",proSn);
        paramMap.put("dataAuth",dataAuth);
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
	}
}

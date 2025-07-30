package moredev.datacenter.production.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonDao;
import moredev.datacenter.production.model.entity.ViewScMoProcessInfo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectDetailVo;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;

/**  
 * @ClassName: MoProTraceDao
 * @Description:单据产品追溯
 * @author ZXM
 * @date 2023-3-17 15:05:23
*/  
public class MoProTraceDao extends CommonDao {

	/**  
	* @Description: 单据产品追溯--同制令单SN数据
	* @param @param moNumber 制令单
	* @param @param dataAuth
	* @param @return    参数  
	* @return Map    返回类型  
	* @author zxm
	* @date 2023年3月17日 
	*/  
	public static  PagingResult<Map<String, Object>> getLotSnMsg(String proSn, String moNumber, String dataAuth,Pager pager) {
		// TODO Auto-generated method stub
		String where="";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		String sql = "SELECT T.PRO_SN , T.MO_NUMBER , T2.PROJECT_NO,T.DATA_AUTH \r\n" + "  FROM T_WIP_TRACKING T\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T1\r\n" + "    ON T1.MO_NUMBER = T.MO_NUMBER\r\n"
				+ "   AND T1.DATA_AUTH = T.DATA_AUTH  LEFT JOIN T_PM_PROJECT_BASE T2\r\n" + 
				"		ON T2.ID=T1.PROJECT_ID\r\n" + " WHERE T.MO_NUMBER = ?\r\n" + "   AND T.DATA_AUTH = ? ";
		if(proSn!=null||!StrKit.toString(proSn).equals("")) {
			where +=" AND T.PRO_SN LIKE '%' || ? || '%' order by T.PRO_SN  ";

			pagingResult =  daoSupport.pageForMapList(sql+where, pager,new Object[]  {moNumber,dataAuth,proSn} );
		}else {

			where +="  order by T.PRO_SN  ";
			pagingResult =  daoSupport.pageForMapList(sql+where, pager,new Object[]  {moNumber,dataAuth} );
		}
		pagingResult.setItems(ServiceFacade.getDaoSupport().convertMapKey(pagingResult.getItems(), MapKeyCaseType.UPPER));
		return pagingResult;
	}
	
	

	/**  
	* @Description: 单据产品追溯--产品SN的基本信息数据
	* @param @param proSn 产品SN
	* @param @param dataAuth
	* @param @return    参数  
	* @return List    返回类型  
	* @author zxm
	* @date 2023年3月17日 
	*/  
	public static List<Map<String,Object>> getProSnMsg(String proSn,String dataAuth) {

		String sql = "SELECT * from V_SC_MO_SN_TRA_INFO t WHERE 1=1 AND T.PRO_SN = ?  AND T.DATA_AUTH = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String,Object>> map =  daoSupport.queryForMapList(sql, new Object[] {proSn,dataAuth});
		map = ServiceFacade.getDaoSupport().convertMapKey(map, MapKeyCaseType.UPPER);
		return map;
	}
	
	/**  
	* @Description: 单据产品追溯--制程tab页信息数据
	* @param @param proSn 产品SN
	* @param @param dataAuth
	* @param @return    参数  
	* @author zxm
	* @date 2023年3月17日 
	*/  
	/*public static  PagingResult<Map<String, Object>> getProcessTab(String proSn, String dataAuth,Pager pager) {
		// TODO Auto-generated method stub
		String where="";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		String sql = "SELECT * FROM V_SC_MO_PROCESS_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=?  ";
		pagingResult =  daoSupport.pageForMapList(sql, pager,new Object[]  {proSn,dataAuth} );
		return pagingResult;
	}*/
	
	
	/**  
	* @Description: 单据产品追溯--制程tab页信息数据
	* @param @param proSn 产品SN
	* @param @param dataAuth
	* @param @return    参数  
	* @author zxm
	* @date 2023年3月27日 
	*/  
	public static List<Map<String, Object>> getProcessTabList(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_PROCESS_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}
	
	
	public  List<ViewScMoProcessInfo> getProcessTabList1(String proSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = " SELECT *\r\n" + 
				"  FROM (SELECT T.ID,\r\n" + 
				"               T.PRO_SN,\r\n" + 
				"               T.DATA_AUTH,\r\n" + 
				"               T.GROUP_CODE,\r\n" + 
				"               T6.GROUP_NAME,\r\n" + 
				"               T.WORK_STATIONSN,\r\n" + 
				"               T.WORK_STATIONNAME,\r\n" + 
				"               T4.AREA_SN,\r\n" + 
				"               T4.AREA_NAME,\r\n" + 
				"               A.VALUE            AS ERROR_FLAG,\r\n" + 
				"               T.MO_NUMBER,\r\n" + 
				"               T10.PROJECT_NO,\r\n" + 
				"               T9.ITEM_CODE       AS MODEL_CODE,\r\n" + 
				"               T7.NAME            AS OPERATOR_USER,\r\n" + 
				"               T.IN_TIME\r\n" + 
				"          FROM T_WIP_DETAIL T\r\n" + 
				"          LEFT JOIN T_CO_AREA T3\r\n" + 
				"            ON T3.ID = T.WORK_STATIONID\r\n" + 
				"           AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"          LEFT JOIN T_CO_AREA T4\r\n" + 
				"            ON T3.PARENT_ID = T4.ID\r\n" + 
				"           AND T4.DATA_AUTH = T3.DATA_AUTH\r\n" + 
				"          LEFT JOIN T_CO_GROUP T6\r\n" + 
				"            ON T6.GROUP_CODE = T.GROUP_CODE\r\n" + 
				"           AND T6.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"          LEFT JOIN SY_USER T7\r\n" + 
				"            ON T7.ID = T.OPERATOR\r\n" + 
				"          LEFT JOIN SY_DICT_VAL A\r\n" + 
				"            ON A.CODE = T.ERROR_FLAG\r\n" + 
				"           AND A.DICT_CODE = 'ERROR_FLAG'\r\n" + 
				"          LEFT JOIN T_CO_BOM T8\r\n" + 
				"            ON T8.ID = T.MODEL_CODE_ID\r\n" + 
				"          LEFT JOIN T_CO_ITEM T9\r\n" + 
				"            ON T8.ITEM_CODE_ID = T9.ID\r\n" + 
				"          LEFT JOIN T_PM_PROJECT_BASE T10\r\n" + 
				"            ON T10.ID = T.PROJECT_ID\r\n" + 
				"         ORDER BY T.IN_TIME ASC) A\r\n" + 
				" WHERE 1 = 1\r\n" + 
				"   AND A.PRO_SN = ?\r\n" + 
				"   AND A.DATA_AUTH = ? ";
		List<ViewScMoProcessInfo> viewScMoProcess = daoSupport.queryForBeanList(sql, new Object[] { proSn, dataAuth },
						ViewScMoProcessInfo.class);
		
		return viewScMoProcess;
		
	}
	
	/**
	 * @Description: 单据产品追溯--人员tab页信息数据
	 * @Param: moNumber 制令单
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getEmpDutyTabList(String moNumber, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_EMP_DUTY_INFO T WHERE T.MO_NUMBER =?  AND T.DATA_AUTH=? ";		
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { moNumber,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--物料tab页信息数据
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getItemTabList(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_ITEM_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--通过首检信息获取单号
	 * @Param: itemSn 母本SN
	 * @Param: dataAuth 组织机构
	 * @Return: Map
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */

	public static List<Map<String, Object>> getFAIproSnInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM T_QM_FAI_SN_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList =  daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}
	/**
	 * @Description: 单据产品追溯--获取品质信息
	 * @Param: itemSn 母本SN
	 * @Param: dataAuth 组织机构
	 * @Return: Map
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */

	public static  PagingResult<Map<String, Object>> getInspectInfo(String docNo, String dataAuth,Pager pager) {
		// TODO Auto-generated method stub
		String where="";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		String sql = " SELECT * FROM V_SC_MO_INSPECT_INFO T  WHERE T.DOC_NO = ?  AND T.DATA_AUTH=?  ";
		pagingResult =  daoSupport.pageForMapList(sql, pager,new Object[]  {docNo,dataAuth} );

		pagingResult.setItems(ServiceFacade.getDaoSupport().convertMapKey(pagingResult.getItems(), MapKeyCaseType.UPPER));
		return pagingResult;
	}
	
	/**
	 * @Description: 单据产品追溯--获取品质信息
	 * @Param: proSn 母本SN
	 * @Param: dataAuth 组织机构
	 * @Return: Map
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getInspectTabList(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_INSPECT_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}
	
	/**
	 * @Description: 单据产品追溯--获取首检品质信息
	 * @Param: proSn 母本SN
	 * @Param: dataAuth 组织机构
	 * @Return: Map
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getFAIInspectList(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_FAI_INSPECT_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList =  daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--设备页信息数据-通过设备
	 * @Param: productSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getDeviceInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_DEVICE_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList =  daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--设备页信息数据-通过FEEDER
	 * @Param: productSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月17日 
	 */
	public static List<Map<String, Object>> getFeederInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_FEEDER_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--質量页信息维修数据
	 * @Param: productSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getRepairInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_REPAIR_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--关键件页信息数据
	 * @Param: productSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月27日 
	 */
	public static List<Map<String, Object>> getKeypInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_KEYP_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 单据产品追溯--辅料制具页信息数据
	 * @Param: productSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: zxm
	 * @ChangeLog:2023年3月17日 
	 */
	public static List<Map<String, Object>> getItemToolInfo(String proSn, String dataAuth) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = " SELECT * FROM V_SC_MO_ITEM_TOOL_INFO T WHERE T.PRO_SN =?  AND T.DATA_AUTH=? ";
		List<Map<String, Object>> mList = daoSupport.queryForMapList(selectSql, new Object[] { proSn,dataAuth });
		mList = ServiceFacade.getDaoSupport().convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

}

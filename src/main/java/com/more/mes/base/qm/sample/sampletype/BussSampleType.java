package com.more.mes.base.qm.sample.sampletype;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年9月16日 下午12:00:54
 */
public class BussSampleType {

	/**
	 * 
	 * @Description:数据唯一性校验 校验规则为 同检验阶别、同项目类型、同抽样方案、同缺陷等级只能设置有一笔数据
	 * @author hqj
	 * @date 2022年9月20日 下午5:56:49
	 * @param testStep
	 * @param testItemType
	 * @param planId
	 * @param errorLevel
	 * @param dataAuth
	 */
	@Deprecated
	public static void isExist(String testStep, String testItemType, String planId, String errorLevel,
			String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();

		String selectSql = "SELECT COUNT(0)  from T_QM_SAMPLE_TYPE WHERE  TEST_STEP=?  AND TEST_ITEM_TYPE=? AND PLAN_ID =? AND ERROR_LEVEL =? AND DATA_AUTH =?";
		int count = daoSupport.queryForInt(selectSql, testStep, testItemType, planId, errorLevel, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同检验阶别、同项目类型、同抽样方案、同缺陷等级只能设置有一笔数据", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:获取抽样方案列表的下拉框选择对象
	 * @author hqj
	 * @date 2022年9月20日 下午5:57:09
	 * @param sampleScheme
	 * @param testStep
	 * @param dataAuth
	 * @return
	 */
	public static List<SelectorDataSourceVo> getPlanId(String sampleScheme, String testStep, String dataAuth) {
		String selectSql = "SELECT T.ID AS VALUE,T.PLAN_NAME AS LABEL  FROM   T_QM_SAMPLING_PLAN T  WHERE T.SAMPLE_SCHEME=? AND t.TEST_STEP =? AND t.DATA_AUTH =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBeanList(selectSql, new Object[] { sampleScheme, testStep, dataAuth },
				SelectorDataSourceVo.class);
	}

	/**
	 * 
	 * @Description:获取AQL值列表的下拉框选择对象
	 * @author hqj
	 * @date 2022年9月20日 下午5:57:36
	 * @param planId
	 * @param dataAuth
	 * @return
	 */
	public static List<SelectorDataSourceVo> getAqlVal(String planId, String dataAuth) {
		String selectSql = "SELECT  DISTINCT AQL_VALUE AS VALUE, AQL_VALUE AS LABEL FROM T_QM_SAMPLING_DETAIL WHERE PLAN_ID = ? AND DATA_AUTH = ? ORDER BY AQL_VALUE";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<SelectorDataSourceVo> result = daoSupport.queryForBeanList(selectSql,
				new Object[] { planId, dataAuth }, SelectorDataSourceVo.class);
		return result;
	}

	/**
	 * 
	 * @Description: 校验是否存在对应的检验水平与水平等级 抽样标准为“C=0抽样标准” 时，无需校验
	 * @author hqj
	 * @date 2022年9月20日 下午5:54:31
	 * @param testLevel
	 * @param testStep
	 * @param sampleScheme
	 * @param testGrade
	 * @param dataAuth
	 */
	public static void isTestLevelExist(String testLevel, String testStep, String sampleScheme, String testGrade,
			String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String countSql = "SELECT COUNT(1) FROM T_QM_SAMPLE_CODE  where TEST_STEP = ? and SAMPLE_SCHEME = ? AND DATA_AUTH = ?  AND TEST_GRADE = ? ";
		String sqlwhere = " AND TEST_LEVEL = ?";
		List<String> params = new ArrayList<String>();
		params.add(testStep);
		params.add(sampleScheme);
		params.add(dataAuth);
		params.add(testGrade);
		if ("0".equals(sampleScheme)) { // 抽样标准为GB/T2828.1-2012 时，需要校验检验水平
			countSql += sqlwhere;
			params.add(testLevel);
		}
		int count = daoSupport.queryForInt(countSql, params.toArray());
		if (count == 0 && !"2".equals(sampleScheme)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("选中的检验阶别与抽样标准下，不存在对应的检验水平或水平等级", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:检验除指定主键外是否存在重复的同检验阶别、同项目类型、同抽样方案、同缺陷等级的数据
	 * @author hqj
	 * @date 2022年10月20日 上午10:02:08
	 * @param testStep
	 * @param testItemType
	 * @param planId
	 * @param errorLevel
	 * @param dataAuth
	 * @param id
	 */
	@Deprecated
	public static void isExist(String testStep, String testItemType, String planId, String errorLevel, String dataAuth,
			String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();

		String selectSql = "SELECT COUNT(0)  from T_QM_SAMPLE_TYPE WHERE  TEST_STEP=?  AND TEST_ITEM_TYPE=? AND PLAN_ID =? AND ERROR_LEVEL =? AND DATA_AUTH =? AND ID != ?";
		int count = daoSupport.queryForInt(selectSql, testStep, testItemType, planId, errorLevel, dataAuth, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同检验阶别、同项目类型、同抽样方案、同缺陷等级只能设置有一笔数据", "default_module"));
		}
	}

	/**
	 * 
	 * @Description: 检验是否存在重复的同检验阶别、同项目类型的数据
	 * @author hqj
	 * @date 2022年10月20日 上午9:58:00
	 * @param testStep
	 * @param testItemType
	 * @param dataAuth
	 */
	public static void isExistSame(String testStep, String testItemType,String sampleScheme,String planId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();

		String selectSql = "SELECT COUNT(1)  from T_QM_SAMPLE_TYPE WHERE  TEST_STEP=?  AND TEST_ITEM_TYPE=?  AND SAMPLE_SCHEME=? AND PLAN_ID=? AND DATA_AUTH =?";
		int count = daoSupport.queryForInt(selectSql, testStep, testItemType, sampleScheme,planId,dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),					
					ServiceFacade.getMessageSource().getProText("同检验阶别、同项目类型、同抽样标准、同抽样方案只能设置有一笔数据", "default_module"));
		}
	}

	/**
	 * 
	 * @Description:检验除指定主键外是否存在重复的同检验阶别、同项目类型的数据
	 * @author hqj
	 * @date 2022年10月20日 上午10:02:08
	 * @param testStep
	 * @param testItemType
	 * @param planId
	 * @param errorLevel
	 * @param dataAuth
	 * @param id
	 */
	public static void isExist(String testStep, String testItemType, String dataAuth,
			String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();

		String selectSql = "SELECT COUNT(0)  from T_QM_SAMPLE_TYPE WHERE  TEST_STEP=?  AND TEST_ITEM_TYPE=?  AND DATA_AUTH =? AND ID != ?";
		int count = daoSupport.queryForInt(selectSql, testStep, testItemType, dataAuth, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同检验阶别、同项目类型只能设置有一笔数据", "default_module"));
		}
	}

	/**  
	* @Description:获取检验水平下拉框数据
	* @param @param planId
	* @param @param dataAuth
	* @param @return    参数  
	* @return List<SelectorDataSourceVo>    返回类型  
	* @author chs
	* @date 2023年5月9日 
	*/  
	public static List<SelectorDataSourceVo> getTestLevel(String testStep,String sampleScheme, String dataAuth) {
		List<SelectorDataSourceVo> qList =null;
		String sql="  SELECT distinct\r\n" + 
				"	T2.code AS VALUE,\r\n" + 
				"	T2.value as LABEL\r\n" + 
				"	FROM\r\n" + 
				"	T_QM_SAMPLE_CODE T  left join SY_DICT_VAL t2 ON T.TEST_LEVEL = T2.CODE AND T2.DICT_CODE = 'TEST_LEVEL'\r\n" + 
				"	WHERE 1=1 \r\n";
		
		if(StrKit.isBlank(testStep)||StrKit.isBlank(sampleScheme)) {
				String sqlWhere = " and t.DATA_AUTH = ? and t.TEST_LEVEL is not null";
				sql += sqlWhere;
			  qList = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {dataAuth},SelectorDataSourceVo.class);
		}else {
			String sqlWhere = "AND t.TEST_STEP = ? AND t.SAMPLE_SCHEME = ? and t.DATA_AUTH = ? ";
			sql += sqlWhere;
			qList = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {testStep,sampleScheme,dataAuth },SelectorDataSourceVo.class);
		}	
		return qList;
	}

	/**  
	* @Description: 获取水平等级下拉框数据   
	* @param @param testStep
	* @param @param sampleScheme
	* @param @param dataAuth
	* @param @return    参数  	
	* @return List<SelectorDataSourceVo>    返回类型  
	* @author chs
	* @date 2023年5月10日 
	*/  
	public static List<SelectorDataSourceVo> getTestGrade(String planId, String dataAuth,String testStep,String sampleScheme) {
		if("1".equals(testStep) && "1".equals(sampleScheme)) {
			List<SelectorDataSourceVo> qList =null;
			String sql= "SELECT DISTINCT COALESCE(test_grade,'T') AS VALUE,COALESCE(test_grade,'T') AS LABEL  from T_QM_SAMPLING_DETAIL WHERE data_auth = ? ";
			String end = "and plan_id = ?";
			String order = " ORDER by VALUE";
			if(StrKit.isBlank(planId)) {
				  qList = ServiceFacade.getDaoSupport().queryForBeanList(sql + order , new Object[] {dataAuth},SelectorDataSourceVo.class);
			}else {
				qList = ServiceFacade.getDaoSupport().queryForBeanList(sql  + end + order, new Object[] {dataAuth,planId},SelectorDataSourceVo.class);
			}	
			return qList;
		}else {
			List<SelectorDataSourceVo> qList =null;
			String sql = "SELECT distinct TEST_GRADE as VALUE,TEST_GRADE AS LABEL "
					+ "from T_QM_SAMPLE_CODE  WHERE TEST_STEP = ? and SAMPLE_SCHEME = ? and data_auth = ?  ORDER BY TEST_GRADE";
			qList = ServiceFacade.getDaoSupport().queryForBeanList(sql  , new Object[] {testStep,sampleScheme,dataAuth},SelectorDataSourceVo.class);
			return qList;
		}

	}

}


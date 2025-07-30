package moredev.productionctrl.empmanage.modelview.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.prduct.model.Ampeliograph;
import com.more.buss.db.prduct.model.EmpAmpeliographGrade;
import com.more.buss.db.prduct.model.Project;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

import moredev.productionctrl.empmanage.model.entity.EmpGrapeFormSub;

/**
 * @ClassName  BussEmpGrape
 * @Description: ...TODO 员工葡萄绩效dao层
 * @version v1.0
 * @author lgh
 * @date 2022年11月23日上午10:29:57
 */
public class BussEmpGrape {

	/**@Description: TODO methods
	 * @param empId 员工ID
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月23日 上午10:46:10
	 */
	public List<Map<String, Object>> getdateInfoYmd(String empId,String empDate) {
		// TODO Auto-generated method stub
		String  sql ="SELECT F.ID AS \"ID\", \r\n" + 
				"	   create_time AS \"CREATE_TIME\", \r\n" + 
				"	   F.DATA_AUTH AS \"DATA_AUTH\", \r\n" + 
				"	   F.EMP_ID AS \"EMP_ID\", \r\n" + 
				"	   (SELECT NAME || '(' || LOGIN_NAME || ')' \r\n" + 
				"		  FROM SY_USER \r\n" + 
				"		 WHERE ID = F.EMP_ID) AS \"EMP_NAME\", \r\n" + 
				"	   (SELECT NAME \r\n" + 
				"		  FROM SY_DEPT \r\n" + 
				"		 WHERE ID = (SELECT DEPT_ID FROM SY_USER WHERE ID = F.EMP_ID)) AS \"DEPT_NAME\", \r\n" + 
				"	   TOTAL_SCORE AS \"TOTAL_SCORE\", \r\n" + 
				"	   to_char(CHECK_DATE, 'yyyy-MM-dd') AS \"CHECK_DATE\", \r\n" + 
				"	   MEMO AS \"MEMO\" \r\n" + 
				"  FROM (SELECT ROW_NUMBER() OVER(PARTITION BY check_date ORDER BY create_time DESC) rn, \r\n" + 
				"			   T_EMP_GRAPE_FORM.* \r\n" + 
				"		  FROM T_EMP_GRAPE_FORM WHERE EMP_ID = ? AND to_char(CHECK_DATE, 'yyyy-MM') = ?) F \r\n" +
				" WHERE rn = 1 \r\n" + 
				"   and EMP_ID = ? \r\n" + 
				"   AND to_char(CHECK_DATE, 'yyyy-MM') = ? ";
		List<Map<String, Object>> list =ServiceFacade.getDaoSupport().queryForMapList(sql,empId,empDate,empId,empDate);
		return list;
	}

	public void delEmpLevelItem(String dataAuth) {
		String sql ="DELETE FROM T_EMP_GRAPE_LEVEL T WHERE T.DATA_AUTH=?";
		ServiceFacade.getDaoSupport().executeSQL(sql,dataAuth);		
	}

	public void saveEmpGrapeLevel(EmpAmpeliographGrade empAmpeliographGrade) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(empAmpeliographGrade);
		
	}

	/**@Description: TODO 获取等级设置
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月23日 下午4:13:23
	 */
	public List<Map<String, Object>> getEmpGrapeLevelInfo(String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT * FROM T_EMP_GRAPE_LEVEL WHERE DATA_AUTH=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,dataAuth);
		return list;
	}

	public int queryOnlyEmpGrapeItem(String dept) {
		// TODO Auto-generated method stub
		String sql ="SELECT COUNT(*) FROM T_EMP_GRAPE_ITEM WHERE EMP_DEPT=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,dept);
		return count;
	}

	public void saveEmpGrapeItem(Project project) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(project);
	}

	public void delEmpGroupItem(String dept) {
		// TODO Auto-generated method stub
		String sql ="DELETE FROM T_EMP_GRAPE_ITEM T WHERE T.EMP_DEPT=? ";
		ServiceFacade.getDaoSupport().executeSQL(sql,dept);
	}

	public List<Map<String, Object>> getGrapeItemInfo(String deptId,String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT EMP_DEPT,ITEM_NAME,SCORE,(SELECT NAME FROM SY_DEPT WHERE ID=EMP_DEPT) AS EMP_DEPT_NAME FROM T_EMP_GRAPE_ITEM WHERE EMP_DEPT=? AND DATA_AUTH=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,deptId,dataAuth);
		return list;
	}

	public List<Map<String, Object>> getEmpGrapeFormId(String empId, String thisDate) {
		// TODO Auto-generated method stub
		String sql ="SELECT ID FROM T_EMP_GRAPE_FORM WHERE EMP_ID=? AND to_char(CHECK_DATE, 'yyyy-MM')=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId,thisDate);
		return list;
	}

	/**@Description: TODO 删除葡萄图主表信息
	 * @param id
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午11:16:28
	 */
	public void delEmpGroupSub(String id) {
		String sql ="DELETE FROM T_EMP_GRAPE_FORM T WHERE T.ID=?";
		ServiceFacade.getDaoSupport().executeSQL(sql,id);		
	
	}
	/**@Description: TODO 删除葡萄图子表信息
	 * @param id
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午11:17:07
	 */
	public void delEmpGroupForm(String id) {
		// TODO Auto-generated method stub
		String sql ="DELETE FROM T_EMP_GRAPE_FORM_SUB T WHERE T.FORM_ID=?";
		ServiceFacade.getDaoSupport().executeSQL(sql,id);	
	}

	public void saveEmpGrapeItem(Ampeliograph ampeliograph) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(ampeliograph);
	}

	public void saveEmpGrapeSub(EmpGrapeFormSub empGrapeFormSub) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(empGrapeFormSub);		
	}

	public List<Map<String, Object>> GetGrapeEmpInfo(String empId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="select EMP_DEPT,ITEM_NAME,SCORE,(SELECT NAME FROM SY_DEPT WHERE ID=EMP_DEPT) AS EMP_DEPTNAME from T_EMP_GRAPE_ITEM WHERE EMP_DEPT=(SELECT DEPT_ID FROM SY_USER WHERE ID=? ) AND DATA_AUTH=? ORDER BY ITEM_NAME ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId,dataAuth);
		return list;
	}

	public List<Map<String, Object>> getGrapeEmpBase(String empId) {
		// TODO Auto-generated method stub
		String sql ="select t2.name as EMP_DEPTNAME,t1.id as EMP_DEPT from sy_user t1 left join sy_dept t2 on t1.dept_id=t2.id where t1.id=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId);
		return list;
	}

	public List<Map<String, Object>> getColorInfo(String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="select ID AS \"ID\",DEPT_ID AS \"DEPT_ID\",CREATE_USER AS \"CREATE_USER\",CREATE_TIME AS \"CREATE_TIME\",EDIT_USER AS \"EDIT_USER\",EDIT_TIME AS \"EDIT_TIME\",DATA_AUTH AS \"DATA_AUTH\",GRAPE_COLOR AS \"GRAPE_COLOR\",GRAPE_SCORE AS \"GRAPE_SCORE\",DATA_VERSION AS \"DATA_VERSION\" from T_EMP_GRAPE_LEVEL WHERE DATA_AUTH=? ORDER BY GRAPE_SCORE DESC ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,dataAuth);
		return list;
	}

	public List<Map<String, Object>> getGrapeDetailSubInfo(String listId) {
		// TODO Auto-generated method stub
		String sql ="SELECT to_char(F.CHECK_DATE, 'yyyy-MM-dd') AS \"CHECK_DATE\",ITEM_NAME AS \"ITEM_NAME\",SCORE AS \"SCORE\",S.MEMO AS \"MEMO\"  from T_EMP_GRAPE_FORM F,T_EMP_GRAPE_FORM_SUB S WHERE F.ID=S.FORM_ID AND S.FORM_ID=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,listId);
		return list;
	}

	public PagingResult<Map<String, Object>> queryData(String dataAuth, String searchDate, String searchEmpId,
			String searchDataAuth, String firstload, McPager page) {
		// TODO Auto-generated method stub
		//ServiceFacade.getUserDetailService().get
		PagingResult<Map<String, Object>> resultList = null;
		String whereSql = "WHERE 1=1 ";
		Map<String, String> map = new HashMap<String, String>();
		if(StrKit.isNotBlank(searchDataAuth)) {
			whereSql += " AND DATA_AUTH=:DATA_AUTH ";
			map.put("DATA_AUTH",searchDataAuth );
		}else {
			whereSql += " AND DATA_AUTH=:DATA_AUTH ";
			map.put("DATA_AUTH",dataAuth);
		}
		if (StrKit.isNotBlank(searchDate)) {
			whereSql += " AND to_char(CHECK_DATE, 'yyyy-MM')=:CHECK_DATE ";
			map.put("CHECK_DATE", searchDate);
		}
		if (StrKit.isNotBlank(searchEmpId)) {
			whereSql += " AND EMP_ID=:EMP_ID ";
			map.put("EMP_ID", searchEmpId);
		}
		String sql = "SELECT CAST(AVG(F.TOTAL_SCORE) as DECIMAL(18,1)) AS \"MONTH_SCORE_VAL\","
				+ "to_char(F.CHECK_DATE,'yyyy-mm') AS \"ASSESS_MONTH_VAL\","
				+ "(SELECT NAME FROM SY_DEPT WHERE ID=(SELECT DEPT_ID FROM SY_USER WHERE ID=F.EMP_ID)) AS \"DEPART_VAL\", "
				+ "F.EMP_ID AS \"EMP_ID\",(SELECT NAME ||'('|| LOGIN_NAME ||')' FROM SY_USER WHERE ID=F.EMP_ID) AS "
				+ "\"PERSON_VAL\" FROM T_EMP_GRAPE_FORM F " + whereSql + " GROUP BY EMP_ID,to_char(F.CHECK_DATE,'yyyy-mm')";
		resultList = ServiceFacade.getDaoSupport().pageForMapList(sql,page,map);
		return resultList;
	}

	public List<Map<String, Object>> getdateInfo(String empId, String checkData) {
		// TODO Auto-generated method stub
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			// TODO Auto-generated method stub
			String sql ="SELECT COALESCE(TOTAL_SCORE,0) AS score,to_char(CHECK_DATE, 'dd') AS dayDate FROM T_EMP_GRAPE_FORM WHERE EMP_ID=? AND to_char(CHECK_DATE, 'yyyy-MM')=? ";
			List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId,checkData);
			return list;
		}else {
			String sql ="SELECT coalesce(TOTAL_SCORE,0) AS score,to_char(CHECK_DATE, 'dd') AS dayDate FROM T_EMP_GRAPE_FORM WHERE EMP_ID=? AND to_char(CHECK_DATE, 'yyyy-MM')=? ";
			List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId,checkData);
			return list;
		}

	}

	public List<Map<String, Object>> getGrapeInfo(String empId, String date, String dataAuth) {
		// TODO Auto-generated method stub
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			String sql ="select ID AS \"ID\", EMP_ID AS \"EMP_ID\", CHECK_DATE AS \"CHECK_DATE\", TOTAL_SCORE as \"SCORE\", MEMO AS \"MEMO\" from T_EMP_GRAPE_FORM WHERE EMP_ID = ? AND CHECK_DATE >= TO_DATE(?, 'YYYY-MM') AND CHECK_DATE < (TO_DATE(?, 'YYYY-MM') + '1 month'::interval)AND DATA_AUTH = ?";
			List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId,date,date,dataAuth);
			return list;
		}else {
			String sql ="select ID AS \"ID\", EMP_ID AS \"EMP_ID\", CHECK_DATE AS \"CHECK_DATE\", TOTAL_SCORE as \"SCORE\", MEMO AS \"MEMO\" from T_EMP_GRAPE_FORM WHERE EMP_ID = ? AND CHECK_DATE >= TO_DATE(?, 'YYYY-MM') AND CHECK_DATE < ADD_MONTHS(TO_DATE(?, 'YYYY-MM'), 1)AND DATA_AUTH = ?";
			List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,empId,date,date,dataAuth);
			return list;
		}
	
	}

	public List<Map<String, Object>> getGrapeInfo(String id) {
		// TODO Auto-generated method stub
		String sql="select ID AS \"ID\",DEPT_ID AS \"DEPT_ID\",CREATE_USER AS \"CREATE_USER\",CREATE_TIME AS \"CREATE_TIME\",EDIT_USER AS \"EDIT_USER\",EDIT_TIME AS \"EDIT_TIME\",DATA_AUTH AS \"DATA_AUTH\",FORM_ID AS \"FORM_ID\",ITEM_NAME AS \"ITEM_NAME\",SCORE AS \"SCORE\",MEMO AS \"MEMO\",DATA_VERSION AS \"DATA_VERSION\" from T_EMP_GRAPE_FORM_SUB WHERE FORM_ID=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,id);
		return list;
	}

	public List<Map<String, Object>> ExeclGrapeInfo(String searchDate, String searchEmpId, String searchDataAuth,
			UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		String whereSql = "WHERE 1=1 ";
		Map<String, Object> map = new HashMap<String, Object>();
		if (StrKit.isNotBlank(searchDate)) {
			whereSql += " AND to_char(CHECK_DATE, 'yyyy-MM')=:CHECK_DATE";
			map.put("CHECK_DATE", searchDate);
		}
		if (StrKit.isNotBlank(searchEmpId)) {
			whereSql += " AND EMP_ID=:EMP_ID";
			map.put("EMP_ID", searchEmpId);
		}
		if (!"".equals(searchDataAuth)) {
			whereSql += " AND DATA_AUTH=:DATA_AUTH";
			map.put("DATA_AUTH", searchDataAuth);
		}else {
			whereSql += " AND DATA_AUTH=:DATA_AUTH";
			map.put("DATA_AUTH", userPrincipal.getDataAuth());
		}
		String sql = "SELECT (SELECT NAME FROM SY_DEPT WHERE ID=F.DATA_AUTH) AS DATA_AUTH ,to_char(F.CHECK_DATE,'yyyy-mm') AS CHECK_DATE,\r\n"
				+ "        (SELECT NAME FROM SY_DEPT WHERE ID=(SELECT DEPT_ID FROM SY_USER WHERE ID=F.EMP_ID)) AS DEMP_NAME,\r\n"
				+ "        (SELECT NAME ||'('|| LOGIN_NAME ||')' FROM SY_USER WHERE ID=F.EMP_ID) AS EMP_NAME,\r\n"
				+ "        CAST(AVG(F.TOTAL_SCORE) as DECIMAL(18,1)) AS TOTAL_SCORE \r\n" + "FROM T_EMP_GRAPE_FORM F "
				+ whereSql + "  GROUP BY EMP_ID,to_char(F.CHECK_DATE,'yyyy-mm') ,DATA_AUTH order by emp_id desc";
		
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql, map);
		return list;
	}
	
	/**
	 * 
	 * @MethodName: getGroupInfoList
	 * @Description: 获取组织机构的工序信息
	 * @author wangxiang
	 * @param dataAuth
	 * @return List<Map<String,Object>>
	 * @date 2023-02-09 16:30:55
	 */
	public List<Map<String, Object>> getGroupInfoList(String dataAuth) {
		
		String sql = "SELECT T.ID, T.GROUP_CODE AS KEY,T.GROUP_NAME AS VALUE,PRODUCT_STEP,V.VALUE \r\n" + 
				" FROM  T_CO_GROUP T \r\n" + 
				" LEFT JOIN SY_DICT_VAL V ON T.PRODUCT_STEP= V.CODE AND V.DICT_CODE='PRODUCT_STEP'\r\n" + 
				" WHERE T.DATA_AUTH = ?  ";
		
		return	ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {dataAuth});
	}

	/**
	 * 
	 * @MethodName: getGroupProductStepList
	 * @Description: 工序阶别
	 * @author wangxiang
	 * @return List<Map<String,Object>>
	 * @date 2023-02-09 16:32:08
	 */
	public List<Map<String, Object>> getGroupProductStepList() {
		
		String sql = "SELECT CODE AS KEY ,VALUE FROM  SY_DICT_VAL  WHERE DICT_CODE='PRODUCT_STEP' ";
				
		return	ServiceFacade.getDaoSupport().queryForMapList(sql);
	}


}

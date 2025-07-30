package moredev.productionctrl.empmanage.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;


import com.more.buss.db.prduct.model.EmpAmpeliographGrade;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;


import moredev.productionctrl.empmanage.dao.EmpGrapeFormDao;


@Repository
public class EmpGrapeFormDaoImpl implements EmpGrapeFormDao {

	private DaoSupport daoSupport =ServiceFacade.getDaoSupport();
	
	@Override
	public List<EmpAmpeliographGrade> getEmpAmpeliographGradeList(String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.GRAPE_COLOR,T.GRAPE_SCORE, T.GRAPE_LEVEL\r\n" + 
				"  FROM T_EMP_GRAPE_LEVEL T\r\n" + 
				" WHERE T.DATA_AUTH = ? \r\n" + 
				" ORDER BY T.GRAPE_SCORE ASC ";
		List<EmpAmpeliographGrade> queryForBeanList = daoSupport.queryForBeanList(sql,new Object[] {dataAuth},EmpAmpeliographGrade.class);
		return queryForBeanList;
	}

	@Override
	public List<Map<String, Object>> getEmpGrapeFormListByUerdId(String userId,String serachMonth, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T.TOTAL_SCORE, T.EMP_ID,T1.NAME EMP_NAME,\r\n" + 
				"               TO_NUMBER(TO_CHAR(T.CHECK_DATE, 'DD')) SINGLE_DAY_DATE, \r\n" + 
				"               TO_CHAR(T.CHECK_DATE,'YYYY') MONTH_DATA, \r\n" + 
				"               TO_CHAR(T.CHECK_DATE,'MM') YEAR_DATA \r\n" + 
				"          FROM T_EMP_GRAPE_FORM T \r\n" + 
				"         LEFT JOIN SY_USER T1\r\n" + 
				"         ON  T.EMP_ID=T1.ID"+
				"  where to_char(t.check_date,'YYYY-mm')=? "+
				"    and T.EMP_ID = ?\r\n" + 
				"   AND T.DATA_AUTH in (select dept_id from sy_data_auth where user_id=? ) \r\n" ;

		List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(sql,serachMonth,userId,dataAuth);
		return queryForMapList;
	}

}

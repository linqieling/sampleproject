package moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.dao;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.more.buss.db.baseinfo.qm.sample.QmSamplingDetail;
import com.more.buss.db.baseinfo.qm.sample.QmSamplingPlan;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo.QmSamplingDetailVo;
import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo.QmSamplingPlanVo;
import moredev.common.cls.commonmode.CommonDao;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年11月4日 下午4:12:29
 */
public class QmSamplingPlanDao extends CommonDao {

	public List<QmSamplingDetailVo> getDetail(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT RE_VALUE,AC_VALUE,AQL_VALUE,SAMPLE_QTY,LETTER,START_QTY,END_QTY,COLUMN_SEQ,"
				+ "ROW_SEQ,TEST_GRADE,INSEPCT_GRADE FROM T_QM_SAMPLING_DETAIL WHERE PLAN_ID = ? ORDER BY ROW_SEQ,COLUMN_SEQ";
		List<QmSamplingDetailVo> qmSamplingPlanDtList = daoSupport.queryForBeanList(selectSql, new Object[] { id },
				QmSamplingDetailVo.class);
		return qmSamplingPlanDtList;
	}

	public QmSamplingPlanVo get(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT PLAN_NAME,SAMPLE_SCHEME,TEST_STEP FROM T_QM_SAMPLING_PLAN WHERE ID = ?";
		QmSamplingPlanVo resultMap = daoSupport.queryForBean(selectSql, new Object[] { id },
				QmSamplingPlanVo.class);
		return resultMap;
	}

	public void deleteDetail(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteDetailSql = "DELETE FROM T_QM_SAMPLING_DETAIL WHERE PLAN_ID = ?";
		daoSupport.executeSQL(deleteDetailSql, id);
	}

	public void delete(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteSql = "DELETE FROM T_QM_SAMPLING_PLAN WHERE ID = ?";
		daoSupport.executeSQL(deleteSql, id);
	}

	public List<Map<String, Object>> getSampleCode(String testStep, String sampleScheme, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT LETTER FROM  T_QM_SAMPLE_CODE  "
				+ "WHERE TEST_STEP = ?  AND SAMPLE_SCHEME =?  AND DATA_AUTH = ? GROUP BY LETTER ORDER BY LETTER ";
		List<Map<String, Object>> resList = daoSupport.queryForMapList(sql,
				new Object[] { testStep, sampleScheme, dataAuth });
		return resList;
	}
	public List<Map<String, Object>> getAddSampleCode(String testStep, String sampleScheme) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT LETTER FROM  T_QM_SAMPLE_CODE  "
				+ "WHERE TEST_STEP = ?  AND SAMPLE_SCHEME =? GROUP BY LETTER ORDER BY LETTER ";
		List<Map<String, Object>> resList = daoSupport.queryForMapList(sql,
				new Object[] { testStep, sampleScheme});
		return resList;
	}
	public void deleteDetailByArr(String[] idArr, UserPrincipal userPrincipal) {
		IWrapper<QmSamplingDetail> dWrapper = WrapperBuilder.create(QmSamplingDetail.class);
		dWrapper.in(QmSamplingDetail::getPlanId, Arrays.asList(idArr));
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.delete(dWrapper);
	}

	public void deleteByArr(String[] idArr, UserPrincipal userPrincipal) {
		IWrapper<QmSamplingPlan> dWrapper = WrapperBuilder.create(QmSamplingPlan.class);
		dWrapper.in(QmSamplingPlan::getId, Arrays.asList(idArr));
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.delete(dWrapper);
	}


}


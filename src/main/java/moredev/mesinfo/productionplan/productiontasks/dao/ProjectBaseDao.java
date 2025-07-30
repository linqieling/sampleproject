package moredev.mesinfo.productionplan.productiontasks.dao;

import cn.hutool.core.convert.Convert;
import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.common.cls.commonmode.CommonDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectSn;
import moredev.mesinfo.productionplan.productiontasks.model.vo.CoBomDetailVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectBaseVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;
import moredev.productionplan.productpointlist.preparemo.model.entity.PmPrepareMoSub;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
 
/**
 * @Description:工单信息数据库操作类
 * @version 1.0
 * @author hqj
 * @date 2022年12月5日 上午11:21:41
 */
public class ProjectBaseDao extends CommonDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 获取产品BOM信息
	 *
	 * @param dataAuth
	 * @param modelCodeId 产品BOM主键
	 * @param productStep 阶别
	 * @return
	 */
	public List<CoBomDetailVo> getCoBomInfo(String dataAuth, String modelCodeId, String productStep) {
		List<Object> whereList = new ArrayList<Object>();
		// 2024/05/25 lj #38580 增加组织机构查询条件 
		String sql = "SELECT T.BOM_ID AS MODEL_CODE_ID,T.PRODUCT_STEP,T2.UNIT,T1.ITEM_CODE,T.ITEM_QTY,T.POINT_LOCATION,"
				+ "T1.ITEM_NAME,T1.ITEM_SPEC,T1.ID AS ITEM_CODE_ID FROM T_CO_BOM_DETAIL T "
				+ "LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID AND T.DATA_AUTH = T1.DATA_AUTH "
				+ "LEFT JOIN T_CO_ITEM_EXTEND T2 ON T.ITEM_CODE_ID = T2.ITEM_ID AND T.DATA_AUTH = T2.DATA_AUTH "
				+ "WHERE T.BOM_ID = ? AND T.DATA_AUTH = ?";
		whereList.add(modelCodeId);
		whereList.add(dataAuth);
		// 判断阶别是否为空
		if (StringUtils.isNotBlank(productStep)) {
			sql += " AND T.PRODUCT_STEP = ? ";
			whereList.add(productStep);
		}
		// 查询数据
		List<CoBomDetailVo> coBomDetailVoList = daoSupport.queryForBeanList(sql,
				whereList.toArray(),
				CoBomDetailVo.class);

		return coBomDetailVoList;

	}

	public long getProjectNoBaseCount(String dataAuth, String projectNo, String id) {
		IWrapper<PmProjectBase> qWrapper = WrapperBuilder.create(PmProjectBase.class);
		qWrapper.eq(PmProjectBase::getProjectNo, projectNo).eq(PmProjectBase::getDataAuth, dataAuth)
				.neq(StrKit.isNotBlank(id), PmProjectBase::getId, id);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public long getProjectSnCount(String dataAuth, String proSn, String id) {
		IWrapper<PmProjectSn> qWrapper = WrapperBuilder.create(PmProjectSn.class);
		qWrapper.eq(PmProjectSn::getDataAuth, dataAuth).eq(PmProjectSn::getProSn, proSn).neq(StrKit.isNotBlank(id),
				PmProjectSn::getId, id);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public long getSysParamCount(String dataAuth) {
		IWrapper<SysParameterIni> qWrapper = WrapperBuilder.create(SysParameterIni.class);
		qWrapper.eq(SysParameterIni::getVrClass, "SMT013").eq(SysParameterIni::getVrValue, "0")
				.eq(SysParameterIni::getDataAuth, dataAuth);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public long getPrepareDocCount(String modelCodeId, String dataAuth) {
		IWrapper<PmPrepareDoc> qWrapper = WrapperBuilder.create(PmPrepareDoc.class);
		qWrapper.eq(PmPrepareDoc::getModelCodeId, modelCodeId)
				.eq(PmPrepareDoc::getDataAuth, dataAuth)
				.eq(PmPrepareDoc::getIsOpen,"Y")
				.eq(PmPrepareDoc::getStatus,"4");
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public CoBarcodeRule getBarCode(String type, String dataAuth) {
		IWrapper<CoBarcodeRule> qWrapper = WrapperBuilder.create(CoBarcodeRule.class);
		qWrapper.eq(CoBarcodeRule::getIsDefault, "Y").eq(CoBarcodeRule::getBarcodeType, type)
				.eq(CoBarcodeRule::getDataAuth, dataAuth);
		CoBarcodeRule coBarcodeRule = daoSupport.queryForBean(qWrapper);
		return coBarcodeRule;
	}

	public List<PmPrepareDoc> getPrepareDocListInfo(String modelCodeId, String dataAuth) {
		IWrapper<PmPrepareDoc> qWrapper = WrapperBuilder.create(PmPrepareDoc.class);
		qWrapper.eq(PmPrepareDoc::getModelCodeId, modelCodeId).eq(PmPrepareDoc::getDataAuth, dataAuth)
				.eq(PmPrepareDoc::getIsOpen, "Y").eq(PmPrepareDoc::getStatus, "4");
		List<PmPrepareDoc> pmPrepareDocs = daoSupport.queryForBeanList(qWrapper);
		return pmPrepareDocs;
	}

	/**
	 *
	 * 是否开启自动领料
	 * @return
	 */
	public int isAutoPushPicking() {
		String sql = "SELECT COUNT(1) FROM t_sys_parameter_ini WHERE vr_class = 'SC002' AND vr_value = '1' ";
		return daoSupport.queryForInt(sql, new Object[]{});
	}

	public List<PmPrepareMoSub> getPrepareDocSubInfo(String docId) {
		String sql = "  SELECT T.ITEM_ID,T3.ITEM_SN,T3.ITEM_NAME,T3.ITEM_TYPE,"
				+ "T3.PRODUCT_STEP,T3.AFFECT_INFO,T.STATUS,T.CHECK_USER,T.CHECK_TIME,T.CHECK_MEMO,"
				+ "T4.NAME CHECK_USER_NAME,T.AUDIT_USER,T.AUDIT_TIME,T.AUDIT_MEMO,T5.NAME AUDIT_USER_NAME "
				+ "FROM T_PM_PREPARE_DOC_SUB T LEFT JOIN T_PM_PREPARE_ITEM_SUB T2 "
				+ "ON T.ITEM_ID = T2.ID  LEFT JOIN T_PM_PREPARE_ITEM T3 "
				+ "ON T2.ITEM_ID = T3.ID LEFT JOIN SY_USER T4 ON T.CHECK_USER = T4.ID LEFT JOIN SY_USER T5 "
				+ "ON T.AUDIT_USER = T5.ID WHERE T.DOC_ID = ?";
		List<PmPrepareMoSub> pmPrepareMoSubs = daoSupport.queryForBeanList(sql, new Object[] { docId },
				PmPrepareMoSub.class);
		return pmPrepareMoSubs;
	}

	public long getProjectSnCountInTrack(String dataAuth, String proSn) {
		IWrapper<WipTracking> qWrapper = WrapperBuilder.create(WipTracking.class);
		qWrapper.eq(WipTracking::getDataAuth, dataAuth).eq(WipTracking::getProSn, proSn);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public PmProjectBaseVo getProjectBaseInfo(String docId) {
		String sql = "SELECT T.ID,T.PROJECT_NO,T.MODEL_CODE_ID,T.MODEL_VER,T.CUST_ID,T.AREA_ID,T.PROJECT_TYPE,T.PLAN_QTY,"
				+ "T.PLAN_DELIVERY_DATE,T.PRODUCT_STEP,T.INPUT_QTY,T.OUTPUT_QTY,T.PLAN_START,T.PLAN_END_TIME,T.ACTUAL_START_TIME,"
				+ "T.ACTUAL_END_TIME,T.SALES_NO,T2.ITEM_NAME,T2.ITEM_SPEC "
				+ "FROM T_PM_PROJECT_BASE T LEFT JOIN T_CO_BOM T1 ON T.MODEL_CODE_ID = T1.ID "
				+ "LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID WHERE T.ID =?";
		PmProjectBaseVo pmProjectBaseVo = daoSupport.queryForBean(sql, new Object[] { docId }, PmProjectBaseVo.class);
		return pmProjectBaseVo;
	}

	public long getDeviceOnlineCount(String docId, String dataAuth) {
		String sql = "SELECT COUNT(0)  FROM T_PM_DEVICE_ONLINE T WHERE T.MO_NUMBER IN (SELECT MO_NUMBER FROM T_PM_MO_BASE T1 WHERE T1.PROJECT_ID = ? AND T1.DATA_AUTH = ?)  AND T.DEVICE_STATUS <> '0'  AND T.DATA_AUTH = ?";
		int count = daoSupport.queryForInt(sql, new Object[] { docId, dataAuth, dataAuth });
		return count;
	}

	public void closeMonumberInfo(String status, String docId, String dataAuth) {
		String updateSql = "UPDATE T_PM_MO_BASE SET STATUS = ? WHERE PROJECT_ID = ? AND DATA_AUTH=?";
		daoSupport.executeSQL(updateSql, new Object[] { status, docId, dataAuth });
	}

	public PmProjectBase getProjectBase(String docId) {
		return daoSupport.find(docId, PmProjectBase.class);
	}

	public long getApsProjectCount(String docId, String dataAuth) {
		String countSql = "SELECT COUNT(0)  FROM T_APS_PLAN_INFO  WHERE PROJECT_ID = ? AND DATA_AUTH = ? ";
		int count = daoSupport.queryForInt(countSql, new Object[] { docId, dataAuth });
		return count;
	}

	public BigDecimal getMoPlanQtySum(String docId, String productStep, String productSide) {
		String sql = "SELECT SUM(T.PLAN_QTY) PLAN_QTY  FROM T_PM_MO_BASE T WHERE T.PROJECT_ID = ?  "
				+ "AND T.PRODUCT_STEP = ? AND T.PRODUCT_SIDE = ? AND T.STATUS != '2' "
				+ "GROUP BY T.PRODUCT_STEP, T.PRODUCT_SIDE";
		BigDecimal sum = Convert.toBigDecimal(daoSupport.queryForObject(sql, new Object[]{docId, productStep, productSide}, BigDecimal.class),BigDecimal.ZERO);
		return sum;
	}
	public BigDecimal getMoPlanQtySum(String docId, String productStep, String productSide,String moId) {
		String sql = "SELECT SUM(T.PLAN_QTY) PLAN_QTY  FROM T_PM_MO_BASE T WHERE T.PROJECT_ID = ?  "
				+ "AND T.PRODUCT_STEP = ? AND T.PRODUCT_SIDE = ?  AND ID <> ? AND T.STATUS != '2' "
				+ "GROUP BY T.PRODUCT_STEP, T.PRODUCT_SIDE";
		BigDecimal sum = Convert.toBigDecimal(daoSupport.queryForObject(sql, new Object[] { docId, productStep, productSide,moId }, BigDecimal.class), BigDecimal.ZERO);
		return sum;
	}

	public static void main(String[] args) {
		String sql = "SELECT T.BOM_ID AS MODEL_CODE_ID,T.PRODUCT_STEP,T2.UNIT,T1.ITEM_CODE,T.ITEM_QTY,T.POINT_LOCATION,"
				+ "T1.ITEM_NAME,T1.ITEM_SPEC,T1.ID AS ITEM_CODE_ID FROM T_CO_BOM_DETAIL T "
				+ "LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID "
				+ "LEFT JOIN T_CO_ITEM_EXTEND T2 ON T.ITEM_CODE_ID = T2.ITEM_ID "
				+ "WHERE T.BOM_ID = ? AND T.PRODUCT_STEP = ?";
//		System.out.println(sql);
	}
	public List numberSegmentPrint(UserPrincipal userPrincipal,String Id){
		String sql = "SELECT T1.ID,T3.ITEM_CODE,T3.ITEM_NAME ,T3.ITEM_SPEC \r\n" + 
				"FROM T_PM_PROJECT_BASE T1\r\n" + 
				"LEFT JOIN T_CO_BOM T2\r\n" + 
				"ON T1.MODEL_CODE_ID = T2.ID AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + 
				"LEFT JOIN T_CO_ITEM T3\r\n" + 
				"ON T2.ITEM_CODE_ID = T3.ID AND T2.DATA_AUTH = T3.DATA_AUTH\r\n" + 
				"WHERE T1.ID = ? ";
		List<Map<String, Object>> res = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(sql, new Object[] {Id}));
		
		return res;
	}
	
	public Boolean proSnPrint(String projectSnId,String userId,Boolean hasPrint) {
		PmProjectSn pmProjectSn = new PmProjectSn();
		// 判断是否为第一次打印
		if(hasPrint) {
			pmProjectSn.setPrintUser(userId);
			pmProjectSn.setPrintTime(new Date());
		}else {
			pmProjectSn.setReprintUser(userId);
			pmProjectSn.setReprintTime(new Date());
		}
		pmProjectSn.setId(projectSnId);
		int rows = daoSupport.update(pmProjectSn);
		return rows > 0 ? true : false;
	}
}


package moredev.systemmodel.datacollection.dao;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
 
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.DbType; 
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;

@Repository
public abstract class DctCommonWbsDaoImpl extends BaseDaoImpl<CoArea> implements IDctCommonWbsDao {
	 private Logger log = LoggerFactory.getLogger(this.getClass());

	@Override
	public CoArea selGroupCode(String workId) {
		String sql = " SELECT T.ID,T.DATA_AUTH,T.AREA_NAME,T.AREA_SN, "
				+ " T.AREA_TYPE,T.GROUP_CODE,T.PRODUCT_STEP,T.TRACK_TYPE, " + " T.PARENT_ID,T1.AREA_SN AS PARENT_SN "
				+ " FROM T_CO_AREA T " + " LEFT JOIN T_CO_AREA T1 "
				+ " ON T.PARENT_ID = T1.ID " + " WHERE T.ID =? OR T.AREA_SN = ? ";

		return getJdbcDaoSupport().queryForBean(sql, new Object[] { workId,workId }, CoArea.class);
	}

	@Override
	public PmMoOnline getOnlineMo(String areaId, String dataAuthId, String moNumber) {
		IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
		qWrapper.eq(StrKit.isNotEmpty(areaId), PmMoOnline::getAreaId, areaId).eq(PmMoOnline::getDataAuth, dataAuthId)
				.eq(StrKit.isNotEmpty(moNumber), PmMoOnline::getMoNumber, moNumber);
		List<PmMoOnline> mList = ServiceFacade.getDaoSupport().queryForBeanList(qWrapper);
		return mList==null||mList.size()==0?null:mList.get(0);
	}

	@Override
	public CoGroup getProcessInfo(String dataAuth, String groupCode) {
		IWrapper<CoGroup> qWrapper = WrapperBuilder.create(CoGroup.class);
		qWrapper.eq(CoGroup::getDataAuth, dataAuth).eq(CoGroup::getGroupCode, groupCode);
		return ServiceFacade.getDaoSupport().queryForBean(qWrapper);

	}

	/**
	 * @Description:获取esop文件地址
	 * @Param: fileCode 文件编码 dataId
	 * @Author: wzy
	 * @ChangeLog: 2021-2-22 wzy 创建方法
	 *
	 */
	@Override
	public CoEsopInfo getEsopFile(String modelCodeId, String proSide, String proStep, String groupId,
			String dataAuth, String isDetault, String isValid) {
		// TODO Auto-generated method stub
		String sql = " SELECT T2.* " + " FROM T_CO_ESOP_MODEL_INFO T "
				+ " LEFT JOIN T_CO_ESOP_FILE_MODEL_INFO_SUB T1 ON T.ID = T1.ESOP_MODEL_ID "
				+ " LEFT JOIN T_CO_ESOP_INFO T2 ON T1.ESOP_FILE_ID = T2.ID " + " WHERE 1=1 ";
		List<Object> list = new ArrayList<Object>();
		if (StrKit.isNotBlank(modelCodeId)) {
			sql += " AND T.MODEL_CODE_ID = ? ";
			list.add(modelCodeId);
		}
		if (StrKit.isNotBlank(proSide)) {
			sql += " AND T.PRODUCT_SIDE = ? ";
			list.add(proSide);
		}
		if (StrKit.isNotBlank(proStep)) {
			sql += " AND T.PRODUCT_STEP = ? ";
			list.add(proStep);
		}
		if (StrKit.isNotBlank(groupId)) {
			sql += " AND T.GROUP_ID = ? ";
			list.add(groupId);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T.DATA_AUTH = ? ";
			list.add(dataAuth);
		}

		if (StrKit.isNotBlank(isValid)) {
			sql += " AND T1.IS_VALID = ? ";
			list.add(isValid);
		}

		if (StrKit.isNotBlank(isDetault)) {
			sql += " AND T1.IS_DEFAULT = ? ";
			list.add(isDetault);
		}

//		sql += " AND T2.DATA_STATUS ='0' ";
		int dbType = ServiceFacade.getDaoSupport().getDbType().getValue();
		if (dbType == DbType.ORACLE.getValue()){
            sql += " AND ROWNUM=1 ";
        } else if(dbType == DbType.POSTGRESQL.getValue()){
            sql += " limit 1 ";
        } else if (dbType == DbType.DM.getValue()){
            sql += " limit 1 ";
        } else {
            // 其他默认ORACLE
            sql += " AND ROWNUM=1 ";
        }
	
		CoEsopInfo coEsopInfo = ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), CoEsopInfo.class);
 
		return coEsopInfo;
	}


}

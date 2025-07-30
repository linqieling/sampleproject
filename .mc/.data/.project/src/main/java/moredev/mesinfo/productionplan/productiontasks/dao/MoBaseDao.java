package moredev.mesinfo.productionplan.productiontasks.dao;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.log.BussLogger;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.common.cls.commonmode.CommonDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.*;
import moredev.mesinfo.productionplan.productiontasks.model.vo.*;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfo;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfoLog;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipLastError;
import moredev.productionctrl.technologymanagement.processflow.model.entity.*;
import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;
import moredev.productionplan.productpointlist.preparedoc.model.vo.PmPrepareDocSubVo;
import moredev.productionplan.productpointlist.preparemo.model.entity.PmPrepareMo;
import moredev.productionplan.productpointlist.preparemo.model.entity.PmPrepareMoSub;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author hqj
 * @version 1.0
 * @Description: 制令单信息数据库查询类
 * @date 2023年2月2日 下午4:34:26
 */
public class MoBaseDao extends CommonDao {

    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    public List<PmMoBase> getMoBaseListByProjectId(String projectId) {
        IWrapper<PmMoBase> qWrapper = WrapperBuilder.create(PmMoBase.class);
        qWrapper.eq(PmMoBase::getProjectId, projectId);
        List<PmMoBase> pmMoBaseList = daoSupport.queryForBeanList(qWrapper);
        return pmMoBaseList;
    }

    public CoBom getCoBomByModelCodeId(String modelCodeId) {
        return daoSupport.find(modelCodeId, CoBom.class);
    }

    public CoItem getCoItemById(String itemCodeId) {
        return daoSupport.find(itemCodeId, CoItem.class);
    }

    public CoTechnicsRouteGroup getStartProcedureByTechId(String techId) {
        IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
        qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId).eq(CoTechnicsRouteGroup::getStartFlag, "Y");
        // 可能会有多到开始工序
        List<CoTechnicsRouteGroup> list = daoSupport.findAll(qWrapper);
        if (list == null || list.isEmpty()) {
            return null;
        } else {
            return list.get(0);
        }
//		return daoSupport.find(qWrapper);
    }

    public CoTechnics getCoTechnicsByTechId(String techId) {
        IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
        qWrapper.eq(CoTechnics::getId, techId);
        return daoSupport.find(qWrapper);
    }

    public CoTechnicsRouteGroup getEndProcedureByTechId(String techId) {
        IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
        qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId).eq(CoTechnicsRouteGroup::getEndFlag, "Y");
        // 可能会有多到结束工序
        List<CoTechnicsRouteGroup> list = daoSupport.findAll(qWrapper);
        if (list == null || list.isEmpty()) {
            return null;
        } else {
            return list.get(0);
        }
//		return daoSupport.find(qWrapper);
    }

    public CoArea getCoAreaById(String areaId) {
        return daoSupport.find(areaId, CoArea.class);
    }

    public PmMoBase getMoBaseById(String id) {
        return daoSupport.find(id, PmMoBase.class);
    }

    public List<CoDeviceVo> getCoDeviceVoByAreaId(String areaId, String areaType, String groupType, String productStep, String techId) {
    	String one = "1";
        if (one.equals(productStep)) {
            String selectSql = "SELECT T1.DEVICE_SEQ,T1.ID,T2.ID AS DEVICE_ID,T2.DEVICE_SN,T2.DEVICE_NAME,T2.DEVICE_TYPE,T6.VALUE AS DEVICE_MODEL,\r\n" +
            		" T3.MO_NUMBER,COALESCE(T3.DEVICE_STATUS,'0') DEVICE_STATUS,T.TRACK_TYPE AS TRACK_TYPE,'N' AS CHECK_THIS_TIME \r\n" +
            		" FROM T_CO_DEVICE T2 LEFT JOIN T_CO_AREA_DEVICE T1 ON T1.DEVICE_ID= T2.ID \r\n" +
            		" LEFT JOIN T_CO_AREA T  ON T.ID= T1.AREA_ID \r\n" +
            		" LEFT JOIN T_PM_DEVICE_ONLINE T3 ON T3.DEVICE_ID=T2.ID  AND T.TRACK_TYPE= T3.TRACK_TYPE \r\n" +
            		" LEFT JOIN T_CO_GROUP T5 ON T5.GROUP_CODE= T.GROUP_CODE AND T5.DATA_AUTH= T.DATA_AUTH \r\n" +
            		" LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE = 'DEVICE_CLASS' AND T6.CODE = T2.DEVICE_MODEL\r\n" +
            		" WHERE T.PARENT_ID=? AND T.AREA_TYPE=? AND T5.GROUP_TYPE=?  ORDER BY T1.DEVICE_SEQ";
            return daoSupport.queryForBeanList(selectSql, new Object[]{areaId, areaType, groupType}, CoDeviceVo.class);
        } else {
            String selectSql = "SELECT T1.DEVICE_SEQ,T1.ID,T2.ID AS DEVICE_ID,T2.DEVICE_SN,T2.DEVICE_NAME,T2.DEVICE_TYPE,T6.VALUE AS DEVICE_MODEL,"
                    + "T3.MO_NUMBER, COALESCE(T3.DEVICE_STATUS, '0') AS DEVICE_STATUS,T.TRACK_TYPE AS TRACK_TYPE,'N' AS CHECK_THIS_TIME,T.AREA_NAME,T1.AREA_ID "
                    + "FROM T_CO_DEVICE T2 LEFT JOIN T_CO_AREA_DEVICE T1 ON T1.DEVICE_ID= T2.ID "
                    + "LEFT JOIN T_CO_AREA T  ON T.ID= T1.AREA_ID "
                    + "LEFT JOIN T_PM_DEVICE_ONLINE T3 ON T3.DEVICE_ID = T2.ID  AND T.TRACK_TYPE = T3.TRACK_TYPE "
                    + "LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T5 ON T5.GROUP_CODE= T.GROUP_CODE AND T5.DATA_AUTH= T.DATA_AUTH "
                    + " LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE = 'DEVICE_CLASS' AND T6.CODE = T2.DEVICE_MODEL \r\n"
                    + "WHERE T.PARENT_ID = ? "
                    + "AND T5.TECH_ID = ? "
                    + "AND T5.START_FLAG = 'Y' "
                    + "AND T5.BRANCH_PROCESS = 'Y' "
                    + "ORDER BY T1.DEVICE_SEQ";
            return daoSupport.queryForBeanList(selectSql, new Object[]{areaId, techId}, CoDeviceVo.class);
        }

    }

    public List<PmProjectDetailVo> getOnlineBomListByProjectId(String projectId, String productStep) {
        List<Object> whereList = new ArrayList<>();
        String selectSql = " SELECT T.ID,T.ITEM_CODE_ID,T.PRODUCT_STEP,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,"
                + "T.ITEM_UNIT,T.POINT_LOCATION,T.ITEM_QTY FROM T_PM_PROJECT_DETAIL T "
                + "LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID WHERE T.PROJECT_ID = ?";
        whereList.add(projectId);
        // 判断阶别是否为空
        if (StringUtils.isNotBlank(productStep)) {
            selectSql += " AND T.PRODUCT_STEP = ? ";
            whereList.add(productStep);
        }
        return daoSupport.queryForBeanList(selectSql, whereList.toArray(), PmProjectDetailVo.class);
    }

    public List<PmMoOnlineLogVo> getMoOnlineLogListByMoId(String moId) {
        String selectSql = "SELECT T.ID, T.MO_NUMBER,TPPB.PROJECT_NO,T.AREA_SN, T6.AREA_NAME,T.MODEL_CODE,\r\n"
                + "T2.ITEM_NAME AS MODEL_NAME,T2.ITEM_SPEC AS MODEL_SPEC,T1.MODEL_VER,T.PRODUCT_STEP,\r\n"
                + "T.PRODUCT_SIDE,T.PLAN_QTY,T.ACTUAL_ONLINE_TIME,T.ONLINE_EMP,T5.NAME AS ONLINE_EMP_NAME,\r\n"
                + "TO_CHAR(T.ONLINE_TIME, 'YYYY-MM-DD HH24:MI:SS') AS ONLINE_TIME_STR FROM T_PM_MO_ONLINE_LOG T \r\n"
                + "LEFT JOIN T_CO_BOM T1 ON T.MODEL_CODE_ID = T1.ID LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID \r\n"
                + "LEFT JOIN SY_USER T5 ON T.ONLINE_EMP = T5.ID \r\n"
                + "LEFT JOIN T_CO_AREA T6 ON T.AREA_ID = T6.ID \r\n"
                + "LEFT JOIN T_PM_PROJECT_BASE TPPB ON TPPB.ID = T.PROJECT_ID\r\n" + "WHERE T.MO_ID = ?";
        return daoSupport.queryForBeanList(selectSql, new Object[]{moId}, PmMoOnlineLogVo.class);
    }

    public List<OnlineItemVo> getOnlineItemList(String modelCodeId, String productStep, String productSide) {
        String selectSql = "SELECT \n" +
                "  T7.ITEM_GENRE AS ITEM_TYPE,\n" +
                "  T3.ITEM_CODE AS MODEL_CODE,\n" +
                "  T3.ITEM_NAME,\n" +
                "  T3.ITEM_SPEC,\n" + 
                "  T6.GROUP_NAME AS GROUP_NAME,\n" +
                "  T2.CONTROL_QTY,\n" +
                "  T2.ITEM_SOURCE,\n" +
                "  A.NAME AS CREATE_USER_NAME,\n" +
                "  T.CREATE_TIME \n" +
                "FROM \n" +
                "  T_CO_TECH_ITEM T \n" +
                "  LEFT JOIN T_CO_TECH_ITEM_SUB T2 ON T.ID = T2.TI_ID \n" +
                "  LEFT JOIN T_CO_ITEM T3 ON T3.ID = T2.ITEM_CODE_ID \n" +
                "  LEFT JOIN SY_USER A ON A.ID = T.CREATE_USER \n" +
                "  LEFT JOIN T_CO_GROUP T6 ON T.GROUP_ID = T6.ID \n" +
                "\tLEFT JOIN T_CO_ITEM_EXTEND T7 ON T3.ID = T7.ITEM_ID\n" +
                "WHERE \n" +
                "  T.MODEL_CODE_ID = ? \n" +
                "  AND T.PRODUCT_STEP = ?";
        List<String> paramList = new ArrayList();
        paramList.add(modelCodeId);
        paramList.add(productStep);
        if (StrKit.isNotBlank(productSide)) {
            selectSql += " AND T.PRODUCT_SIDE = ?";
            paramList.add(productSide);
        }
        return daoSupport.queryForBeanList(selectSql, paramList.toArray(), OnlineItemVo.class);
    }

    public List<StandTimeVo> getStandTimeList(String moId) {
        String selectSql = "SELECT T1.MO_NUMBER,T3.ITEM_CODE,T2.MODEL_VER,T.PRODUCT_SIDE,T.STANDARD_TIME STAND_TIME FROM T_CO_STANDARD_TIME T "
                + " JOIN T_PM_MO_BASE T1 ON T1.MODEL_CODE_ID = T.MODEL_CODE_ID "
                + " JOIN T_CO_BOM T2 ON T2.ID = T1.MODEL_CODE_ID "
                + " JOIN T_CO_ITEM T3 ON T2.ITEM_CODE_ID = T3.ID WHERE T1.ID = ?";
        return daoSupport.queryForBeanList(selectSql, new Object[]{moId}, StandTimeVo.class);
    }

	public List<EsopInfoVo> getEsopInfoList(String moId, String techId) {
		String selectSql = "SELECT T2.FILE_CODE,T2.FILE_NAME,T2.FILE_VER,T5.GROUP_NAME,T2.ANNEX AS ANNEX_GROUP, "
                + "T.IS_DEFAULT,T.IS_VALID FROM T_CO_ESOP_FILE_MODEL_INFO_SUB T "
                + "INNER JOIN T_CO_ESOP_MODEL_INFO T1 ON  T.ESOP_MODEL_ID = T1.ID "
                + "INNER JOIN T_CO_ESOP_INFO T2 ON T.ESOP_FILE_ID =T2.ID "
                + "INNER JOIN T_PM_MO_BASE T3 ON T3.MODEL_CODE_ID = T1.MODEL_CODE_ID AND T1.PRODUCT_STEP = T3.PRODUCT_STEP AND T1.PRODUCT_SIDE = T3.PRODUCT_SIDE "
				+ "INNER JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON  T4.GROUP_ID = T1.GROUP_ID "
				+ "INNER JOIN T_CO_GROUP T5 ON T4.GROUP_ID = T5.ID WHERE T3.ID = ? AND T4.TECH_ID = ?";
        /*
         * String selectSql =
         * "SELECT T2.FILE_CODE,T2.FILE_NAME,T2.FILE_VER,T5.GROUP_NAME,T2.ANNEX, " +
         * "T1.IS_DEFAULT,T1.IS_VALID FROM T_CO_ESOP_FILE_MODEL_INFO_SUB T " +
         * "LEFT JOIN T_CO_ESOP_MODEL_INFO T1 ON  T.ESOP_MODEL_ID = T1.ID " +
         * "LEFT JOIN T_CO_ESOP_INFO T2 ON T.ESOP_FILE_ID =T2.ID " +
         * "LEFT JOIN T_PM_MO_BASE T3 ON T3.MODEL_CODE_ID = T1.MODEL_CODE_ID AND T1.PRODUCT_STEP = T3.PRODUCT_STEP AND T1.PRODUCT_SIDE = T3.PRODUCT_SIDE "
         * + "LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4 ON T4.TECH_ID = T3.TECH_ID LEFT " +
         * "JOIN T_CO_GROUP T5 ON T4.GROUP_ID = T5.ID WHERE T3.ID = ?";
         */
		List<EsopInfoVo> esopInfoVos = daoSupport.queryForBeanList(selectSql, new Object[] { moId, techId },
				EsopInfoVo.class);
		for (EsopInfoVo esopInfoVo : esopInfoVos) {
			if (StrKit.isNotBlank(esopInfoVo.getAnnexGroup())) {
				List<String> annex = getAnnexByFileGroupId(esopInfoVo.getAnnexGroup());
				esopInfoVo.setAnnex(annex);
			}
		}
		return esopInfoVos;
    }

	private List<String> getAnnexByFileGroupId(String annexGroup) {
		List<String> res = null;
		if (StrKit.isNotBlank(annexGroup)) {
		String selectSql = "SELECT ID FROM MS_UPLOAD_FILE T WHERE T.GROUP_ID = ?";
			List<Map<String, Object>> queryForMapList = daoSupport.queryForMapList(selectSql,
					new Object[] { annexGroup });
			res = new ArrayList<String>(queryForMapList.size());
			for (Map<String, Object> map : queryForMapList) {
				res.add(StrKit.toString(map.get("ID")));
			}
		}
		return res;
	}

	public List<MaterialDetaiVo> getLoadpointList(String modelCodeId, String productSide, String deviceSeq,
                                                  String trackType, String dataAuth, String areaId) {
        List<Object> whereList = new ArrayList<Object>();
        // 2024/04/24 lj #37823 原连表条件使用 T_CO_MATERIAL_TABLE(T5).PRODUCT_SIDE = T_CO_BOM_DETAIL(S).PRODUCT_STEP 导致查询错误，改为条件T_CO_BOM_DETAIL(T5).PRODUCT_STEP = 1
        String selectSql = "SELECT T.ID,\r\n" +
        		"       S.TABLE_NAME,\r\n" +
        		"       S.TABLE_TYPE,\r\n" +
        		"       T.DEVICE_TYPE    DEVICE_TYPE_NAME,\r\n" +
        		"       B.ITEM_CODE,\r\n" +
        		"       T.ITEM_CODE_ID,\r\n" +
        		"       T.DEVICE_SEQ,\r\n" +
        		"       T.TABLE_NO,\r\n" +
        		"       T.LOADPOINT,\r\n" +
        		"       T.CHANEL_SN,\r\n" +
        		"       T.POINT_QTY,\r\n" +
        		"       T.POINT_LOCATION,\r\n" +
        		"       T.IS_TRAY,\r\n" +
        		"       T.IS_SKIP,\r\n" +
        		"       T.TRACK_TYPE,\r\n" +
        		"       T.GROUP_SN       GROUP_SN_NAME,\r\n" +
        		"       T.GROUP_SN,\r\n" +
        		"       T.FEEDER_SPEC,\r\n" +
        		"       B.ITEM_NAME,\r\n" +
        		"       B.ITEM_SPEC,\r\n" +
        		"       T3.VALUE         AS ITEM_GROUP,\r\n" +
        		"       T.MT_ID,\r\n" +
        		"       CASE \r\n" +
        		"         WHEN T5.ID IS NOT NULL  THEN 'Y'\r\n" +
        		"         ELSE 'N'\r\n" +
        		"       END AS IS_BOM\r\n" +
        		"  FROM T_CO_MATERIAL_DETAIL T\r\n" +
        		"  JOIN T_CO_MATERIAL_TABLE S\r\n" +
        		"    ON S.ID = T.MT_ID\r\n" +
        		"  JOIN T_CO_MATERIAL_LINE A\r\n" +
        		"    ON A.MT_ID = S.ID\r\n" +
        		"  JOIN T_CO_ITEM B\r\n" +
        		"    ON B.ID = T.ITEM_CODE_ID\r\n" +
        		"  LEFT JOIN SY_DICT_VAL T2\r\n" +
        		"    ON S.TABLE_TYPE = T2.CODE\r\n" +
        		"   AND T2.DICT_CODE = 'MT_TYPE'\r\n" +
        		"  LEFT JOIN SY_DICT_VAL T3\r\n" +
        		"    ON S.TABLE_TYPE = T3.CODE\r\n" +
        		"   AND T3.DICT_CODE = 'ITEM_GROUP'\r\n" +
        		"  LEFT JOIN T_CO_BOM T4\r\n" +
        		"    ON T4.ID = S.MODEL_CODE_ID\r\n" +
        		"  LEFT JOIN T_CO_BOM_DETAIL T5\r\n" +
        		"    ON T5.BOM_ID = T4.ID\r\n" +
        		"   AND T5.ITEM_CODE_ID = T.ITEM_CODE_ID\r\n" +
//        		"   AND T5.PRODUCT_STEP = S.PRODUCT_SIDE\r\n" +
        		"   AND T5.PRODUCT_STEP = '1' \r\n" +
        		" WHERE 1 = 1  ";
        if (StrKit.isNotBlank(modelCodeId)) {
            selectSql += " AND S.MODEL_CODE_ID = ? ";
            whereList.add(modelCodeId);
        }
        if (StrKit.isNotBlank(productSide)) {
            selectSql += " AND S.PRODUCT_SIDE = ? ";
            whereList.add(productSide);
        }
        if (StrKit.isNotBlank(deviceSeq)) {
            selectSql += " AND T.DEVICE_SEQ = ? ";
            whereList.add(StrKit.toInt(deviceSeq, 0));
        }
        selectSql += " AND S.IS_VALID = 'Y' ";
        if (StrKit.isNotBlank(trackType)) {
            selectSql += " AND S.TRACK_TYPE = ? ";
            whereList.add(trackType);
        }

        if (StrKit.isNotBlank(dataAuth)) {
            selectSql += " AND T.DATA_AUTH =? ";
            whereList.add(dataAuth);
        }
        if (StrKit.isNotBlank(areaId)) {
            selectSql += " AND A.AREA_ID = ? ";
            whereList.add(areaId);
        }
        selectSql += " AND T2.CODE = '1' ";
        return daoSupport.queryForBeanList(selectSql, whereList.toArray(), MaterialDetaiVo.class);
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
        // 2024/04/22 lj #36664 查询条件新增审核状态和启用状态
        qWrapper.eq(PmPrepareDoc::getModelCodeId, modelCodeId).eq(PmPrepareDoc::getDataAuth, dataAuth)
                 // 是否启用 Y.已启用
                .eq(PmPrepareDoc::getIsOpen,"Y") 
                 // 指示单状态 4.已审核
                .eq(PmPrepareDoc::getStatus,"4"); 
        long count = daoSupport.count(qWrapper);
        return count;
    }

    /**
     * @Description: 校验当前线别是否有在线制令单
     * @Param: dataAuth 组织机构
     * @Param: projectId 工单ID
     * @Param: areaId 线别id
     * @Param: trackType 轨道
     * @Author: csj
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public long checkOnlineMo(String projectId, String areaId, String trackType, String dataAuth) {
        return checkOnlineMo(projectId, areaId, trackType, dataAuth, "");
    }

    /**
     * @Description: 校验当前线别是否有在线制令单
     * @Param: dataAuth 组织机构
     * @Param: projectId 工单ID
     * @Param: areaId 线别id
     * @Param: trackType 轨道
     * @Param: moNumber 制令单号
     * @Author: csj
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public long checkOnlineMo(String projectId, String areaId, String trackType, String dataAuth, String moNumber) {
        IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
        qWrapper.eq(StrKit.isNotEmpty(projectId), PmMoOnline::getProjectId, projectId)
                .eq(PmMoOnline::getDataAuth, dataAuth).eq(StrKit.isNotEmpty(areaId), PmMoOnline::getAreaId, areaId)
                .eq(StrKit.isNotEmpty(trackType), PmMoOnline::getTrackType, trackType)
                .eq(StrKit.isNotEmpty(moNumber), PmMoOnline::getMoNumber, moNumber);
        long count = daoSupport.count(qWrapper);
        return count;
    }

    /**
     * @Description: 校验当前指令单是否在其他线别上
     * @Param: moNumber 制令单号
     * @Param: areaId 线别id
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public long getOnlineMoArea(String moNumber, String areaId, String dataAuth) {
        IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
        qWrapper.eq(PmMoOnline::getMoNumber, moNumber).eq(PmMoOnline::getDataAuth, dataAuth).neq(PmMoOnline::getAreaId,
                areaId);
        long count = daoSupport.count(qWrapper);
        return count;
    }

    /**
     * @Description: 根据id获取工单信息
     * @Param: id 工单信息id
     * @Return: PmProjectBase
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public PmProjectBase getProjectInfo(String id) {
        IWrapper<PmProjectBase> qWrapper = WrapperBuilder.create(PmProjectBase.class);
        qWrapper.eq(PmProjectBase::getId, id);
        return daoSupport.queryForBean(qWrapper);
    }

    /**
     * @Description: 获取参数配置信息
     * @Param: vrClass 参数配置编码
     * @Param: dataAuth 组织机构
     * @Return: SysParameterIni
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public SysParameterIni getParameterInfo(String vrClass, String dataAuth) {
        // TODO Auto-generated method stub
        IWrapper<SysParameterIni> qWrapper = WrapperBuilder.create(SysParameterIni.class);
        qWrapper.eq(SysParameterIni::getVrClass, vrClass).eq(SysParameterIni::getDataAuth, dataAuth);
        return daoSupport.queryForBean(qWrapper);
    }

    /**
     * @Description: 根据工艺ID获得工序
     * @Param: techId 工艺id
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public List<CoTechnicsRouteGroup> getGroupByTechId(String techId) {
        IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
        qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @Description: 工艺流程的工序是否存在于线体工序中
     * @Param: groupCode 工序编码
     * @Param: areaId 线别id
     * @Param: dataAuth 组织机构
     * @Author: yy
     * @ChangeLog: 2021-05-28 yy 创建方法
     */
    public CoArea getAreaGroupByTech(String groupCode, String areaId, String dataAuth) {
        IWrapper<CoArea> qWrapper = WrapperBuilder.create(CoArea.class);
        qWrapper.eq(CoArea::getParentId, areaId);
        qWrapper.eq(CoArea::getGroupCode, groupCode);
        qWrapper.eq(CoArea::getDataAuth, dataAuth);
        List<CoArea> coAreaList = daoSupport.queryForBeanList(qWrapper);
        if (coAreaList != null && coAreaList.size() > 0) {
            return coAreaList.get(0);
        } else {
            return null;
        }
    }

    /**
     * @Description: 根据工单id获取制令单的计划数量之和
     * @Param: id 工单信息id
     * @Param: productStep 生产阶别
     * @Param: productSide 面别
     * @Param: moNumber 制令单
     * @Return: map
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public Map<String, Object> getMoPlanQtySum(String projectId, String productStep, String productSide,
                                               String moNumberId) {
        Map<String, Object> map = new HashMap<String, Object>(4);
        String sql = "SELECT coalesce(SUM(T.PLAN_QTY),0) PLAN_QTY" + "  FROM T_PM_MO_BASE T"
                + " WHERE T.PROJECT_ID = :projectId ";

        map.put("projectId", projectId);

        if (StrKit.isNotBlank(productStep)) {
            sql += " AND T.PRODUCT_STEP=:productStep ";
            map.put("productStep", productStep);
        }
        if (StrKit.isNotBlank(productSide)) {
            sql += "  AND T.PRODUCT_SIDE =:productSide ";
            map.put("productSide", productSide);
        }

        if (StrKit.isNotBlank(moNumberId)) {
            sql += "  AND T.ID<>:moNumberId ";
            map.put("moNumberId", moNumberId);
        }
        return daoSupport.queryForMap(sql, map);

    }

    /**
     * @Description: 调用制令单下线存储
     * @Param: dataAuth 组织机构
     * @Param: AreaSn 线别SN
     * @Param: trackType 轨道
     * @Author: WZY
     * @ChangeLog: 2023-02-20 WZY 创建方法
     */
    public String downLine(String dataAuth, String areaId, String trackType, String userId, String locale) {
        // TODO Auto-generated method stub
        IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
        qWrapper.eq(StrKit.isNotEmpty(trackType), PmMoOnline::getTrackType, trackType)
                .eq(PmMoOnline::getDataAuth, dataAuth).eq(PmMoOnline::getAreaId, areaId);
        PmMoOnline moOnline = daoSupport.queryForBean(qWrapper);

        IWrapper<CoArea> areaWrapper = WrapperBuilder.create(CoArea.class);
        areaWrapper.eq(CoArea::getId, areaId);
        CoArea area = daoSupport.queryForBean(areaWrapper);
        String proc = "P_SMT_XL_SAVE_INFO";
        /*
         * //存储过程前5个为入参 Object[] inArgs = new Object[] {dataAuth, "6", area.getAreaSn(),
         * "", "","","",moOnline.getMoNumber(),
         * "","",userId,trackType,locale,"","","","",""}; int[] outTypes = new
         * int[]{Types.VARCHAR,Types.VARCHAR,Types.VARCHAR}; Object[] result =
         * daoSupport.executeProcedure(proc, inArgs, outTypes); return
         * StrKit.toString(result[2]);
         */

        // 有inout，使用Map入参
        Map<String, Object> paramMap = new HashMap<>(20);
        paramMap.put("M_DATA_AUTH", dataAuth);
        paramMap.put("M_MARK", "6");
        paramMap.put("M_AREA_SN", area.getAreaSn());
        paramMap.put("M_TRUCK_SN", "");
        paramMap.put("M_LOADPOINT_SN", "");
        paramMap.put("M_ITEM_SN", "");
        paramMap.put("M_ITEM_CODE", "");
        paramMap.put("M_MO_NUMBER", moOnline.getMoNumber());
        paramMap.put("M_PROC_FACE", "");
        paramMap.put("M_TABLE_NO", "");
        paramMap.put("M_EMP", userId);
        paramMap.put("M_TRACK_TYPE", trackType);
        paramMap.put("M_LANG", locale);
        paramMap.put("M_WORK_STATIONSN", "");
        paramMap.put("M_WORK_STATIONID", "");
        paramMap.put("M_CUR_CMD_CODE", "");
        paramMap.put("M_DEVICE_SN", "");
        paramMap.put("M_DEVICE_SEQ", null);
        paramMap.put("FLOWCODE", "");
        paramMap.put("RES", "");
        Map<String, Object> result = daoSupport.executeProcedure(proc, paramMap);
        return StrKit.toString(result.get("RES"));
    }

    /**
     * @Description: 获取员工上岗记录
     * @Param: areaId 线别ID
     * @Param: dataAuth 组织机构
     * @Param: status 状态
     * @Return: List<EmpDutyInfo>
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public List<EmpDutyInfo> getEmpDutyOnInfo(String areaId, String dataAuth, String status) {
        IWrapper<EmpDutyInfo> qWrapper = WrapperBuilder.create(EmpDutyInfo.class);
        qWrapper.eq(EmpDutyInfo::getAreaId, areaId).eq(EmpDutyInfo::getDataAuth, dataAuth).eq(EmpDutyInfo::getStatus,
                status);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @param id     制令单id
     * @param status 状态
     * @return
     * @Description: 员工离岗
     * @Author: csj
     * @ChangeLog: 2021-01-30 csj 创建方法
     */
    public void offEmpDutyInfo(String userId, Date time, String areaId, String dataAuth, String status) {
        String editSql = "UPDATE T_EMP_DUTY_INFO T\r\n"
                + "   SET STATUS = '2', EDIT_USER = ?, EDIT_TIME = ?,OFF_TIME=?\r\n" + " WHERE T.AREA_ID = ?\r\n"
                + "   AND T.DATA_AUTH = ?\r\n" + "   AND T.STATUS =? ";
        daoSupport.executeSQL(editSql, new Object[]{userId, time, time, areaId, dataAuth, status});
    }

    public void insertDutyInfoLog(String id, String dataAuth, Date time, String userId, String status,
                                  String operateSource, String memo, String workstationId, String moNumber, String areaId,
                                  BigDecimal minutes) {
        EmpDutyInfoLog dutyInfoLog = new EmpDutyInfoLog();
        dutyInfoLog.setId(id);
        dutyInfoLog.setDataAuth(dataAuth);
        dutyInfoLog.setCreateTime(time);
        dutyInfoLog.setCreateUser(userId);
        dutyInfoLog.setStatus(status);
        dutyInfoLog.setOperateTime(time);
        dutyInfoLog.setOperateSource(operateSource);
        dutyInfoLog.setMemo(memo);
        dutyInfoLog.setWorkstationId(workstationId);
        dutyInfoLog.setMoNumber(moNumber);
        dutyInfoLog.setAreaId(areaId);
        dutyInfoLog.setTotalTime(minutes);
        daoSupport.insert(dutyInfoLog);
    }

    /**
     * @Description: 获取当前面别阶别下是否存在已审核的指示单
     * @Param: modelCodeId 产品ID
     * @Param: dataAuth 组织机构
     * @Return: PmPrepareDoc
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public PmPrepareDoc getPrepareDocInfo(String modelCodeId, String dataAuth) {
        IWrapper<PmPrepareDoc> qWrapper = WrapperBuilder.create(PmPrepareDoc.class);
        qWrapper.eq(PmPrepareDoc::getModelCodeId, modelCodeId).eq(PmPrepareDoc::getDataAuth, dataAuth);
        return daoSupport.queryForBean(qWrapper);
    }

    public void insertPmPrepareMo(String id, String dataAuth, Date time, String userId, String prepareDoc,
                                  String status, String moNumber, String modelCodeId, String memo) {
        PmPrepareMo pareDoc = new PmPrepareMo();
        pareDoc.setId(id);
        pareDoc.setDataAuth(dataAuth);
        pareDoc.setCreateTime(time);
        pareDoc.setCreateUser(userId);
        pareDoc.setPrepareDoc(prepareDoc);
        pareDoc.setStatus(status);
        pareDoc.setMoNo(moNumber);
        pareDoc.setModelCodeId(modelCodeId);
        pareDoc.setMemo(memo);
        daoSupport.insert(pareDoc);
    }

    public void insertPmPrepareMoSub(String id, String dataAuth, Date time, String userId, String docId, String itemId,
                                     String itemSn, String itemName, String itemType, String productStep, String affectInfo, String status,
                                     String checkUser, Date checkTime, String checkMemo, String checkUserName, String auditUser, Date auditTime,
                                     String auditUserName, String auditMemo) {
        PmPrepareMoSub pareDoc = new PmPrepareMoSub();
        pareDoc.setId(id);
        pareDoc.setDataAuth(dataAuth);
        pareDoc.setCreateTime(time);
        pareDoc.setCreateUser(userId);
        pareDoc.setDocId(docId);
        pareDoc.setItemId(itemId);
        pareDoc.setItemSn(itemSn);
        pareDoc.setItemName(itemName);
        pareDoc.setItemType(itemType);
        pareDoc.setProductStep(productStep);
        pareDoc.setAffectInfo(affectInfo);
        pareDoc.setStatus(status);
        pareDoc.setCheckUser(checkUser);
        pareDoc.setCheckTime(checkTime);
        pareDoc.setCheckMemo(checkMemo);
        pareDoc.setCheckUserName(checkUserName);
        pareDoc.setAuditUser(auditUser);
        pareDoc.setAuditTime(auditTime);
        pareDoc.setAuditUserName(auditUserName);
        pareDoc.setAuditMemo(auditMemo);
        daoSupport.insert(pareDoc);
    }

    /**
     * @Description: 获取当前面别阶别下是否存在已审核的指示单明细
     * @Param: docId 指示单Id
     * @Return: list
     * @Author: wzy
     * @ChangeLog: 2023-02-21 wzy 创建方法
     */
    public List<PmPrepareDocSubVo> getPrepareDocSubInfo(String docId) {
        String sql = "  SELECT T.ID,\r\n" + "         T.DATA_AUTH,\r\n" + "         T.ITEM_ID,\r\n"
                + "         T3.ITEM_SN,\r\n" + "         T3.ITEM_NAME,\r\n" + "         T3.ITEM_TYPE,\r\n"
                + "         T3.PRODUCT_STEP,\r\n" + "         T3.AFFECT_INFO,\r\n" + "         T.STATUS,\r\n"
                + "         T.CHECK_USER,\r\n" + "         T.CHECK_TIME,\r\n" + "         T.CHECK_MEMO,\r\n"
                + "         T4.NAME CHECK_USER_NAME,\r\n" + "         T.AUDIT_USER,\r\n" + "         T.AUDIT_TIME,\r\n"
                + "         T.AUDIT_MEMO,\r\n" + "         T5.NAME AUDIT_USER_NAME\r\n"
                + "    FROM T_PM_PREPARE_DOC_SUB T\r\n" + "    LEFT JOIN T_PM_PREPARE_ITEM_SUB T2\r\n"
                + "      ON T.ITEM_ID = T2.ID\r\n" + "    LEFT JOIN T_PM_PREPARE_ITEM T3\r\n"
                + "      ON T2.ITEM_ID = T3.ID\r\n" + "    LEFT JOIN SY_USER T4\r\n"
                + "      ON T.CHECK_USER = T4.ID\r\n" + "    LEFT JOIN SY_USER T5\r\n"
                + "      ON T.AUDIT_USER = T5.ID\r\n" + "   WHERE T.DOC_ID = ?";
        return daoSupport.queryForBeanList(sql, new Object[]{docId}, PmPrepareDocSubVo.class);
    }

    /**
     * @return
     * @Description: 删除在线制令单
     * @Param: areaSn 线别
     * @Author: csj
     * @ChangeLog: 2023-02-21 csj 创建方法
     */
    public void delOnlineMoInfo(String areaId, String trackType, String dataAuth) {
        List<Object> whereList = new ArrayList<Object>();
        String editSql = "  DELETE FROM T_PM_MO_ONLINE WHERE 1=1 ";
        if (StrKit.isNotBlank(areaId)) {
            editSql += "  AND AREA_ID=? ";
            whereList.add(areaId);
        }
        if (StrKit.isNotBlank(dataAuth)) {
            editSql += "  AND DATA_AUTH=? ";
            whereList.add(dataAuth);
        }
        if (StrKit.isNotBlank(trackType)) {
            editSql += "  AND TRACK_TYPE=? ";
            whereList.add(trackType);
        }
        daoSupport.executeSQL(editSql, whereList.toArray());

    }

    /**
     * @Description: 修改上线制令单日志表的下线时间
     * @Param: moNumber 制令单号
     * @Param: dataAuth 组织机构
     * @Param: areaId 线别id
     * @Param: trackType 轨道
     * @Param: emp 用户ID
     * @Author: zxm
     * @ChangeLog: 2022-04-18 zxm 创建方法 editMoLineLogOff
     */
    public void editMoLineLogOff(String areaId, String trackType, String moNumber, String dataAuth, String emp) {
        List<Object> whereList = new ArrayList<Object>();
        String sql = " ";
        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
        	sql = " UPDATE T_PM_MO_ONLINE_LOG T\r\n" + "   SET OFFLINE_TIME = now(),\r\n"
                    + "       OFFLINE_EMP  = ?,\r\n" + "       EDIT_USER    = ?,\r\n"
                    + "       EDIT_TIME    = now()\r\n" + " WHERE coalesce(T.OFFLINE_EMP ::text, '') = ''  ";
        } else {
        	sql = " UPDATE T_PM_MO_ONLINE_LOG T\r\n" + "   SET T.OFFLINE_TIME = SYSDATE,\r\n"
                    + "       T.OFFLINE_EMP  = ?,\r\n" + "       T.EDIT_USER    = ?,\r\n"
                    + "       T.EDIT_TIME    = SYSDATE\r\n" + " WHERE T.OFFLINE_EMP IS NULL ";
        }
        whereList.add(emp);
        whereList.add(emp);
        if (StrKit.isNotBlank(areaId)) {
            sql += "  AND T.AREA_ID=? ";
            whereList.add(areaId);
        }
        if (StrKit.isNotBlank(dataAuth)) {
            sql += "  AND T.DATA_AUTH=? ";
            whereList.add(dataAuth);
        }
        if (StrKit.isNotBlank(trackType)) {
            sql += "  AND T.TRACK_TYPE=? ";
            whereList.add(trackType);
        }

        if (StrKit.isNotBlank(moNumber)) {
            sql += "  AND T.MO_NUMBER=? ";
            whereList.add(moNumber);
        }
        daoSupport.executeSQL(sql, whereList.toArray());
    }

    public void insertPmMoOnline(String id, String dataAuth, Date time, String userId, String projectId,
                                 String moNumber, String modelCodeId, String modelVer, String productStep, String areaId, String status,
                                 String productSide, BigDecimal planQty, String trackType, String mountMode, String techId, String memo,
                                 String moNumberId) {
        PmMoOnline pareDoc = new PmMoOnline();
        pareDoc.setId(id);
        pareDoc.setDataAuth(dataAuth);
        pareDoc.setCreateTime(time);
        pareDoc.setCreateUser(userId);
        pareDoc.setProjectId(projectId);
        pareDoc.setMoNumber(moNumber);
        pareDoc.setModelCodeId(modelCodeId);
        pareDoc.setModelVer(modelVer);
        pareDoc.setProductStep(productStep);
        pareDoc.setAreaId(areaId);
        pareDoc.setStatus(status);
        pareDoc.setProductSide(productSide);
        pareDoc.setPlanQty(planQty);
        pareDoc.setTrackType(trackType);
        pareDoc.setMountMode(mountMode);
        pareDoc.setTechId(techId);
        pareDoc.setOnlineTime(time);
        pareDoc.setOnlineEmp(userId);
        pareDoc.setMemo(memo);
        pareDoc.setMoNumberId(moNumberId);
        daoSupport.insert(pareDoc);
    }

    /**
     * @Description: 根据id获取制令单信息
     * @Param: id 制令单信息id
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2023-02-21 csj 创建方法
     */
    public PmMoBase getMoBaseInfo(String id) {
        IWrapper<PmMoBase> qWrapper = WrapperBuilder.create(PmMoBase.class);
        qWrapper.eq(PmMoBase::getId, id);
        return daoSupport.queryForBean(qWrapper);
    }

    public void insertPmMoOnlineLog(String id, String dataAuth, Date time, String userId, String projectId,
                                    String moNumber, String modelCodeId, String modelVer, String productStep, String areaId, String status,
                                    String productSide, BigDecimal planQty, String trackType, String mountMode, String techId, String memo,
                                    BigDecimal inputQty, BigDecimal outputQty, BigDecimal scrapQty, Date planStartTime, Date planEndTime,
                                    Date actualStartTime, Date actualEndTime, Date actualOnlineTime, String snRuleId, String contrelType,
                                    BigDecimal panelQty, BigDecimal linkQty, String technicsName, String technicsJson, String startGroup,
                                    String endGroup, String closeReason, Date closeTime, String closeEmp, String moNumberId, String modelCode) {
        PmMoOnlineLog pareDoc = new PmMoOnlineLog();
        pareDoc.setId(id);
        pareDoc.setDataAuth(dataAuth);
        pareDoc.setCreateTime(time);
        pareDoc.setCreateUser(userId);
        pareDoc.setProjectId(projectId);
        pareDoc.setMoNumber(moNumber);
        pareDoc.setModelCodeId(modelCodeId);
        pareDoc.setModelVer(modelVer);
        pareDoc.setProductStep(productStep);
        pareDoc.setAreaId(areaId);
        pareDoc.setStatus(status);
        pareDoc.setProductSide(productSide);
        pareDoc.setPlanQty(planQty);
        pareDoc.setTrackType(trackType);
        pareDoc.setMountMode(mountMode);
        pareDoc.setTechId(techId);
        pareDoc.setOnlineTime(time);
        pareDoc.setOnlineEmp(userId);
        pareDoc.setMemo(memo);
        pareDoc.setInputQty(inputQty);
        pareDoc.setOutputQty(outputQty);
        pareDoc.setScrapQty(scrapQty);
        pareDoc.setPlanStartTime(planStartTime);
        pareDoc.setPlanEndTime(planEndTime);
        pareDoc.setActualStartTime(actualStartTime);
        pareDoc.setActualEndTime(actualEndTime);
        pareDoc.setActualOnlineTime(actualOnlineTime);
        pareDoc.setSnRuleId(snRuleId);
        pareDoc.setContrelType(contrelType);
        pareDoc.setPanelQty(panelQty);
        pareDoc.setLinkQty(linkQty);
        pareDoc.setTechnicsName(technicsName);
        pareDoc.setTechnicsJson(technicsJson);
        pareDoc.setStartGroup(startGroup);
        pareDoc.setEndGroup(endGroup);
        pareDoc.setCloseReason(closeReason);
        pareDoc.setCloseTime(closeTime);
        pareDoc.setCloseEmp(closeEmp);
        pareDoc.setMoId(moNumberId);
        pareDoc.setModelCode(modelCode);
        daoSupport.insert(pareDoc);
    }

    /**
     * @Description: 上线时修改备料单的下次备料时间
     * @Param: MoOnlineModel 在线制令单信息实体类
     * @Author: hys
     * @ChangeLog: 2022-09-08 hys 创建方法
     */
    public void editOutMoInfo(String moNumber, String dataAuth, String userId) {
        String sql = "";

        sql = "SELECT PREPARE_INTERVAL, STANDARD_HOUR FROM T_WMS_OUT_MO_INFO WHERE MO_NUMBER = ? AND DATA_AUTH = ? AND STATUS <> '3'";
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[]{moNumber, dataAuth});
        if (list.size() > 0) {
            Map<String, Object> map = list.get(0);
            BigDecimal prepareInterval = BigDecimal
                    .valueOf(Double.parseDouble(map.get("PREPARE_INTERVAL").toString()) * 3600);
            BigDecimal standardHour = BigDecimal.valueOf(Double.parseDouble(map.get("STANDARD_HOUR").toString()));
            Double count = prepareInterval.divide(standardHour, 2).doubleValue();

            if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                sql = "UPDATE T_WMS_OUT_MO_INFO SET NEXT_QTY =?, NEXT_TIME=NOW(), EDIT_USER=?, EDIT_TIME=NOW() ";
            } else {
                sql = "UPDATE T_WMS_OUT_MO_INFO SET NEXT_QTY =?,NEXT_TIME=SYSDATE, EDIT_USER=? ,EDIT_TIME=SYSDATE ";
            }

            sql += " WHERE MO_NUMBER = ? AND DATA_AUTH = ? AND STATUS <> '3'";
            daoSupport.executeSQL(sql, new Object[]{count, userId, moNumber, dataAuth});

        }

    }

    public void editMoOnlineModel(String id, String dataAuth, String productStep, String areaId, String status,
                                  String productSide, BigDecimal planQty, String trackType, String mountMode, String techId, String memo) {
        PmMoOnline moOnline = new PmMoOnline();
        moOnline.setId(id);
        moOnline.setDataAuth(dataAuth);
        moOnline.setProductStep(productStep);
        moOnline.setAreaId(areaId);
        moOnline.setStatus(status);
        moOnline.setProductSide(productSide);
        moOnline.setPlanQty(planQty);
        moOnline.setTrackType(trackType);
        moOnline.setMountMode(mountMode);
        moOnline.setTechId(techId);
        moOnline.setMemo(memo);
        daoSupport.update(moOnline);
    }

    /**
     * @Description: 获取制令单上线日志信息
     * @Param: moNumber 制令单信息
     * @Param: dataAuth 组织机构
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2023-02-21 csj 创建方法
     */
    public PmMoOnlineLog getPmMoOnlineLog(String moNumber, String dataAuth) {
        IWrapper<PmMoOnlineLog> qWrapper = WrapperBuilder.create(PmMoOnlineLog.class);
        qWrapper.eq(PmMoOnlineLog::getMoNumber, moNumber).eq(PmMoOnlineLog::getDataAuth, dataAuth).orderByDesc(PmMoOnlineLog::getCreateTime);
        return daoSupport.queryForBeanList(qWrapper).get(0);
    }

    public void savePmDeviceOnline(String id, String dataAuth, Date createTime, String createUser, String moNumber,
                                   String areaId, String deviceStatus, String deviceId, String trackType, BigDecimal deviceSeq) {
        PmDeviceOnline deviceOnline = new PmDeviceOnline();
        deviceOnline.setId(id);
        deviceOnline.setDataAuth(dataAuth);
        deviceOnline.setCreateTime(createTime);
        deviceOnline.setCreateUser(createUser);
        deviceOnline.setDeviceStatus("0");
        deviceOnline.setMoNumber(moNumber);
        deviceOnline.setAreaId(areaId);
        deviceOnline.setDeviceStatus(deviceStatus);
        deviceOnline.setDeviceId(deviceId);
        deviceOnline.setTrackType(trackType);
        deviceOnline.setDeviceSeq(deviceSeq);
        daoSupport.insert(deviceOnline);
    }

    public void savePmDeviceOnlineLog(String id, String dataAuth, Date createTime, String createUser, String moNumber,
                                      String moLogId, String deviceStatus, String trackType, String deviceId, String deviceSn, String deviceType,
                                      String deviceName, String deviceModel, String memo) {
        PmDeviceOnlineLog deviceOnline = new PmDeviceOnlineLog();
        deviceOnline.setId(id);
        deviceOnline.setDataAuth(dataAuth);
        deviceOnline.setCreateTime(createTime);
        deviceOnline.setCreateUser(createUser);
        deviceOnline.setMoNumber(moNumber);
        deviceOnline.setMoLogId(moLogId);
        deviceOnline.setDeviceStatus(deviceStatus);
        deviceOnline.setTrackType(trackType);
        deviceOnline.setDeviceId(deviceId);
        deviceOnline.setDeviceSn(deviceSn);
        deviceOnline.setDeviceType(deviceType);
        deviceOnline.setDeviceName(deviceName);
        deviceOnline.setDeviceModel(deviceModel);
        deviceOnline.setMemo(memo);
        daoSupport.insert(deviceOnline);
    }

    public void saveMaterialOnline(String id, String dataAuth, Date createTime, String createUser, String areaId,
                                   String chanelSn, String deviceType, String groupSn, BigDecimal deviceSeq, String isQcTest, String isSkip,
                                   String isTray, String itemCodeId, String loadpoint, String modelCodeId, String moNumber, String mtId,
                                   String pointLocation, String tableNo, BigDecimal pointQty, String productSide, String projectId,
                                   String trackType, String feederSpec, String isLoad) {
        CoMaterialOnline materialOnline = new CoMaterialOnline();
        materialOnline.setId(id);
        materialOnline.setDataAuth(dataAuth);
        materialOnline.setCreateTime(createTime);
        materialOnline.setCreateUser(createUser);
        materialOnline.setAreaId(areaId);
        materialOnline.setChanelSn(chanelSn);
        if (deviceSeq + "" != "") {
            materialOnline.setDeviceSeq(StrKit.toString(deviceSeq));
        }
        materialOnline.setDeviceType(deviceType);
        materialOnline.setGroupSn(groupSn);
        materialOnline.setIsQcTest(isQcTest);
        materialOnline.setIsSkip(isSkip);
        materialOnline.setIsTray(isTray);
        materialOnline.setItemCodeId(itemCodeId);
        materialOnline.setLoadpoint(loadpoint);
        materialOnline.setModelCodeId(modelCodeId);
        materialOnline.setMoNumber(moNumber);
        materialOnline.setMtId(mtId);
        materialOnline.setPointLocation(pointLocation);
        materialOnline.setTableNo(tableNo);
        materialOnline.setPointQty(pointQty);
        materialOnline.setProductSide(productSide);
        materialOnline.setProjectId(projectId);
        materialOnline.setTrackType(trackType);
        materialOnline.setFeederSpec(feederSpec);
        materialOnline.setIsLoad(isLoad);
        daoSupport.insert(materialOnline);
    }

    public void saveMaterialOnlineLog(String id, String dataAuth, Date createTime, String createUser, String areaId,
                                      String chanelSn, String deviceType, String groupSn, BigDecimal deviceSeq, String isQcTest, String isSkip,
                                      String isTray, String itemCodeId, String loadpoint, String modelCodeId, String moNumber, String mtId,
                                      String pointLocation, String tableNo, BigDecimal pointQty, String productSide, String projectId,
                                      String trackType, String feederSpec, String isLoad) {
        CoMaterialOnline materialOnline = new CoMaterialOnline();
        materialOnline.setId(id);
        materialOnline.setDataAuth(dataAuth);
        materialOnline.setCreateTime(createTime);
        materialOnline.setCreateUser(createUser);
        materialOnline.setAreaId(areaId);
        materialOnline.setChanelSn(chanelSn);
        materialOnline.setDeviceSeq(StrKit.toString(deviceSeq));
        materialOnline.setDeviceType(deviceType);
        materialOnline.setGroupSn(groupSn);
        materialOnline.setIsQcTest(isQcTest);
        materialOnline.setIsSkip(isSkip);
        materialOnline.setIsTray(isTray);
        materialOnline.setItemCodeId(itemCodeId);
        materialOnline.setLoadpoint(loadpoint);
        materialOnline.setModelCodeId(modelCodeId);
        materialOnline.setMoNumber(moNumber);
        materialOnline.setMtId(mtId);
        materialOnline.setPointLocation(pointLocation);
        materialOnline.setTableNo(tableNo);
        materialOnline.setPointQty(pointQty);
        materialOnline.setProductSide(productSide);
        materialOnline.setProjectId(projectId);
        materialOnline.setTrackType(trackType);
        materialOnline.setFeederSpec(feederSpec);
        materialOnline.setIsLoad(isLoad);
        daoSupport.insert(materialOnline);
    }

    /**
     * @Description: 获取料表信息
     * @Param: deviceSeq tableNo loadpoint cancelSn areaSn dataAuth
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2021-06-16 csj 创建方法
     */
    public long getMaterialOnlineInfo(BigDecimal deviceSeq, String tableNo, String loadpoint, String cancelSn,
                                      String areaId, String dataAuth) {

        IWrapper<CoMaterialOnline> qWrapper = WrapperBuilder.create(CoMaterialOnline.class);
        qWrapper.eq(CoMaterialOnline::getDeviceSeq, deviceSeq.toString()).eq(CoMaterialOnline::getTableNo, tableNo)
                .eq(CoMaterialOnline::getLoadpoint, loadpoint).eq(CoMaterialOnline::getChanelSn, cancelSn)
                .eq(CoMaterialOnline::getAreaId, areaId).eq(CoMaterialOnline::getDataAuth, dataAuth)
                .eq(CoMaterialOnline::getIsLoad, "Y");
        return daoSupport.count(qWrapper);

    }

    /**
     * @return
     * @Description: 新增物料作业记录
     * @Param: moNumber, modelCode, processSide, areaSn, workStation,
     * trackType,deviceSeq,tableNo,loadpoint,cancelSn,areaSn dataAuth
     * @Author: csj
     * @ChangeLog: 2021-02-05 csj 创建方法
     */
    public void insertStationItem(String moNumber, String areaId, String trackType, BigDecimal deviceSeq,
                                  String tableNo, String loadpoint, String cancelSn, String dataAuth, String userId) {
        String sql = "INSERT INTO T_WIP_STATION_ITEM\r\n" + "  (FEEDER_SN,\r\n" + "   ID,\r\n" + "   DEPT_ID,\r\n"
                + "   CREATE_USER,\r\n" + "   CREATE_TIME,\r\n" + "   DATA_AUTH,\r\n" + "   MO_NUMBER,\r\n"
                + "   ACTION_TYPE,\r\n" + "   AREA_SN,\r\n" + "   WORKSTATION_ID,\r\n" + "   TRUCK_NO,\r\n"
                + "   DEVICE_ID,\r\n" + "   DEVICE_SEQ,\r\n" + "   TABLE_NO,\r\n" + "   LOADPOINT,\r\n"
                + "   CHANEL_SN,\r\n" + "   TRACK_TYPE,\r\n" + "   IS_TRAY,\r\n" + "   IS_SKIP,\r\n"
                + "   ITEM_CODE_STATION,\r\n" + "   ITEM_TYPE,\r\n" + "   IS_ONLINE,\r\n" + "   POINT_QTY,\r\n"
                + "   POINT_LOCATION,\r\n" + "   ITEM_SN,\r\n" + "   ITEM_LOT,\r\n" + "   ITEM_CODE_ID,\r\n"
                + "   ITEM_INIT_QTY,\r\n" + "   ITEM_QTY,\r\n" + "   ITEM_SN_OLD,\r\n" + "   ITEM_CODE_ID_OLD,\r\n"
                + "   ITEM_LOT_OLD,\r\n" + "   ITEM_QTY_OLD,\r\n" + "   LAST_SUB_TIME,\r\n" + "   MEMO)\r\n"
                + "  SELECT FEEDER_SN,\r\n" + "         ?,\r\n" + "         ?,\r\n" + "         ?,\r\n"
                + "         ?,\r\n" + "         ?,\r\n" + "         ?,\r\n" + "         '0',\r\n" + "         ?,\r\n"
                + "         WORKSTATION_ID,\r\n" + "         TRUCK_NO,\r\n" + "         DEVICE_ID,\r\n"
                + "         DEVICE_SEQ,\r\n" + "         TABLE_NO,\r\n" + "         LOADPOINT,\r\n"
                + "         CHANEL_SN,\r\n" + "         ?,\r\n" + "         IS_TRAY,\r\n" + "         IS_SKIP,\r\n"
                + "         ITEM_CODE_STATION,\r\n" + "         ITEM_TYPE,\r\n" + "         'Y',\r\n"
                + "         POINT_QTY,\r\n" + "         POINT_LOCATION,\r\n" + "         ITEM_SN,\r\n"
                + "         ITEM_LOT,\r\n" + "         ITEM_CODE_ID,\r\n" + "         ITEM_INIT_QTY,\r\n"
                + "         ITEM_QTY,\r\n" + "         ITEM_SN_OLD,\r\n" + "         ITEM_CODE_ID_OLD,\r\n"
                + "         ITEM_LOT_OLD,\r\n" + "         ITEM_QTY_OLD,\r\n" + "         LAST_SUB_TIME,\r\n"
                + "         MEMO\r\n" + "    FROM T_WIP_STATION_ITEM\r\n" + "   WHERE DEVICE_SEQ = ?\r\n"
                + "     AND TABLE_NO = ?\r\n" + "     AND LOADPOINT = ?\r\n" + "     AND CHANEL_SN = ?\r\n"
                + "     AND AREA_SN = ?\r\n" + "     AND IS_ONLINE = 'Y'\r\n" + "     AND DATA_AUTH = ?\r\n";
        daoSupport.executeSQL(sql, new Object[]{IdKit.simpleUUID(), dataAuth, userId, DateKit.currentTime(), dataAuth, moNumber,
                areaId, trackType, deviceSeq, tableNo, loadpoint, cancelSn, areaId, dataAuth});
    }

    /**
     * @Description: 保存在线料站表变更记录
     * @Param: materialOnline 在线料表实体类
     * @Return:
     * @Author: sr
     * @ChangeLog: 2021年10月13日 sr 创建方法
     */
    public void saveMaterialChangeLog(String id, String dataAuth, Date createTime, String createUser, String areaId,
                                      String chanelSn, BigDecimal deviceSeq, String isSkip, String isTray, String itemCodeId, String loadpoint,
                                      String mtId, String pointLocation, BigDecimal pointQty, BigDecimal tableNo, String trackType,
                                      String changeType, String tcmoId) {
        PmMaterialChangeLog materialChangeLog = new PmMaterialChangeLog();
        materialChangeLog.setId(id);
        materialChangeLog.setDataAuth(dataAuth);
        materialChangeLog.setCreateTime(createTime);
        materialChangeLog.setCreateUser(createUser);
        materialChangeLog.setChanelSn(chanelSn);
        materialChangeLog.setDeviceSeq(deviceSeq);
        materialChangeLog.setIsSkip(isSkip);
        materialChangeLog.setIsTray(isTray);
        materialChangeLog.setItemCodeId(itemCodeId);
        materialChangeLog.setLoadpoint(loadpoint);
        materialChangeLog.setMtId(mtId);
        materialChangeLog.setPointLocation(pointLocation);
        materialChangeLog.setPointQty(pointQty);
        materialChangeLog.setTableNo(tableNo);
        materialChangeLog.setTrackType(trackType);
        materialChangeLog.setChangeType(changeType);
        materialChangeLog.setTcmoId(tcmoId);
        daoSupport.insert(materialChangeLog);
    }

    /**
     * @Description: 获取设备序号信息
     * @Param: areaSn deviceSeq dataAuth moNumber
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2021-06-16 csj 创建方法
     */
    public long isLoadMaterialOnline(BigDecimal deviceSeq, String areaId, String dataAuth, String moNumber,
                                     String isSkip, String isLoad) {
        IWrapper<CoMaterialOnline> qWrapper = WrapperBuilder.create(CoMaterialOnline.class);
        qWrapper.eq(CoMaterialOnline::getDeviceSeq, deviceSeq.toString()).eq(CoMaterialOnline::getMoNumber, moNumber)
                .eq(CoMaterialOnline::getIsSkip, isSkip).eq(CoMaterialOnline::getIsLoad, isLoad)
                .eq(CoMaterialOnline::getAreaId, areaId).eq(CoMaterialOnline::getDataAuth, dataAuth);
        return daoSupport.count(qWrapper);

    }

    /**
     * @return
     * @Description: 修改設備狀態
     * @Param: areaId 线别ID
     * @Param: trackType 轨道
     * @Param: dataAuth 组织机构
     * @Param: deviceSeq 设备序号
     * @Author: csj
     * @ChangeLog: 2023-02-21 csj 创建方法
     */
    public void updateDeviceOnline(String areaId, String trackType, String dataAuth, BigDecimal deviceSeq) {
        List<Object> whereList = new ArrayList<Object>();
        String editSql = "UPDATE T_PM_DEVICE_ONLINE T SET DEVICE_STATUS = '3' WHERE 1=1 ";
        if (StrKit.isNotBlank(areaId)) {
            editSql += "  AND AREA_ID=? ";
            whereList.add(areaId);
        }
        if (StrKit.isNotBlank(dataAuth)) {
            editSql += "  AND DATA_AUTH=? ";
            whereList.add(dataAuth);
        }
        if (StrKit.isNotBlank(trackType)) {
            editSql += "  AND TRACK_TYPE=? ";
            whereList.add(trackType);
        }
        if (StrKit.isNotBlank(deviceSeq)) {
            editSql += "  AND DEVICE_SEQ=? ";
            whereList.add(deviceSeq);
        }
        daoSupport.executeSQL(editSql, whereList.toArray());

    }

    /**
     * @Description: 修改制令单
     * @Param: MoBaseModel 制令单实体类
     * @Author: wzy
     * @ChangeLog: 2023-02-21 wzy 创建方法
     */
    public void editMoBaseInfo(String id, String dataAuth, Date createTime, String createUser, String projectId,
                               String status, String productStep, String productSide, String areaId, BigDecimal planQty,
                               Date planStartTime, Date planEndTime, String snRuleId, String transferSn, String controlType,
                               BigDecimal panelQty, BigDecimal linkQty, BigDecimal maxRepairQty, String techId, String startGroup,
                               String endGroup, String memo, String trackType, String mountMode) {
        PmMoBase moBase = getMoBaseById(id);
        moBase.setId(id);
        moBase.setDataAuth(dataAuth);
        moBase.setCreateTime(createTime);
        moBase.setCreateUser(createUser);
        moBase.setProjectId(projectId);
        // moBase.setStatus(status);//界面上会显示成其他
        moBase.setProductStep(productStep);
        moBase.setProductSide(productSide);
        moBase.setAreaId(areaId);
        moBase.setPlanQty(planQty);
        moBase.setPlanStartTime(planStartTime);
        moBase.setPlanEndTime(planEndTime);
        moBase.setSnRuleId(snRuleId);
        moBase.setTransferSn(transferSn);
        moBase.setControlType(controlType);
        moBase.setPanelQty(panelQty);
        moBase.setLinkQty(linkQty);
        moBase.setMaxRepairQty(maxRepairQty);
        moBase.setTechId(techId);
        moBase.setStartGroup(startGroup);
        moBase.setEndGroup(endGroup);
        moBase.setMemo(memo);
        moBase.setTrackType(trackType);
        moBase.setMountMode(mountMode);
        daoSupport.update(moBase, false);
    }

    /**
     * @param id       工单id
     * @param status   下达状态
     * @param editTime 修改时间
     * @param editUser 修改人
     * @return
     * @Description: 修改工单下达状态
     * @Author: wzy
     * @ChangeLog: 2023-02-23 wzy 创建方法
     */
    public void editProjectStatus(String status, String id, Date editTime, String editUser) {
        PmProjectBase base = new PmProjectBase();
        base.setId(id);
        base.setStatus(status);
        base.setEditTime(editTime);
        base.setEditUser(editUser);
        daoSupport.update(base);
    }

    /**
     * @Description: 获取员工离岗记录
     * @Param: areaSn 线别
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2021-02-05 csj 创建方法
     */
    public List<EmpDutyInfo> getEmpDutyOffInfo(String areaId, String dataAuth, String status) {
        IWrapper<EmpDutyInfo> qWrapper = WrapperBuilder.create(EmpDutyInfo.class);
        qWrapper.eq(EmpDutyInfo::getAreaId, areaId).eq(EmpDutyInfo::getStatus, status).eq(EmpDutyInfo::getDataAuth,
                dataAuth);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @param areaId   线别ID
     * @param moNumber 制令单号
     * @param dataAuth 组织机构
     * @param userId   用户id
     * @return
     * @Description: 员工上岗
     * @Author: wzy
     * @ChangeLog: 2023-02-22 wzy 创建方法
     */
    public void onEmpDutyInfo(String areaId, String moNumber, String dataAuth, String userId) {
        String editSql = "UPDATE T_EMP_DUTY_INFO T\r\n"
                + "   SET MO_NUMBER = ?, STATUS = '1', EDIT_USER = ?, EDIT_TIME = ?,ON_TIME=?,OFF_TIME=null\r\n"
                + " WHERE T.AREA_ID = ?\r\n" + "   AND T.DATA_AUTH = ?\r\n" + "   AND T.STATUS = '2' ";
        daoSupport.executeSQL(editSql,
                new Object[]{moNumber, userId, DateKit.currentTime(), DateKit.currentTime(), areaId, dataAuth});
    }

    /**
     * @Description: 新增员工在岗情况历史记录表
     * @Param: ModelEmpDutyLog 员工在岗情况历史记录实体类
     * @Author: wzy
     * @ChangeLog: 2023-2-22 wzy 创建方法
     */

    public void saveEmpDutyLog(String id, String dataAuth, Date createTime, String createUser, String dutyId,
                               String status, Date operateTime, String operateSource, String memo, String workstationId, String moNumber,
                               String areaId) {
        EmpDutyInfoLog infoLog = new EmpDutyInfoLog();
        infoLog.setId(id);
        infoLog.setDataAuth(dataAuth);
        infoLog.setCreateTime(createTime);
        infoLog.setCreateUser(createUser);
        infoLog.setDutyId(dutyId);
        infoLog.setStatus(status);
        infoLog.setOperateTime(operateTime);
        infoLog.setOperateSource(operateSource);
        infoLog.setMemo(memo);
        infoLog.setWorkstationId(workstationId);
        infoLog.setMoNumber(moNumber);
        infoLog.setAreaId(areaId);
        daoSupport.update(infoLog);
    }

    /**
     * @Description: 根据制令单获取工艺
     * @Param: moNumber 制令单信息
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public CoTechnics getMoTechInfo(String moNumber, String dataAuth) {
        IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
        qWrapper.eq(CoTechnics::getMoNumber, moNumber).eq(CoTechnics::getDataAuth, dataAuth);
        return daoSupport.queryForBean(qWrapper);
    }

    /**
     * @Description: 根据制令单获取工艺
     * @Param: moNumber 制令单信息
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public PmMoOnline getMoTechInfoByOnLine(String moNumber, String dataAuth) {
        IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
        qWrapper.eq(PmMoOnline::getMoNumber, moNumber).eq(PmMoOnline::getDataAuth, dataAuth);
        return daoSupport.queryForBean(qWrapper);
    }

    /**
     * @Description: 根据制令单获取工艺
     * @Param: moNumber 制令单信息
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public CoTechnics getTechniceInfoById(String id) {
        IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
        qWrapper.eq(CoTechnics::getId, id);
        return daoSupport.queryForBean(qWrapper);
    }

    /**
     * @Description: 根据工艺ID获取工艺流程工序信息
     * @Param: techId 工艺信息id
     * @Return: list
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public List<CoTechnicsRouteGroup> getTechniceRouteGroupById(String techId) {
        IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
        qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @Description: 根据工艺ID获取工艺流程控制(连线)信息
     * @Param: techId 工艺信息id
     * @Return: list
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public List<CoTechnicsRouteControl> getTechniceRouteControlById(String techId) {
        IWrapper<CoTechnicsRouteControl> qWrapper = WrapperBuilder.create(CoTechnicsRouteControl.class);
        qWrapper.eq(CoTechnicsRouteControl::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @Description: 根据工艺ID获取工艺流程管控参数信息
     * @Param: techId 工艺信息id
     * @Return: list
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public List<CoTechnicsRouteParam> getTechniceRouteParamById(String techId) {
        IWrapper<CoTechnicsRouteParam> qWrapper = WrapperBuilder.create(CoTechnicsRouteParam.class);
        qWrapper.eq(CoTechnicsRouteParam::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @Description: 根据工艺ID获取工艺流程工序自定义参数信息
     * @Param: techId 工艺信息id
     * @Return: list
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public List<CoTechnicsRouteCustattr> getTechniceRouteCustAttrById(String techId) {
        IWrapper<CoTechnicsRouteCustattr> qWrapper = WrapperBuilder.create(CoTechnicsRouteCustattr.class);
        qWrapper.eq(CoTechnicsRouteCustattr::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    /**
     * @Description: 根据工艺ID获取工艺流程信息信息
     * @Param: techId 工艺信息id
     * @Return: list
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public List<CoTechnicsRoute> getTechniceRouteByTechId(String techId) {
        IWrapper<CoTechnicsRoute> qWrapper = WrapperBuilder.create(CoTechnicsRoute.class);
        qWrapper.eq(CoTechnicsRoute::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    public List<CoTechnicsBranchProcess> getTechnicsBranchProcessByTechId(String techId) {
        IWrapper<CoTechnicsBranchProcess> qWrapper = WrapperBuilder.create(CoTechnicsBranchProcess.class);
        qWrapper.eq(CoTechnicsBranchProcess::getTechId, techId);
        return daoSupport.queryForBeanList(qWrapper);
    }

    public void saveCoTechnicsRouteParam(CoTechnicsRouteParam routeParam) {
        daoSupport.insert(routeParam);
    }

    public void saveCoTechnicsRouteControl(CoTechnicsRouteControl routeControl) {
        daoSupport.insert(routeControl);
    }

    public void saveCoTechnicsRouteCustattr(CoTechnicsRouteCustattr routeCustattr) {
        daoSupport.insert(routeCustattr);
    }

    public void saveCoTechnicsRouteGroup(CoTechnicsRouteGroup routeGroup) {
        daoSupport.insert(routeGroup);
    }

    public void saveCoTechnicsRoute(CoTechnicsRoute coTechnicsRoute) {
        daoSupport.insert(coTechnicsRoute);
    }

    public void saveCoTechnics(CoTechnics technics) {
        daoSupport.insert(technics);
    }

    /**
     * @return
     * @Description: 新增工艺与产品料号关联信息表
     * @Param: oldTechId, newTechId, moNumber, dataAuth
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public void insertTechnicsModel(String oldTechId, String newTechId, String moNumber, String dataAuth,
                                    String userId) {
        String sql = "INSERT INTO T_CO_TECHNICS_MODEL\r\n" + "  (ID,\r\n" + "   DEPT_ID,\r\n" + "   CREATE_USER,\r\n"
                + "   CREATE_TIME,\r\n" + "   DATA_AUTH,\r\n" + "   TECH_ID,\r\n" + "   MODEL_CODE_ID,\r\n"
                + "   MEMO)\r\n" + "  SELECT F_C_GETNEWID(), ?, ?, ?, ?, ?, T.MODEL_CODE_ID, T.MEMO\r\n"
                + "    FROM T_CO_TECHNICS_MODEL T\r\n" + "   WHERE T.TECH_ID = ?\r\n";
        daoSupport.executeSQL(sql,
                new Object[]{dataAuth, userId, DateKit.currentTime(), dataAuth, newTechId, oldTechId});
    }

    /**
     * @return
     * @Description: 新增工艺流程统计信息表
     * @Param: oldTechId, newTechId, moNumber, dataAuth
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public void insertTechnicsRouteCount(String oldTechId, String newTechId, String moNumber, String dataAuth,
                                         String userId) {
        String sql = "INSERT INTO T_CO_TECHNICS_ROUTE_COUNT\r\n" + "  (ID,\r\n" + "   DEPT_ID,\r\n"
                + "   CREATE_USER,\r\n" + "   CREATE_TIME,\r\n" + "   DATA_AUTH,\r\n" + "   TECH_ID,\r\n"
                + "   STATIC_STEP,\r\n" + "   START_GROUP_ID,\r\n" + "   END_GROUP_ID,\r\n" + "   MEMO)\r\n"
                + "  SELECT F_C_GETNEWID(),\r\n" + "         ?,\r\n" + "         ?,\r\n" + "         ?,\r\n"
                + "         ?,\r\n" + "         ?,\r\n" + "         T.STATIC_STEP,\r\n"
                + "         T.START_GROUP_ID,\r\n" + "         T.END_GROUP_ID,\r\n" + "         T.MEMO\r\n"
                + "    FROM T_CO_TECHNICS_ROUTE_COUNT T\r\n" + "   WHERE T.TECH_ID = ?\r\n";
        daoSupport.executeSQL(sql,
                new Object[]{dataAuth, userId, DateKit.currentTime(), dataAuth, newTechId, oldTechId});
    }

    /**
     * @param moNumber 制令单id
     * @return
     * @Description: 修改上线制令单工艺字段
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public void updateOnlineMoTechInfo(String techId, String moNumber, String dataAuth, String userId) {
        String editSql = "UPDATE T_PM_MO_ONLINE T\r\n" + "   SET TECH_ID       = ?,\r\n"
                + "       EDIT_USER    = ?,\r\n" + "       EDIT_TIME   = ?\r\n" + "       "
                + " WHERE T.MO_NUMBER = ? AND T.DATA_AUTH=? ";
        daoSupport.executeSQL(editSql, new Object[]{techId, userId, DateKit.currentTime(), moNumber, dataAuth});
    }

    /**
     * @param moNumber 制令单id
     * @return
     * @Description: 修改基础制令单工艺字段
     * @Author: csj
     * @ChangeLog: 2022-04-22 csj 创建方法
     */
    public void updateMoTechInfo(String techId, String moNumber, String dataAuth, String userId) {
        String editSql = "UPDATE T_PM_MO_BASE T\r\n" + "   SET TECH_ID       = ?,\r\n" + "       EDIT_USER    = ?,\r\n"
                + "       EDIT_TIME   = ?\r\n" + "       " + " WHERE T.MO_NUMBER = ? AND T.DATA_AUTH=? ";
        daoSupport.executeSQL(editSql, new Object[]{techId, userId, DateKit.currentTime(), moNumber, dataAuth});
    }

    public void delTechniceInfo(String tempTechId) {
        // TODO Auto-generated method stub
        CoTechnics technics = new CoTechnics();
        technics.setId(tempTechId);
        daoSupport.delete(technics);
    }

    /**
     * @Description: 删除工艺流程工序信息
     * @Param: techId 工艺信息id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2020-12-02 csj 创建方法
     */
    public void delTechniceRouteGroup(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_ROUTE_GROUP WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 删除工艺流程自定义参数信息
     * @Param: techId 工艺信息id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2022-02-25 csj 创建方法
     */
    public void delTechniceRouteCustAttr(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_ROUTE_CUSTATTR WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 删除工艺与产品料号关联信息
     * @Param: techId 工艺信息id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2020-12-02 csj 创建方法
     */
    public void delTechniceModel(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_MODEL WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 删除工艺流程控制(连线)信息
     * @Param: techId 工艺信息id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2020-12-02 csj 创建方法
     */
    public void delTechniceRouteControl(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_ROUTE_CONTROL WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 删除工艺流程信息
     * @Param: techId 工艺信息id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2020-12-02 csj 创建方法
     */
    public void delTechniceRoute(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_ROUTE WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 删除工艺流程管控参数信息
     * @Param: rgId 流程控制连线id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2020-12-02 csj 创建方法
     */
    public void delTechniceRouteParam(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_ROUTE_PARAM WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 删除工艺流程统计信息
     * @Param: techId 工艺信息id
     * @Return: isbool ture-成功 false-失败
     * @Author: csj
     * @ChangeLog: 2020-12-02 csj 创建方法
     */
    public void delTechniceRouteCount(String tempTechId) {
        // TODO Auto-generated method stub
        String delSql = " DELETE FROM T_CO_TECHNICS_ROUTE_COUNT WHERE TECH_ID=? ";
        daoSupport.executeSQL(delSql, new Object[]{tempTechId});
    }

    /**
     * @Description: 校验当前指令单是否在其他线别上
     * @Param: moNumber 制令单号
     * @Param: dataAuth 组织机构
     * @Author: wzy
     * @ChangeLog: 2023-02-20 wzy 创建方法
     */
    public long getOnlineMo(String moNumber, String dataAuth) {
        IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
        qWrapper.eq(PmMoOnline::getMoNumber, moNumber).eq(PmMoOnline::getDataAuth, dataAuth);
        long count = daoSupport.count(qWrapper);
        return count;
    }

    /**
     * @Description: 调用初始化制令单存储
     * @Param: dataAuth 组织机构
     * @Author: zxm
     * @ChangeLog: 2021-09-07 zxm
     */
    public String initMoNumber(String dataAuth, String moId, String userId, String local) {
        // TODO Auto-generated method stub
        String proc = "P_SC_CLEAR_MO_ACT";
        // 存储过程前5个为入参
        Object[] inArgs = new Object[]{dataAuth, moId, "", userId, local};
        int[] outTypes = new int[]{Types.VARCHAR, Types.VARCHAR};
        Object[] result = daoSupport.executeProcedure(proc, inArgs, outTypes);
        return StrKit.toString(result[1]);
    }

    /**
     * @Description: 获取不良信息
     * @Param: dataAuth 组织机构
     * @Param: moId 制令单id
     * @Author: wzy
     * @ChangeLog: 2023-2-22 wzy 创建方法
     */
    public List<Map<String, Object>> getBadInfo(String dataAuth, String moId) {

        String sql = "SELECT  \r\n" +
        		"         COALESCE ( B.ID, A.ID ) \"id\",  \r\n" +
        		"         A.MO_NUMBER \"moNumber\",  \r\n" +
        		"         A.GROUP_NAME \"groupName\",  \r\n" +
        		"         A.GROUP_CODE \"groupCode\",  \r\n" +
        		"         A.GROUP_ID \"groupId\",  \r\n" +
        		"         A.GROUP_SEQ,  \r\n" +
        		"         A.TECHNICS_NAME,  \r\n" +
        		"         A.TECH_ID \"techId\",  \r\n" +
        		"         A.DATA_AUTH,  \r\n" +
        		"         B.ERROR_CODE \"errorCode\",  \r\n" +
        		"         B.ERROR_NAME \"errorName\",  \r\n" +
        		"         COALESCE ( B.NG_QTY, 0 ) \"ngQty\",  \r\n" +
        		"         COALESCE ( A.BAD_COUNT, 0 ) \"badCount\",  \r\n" +
        		"         A.CONTROL_TYPE,\r\n" +
        		"        CASE  \r\n" +
        		"             \r\n" +
        		"           WHEN COALESCE ( B.NG_QTY, 0 ) >= COALESCE ( A.BAD_COUNT, 0 )   \r\n" +
        		"           AND COALESCE ( A.BAD_COUNT, 0 ) > 0 AND A.CONTROL_TYPE = '1' THEN  \r\n" +
        		"             'Y' \r\n" +
        		"           WHEN COALESCE ( B.NG_QTY, 0 ) >= COALESCE ( A.BAD_COUNT, 0 )   \r\n" +
        		"           AND COALESCE ( A.BAD_COUNT, 0 ) > 0 AND A.CONTROL_TYPE = '2' THEN  \r\n" +
        		"             'S' ELSE'N'   \r\n" +
        		"           END \"status\"  \r\n" +
        		"        FROM  \r\n" +
        		"         (  \r\n" +
        		"         SELECT  \r\n" +
        		"           T2.GROUP_CODE,  \r\n" +
        		"           T2.ID,  \r\n" +
        		"           T.ID MO_ID,  \r\n" +
        		"           T2.GROUP_ID,  \r\n" +
        		"           T3.GROUP_NAME,  \r\n" +
        		"           T2.GROUP_SEQ,  \r\n" +
        		"           T1.TECHNICS_NAME,  \r\n" +
        		"           T.TECH_ID,  \r\n" +
        		"           T.MO_NUMBER,  \r\n" +
        		"           T3.CONTROL_TYPE,\r\n" +
        		"           COALESCE ( T3.BAD_COUNT, 0 ) BAD_COUNT,  \r\n" +
        		"           T.DATA_AUTH   \r\n" +
        		"         FROM  \r\n" +
        		"           T_PM_MO_BASE  \r\n" +
        		"           T LEFT JOIN T_CO_TECHNICS T1 ON T.TECH_ID = T1.ID   \r\n" +
        		"           AND T.DATA_AUTH = T1.DATA_AUTH  \r\n" +
        		"           LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2 ON T1.ID = T2.TECH_ID   \r\n" +
        		"           AND T1.DATA_AUTH = T2.DATA_AUTH  \r\n" +
        		"           LEFT JOIN T_CO_GROUP T3 ON T2.GROUP_ID = T3.ID   \r\n" +
        		"         ORDER BY  \r\n" +
        		"           GROUP_SEQ   \r\n" +
        		"         )  \r\n" +
        		"         A LEFT JOIN (  \r\n" +
        		"         SELECT  \r\n" +
        		"           T5.ID,  \r\n" +
        		"           T4.GROUP_CODE,  \r\n" +
        		"           T5.MO_NUMBER,  \r\n" +
        		"           T5.ERROR_CODE,  \r\n" +
        		"           T5.NG_QTY,  \r\n" +
        		"           T5.DATA_AUTH,  \r\n" +
        		"           T6.ERROR_NAME   \r\n" +
        		"         FROM  \r\n" +
        		"           T_WIP_LAST_ERROR T5  \r\n" +
        		"           LEFT JOIN T_CO_AREA T4 ON T4.ID = T5.WORK_STATIONID   \r\n" +
        		"           AND T4.DATA_AUTH = T5.DATA_AUTH  \r\n" +
        		"           LEFT JOIN T_CO_ERROR_CODE T6 ON T5.ERROR_CODE = T6.ERROR_CODE   \r\n" +
        		"           AND T5.DATA_AUTH = T6.DATA_AUTH   \r\n" +
        		"         ) B ON A.MO_NUMBER = B.MO_NUMBER   \r\n" +
        		"         AND A.GROUP_CODE = B.GROUP_CODE   \r\n" +
        		"         AND A.DATA_AUTH = B.DATA_AUTH   \r\n" +
        		"        WHERE  \r\n" +
        		"         A.MO_ID = ? \r\n" +
        		"        ORDER BY  \r\n" +
        		"         A.GROUP_SEQ,  \r\n" +
        		"         NG_QTY DESC";
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, moId);
        return list;
    }

    /**
     * @Description: 清除WipLastError信息
     * @Param: id 不良信息
     * @Author: wzy
     * @ChangeLog: 2023-2-22 wzy 创建方法
     */
    public void delWipLastError(String id) {
        // TODO Auto-generated method stub
        WipLastError lastError = new WipLastError();
        lastError.setId(id);
        daoSupport.delete(lastError);
    }

    /**
     * @Description: 线别是否双轨
     * @Param: areaId 线别id
     * @Param: isTwoTrack 是否双规
     * @Author: wzy
     * @ChangeLog: 2023-2-22 wzy 创建方法
     */
    public long checkTrackType(String areaId, String isTwoTrack) {
        // TODO Auto-generated method stub
        IWrapper<CoArea> qWrapper = WrapperBuilder.create(CoArea.class);
        qWrapper.eq(CoArea::getId, areaId).eq(CoArea::getIsTwoTrack, isTwoTrack);
        return daoSupport.count(qWrapper);
    }

    /**
     * @Description: 获取轨道信息
     * @Author: wzy
     * @ChangeLog: 2023-2-22 wzy 创建方法
     */
    public List<SelectorDataSourceVo> getTrackType(boolean isTwoTrack) {
        String sql = " SELECT CODE AS VALUE,VALUE AS LABEL FROM SY_DICT_VAL " + " WHERE DICT_CODE ='TRACK_TYPE' ";
        if (isTwoTrack) {
            sql += " AND CODE<>'S' ";
        } else {
            sql += " AND CODE = 'S' ";
        }
        return ServiceFacade.getDaoSupport().queryForBeanList(sql, SelectorDataSourceVo.class);
    }

    /**
     * @Description: 根据线体ID获取工作中心绑定的轨道信息 
     * @ChangeLog: 2024/08/05 lj #39760
     */
    public List<SelectorDataSourceVo> getTrackTypeByAreaId(String areaId) {
        String sql = "SELECT DISTINCT CODE AS VALUE,VALUE AS LABEL FROM \n" +
                "T_CO_AREA T1\n" +
                "INNER JOIN SY_DICT_VAL T2\n" +
                "ON T1.TRACK_TYPE = T2.CODE\n" +
                "WHERE AREA_TYPE = '2'\n" +
                "AND DICT_CODE ='TRACK_TYPE'\n" +
                "AND PARENT_ID = ?";
        return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{areaId}, SelectorDataSourceVo.class);
    }

    /**
     * @Title: isExitPmMoBase
     * @author cgc
     * @date 2023年4月17日上午10:52:41
     * @Description:判断该工单是否有已下达的制令单
     */
    public Boolean isExitPmMoBase(String docId, String id) {
        String sql = " SELECT COUNT(1) from T_PM_MO_BASE T where T.PROJECT_ID = ? and id != ?";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, docId, id);
        if (count > 0) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * @Title: updataProject
     * @author cgc
     * @date 2023年4月17日上午10:56:52
     * @Description:修改对应工单的状态
     */
    public void updataProjectBase(String docId) {
        String sql = "UPDATE T_PM_PROJECT_BASE set RELEASE_STATUS = '1'  where ID = ? ";
        ServiceFacade.getDaoSupport().executeSQL(sql, docId);
    }

    /**
     * 根据生产阶别获取线别
     *
     * @param productStep 生产阶别
     * @param dataAuth
     * @return
     */
    public List<SelectorDataSourceVo> getAreaListByStep(String productStep, String dataAuth) {
        String sql = " SELECT ID AS VALUE,AREA_NAME AS LABEL FROM T_CO_AREA WHERE DATA_AUTH = ? AND PRODUCT_STEP = ? ";
        return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{dataAuth, productStep},
                SelectorDataSourceVo.class);
    }

    /**
     * 根据生产阶别获取线别
     *
     * @param productStep 生产阶别
     * @param dataAuth
     * @return
     */
    public List<SelectorDataSourceVo> getAreaListByProductStep(String productStep, String dataAuth) {
        String sql = " SELECT ID AS VALUE,AREA_NAME AS LABEL FROM T_CO_AREA WHERE DATA_AUTH = ? AND PRODUCT_STEP = ? AND  AREA_TYPE='1'";
        return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{dataAuth, productStep},
                SelectorDataSourceVo.class);
    }

    /**
     * 获取工艺参数信息
     *
     * @param dataId 制令单ID
     * @return
     */
    public List<TechnicsParamVo> getTechnicsParam(String dataId) {
        String sql = " SELECT T6.ID,\r\n" + "       TCI.ITEM_CODE,\r\n" + "       T4.ITEM_VER,\r\n"
                + "       T5.VALUE PRODUCT_SIDE_NAME,\r\n" + "       T2.GROUP_NAME,\r\n" + "       T6.PARAM_CODE,\r\n"
                + "       T7.PARAM_NAME,\r\n" + "       T6.IS_DISPLAY,\r\n" + "       T6.PARAM_ATTR,\r\n"
                + "       T6.PARAM_RANGE,\r\n" + "       T8.VALUE PARAM_ATTR_NAME,\r\n"
                + "       T9.VALUE PARAM_RANGE_NAME,\r\n" + "       T6.MAX_VALUE,\r\n" + "       T6.MIN_VALUE,\r\n"
                + "       T6.PARAM_UNIT\r\n" + "  FROM T_PM_MO_BASE T\r\n" + " INNER JOIN T_CO_GROUP T2\r\n"
                + "    ON T2.DATA_AUTH = T.DATA_AUTH\r\n" + " INNER JOIN T_CO_TECHNICS_ROUTE_GROUP T3\r\n"
                + "    ON T.TECH_ID = T3.TECH_ID\r\n" + "   AND T3.GROUP_ID = T2.ID\r\n"
                + "   AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + " LEFT JOIN T_CO_BOM TCB ON TCB.ID = T.MODEL_CODE_ID\r\n"
                + " LEFT JOIN T_CO_ITEM TCI ON TCI.ID = TCB.ITEM_CODE_ID\r\n" + " INNER JOIN T_CO_TECHNICS_PARAM T4\r\n"
                + "    ON T4.GROUP_ID = T2.ID\r\n" + "   AND T4.PRODUCT_SIDE = T.PRODUCT_SIDE\r\n"
                + "   AND T4.BOM_ID = T.MODEL_CODE_ID\r\n" + " INNER JOIN SY_DICT_VAL T5\r\n"
                + "    ON T5.CODE = T4.PRODUCT_SIDE\r\n" + "   AND T5.DICT_CODE = 'PRODUCT_SIDE'\r\n"
                + " INNER JOIN T_CO_TECHNICS_PARAM_SUB T6\r\n" + "    ON T6.PARAM_ID = T4.ID\r\n"
                + "   AND T6.DATA_AUTH = T.DATA_AUTH\r\n" + " INNER JOIN T_CO_GROUP_PARAM T7\r\n"
                + "    ON T7.PARAM_CODE = T6.PARAM_CODE\r\n" + "   AND T7.DATA_AUTH = T.DATA_AUTH\r\n"
                + "    INNER JOIN SY_DICT_VAL T8\r\n" + "    ON T8.CODE = T6.PARAM_ATTR\r\n"
                + "   AND T8.DICT_CODE = 'PARAM_ATTR'\r\n" + "    INNER JOIN SY_DICT_VAL T9\r\n"
                + "    ON T9.CODE = T6.PARAM_RANGE\r\n" + "   AND T9.DICT_CODE = 'PARAM_RANGE'\r\n"
                + " WHERE T.ID = ? ";
        return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{dataId}, TechnicsParamVo.class);
    }

    /**
     * 获取上线制令单的计划数量
     *
     * @param docId
     * @return
     */
    public BigDecimal getOnLinePlanQty(String docId) {
        return ServiceFacade.getDaoSupport().queryForObject("SELECT TPMO.PLAN_QTY FROM T_PM_MO_ONLINE TPMO\r\n"
                + "LEFT JOIN T_PM_MO_BASE TPMB ON TPMB.MO_NUMBER = TPMO.MO_NUMBER AND TPMB.DATA_AUTH = TPMO.DATA_AUTH\r\n"
                + "WHERE TPMB.ID = ?", new Object[]{docId}, BigDecimal.class);
    }

    /**
     * 根据制令单号获取上线制令单信息
     *
     * @param moNumber 制令单号
     * @return
     */
    public PmMoOnline getOnlineMoByMoNumber(String moNumber, String dataAuth) {
        IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
        qWrapper.eq(PmMoOnline::getMoNumber, moNumber).eq(PmMoOnline::getDataAuth, dataAuth);
        List<PmMoOnline> pmMoOnlineList = daoSupport.queryForBeanList(qWrapper);
        PmMoOnline pmMoOnline = null;
        // 防止异常数据导致的报错
        if (CollKit.isNotEmpty(pmMoOnlineList)) {
            pmMoOnline = pmMoOnlineList.get(0);
        }
        return pmMoOnline;
    }

    /**
     * 获取工艺的开始和结束工序名称
     *
     * @param techId
     * @return
     */
    public Map<String, Object> getStartEndGroupByTechId(String techId) {
        String sql = "SELECT\r\n" + "	T3.GROUP_NAME AS START_GROUP,\r\n" + "	T4.GROUP_NAME AS END_GROUP\r\n"
                + "FROM\r\n" + "	T_CO_TECHNICS_ROUTE T\r\n" + "LEFT JOIN T_CO_TECHNICS T2 ON\r\n"
                + "	T.TECH_ID = T2.ID\r\n" + "LEFT JOIN T_CO_GROUP T3 ON\r\n" + "	T3.ID = T.START_GROUP_ID\r\n"
                + "LEFT JOIN T_CO_GROUP T4 ON\r\n" + "	T4.ID = T.END_GROUP_ID\r\n" + "WHERE\r\n" + "	T.TECH_ID = ?";
        return daoSupport.queryForMap(sql, new Object[]{techId});
    }

    /**
     * @Description: 根据制令单ID获取工艺信息
     * @Param: moNumber 制令单 dataAuth 组织机构
     * @Return: map
     * @Author: csj
     * @ChangeLog: 2023-03-27 csj 创建方法
     */
    public Map<String, Object> getTechPhotoByMoId(String techId) {
        Map<String, Object> map = new HashMap<String, Object>(1);
        String sql = " SELECT *\r\n" + "  FROM T_CO_TECHNICS T\r\n" + "   WHERE T.ID = ? ";
        return daoSupport.queryForMap(sql, new Object[]{techId});

    }

    /**
     * @Description: 根据制令单ID删除制令单
     * @Return: map
     * @Author: caojf
     * @ChangeLog: 2023-06-19 caojf 创建方法
     */
    public String delMoBaseInfo(String moId, String pmId) {
        String res = "OK";
        IWrapper<PmProjectBase> qWrapper = WrapperBuilder.create(PmProjectBase.class);
        qWrapper.eq(PmProjectBase::getId, pmId);
        // 查找当前工单信息
        PmProjectBase pmBase = daoSupport.find(qWrapper);

        IWrapper<PmMoBase> mWrapper = WrapperBuilder.create(PmMoBase.class);
        mWrapper.eq(PmMoBase::getProjectId, pmId);
        // 查找当前工单所有下达的制令单
        List<PmMoBase> moBaseList = daoSupport.findAll(mWrapper);
        // 获取当前制令单
        PmMoBase moBase = moBaseList.stream().filter(n -> n.getId().equals(moId)).findFirst().get();

        String one = "1";
        // 非开立状态制令单不允许删除
        if (!moBase.getStatus().equals(one)) {
            return ServiceFacade.getMessageSource().getProText("非开立状态制令单不允许删除", "default_module");
        }

		// 判断当前制令单信息存在于制令单上线表的话不允许删除
		IWrapper<PmMoOnline> onlineWrapper = WrapperBuilder.create(PmMoOnline.class);
		onlineWrapper.eq(PmMoOnline::getMoNumber, moBase.getMoNumber()).eq(PmMoOnline::getDataAuth,
				moBase.getDataAuth());
		long onlineCount = daoSupport.count(onlineWrapper);
		if (onlineCount > 0) {
			return ServiceFacade.getMessageSource().getProText("制令单信息已上线", "default_module");
		}

        moBaseList = moBaseList.stream().filter(n -> !n.getId().equals(moId)).collect(Collectors.toList());
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        AppToolService appToolService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();

        // 如果除了当前制令单外不存在其他制令单，则工单状态更改为开立
        if (moBaseList == null || moBaseList.size() == 0) {
            pmBase.setReleaseStatus("1");
            // pmBase.setPlanQty(BigDecimal.ZERO);
        } else {
            // 获取所有同阶别同面别制令单
            moBaseList = moBaseList.stream()
                    .filter(n -> !n.getId().equals(moId) && n.getProductSide().equals(moBase.getProductSide())
                            && n.getProductStep().equals(moBase.getProductStep()))
                    .collect(Collectors.toList());
            BigDecimal planQty = moBaseList.stream().map(PmMoBase::getPlanQty).reduce(BigDecimal.ZERO, BigDecimal::add);
            pmBase.setReleaseStatus("2");
            // pmBase.setPlanQty(planQty);
        }
        appToolService.editSysDefCol(pmBase, userPrincipal);
        daoSupport.update(pmBase);
        daoSupport.delete(moBase);
        return "OK";
    }

    /**
     * @Title: 校验原先是否存在FQC单未完成,
     */
    public int isExitNotCompletedFQC(String technicsId, String dataAuth) {
        String sql = "   SELECT count(1)  FROM T_QM_INSPECT_PARENT_INFO t JOIN T_WIP_TRACKING t1 ON t.ITEM_SN=t1.PRO_SN AND t1.DATA_AUTH =t.DATA_AUTH \r\n" +
                "         JOIN T_QM_INSPECT_INFO t2 ON t2.id = t.DOC_ID\r\n" +
                "         WHERE t1.TECH_ID =?\r\n" +
                "          AND t1.data_auth = ? \r\n" +
                "          AND ((t2.STATUS IN ('1','3','4')) OR (t2.STATUS = '5' AND t2.TEST_RESULT IS NULL)  OR (t2.STATUS = '5' AND t2.TEST_RESULT ='2')   OR (t2.STATUS = '5' AND t2.TEST_RESULT ='3')) \r\n" +
                " ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, technicsId, dataAuth);
        return count;
    }

    public void saveCoTechnicsBranchProcess(CoTechnicsBranchProcess branchProcess) {
        daoSupport.insert(branchProcess);
    }

    /**
     * 校验当前工作中心是否有在线制令单
     *
     * @param trackType      轨道
     * @param dataAuth       组织机构
     * @param coDeviceVoList 设备列表
     * @return long
     */
    public long checkOnlineDevice(String trackType, String dataAuth, List<CoDeviceVo> coDeviceVoList) {
        long count = 0;
        for (CoDeviceVo coDeviceVo : coDeviceVoList) {
            IWrapper<PmDeviceOnline> qWrapper = WrapperBuilder.create(PmDeviceOnline.class);
            qWrapper.eq(PmDeviceOnline::getDataAuth, dataAuth)
                    .eq(StrKit.isNotEmpty(trackType), PmDeviceOnline::getTrackType, trackType)
                    .eq(PmDeviceOnline::getAreaId, coDeviceVo.getAreaId())
                    .eq(PmDeviceOnline::getDeviceId, coDeviceVo.getDeviceId());
            count += daoSupport.count(qWrapper);
        }
        return count;
    }

    public long checkOnlineDevice(String areaId, String trackType, String dataAuth, List<CoDeviceVo> coDeviceVoList) {
        long count = 0;
        for (CoDeviceVo coDeviceVo : coDeviceVoList) {
            IWrapper<PmDeviceOnline> qWrapper = WrapperBuilder.create(PmDeviceOnline.class);
            qWrapper.eq(PmDeviceOnline::getDataAuth, dataAuth)
                    .eq(StrKit.isNotEmpty(trackType), PmDeviceOnline::getTrackType, trackType)
                    .eq(PmDeviceOnline::getAreaId, areaId)
                    .eq(PmDeviceOnline::getDeviceId, coDeviceVo.getDeviceId());
            count += daoSupport.count(qWrapper);
        }
        return count;
    }

    /**
	 * @Title: 校验该工艺流程是否存在前置工艺，且该前置工艺是否已经上线
     * @Return: map
     * @Author: yy
     * @ChangeLog: 2023-08-31 yy 创建方法
	 */
    public String isExitPreposeTech(String technicsId, String dataAuth, String moNumber, String productStep) {
        String sql = "";
        String res = "";
        IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            qWrapper.eq(CoTechnics::getId, technicsId)
                    .neq(CoTechnics::getPreposeTech, "");
        } else {
            qWrapper.eq(CoTechnics::getId, technicsId)
                    .isNotNull(CoTechnics::getPreposeTech);
        }
        long count = daoSupport.count(qWrapper);

        // 2024-04-26，林逸轩，#38528， 仅SMT阶别 前后置工艺需由同一个工单下达出来，非SMT阶别无需校验为同一个工单
        if (count > 0) {
            sql = " SELECT ID     \r\n" +
                    "  FROM T_CO_TECHNICS TA1\r\n" +
                    " WHERE TA1.TECHNICS_NAME =\r\n" +
                    "       (SELECT T1.TECHNICS_NAME\r\n" +
                    "          FROM T_CO_TECHNICS T1\r\n" +
                    "         WHERE T1.ID =\r\n" +
					"               (SELECT TA.PREPOSE_TECH FROM T_CO_TECHNICS TA WHERE TA.ID = ?))\r\n";
//                    + " AND EXISTS(SELECT ID FROM T_PM_MO_ONLINE TC1 WHERE TC1.MO_NUMBER = TA1.MO_NUMBER AND TC1.DATA_AUTH = TA1.DATA_AUTH)";
			List<Map<String, Object>> idList = new ArrayList<>();
			 String one = "1";
            // 如果是SMT阶别，需要通过当前指令单号关联查询对应的工单中是否有上线的前置工艺制令单
            if (StrKit.equals(one, productStep)) {
                sql += "   AND TA1.MO_NUMBER IN\r\n" +
                        "       (SELECT TB1.MO_NUMBER FROM T_PM_MO_BASE TB1 WHERE TB1.PROJECT_ID = (SELECT T2.PROJECT_ID\r\n" +
                        "                                                          FROM T_PM_MO_BASE T2\r\n" +
                        "                                                         WHERE T2.MO_NUMBER = ?\r\n" +
                        "                                                           AND T2.DATA_AUTH = ?))";
				idList = ServiceFacade.getDaoSupport().queryForMapList(sql,
						new Object[] { technicsId, moNumber, dataAuth });
            } else {
				BussLogger.productInfo(this.getClass(), sql + "--------" + technicsId);
                // 不是SMT阶别的话只需查询所有工单中是否有上线的前置工艺的制令单即可
				idList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { technicsId });
            }
            if (idList != null && !idList.isEmpty()) {
				res = StrKit.toString(idList.get(0).get("ID"));
            } else {
                res = "NG";
                return res;
            }
        }
        /* 2024-04-26，林逸轩，#38528， 仅SMT阶别 前后置工艺需由同一个工单下达出来，非SMT阶别无需校验为同一个工单
        if (count > 0) {
            sql = " SELECT COUNT(1)     \r\n" +
                    "  FROM T_CO_TECHNICS TA1\r\n" +
                    " WHERE TA1.TECHNICS_NAME =\r\n" +
                    "       (SELECT T1.TECHNICS_NAME\r\n" +
                    "          FROM T_CO_TECHNICS T1\r\n" + 
                    "         WHERE T1.ID =\r\n" +
                    "               (SELECT TA.PREPOSE_TECH FROM T_CO_TECHNICS TA WHERE TA.ID = ?))\r\n" +
                    "   AND TA1.MO_NUMBER IN\r\n" +
                    "       (SELECT TB1.MO_NUMBER FROM T_PM_MO_BASE TB1 WHERE TB1.PROJECT_ID = (SELECT T2.PROJECT_ID\r\n" +
                    "                                                          FROM T_PM_MO_BASE T2\r\n" +
                    "                                                         WHERE T2.MO_NUMBER = ?\r\n" +
                    "                                                           AND T2.DATA_AUTH = ?)) "
                    + " AND EXISTS(SELECT ID FROM T_PM_MO_ONLINE TC1 WHERE TC1.MO_NUMBER = TA1.MO_NUMBER AND TC1.DATA_AUTH = TA1.DATA_AUTH)";
            count = ServiceFacade.getDaoSupport().queryForInt(sql, technicsId, moNumber, dataAuth);
            if (count == 0) {
                res = "NG";
                return res;
            } else {
                sql = " SELECT ID     \r\n" +
                        "  FROM T_CO_TECHNICS TA1\r\n" +
                        " WHERE TA1.TECHNICS_NAME =\r\n" +
                        "       (SELECT T1.TECHNICS_NAME\r\n" +
                        "          FROM T_CO_TECHNICS T1\r\n" +
                        "         WHERE T1.ID =\r\n" +
                        "               (SELECT TA.PREPOSE_TECH FROM T_CO_TECHNICS TA WHERE TA.ID = ?))\r\n" +
                        "   AND TA1.MO_NUMBER IN\r\n" +
                        "       (SELECT TB1.MO_NUMBER FROM T_PM_MO_BASE TB1 WHERE TB1.PROJECT_ID = (SELECT T2.PROJECT_ID\r\n" +
                        "                                                          FROM T_PM_MO_BASE T2\r\n" +
                        "                                                         WHERE T2.MO_NUMBER = ?\r\n" +
                        "                                                           AND T2.DATA_AUTH = ?))"
                        + " AND EXISTS(SELECT ID FROM T_PM_MO_ONLINE TC1 WHERE TC1.MO_NUMBER = TA1.MO_NUMBER AND TC1.DATA_AUTH = TA1.DATA_AUTH)  ";
                Map<String, Object> resMap = ServiceFacade.getDaoSupport().queryForMap(sql, technicsId, moNumber, dataAuth);
                res = StrKit.toString(resMap.get("ID"));
            }
        }*/
        return res;
    }
	/**
	 * @Title: 更新产线上的旧制令单工艺改成新制令单工艺
	 * @Author: yy
     * @ChangeLog: 2023-08-31 yy 创建方法
	 */
	public void updateOldTechTrackingInfo(String newTechId, String oldTechId) {
        String updateSql = "UPDATE T_WIP_TRACKING SET TECH_ID = ? WHERE TECH_ID = ?";
        ServiceFacade.getDaoSupport().executeSQL(updateSql,newTechId,oldTechId);
    }

	/**
	 * @Title: 更新产线上的旧制令单工艺改成新制令单工艺
	 * @Author: yy
     * @ChangeLog: 2023-08-31 yy 创建方法
	 */
	public void updateOldTechTrackingTechGroupInfo(String newTechGroupId, String oldTechGroupId) {
        String updateSql = "UPDATE T_WIP_TRACKING SET GROUP_ID = ? WHERE GROUP_ID = ?";
        ServiceFacade.getDaoSupport().executeSQL(updateSql,newTechGroupId,oldTechGroupId);
    }

    public static List<Map<String, Object>> getBadInfoQuery(String dataAuth, String moId) {

        String sql = "SELECT  \r\n" +
        		"         COALESCE ( B.ID, A.ID ) \"id\",  \r\n" +
        		"         A.MO_NUMBER \"moNumber\",  \r\n" +
        		"         A.GROUP_NAME \"groupName\",  \r\n" +
        		"         A.GROUP_CODE \"groupCode\",  \r\n" +
        		"         A.GROUP_ID \"groupId\",  \r\n" +
        		"         A.GROUP_SEQ,  \r\n" +
        		"         A.TECHNICS_NAME,  \r\n" +
        		"         A.TECH_ID \"techId\",  \r\n" +
        		"         A.DATA_AUTH,  \r\n" +
        		"         B.ERROR_CODE \"errorCode\",  \r\n" +
        		"         B.ERROR_NAME \"errorName\",  \r\n" +
        		"         COALESCE ( B.NG_QTY, 0 ) \"ngQty\",  \r\n" +
        		"         COALESCE ( A.BAD_COUNT, 0 ) \"badCount\",  \r\n" +
        		"         A.CONTROL_TYPE,\r\n" +
        		"        CASE  \r\n" +
        		"             \r\n" +
        		"           WHEN COALESCE ( B.NG_QTY, 0 ) >= COALESCE ( A.BAD_COUNT, 0 )   \r\n" +
        		"           AND COALESCE ( A.BAD_COUNT, 0 ) > 0 AND A.CONTROL_TYPE = '1' THEN  \r\n" +
        		"             'Y' \r\n" +
        		"           WHEN COALESCE ( B.NG_QTY, 0 ) >= COALESCE ( A.BAD_COUNT, 0 )   \r\n" +
        		"           AND COALESCE ( A.BAD_COUNT, 0 ) > 0 AND A.CONTROL_TYPE = '2' THEN  \r\n" +
        		"             'S' ELSE'N'   \r\n" +
        		"           END \"status\"  \r\n" +
        		"        FROM  \r\n" +
        		"         (  \r\n" +
        		"         SELECT  \r\n" +
        		"           T2.GROUP_CODE,  \r\n" +
        		"           T2.ID,  \r\n" +
        		"           T.ID MO_ID,  \r\n" +
        		"           T2.GROUP_ID,  \r\n" +
        		"           T3.GROUP_NAME,  \r\n" +
        		"           T2.GROUP_SEQ,  \r\n" +
        		"           T1.TECHNICS_NAME,  \r\n" +
        		"           T.TECH_ID,  \r\n" +
        		"           T.MO_NUMBER,  \r\n" +
        		"           T3.CONTROL_TYPE,\r\n" +
        		"           COALESCE ( T3.BAD_COUNT, 0 ) BAD_COUNT,  \r\n" +
        		"           T.DATA_AUTH   \r\n" +
        		"         FROM  \r\n" +
        		"           T_PM_MO_BASE  \r\n" +
        		"           T LEFT JOIN T_CO_TECHNICS T1 ON T.TECH_ID = T1.ID   \r\n" +
        		"           AND T.DATA_AUTH = T1.DATA_AUTH  \r\n" +
        		"           LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2 ON T1.ID = T2.TECH_ID   \r\n" +
        		"           AND T1.DATA_AUTH = T2.DATA_AUTH  \r\n" +
        		"           LEFT JOIN T_CO_GROUP T3 ON T2.GROUP_ID = T3.ID   \r\n" +
        		"         ORDER BY  \r\n" +
        		"           GROUP_SEQ   \r\n" +
        		"         )  \r\n" +
        		"         A LEFT JOIN (  \r\n" +
        		"         SELECT  \r\n" +
        		"           T5.ID,  \r\n" +
        		"           T4.GROUP_CODE,  \r\n" +
        		"           T5.MO_NUMBER,  \r\n" +
        		"           T5.ERROR_CODE,  \r\n" +
        		"           T5.NG_QTY,  \r\n" +
        		"           T5.DATA_AUTH,  \r\n" +
        		"           T6.ERROR_NAME   \r\n" +
        		"         FROM  \r\n" +
        		"           T_WIP_LAST_ERROR T5  \r\n" +
        		"           LEFT JOIN T_CO_AREA T4 ON T4.ID = T5.WORK_STATIONID   \r\n" +
        		"           AND T4.DATA_AUTH = T5.DATA_AUTH  \r\n" +
        		"           LEFT JOIN T_CO_ERROR_CODE T6 ON T5.ERROR_CODE = T6.ERROR_CODE   \r\n" +
        		"           AND T5.DATA_AUTH = T6.DATA_AUTH   \r\n" +
        		"         ) B ON A.MO_NUMBER = B.MO_NUMBER   \r\n" +
        		"         AND A.GROUP_CODE = B.GROUP_CODE   \r\n" +
        		"         AND A.DATA_AUTH = B.DATA_AUTH   \r\n" +
        		"        WHERE  \r\n" +
        		"         A.MO_ID = ? \r\n" +
        		"        ORDER BY  \r\n" +
        		"         A.GROUP_SEQ,  \r\n" +
        		"         NG_QTY DESC";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, moId);
        return list;
    }
}

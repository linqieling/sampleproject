package moredev.systemmodel.datacollection.dao;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.configinfo.templateconfig.onlineprintconfig.model.entity.OnlinePrintConfig;
import moredev.configinfo.templateconfig.onlineprintconfig.model.entity.OnlinePrintConfigDetail;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.systemmodel.datacollection.model.entity.ViewWmsDocItem;
import moredev.systemmodel.datacollection.model.vo.MoNumberInfoVo;
import moredev.systemmodel.datacollection.model.vo.TechItemVo;

/**
 * @Title 数据采集操作Dao
 * @Description 数据采集操作Dao
 * @ClassName CollectionDao
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-1-17 wzy 创建类
 */
public class CollectionDao {
	private final Log log = LogFactory.getLog(CollectionDao.class);
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 
	 * @MethodName: getOrderSelBywork
	 * @Description: 获取指令信息
	 * @author wzy
	 * @param userId   用户ID
	 * @param dataAuth 组织机构
	 * @param workSn   工作中心SN
	 * @return List<SelectorDataSourceVo>
	 * @date 2023-1-17
	 */
	public List<SelectorDataSourceVo> getOrderSelByWork(String userId, String dataAuth, String workSn) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = " SELECT DISTINCT B.TCL_CODE AS VALUE,  " + " B.TCL_CODE || ' ' || E.TCL_NAME  AS LABEL "
				+ "  FROM T_WORKSTATION_CMD A " + " JOIN T_COMMAND_SET_DETAIL B  " + " ON A.TCS_CODE = B.TCS_CODE "
				+ " JOIN T_CO_JOB_CMDLIST C " + " ON C.CMJ_TCL_CODE = B.TCL_CODE  "
				+ " AND C.CMJ_TCS_CODE = B.TCS_CODE " + " JOIN T_CO_USER_JOB D " + " ON D.JOB_ID = C.JOB_ID "
				+ " LEFT JOIN T_COMMAND_LIST E " + " ON B.TCL_CODE = E.TCL_CODE " + " JOIN T_CO_JOB F "
				+ " ON F.ID = D.JOB_ID " + " WHERE A.TW_STATIONSN = ? " + " AND D.USER_ID = ? "
				+ " AND F.DATA_AUTH = ? " + " UNION ALL   "
				+ " SELECT TCL_CODE AS VALUE, TCL_CODE || ' ' || TCL_NAME AS LABEL " + " FROM T_COMMAND_LIST  "
				+ " WHERE TCL_TYPE = 'A'  " + " ORDER BY VALUE ";
		whereList.add(workSn);
		whereList.add(userId);
		whereList.add(dataAuth);
		return daoSupport.queryForBeanList(sql, whereList.toArray(), SelectorDataSourceVo.class);

	}

	/**
	 * 
	 * @MethodName: getOrderSelByArea
	 * @Description: 获取指令信息
	 * @author wzy
	 * @param userId   用户ID
	 * @param dataAuth 组织机构
	 * @param areaSn   仓库编码
	 * @return List<SelectorDataSourceVo>
	 * @date 2023-1-17
	 */
	public List<SelectorDataSourceVo> getOrderSelByArea(String userId, String dataAuth, String areaSn) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = " SELECT DISTINCT B.TCL_CODE AS \"VALUE\", B.TCL_CODE || ' ' || F.TCL_NAME AS LABEL "
				+ " FROM T_WMS_AREA A " + " JOIN T_COMMAND_SET_DETAIL B " + " ON A.RELATE_ORDERSET = B.TCS_CODE "
				+ " JOIN T_CO_JOB_CMDLIST C " + " ON C.CMJ_TCL_CODE = B.TCL_CODE " + " AND C.CMJ_TCS_CODE = B.TCS_CODE "
				+ " JOIN T_CO_USER_JOB D " + " ON D.JOB_ID = C.JOB_ID " + " LEFT JOIN T_COMMAND_LIST F "
				+ " ON B.TCL_CODE = F.TCL_CODE " + " WHERE A.AREA_SN = ? " + " AND A.DATA_AUTH = ? "
				+ " AND D.USER_ID = ? " + " UNION ALL "
				+ " SELECT TCL_CODE AS \"VALUE\", TCL_CODE || ' ' || TCL_NAME AS LABEL " + " FROM T_COMMAND_LIST "
				+ " WHERE 1 = 1 " + " AND TCL_TYPE = 'A' " + " ORDER BY \"VALUE\" ";
		whereList.add(areaSn);
		whereList.add(dataAuth);
		whereList.add(userId);
		return daoSupport.queryForBeanList(sql, whereList.toArray(), SelectorDataSourceVo.class);

	}

	/**
	 * 
	 * @MethodName: getOrderSelByDocType
	 * @Description: 获取指令信息
	 * @author wzy
	 * @param userId   用户ID
	 * @param dataAuth 组织机构
	 * @param docType  单据类型
	 * @return List<SelectorDataSourceVo>
	 * @date 2023-1-17
	 */
	public List<SelectorDataSourceVo> getOrderSelByDocType(String userId, String dataAuth, String docType) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = " SELECT DISTINCT E.COMMAND_SN AS VALUE, " + " E.COMMAND_SN || ' ' || F.TCL_NAME AS LABEL "
				+ " FROM T_WMS_DOC_TYPE A " + " LEFT JOIN T_WMS_DOC_COMMAND E " + " ON A.TYPE_SN = E.TYPE_SN "
				+ " AND A.DATA_AUTH = E.DATA_AUTH " + " JOIN T_COMMAND_SET_DETAIL B "
				+ " ON E.COMMAND_SET = B.TCS_CODE " + " JOIN T_CO_JOB_CMDLIST C " + " ON C.CMJ_TCL_CODE = B.TCL_CODE "
				+ " AND C.CMJ_TCS_CODE = B.TCS_CODE " + " JOIN T_CO_USER_JOB D " + " ON D.JOB_ID = C.JOB_ID "
				+ " LEFT JOIN T_COMMAND_LIST F " + " ON E.COMMAND_SN = F.TCL_CODE " + " WHERE A.TYPE_SN =? "
				+ " AND A.DATA_AUTH = ? " + " AND D.USER_ID = ? " + " UNION ALL "
				+ " SELECT TCL_CODE AS VALUE, TCL_CODE || ' ' || TCL_NAME AS LABEL " + " FROM T_COMMAND_LIST "
				+ " WHERE 1 = 1 " + " AND TCL_TYPE = 'A' " + " ORDER BY VALUE ";
		whereList.add(docType);
		whereList.add(dataAuth);
		whereList.add(userId);
		return daoSupport.queryForBeanList(sql, whereList.toArray(), SelectorDataSourceVo.class);

	}

	/**
	 * 
	 * @MethodName: getLabelTemplate
	 * @Description: 获取模板信息
	 * @author wzy
	 * @param templateId 模板id
	 * @return LabelTemplate 模板对象
	 * @date 2023-1-17
	 */
	public LabelTemplate getLabelTemplate(String templateId) {
		return daoSupport.find(templateId, LabelTemplate.class);
	}

	/**
	 * 将对象序列化为字符串
	 *
	 * @param obj 需要序列化的对象
	 * @return 返回序列化后的字符串
	 * @throws IOException
	 * @author caojf
	 */
	public static String serialize(Object obj) throws IOException {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		ObjectOutputStream objectOutputStream;
		objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);
		objectOutputStream.writeObject(obj);
		String string = byteArrayOutputStream.toString("ISO-8859-1");
		objectOutputStream.close();
		return string;
	}

	/**
	 * 将字符串反序列化为对象
	 *
	 * @param str 需要序列化的对象
	 * @return 返回反序列化后的对象
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @author caojf
	 */
	public static Object serializeToObject(String str) throws IOException, ClassNotFoundException {
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(str.getBytes("ISO-8859-1"));
		ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream);
		Object object = objectInputStream.readObject();
		objectInputStream.close();
		byteArrayInputStream.close();
		return object;
	}

	/**
	 * @Description: 获取操作类型
	 * @Param: dataAuth 组织机构
	 * @Param: typeSn TYPE_SN
	 * @Param: docNo 单号
	 * @Author: wzy
	 * @ChangeLog: 2020-05-20 wzy 创建方法
	 */
	public static WmsDocType getDocItemType(String dataAuth, String typeSn) {

		String sql = "SELECT OPERATE_TYPE FROM T_WMS_DOC_TYPE WHERE DATA_AUTH=? AND TYPE_SN=? ";

		return daoSupport.queryForBean(sql, new Object[] { dataAuth, typeSn }, WmsDocType.class);
	}

	/**
	 * @Description: 获取单据物料信息 通过入库单
	 * @Param: dataAuth 组织机构
	 * @Param: docNo 单号
	 * @Author: wzy
	 * @ChangeLog: 2022-2-7 wzy 创建方法
	 */
	public static List<ViewWmsDocItem> getDocItemInfoByRec(String dataAuth, String docNo) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = " SELECT T1.ID,T3.DOC_NO,coalesce(T4.ITEM_CODE,T6.ITEM_CODE) AS ITEM_CODE,T1.STATUS, T1.PLAN_QTY,T1.RECEIVE_QTY  AS INOUT_QTY, T1.HANDOVER_QTY, "
				+ " A.NAME          AUTHNAME, T2.VALUE,T3.DOC_TYPE, T1.DATA_AUTH " + " FROM T_WMS_RECEIVE_ITEM T1 "
				+ " LEFT JOIN T_WMS_RECEIVE_DOC T3 " + " ON T1.RECEIVE_DOC_ID = T3.ID " + " LEFT JOIN T_CO_ITEM T4  "
				+ " ON T1.ITEM_CODE_ID = T4.ID " + " LEFT JOIN SY_DEPT A " + " ON A.ID = T1.DATA_AUTH "
				+ " LEFT JOIN SY_DICT_VAL T2 " + " ON T2.DICT_CODE = 'DOC_STATUS' " + " AND T2.CODE = T1.STATUS  "
				+ " LEFT JOIN T_CO_BOM T5 " + " ON T1.MODEL_CODE_ID = T5.ID " + " LEFT JOIN T_CO_ITEM T6 "
				+ " ON T5.ITEM_CODE_ID =T6.ID " + " WHERE 1=1 ";
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T1.DATA_AUTH = ? ";
			whereList.add(dataAuth);
		}
		if (StrKit.isNotBlank(docNo)) {
			sql += " AND T3.DOC_NO = ? ";
			whereList.add(docNo);
		}
		return daoSupport.queryForBeanList(sql, whereList.toArray(), ViewWmsDocItem.class);
	}

	/**
	 * @Description: 获取单据物料信息 通过出库单
	 * @Param: dataAuth 组织机构
	 * @Param: docNo 单号
	 * @Author: wzy
	 * @ChangeLog: 2022-2-7 wzy 创建方法 MODEL_CODE_ID 添加
	 */
	public static List<ViewWmsDocItem> getDocItemInfoByOut(String dataAuth, String docNo) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = "SELECT T.ID,T1.DOC_NO,coalesce(T4.ITEM_CODE,T6.ITEM_CODE) AS ITEM_CODE,T.STATUS,T.PLAN_QTY,T.OUT_QTY      AS INOUT_QTY, "
				+ " COALESCE(SUM(T7.ITEM_QTY),0) AS HANDOVER_QTY, SD.NAME        AS AUTHNAME,T2.VALUE,T1.DOC_TYPE,T.DATA_AUTH "
				+ " FROM T_WMS_OUTSTOCK_ITEM T " + " LEFT JOIN T_WMS_OUTSTOCK_DOC T1 "
				+ " ON T.OUTSTOCK_DOC_ID = T1.ID " + " LEFT JOIN T_CO_ITEM T4 " + " ON T.ITEM_CODE_ID = T4.ID "
				+ " LEFT JOIN SY_DEPT SD " + "  ON T.DATA_AUTH = SD.ID " + " LEFT JOIN SY_DICT_VAL T2 "
				+ " ON T2.DICT_CODE = 'DOC_STATUS' " + " AND T2.CODE = T.STATUS " + " LEFT JOIN T_CO_BOM T5 "
				+ " ON T.MODEL_CODE_ID = T5.ID " + " LEFT JOIN T_CO_ITEM T6 " + " ON T5.ITEM_CODE_ID =T6.ID "
				+ " LEFT JOIN T_WMS_OUTSTOCK_DETAIL T7 ON T7.ITEM_ID = T.ID AND T7.HANDOVER_EMP IS NOT NULL "
				+ " WHERE 1=1 ";
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T.DATA_AUTH = ? ";
			whereList.add(dataAuth);
		}
		if (StrKit.isNotBlank(docNo)) {
			sql += " AND T1.DOC_NO = ? ";
			whereList.add(docNo);
		}

		sql += " GROUP BY T.ID,T1.DOC_NO,coalesce(T4.ITEM_CODE,T6.ITEM_CODE),T.STATUS,T.PLAN_QTY,T.OUT_QTY,SD.NAME ,T2.VALUE,T1.DOC_TYPE,T.DATA_AUTH ";
		return daoSupport.queryForBeanList(sql, whereList.toArray(), ViewWmsDocItem.class);
	}

	/**
	 * @Description: 获取单据物料信息 通过调拨单
	 * @Param: dataAuth 组织机构
	 * @Param: docNo 单号
	 * @Author: wzy
	 * @ChangeLog: 2022-2-7 wzy 创建方法
	 */
	public static List<ViewWmsDocItem> getDocItemInfoByAllot(String dataAuth, String docNo) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = "SELECT T1.ID,T3.DOC_NO,T4.ITEM_CODE,T1.STATUS,T1.PLAN_QTY,T1.RECEIVE_QTY  AS INOUT_QTY, "
				+ " T1.HANDOVER_QTY,A.NAME          AUTHNAME,T2.VALUE,T3.DOC_TYPE,T1.DATA_AUTH "
				+ " FROM T_WMS_ALLOT_ITEM T1 " + " LEFT JOIN T_WMS_ALLOT_DOC T3 " + " ON T1.DOC_ID = T3.ID "
				+ " LEFT JOIN T_CO_ITEM T4 " + " ON T1.ITEM_CODE_ID = T4.ID " + " LEFT JOIN SY_DEPT A "
				+ " ON A.ID = T1.DATA_AUTH " + " LEFT JOIN SY_DICT_VAL T2 " + " ON T2.DICT_CODE = 'DOC_STATUS' "
				+ " AND T2.CODE = T1.STATUS " + " WHERE 1=1 ";
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T1.DATA_AUTH = ? ";
			whereList.add(dataAuth);
		}
		if (StrKit.isNotBlank(docNo)) {
			sql += " AND T3.DOC_NO = ? ";
			whereList.add(docNo);
		}
		return daoSupport.queryForBeanList(sql, whereList.toArray(), ViewWmsDocItem.class);
	}

	/**
	 * @Description: 获取制令单号 获取 制令单信息
	 * @Param: dataAuth 组织机构
	 * @Param: moNumber 单号
	 * @Author: wzy
	 * @ChangeLog: 2022-2-7 wzy 创建方法
	 */
	public static MoNumberInfoVo getMoNumber(String dataAuth, String moNumber) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = " SELECT T1.ID,  T1.MO_NUMBER, T4.ITEM_CODE,   T2.MODEL_VER,T2.ID AS BOM_ID,  "
				+ " T1.PRODUCT_SIDE,T1.PRODUCT_STEP,   T4.ITEM_NAME,  T4.ITEM_SPEC,  T4.ITEM_SPEC,   "
				+ " COALESCE(T1.INPUT_QTY,0) AS INPUT_QTY,  COALESCE(T1.OUTPUT_QTY,0) AS OUTPUT_QTY,   "
				+ " COALESCE(T1.OUTPUT_QTY,0)-COALESCE(T1.SCRAP_QTY,0) AS GOOD_QTY, "
				+ " COALESCE(T1.SCRAP_QTY,0) AS SCRAP_QTY,T1.PLAN_QTY   " + " FROM T_PM_MO_BASE T1  "
				+ " LEFT JOIN T_CO_BOM T2 " + " ON T2.ID = T1.MODEL_CODE_ID " + " LEFT JOIN T_CO_ITEM T4  "
				+ " ON T2.ITEM_CODE_ID = T4.ID  " + " WHERE 1=1 ";
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T1.DATA_AUTH = ? ";
			whereList.add(dataAuth);
		}
		if (StrKit.isNotBlank(moNumber)) {
			sql += " AND T1.MO_NUMBER = ? ";
			whereList.add(moNumber);
		}
		return daoSupport.queryForBean(sql, whereList.toArray(), MoNumberInfoVo.class);
	}

	public static List<TechItemVo> getTechItem(String dataAuth, String moNumber, String groupCode) {
		// TODO Auto-generated method stub
		String sql = "  SELECT T5.VALUE       AS ITEM_TYPE,  \r\n" + "                 T4.ITEM_CODE,  \r\n"
				+ "                 T4.ITEM_NAME,  \r\n" + "                 T4.ITEM_SPEC,  \r\n"
				+ "                 T3.CONTROL_QTY,  \r\n" + "                 T3.ITEM_SOURCE,  \r\n"
				+ "                 T3.ASSY_SEQ,  \r\n" + "                 T6.RULE_NAME   AS BARCODE_RULE  \r\n"
				+ "            FROM T_CO_TECH_ITEM T  \r\n" + "            LEFT JOIN T_PM_MO_BASE T2  \r\n"
				+ "              ON T.MODEL_CODE_ID = T2.MODEL_CODE_ID  \r\n"
				+ "             AND T.PRODUCT_STEP = T2.PRODUCT_STEP   \r\n"
				+ "            LEFT JOIN T_CO_TECH_ITEM_SUB T3  \r\n" + "              ON T3.TI_ID = T.ID  \r\n"
				+ "             AND T3.DATA_AUTH = T.DATA_AUTH  \r\n" + "            LEFT JOIN T_CO_BOM B \r\n"
				+ "              ON T.MODEL_CODE_ID = B.ID  \r\n" + "            LEFT JOIN T_CO_ITEM T4  \r\n"
				+ "              ON T4.ID = B.ITEM_CODE_ID \r\n" + "            LEFT JOIN SY_DICT_VAL T5  \r\n"
				+ "              ON T5.DICT_CODE = 'TCEI_ITEM_TYPE'  \r\n"
				+ "             AND T5.CODE = T3.ITEM_TYPE  \r\n" + "            LEFT JOIN T_CO_BARCODE_RULE T6  \r\n"
				+ "              ON T6.ID = T3.BARCODE_RULE  \r\n"
				+ "             AND T6.DATA_AUTH = T3.DATA_AUTH  \r\n" + "           WHERE T.IS_DEFAULT = 'Y'  \r\n"
				+ "             AND T.GROUP_CODE = ?  \r\n" + "             AND T2.MO_NUMBER = ?  \r\n"
				+ "             AND T.DATA_AUTH = ?  \r\n" + "             AND T3.ITEM_TYPE = '4' ";
		return daoSupport.queryForBeanList(sql, new Object[] { groupCode, moNumber, dataAuth }, TechItemVo.class);
	}

	public static List<WipKeypInfo> getWipKeypInfo(String dataAuth, String moNumber, String groupCode,
			BigDecimal assySeq) {
		// TODO Auto-generated method stub
		IWrapper<WipKeypInfo> qWrapper = WrapperBuilder.create(WipKeypInfo.class);
		qWrapper.eq(WipKeypInfo::getDataAuth, dataAuth).eq(WipKeypInfo::getMoNumber, moNumber)
				.eq(WipKeypInfo::getGroupCode, groupCode).eq(WipKeypInfo::getAssySeq, assySeq)
				.in(WipKeypInfo::getStatus, ListKit.of("1", "2"));
		return daoSupport.queryForBeanList(qWrapper);
	}

	/**
	 * @MethodName: getEsopInfoById
	 * @Description: 通过esopId获取文件信息
	 * @Param: esopId esop文件ID
	 * @Author: wzy
	 * @ChangeLog: 2022-2-7 wzy 创建方法
	 */
	public List<CoEsopInfo> getEsopInfoByEsopId(String esopId) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopInfo> qWrapper = WrapperBuilder.create(CoEsopInfo.class);
		qWrapper.eq(CoEsopInfo::getId, esopId);
		return daoSupport.queryForBeanList(qWrapper);

	}

	/**
	 * @MethodName: showMoEsopFile
	 * @Description: 通过产品信息获取取文件信息
	 * @Param: modelCodeId 产品id
	 * @Param: proSide 面别
	 * @Param: proStep 阶别
	 * @Param: groupId 工序id
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2022-2-7 wzy 创建方法
	 */
	public List<CoEsopInfo> showMoEsopFile(String modelCodeId, String proSide, String proStep, String groupId,
			String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T2.* " + "  FROM T_CO_ESOP_FILE_MODEL_INFO_SUB T\r\n"
				+ "  LEFT JOIN T_CO_ESOP_MODEL_INFO T1\r\n" + "    ON T.ESOP_MODEL_ID = T1.ID\r\n"
				+ "  LEFT JOIN T_CO_ESOP_INFO T2\r\n" + "    ON T.ESOP_FILE_ID = T2.ID\r\n"
				+ " WHERE  /*T.IS_DEFAULT = 'Y' AND*/ T.IS_VALID = 'Y'   ";
		List<Object> list = new ArrayList<Object>();
		if (StrKit.isNotBlank(modelCodeId)) {
			sql += " AND T1.MODEL_CODE_ID = ? ";
			list.add(modelCodeId);
		}
		if (StrKit.isNotBlank(proSide)) {
			sql += " AND T1.PRODUCT_SIDE = ? ";
			list.add(proSide);
		}
		if (StrKit.isNotBlank(proStep)) {
			sql += " AND T1.PRODUCT_STEP = ? ";
			list.add(proStep);
		}
		if (StrKit.isNotBlank(groupId)) {
			sql += " AND T1.GROUP_ID = ? ";
			list.add(groupId);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND T1.DATA_AUTH = ? ";
			list.add(dataAuth);
		}
		log.info(sql + ":" + StrKit.join(",", list));
		return daoSupport.queryForBeanList(sql, list.toArray(), CoEsopInfo.class);
	}

	/**
	 * 获取当前工序的打印模板类型
	 * 
	 * @param groupId
	 * @param dataAuth
	 * @return
	 */
	public List<String> getWorkStationLabelType(String groupId, String dataAuth) {
		List<String> labelTypeList = new ArrayList<String>();
		IWrapper<OnlinePrintConfig> oWrapper = WrapperBuilder.create(OnlinePrintConfig.class);
		oWrapper.eq(OnlinePrintConfig::getGroupId, groupId).eq(OnlinePrintConfig::getIsValid, "Y");
		List<OnlinePrintConfig> pcList = daoSupport.queryForBeanList(oWrapper);
		if (pcList != null && pcList.size() > 0) {
			IWrapper<OnlinePrintConfigDetail> pWrapper = WrapperBuilder.create(OnlinePrintConfigDetail.class);
			pWrapper.in(OnlinePrintConfigDetail::getConfigId,
					pcList.stream().map(n -> n.getId()).collect(Collectors.toList()));
			List<OnlinePrintConfigDetail> pcdList = daoSupport.queryForBeanList(pWrapper);
			if (pcdList != null && pcdList.size() > 0) {
				IWrapper<LabelTemplate> qWrapper = WrapperBuilder.create(LabelTemplate.class);
				qWrapper.in(LabelTemplate::getId,
						pcdList.stream().map(n -> n.getTemplateId()).collect(Collectors.toList()));
				List<LabelTemplate> tplList = daoSupport.queryForBeanList(qWrapper);
				if (tplList != null && tplList.size() > 0) {
					labelTypeList = tplList.stream().map(n -> n.getLabelType()).distinct().collect(Collectors.toList());
				}
			}
		}

		return labelTypeList;

	}

}

package com.more.mes.base.wms.receive;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import com.more.buss.db.templateconfiguration.CoLabelDataconfigure;
import com.more.buss.db.templateconfiguration.CoLabelDatasource;
import com.more.buss.db.templateconfiguration.CoLabelMoresource;
import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.common.cls.BussTemplate;
import moredev.configinfo.templateconfig.model.entity.MlTemplate;

/**
 * @ClassName: BussInitPrint
 * @Description: 初始化打印共用类
 * @author chs
 * @date 2023年5月11日
 * 
 */
public class BussInitPrint {

	/**
	 * @Description: 新增模板
	 * @param @param docType
	 * @param @param tempId
	 * @param @param dataAuth 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2023年5月11日
	 */
	@SuppressWarnings("unchecked")
	public static Object addTempl(Map<String,Object> dataMap,String tempId,String dataAuth) {
		// TODO Auto-generated method stub
		// TODO待优化
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
			List<Map<String, Object>> addMapList = (List<Map<String, Object>>) dataMap.get("dataItems");
			// 模板标签
			String labelName = DataUtils.getMapString(dataMap, "labelName");// 模板名称
			String labelSort = DataUtils.getMapString(dataMap, "labelSort");// 模板分类
			String isDocFlag = DataUtils.getMapString(dataMap, "isDocFlag");// 模板分类
			// 打印日志数据项
			String itemCode = DataUtils.getMapString(dataMap, "selItemCode");// 物料料号
			String itemQty = DataUtils.getMapString(dataMap, "selItemNum");// 物料数量
			String sqlText = DataUtils.getMapString(dataMap, "sql");
			Date date = new Date();
			// 新建模板
			LabelTemplate labelTemplate = new LabelTemplate();
			labelTemplate.setId(tempId);
			labelTemplate.setDataAuth(dataAuth);
			labelTemplate.setCreateUser(userId);
			labelTemplate.setCreateTime(date);
			labelTemplate.setLabelType("2");
			labelTemplate.setStatus("1");
			labelTemplate.setLabelName(labelName);
			labelTemplate.setLabelSort(labelSort);
			labelTemplate.setDocFlag(isDocFlag);
			labelTemplate.setSizeUnit("mm");

			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			BussTemplateDao bussTemplate = new BussTemplateDao();
			// 模板名称唯一性校验
			boolean checkFalt = bussTemplate.checkLabelName(labelName, dataAuth);
			if (!checkFalt) {
				if (!Objects.isNull(transactionManager)) {
					transactionManager.rollback(transactionStatus);
				}
				return  Result.fail("模板名称重复");
			}

			daoSupport.insert(labelTemplate);
			// 保存模板数据源
			CoLabelDatasource labelDataSource = new CoLabelDatasource();
			labelDataSource.setId(IdKit.fastSimpleUUID());
			labelDataSource.setCreateUser(userId);
			labelDataSource.setCreateTime(date);
			labelDataSource.setDataAuth(dataAuth);
			labelDataSource.setTemplateId(tempId);
			labelDataSource.setNumAlias(itemQty);
			labelDataSource.setCodeAlias(itemCode);
			labelDataSource.setSqlText(sqlText);
			daoSupport.insert(labelDataSource);
			// 模板数据项
			LabelDataItems labelDataItems = new LabelDataItems();
			labelDataItems.setDataAuth(dataAuth);
			labelDataItems.setCreateUser(userId);
			labelDataItems.setCreateTime(date);
			labelDataItems.setTemplateId(tempId);
			labelDataItems.setPictureFlag("N");
			// 模板数据项配置信息表
			CoLabelDataconfigure labelDataConfigure = new CoLabelDataconfigure();
			labelDataConfigure.setDataAuth(dataAuth);
			labelDataConfigure.setCreateUser(userId);
			labelDataConfigure.setCreateTime(date);
			labelDataConfigure.setTemplateId(tempId);

			CoLabelMoresource labelMoreSource = new CoLabelMoresource();
			labelMoreSource.setDataAuth(dataAuth);
			labelMoreSource.setCreateUser(userId);
			labelMoreSource.setCreateTime(date);
			labelMoreSource.setTemplateId(tempId);

			String DataItemId;
			String itemsAlias;

			if (addMapList != null && addMapList.size() > 0) {
				for (int i = 0; i < addMapList.size(); i++) {
					Map<String, Object> map = addMapList.get(i);
					// 数据项名称不能为空，必填
					if (map.get("name") == null || "".equals(map.get("name").toString().trim())) {
						if (!Objects.isNull(transactionManager)) {
							transactionManager.rollback(transactionStatus);
						}
						return Result.fail("数据项名称不能为空");
					}
				}

			}

			if (addMapList != null && addMapList.size() > 0) {
				for (int i = 0; i < addMapList.size(); i++) {
					Map<String, Object> map = addMapList.get(i);
					// TODO 缺失是否启用字段，之后再确认 模板数据项
					DataItemId = IdKit.fastSimpleUUID();
					itemsAlias = "F" + (i + 1);
					labelDataItems.setId(DataItemId);
					labelDataItems.setDataItemsName(DataUtils.getMapString(map, "name"));
					labelDataItems.setDataItemsAlias(itemsAlias);
					labelDataItems.setSeq(new BigDecimal(i));
					labelDataItems.setAllowEdit("Y");
					labelDataItems.setAllowDisplay("Y");

					daoSupport.insert(labelDataItems);
					// 模板数据项配置信息表
					labelDataConfigure.setItemAlias(itemsAlias);
					labelDataConfigure.setColumnName(DataUtils.getMapString(map, "item"));
					labelDataConfigure.setListSourceFlag("N");
					labelDataConfigure.setId(IdKit.fastSimpleUUID());
					daoSupport.insert(labelDataConfigure);
					String sourceFlag = DataUtils.getMapString(map, "sourceFlag");
					// 是否存在数据源
					if (StringUtils.isNotBlank(sourceFlag) && sourceFlag.trim().equals("Y")
							&& StringUtils.isNotBlank(isDocFlag) && isDocFlag.trim().equals("Y")) {
						List<Map<String, Object>> itemInfoList = (List<Map<String, Object>>) map.get("itemInfo");
						int columnAlia = 1;
						for (Map<String, Object> object : itemInfoList) {
							String columnAlias = "F" + columnAlia;
							List<String> delId = (List<String>) object.get("delId");
							for (String object2 : delId) {
								bussTemplate.delMoreSourceById(object2.toString());
							}
							labelMoreSource.setItemAlias(itemsAlias);
							labelMoreSource.setColumnAlias(columnAlias);
							labelMoreSource.setColumnName(DataUtils.getMapString(object, "columnData"));
							labelMoreSource.setSqlText(DataUtils.getMapString(object, "displayWay"));
							labelMoreSource.setSourceName(DataUtils.getMapString(object, "controlValue"));
							labelMoreSource.setId(IdKit.fastSimpleUUID());
							daoSupport.insert(labelMoreSource);
							columnAlia++;
						}
					}

				}
			}
			transactionManager.commit(transactionStatus);
			return Result.success("新建模板成功");
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
//					log.error(e);
			return Result.fail("新建模板失败，失败原因为：" + e.getMessage());
		}
	}

	public static Map<String, Object> getSqlText(String docType) {
		String subSqlText = "";
		String sqlText = "";
		Map<String, Object> resMap = new HashMap<String, Object>();
		switch (docType) {
		case "DJ06":
			// 其他入库
			sqlText = "   select DISTINCT t7.NAME \"组织机构\",t.DOC_NO \"入库单号\",t.DOC_NO \"单据明细\",t8.DISPATCH_NAME \"收发类型\", "
					+ "         a.value \"单据状态\",b.value \"是否加急\",c.value \"是否回传ERP\", "
					+ "         TO_CHAR(t.PLAN_RECEIVE_DATE,'yyyy-mm-dd') \"计划收料日期\", "
					+ "         TO_CHAR(t.RECEIVE_DATE,'yyyy-mm-dd hh24:mi:ss') \"实际收料日期\", "
					+ "         t4.name \"开单人\", "
					+ "         TO_CHAR(t.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') \"开单时间\", " + "         t.MEMO \"备注\" , "
					+ "         t5.name \"关结人\", " + "         TO_CHAR(t.CLOSE_TIME,'yyyy-mm-dd hh24:mi:ss') \"关结时间\"  "
					+ "         from T_WMS_RECEIVE_DOC t" + "   left join sy_user t4 on t4.id=t.CREATE_USER\r\n"
					+ "   left join sy_user t5 on t5.id = t.CLOSE_EMP\r\n"
					+ "   left join SY_DEPT  t7 on t7.ID = t.DATA_AUTH\r\n"
					+ "   left join T_WMS_DOC_DISPATCH_TYPE  t8 on t8.DISPATCH_SN = t.DISPATCH_SN and t8.data_auth = t.data_auth\r\n"
					+ "   left join sy_dict_val a on  a.code=t.DOC_STATUS and a.dict_code='DOC_STATUS'\r\n"
					+ "   left join sy_dict_val b on  b.code=t.is_urgent and b.dict_code='YOrN'\r\n"
					+ "   left join sy_dict_val c on  c.code=t.IS_UPLOAD_ERP and c.dict_code='YOrN'"
					+ "   where 1=1 and t.doc_type='DJ06'  ";

			subSqlText = "  select   T3.DOC_NO \"入库单号\",T1.ITEM_SEQ \"项次\",T2.ITEM_CODE \"物料料号\", a.value \"状态\", "
					+ "   T1.CONNECT_DOC \"关联单号\",T4.AREA_NAME \"仓库\", T2.ITEM_NAME \"物料品名\",T2.ITEM_SPEC \"物料规格\", "
					+ "   T1.PLAN_QTY \"计划数量\", T1.RECEIVE_QTY \"入库数量\" ,T1.HANDOVER_QTY \"交接数量\",T1.UPLOAD_QTY \"回传数量\" "
					+ "   from T_WMS_RECEIVE_ITEM T1 "
					+ "   left join T_CO_ITEM T2 ON T1.ITEM_CODE_id = T2.id AND T1.DATA_AUTH=T2.DATA_AUTH "
					+ "   left join T_WMS_RECEIVE_DOC t3  on t3.id = T1.RECEIVE_DOC_ID AND T1.DATA_AUTH=T3.DATA_AUTH "
					+ "   LEFT JOIN SY_DICT_VAL a on  a.code=T1.STATUS AND A.DICT_CODE='DOC_STATUS' "
					+ "   LEFT JOIN T_WMS_AREA T4 on  T4.id=T1.WH_id AND T4.DATA_AUTH=T1.DATA_AUTH "
					+ "   where 1=1  and t3.doc_type='DJ06' ";
			break;
		case "DJ07":
			// 完工不良品入库
			sqlText = "   select DISTINCT t7.NAME \"组织机构\",t.DOC_NO \"入库单号\",t.DOC_NO \"单据明细\",t8.DISPATCH_NAME \"收发类型\", "
					+ "         a.value \"单据状态\",b.value \"是否加急\",c.value \"是否回传ERP\", "
					+ "         TO_CHAR(t.PLAN_RECEIVE_DATE,'yyyy-mm-dd') \"计划入库日期\", "
					+ "         TO_CHAR(t.RECEIVE_DATE,'yyyy-mm-dd hh24:mi:ss') \"实际入库日期\", "
					+ "         t4.name \"开单人\", "
					+ "         TO_CHAR(t.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') \"开单时间\", " + "         t.MEMO \"备注\" , "
					+ "         t5.name \"关结人\", " + "         TO_CHAR(t.CLOSE_TIME,'yyyy-mm-dd hh24:mi:ss') \"关结时间\"  "
					+ "         from T_WMS_RECEIVE_DOC t" + "   left join sy_user t4 on t4.id=t.CREATE_USER\r\n"
					+ "   left join sy_user t5 on t5.id = t.CLOSE_EMP\r\n"
					+ "   left join SY_DEPT  t7 on t7.ID = t.DATA_AUTH\r\n"
					+ "   left join T_WMS_DOC_DISPATCH_TYPE  t8 on t8.DISPATCH_SN = t.DISPATCH_SN and t8.data_auth = t.data_auth\r\n"
					+ "   left join sy_dict_val a on  a.code=t.DOC_STATUS and a.dict_code='DOC_STATUS'\r\n"
					+ "   left join sy_dict_val b on  b.code=t.is_urgent and b.dict_code='YOrN'\r\n"
					+ "   left join sy_dict_val c on  c.code=t.IS_UPLOAD_ERP and c.dict_code='YOrN'"
					+ "   where 1=1 and t.doc_type='DJ07' ";

			subSqlText = "  select  t1.DOC_NO \"入库单号\",t3.ITEM_SEQ \"项次\",tc.ITEM_CODE \"产品料号\", a.value \"状态\", "
					+ "   t3.CONNECT_DOC \"制令单号\",T4.AREA_NAME \"仓库\", tc.ITEM_NAME \"产品品名\",tc.ITEM_SPEC \"产品规格\", "
					+ "   t3.PLAN_QTY \"计划数量\", t3.RECEIVE_QTY \"入库数量\" ,t3.HANDOVER_QTY \"交接数量\",t3.UPLOAD_QTY \"回传数量\" "
					+ "   from T_WMS_RECEIVE_ITEM t3 "
					+ "   left join T_CO_BOM T2 ON t3.MODEL_CODE_ID = T2.id AND t3.DATA_AUTH=T2.DATA_AUTH"
					+ "	  left join T_CO_ITEM tc on tc.id = t2.item_code_id and tc.data_auth = t2.data_auth "
					+ "   left join T_WMS_RECEIVE_DOC t1  on t1.id = t3.RECEIVE_DOC_id AND t3.DATA_AUTH=t1.DATA_AUTH "
					+ "   LEFT JOIN SY_DICT_VAL a on  a.code=t3.STATUS AND A.DICT_CODE='DOC_STATUS' "
					+ "   LEFT JOIN T_WMS_AREA T4 on  T4.id=t3.WH_id AND T4.DATA_AUTH=t3.DATA_AUTH "
					+ "   where 1=1  and t1.doc_type='DJ07' ";
			break;
		case "DJ05":
			// 完工入库
			sqlText = "   select DISTINCT t7.NAME \"组织机构\",t.DOC_NO \"入库单号\",t.DOC_NO \"单据明细\",t8.DISPATCH_NAME \"收发类型\", "
					+ "         a.value \"单据状态\",b.value \"是否加急\",c.value \"是否回传ERP\", "
					+ "         TO_CHAR(t.PLAN_RECEIVE_DATE,'yyyy-mm-dd') \"计划入库日期\", "
					+ "         TO_CHAR(t.RECEIVE_DATE,'yyyy-mm-dd hh24:mi:ss') \"实际入库日期\", "
					+ "         t4.name \"开单人\", "
					+ "         TO_CHAR(t.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') \"开单时间\", " + "         t.MEMO \"备注\" , "
					+ "         t5.name \"关结人\", " + "         TO_CHAR(t.CLOSE_TIME,'yyyy-mm-dd hh24:mi:ss') \"关结时间\"  "
					+ "         from T_WMS_RECEIVE_DOC t" + "   left join sy_user t4 on t4.id=t.CREATE_USER\r\n"
					+ "   left join sy_user t5 on t5.id = t.CLOSE_EMP\r\n"
					+ "   left join SY_DEPT  t7 on t7.ID = t.DATA_AUTH\r\n"
					+ "   left join T_WMS_DOC_DISPATCH_TYPE  t8 on t8.DISPATCH_SN = t.DISPATCH_SN and t8.data_auth = t.data_auth\r\n"
					+ "   left join sy_dict_val a on  a.code=t.DOC_STATUS and a.dict_code='DOC_STATUS'\r\n"
					+ "   left join sy_dict_val b on  b.code=t.is_urgent and b.dict_code='YOrN'\r\n"
					+ "   left join sy_dict_val c on  c.code=t.IS_UPLOAD_ERP and c.dict_code='YOrN'"
					+ "   where 1=1 and t.doc_type='DJ05' ";

			subSqlText = "  select  t1.DOC_NO \"入库单号\",tt.ITEM_SEQ \"项次\",tc.ITEM_CODE \"产品料号\", a.value \"状态\", "
					+ "   tt.CONNECT_DOC \"制令单号\",T4.AREA_NAME \"仓库\", tc.ITEM_NAME \"产品品名\",tc.ITEM_SPEC \"产品规格\", "
					+ "   tt.PLAN_QTY \"计划数量\", tt.RECEIVE_QTY \"入库数量\" ,tt.HANDOVER_QTY \"交接数量\",tt.UPLOAD_QTY \"回传数量\" "
					+ "   from T_WMS_RECEIVE_ITEM tt "
					+ "   left join T_CO_BOM T2 ON tt.model_CODE_ID = T2.id AND tt.DATA_AUTH=T2.DATA_AUTH "
					+ "	  left join T_CO_ITEM tc on tc.id = t2.item_code_id	"
					+ "   left join T_WMS_RECEIVE_DOC t1  on t1.id = tt.RECEIVE_DOC_id AND tt.DATA_AUTH=t1.DATA_AUTH "
					+ "   LEFT JOIN SY_DICT_VAL a on  a.code=tt.STATUS AND A.DICT_CODE='DOC_STATUS' "
					+ "   LEFT JOIN T_WMS_AREA T4 on  T4.id=tt.WH_id AND T4.DATA_AUTH=tt.DATA_AUTH "
					+ "   where 1=1  and t1.doc_type='DJ05' ";
			break;
		case "DJ04":
			// 成品客退
			sqlText = "   select DISTINCT t7.NAME \"组织机构\",t.DOC_NO \"退货单号\",t.DOC_NO \"单据明细\",t8.DISPATCH_NAME \"收发类型\", "
					+ "         a.value \"单据状态\",b.value \"是否加急\",c.value \"是否回传ERP\", "
					+ "         TO_CHAR(t.PLAN_RECEIVE_DATE,'yyyy-mm-dd') \"计划退货日期\", "
					+ "         TO_CHAR(t.RECEIVE_DATE,'yyyy-mm-dd hh24:mi:ss') \"实际退货日期\", "
					+ "         t4.name \"开单人\", "
					+ "         TO_CHAR(t.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') \"开单时间\", " + "         t.MEMO \"备注\" , "
					+ "         t5.name \"关结人\", " + "         TO_CHAR(t.CLOSE_TIME,'yyyy-mm-dd hh24:mi:ss') \"关结时间\"  "
					+ "         from T_WMS_RECEIVE_DOC t" + "   left join sy_user t4 on t4.id=t.CREATE_USER\r\n"
					+ "   left join sy_user t5 on t5.id = t.CLOSE_EMP\r\n"
					+ "   left join SY_DEPT  t7 on t7.ID = t.DATA_AUTH\r\n"
					+ "   left join T_WMS_DOC_DISPATCH_TYPE  t8 on t8.DISPATCH_SN = t.DISPATCH_SN and t8.data_auth = t.data_auth\r\n"
					+ "   left join sy_dict_val a on  a.code=t.DOC_STATUS and a.dict_code='DOC_STATUS'\r\n"
					+ "   left join sy_dict_val b on  b.code=t.is_urgent and b.dict_code='YOrN'\r\n"
					+ "   left join sy_dict_val c on  c.code=t.IS_UPLOAD_ERP and c.dict_code='YOrN'"
					+ "   where 1=1 and t.doc_type='DJ04' ";

			subSqlText = "  select  T3.DOC_NO \"退货单号\",T1.ITEM_SEQ \"项次\",Tc.ITEM_CODE \"产品料号\", a.value \"状态\", "
					+ "   T1.CONNECT_DOC \"销售单号\",T4.AREA_NAME \"仓库\", Tc.ITEM_NAME \"产品品名\",Tc.ITEM_SPEC \"产品规格\", "
					+ "   T1.PLAN_QTY \"计划数量\", T1.RECEIVE_QTY \"入库数量\" ,T1.HANDOVER_QTY \"交接数量\",T1.UPLOAD_QTY \"回传数量\" "
					+ "   from T_WMS_RECEIVE_ITEM T1 "
					+ "	  left join T_CO_ITEM tc on tc.id = t1.item_code_id	"
					+ "   left join T_WMS_RECEIVE_DOC t3  on t3.id = T1.RECEIVE_DOC_id AND T1.DATA_AUTH=T3.DATA_AUTH "
					+ "   LEFT JOIN SY_DICT_VAL a on  a.code=T1.STATUS AND A.DICT_CODE='DOC_STATUS' "
					+ "   LEFT JOIN T_WMS_AREA T4 on  T4.id=T1.WH_id AND T4.DATA_AUTH=T1.DATA_AUTH "
					+ "   where 1=1  and t3.doc_type='DJ04' ";
			break;

		case "DJ03":
			// 生产退料
			sqlText = " SELECT DISTINCT SD.NAME AS \"组织机构\",T.DOC_NO AS \"退料单号\",t.DOC_NO \"单据明细\",TT.DISPATCH_NAME AS \"收发类型\",SDV.VALUE AS \"单据状态\",   \r\n"
					+ "T.IS_URGENT AS \"是否紧急\",T.IS_UPLOAD_ERP AS \"是否上传ERP\", \r\n"
					+ "TO_CHAR(T.PLAN_RECEIVE_DATE,'YYYY-MM-DD')AS \"计划退料日期\", \r\n"
					+ "TO_CHAR(T.RECEIVE_DATE,'YYYY-MM-DD HH24:MI:SS') AS \"实际退料日期\", \r\n"
					+ "SU.NAME AS \"开单人\",TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"开单时间\", \r\n"
					+ " T.MEMO AS \"备注\",SUU.NAME AS \"关结人\",\r\n"
					+ "TO_CHAR(T.CLOSE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"关结时间\" from T_WMS_RECEIVE_DOC t  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T.DOC_STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN SY_USER SU ON T.CREATE_USER=SU.ID LEFT JOIN SY_USER SUU ON T.CLOSE_EMP=SUU.ID   \r\n"
					+ "LEFT JOIN SY_DEPT SD ON T.DATA_AUTH= SD.ID LEFT JOIN T_WMS_DOC_DISPATCH_TYPE TT ON T.DISPATCH_SN = TT.DISPATCH_SN and T.DATA_AUTH = TT.DATA_AUTH \r\n"
					+ "WHERE T.DOC_TYPE='DJ03' ";

			subSqlText = " SELECT SD.NAME AS \"组织机构\",T1.DOC_NO AS \"退料单号\", \r\n"
					+ "T1.CONNECT_DOC AS \"关联单号\",T1.ITEM_SEQ AS \"项次\",Tc.ITEM_CODE AS \"物料料号\",Tc.ITEM_NAME \"物料名称\",Tc.ITEM_SPEC AS \"物料规格\", \r\n"
					+ "T1.PLAN_QTY AS \"计划数量\",T1.RECEIVE_QTY AS \"收料数量\",T1.HANDOVER_QTY AS \"交接数量\",SDV.VALUE AS \"物料行状态\",\r\n"
					+ "TW.AREA_NAME AS \"仓库\",T1.UPLOAD_QTY AS \"回传数量\" FROM T_WMS_RECEIVE_ITEM T1  \r\n"
					+ "LEFT JOIN T_CO_ITEM Tc ON T1.ITEM_CODE_id = Tc.id  \r\n"
					+ "AND T1.DATA_AUTH = Tc.DATA_AUTH LEFT JOIN SY_DEPT SD ON T1.DATA_AUTH =SD.ID  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T1.STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN T_WMS_AREA TW ON T1.WH_id = TW.id  AND T1.DATA_AUTH= TW.DATA_AUTH  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDVV ON TW.WAREHOUSE_TYPE=SDVV.CODE AND SDVV.DICT_CODE='WAREHOUSE_TYPE' WHERE 1=1 \r\n"
					+ "AND TW.AREA_TYPE='1' AND SDVV.CODE!='3' ";
			break;

		case "DJ02":
			// 采购入库
			sqlText = "   select DISTINCT t7.NAME \"组织机构\",t.DOC_NO \"入库单号\",t.DOC_NO \"单据明细\",t8.DISPATCH_NAME \"收发类型\", "
					+ "         a.value \"单据状态\",b.value \"是否加急\",c.value \"是否回传ERP\", "
					+ "         TO_CHAR(t.PLAN_RECEIVE_DATE,'yyyy-mm-dd') \"计划收料日期\", "
					+ "         TO_CHAR(t.RECEIVE_DATE,'yyyy-mm-dd hh24:mi:ss') \"实际收料日期\", "
					+ "         t4.name \"开单人\", "
					+ "         TO_CHAR(t.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') \"开单时间\", " + "         t.MEMO \"备注\" , "
					+ "         t5.name \"关结人\", " + "         TO_CHAR(t.CLOSE_TIME,'yyyy-mm-dd hh24:mi:ss') \"关结时间\"  "
					+ "         from T_WMS_RECEIVE_DOC t" + "   left join sy_user t4 on t4.id=t.CREATE_USER\r\n"
					+ "   left join sy_user t5 on t5.id = t.CLOSE_EMP\r\n"
					+ "   left join SY_DEPT  t7 on t7.ID = t.DATA_AUTH\r\n"
					+ "   left join T_WMS_DOC_DISPATCH_TYPE  t8 on t8.DISPATCH_SN = t.DISPATCH_SN and t8.data_auth = t.data_auth\r\n"
					+ "   left join sy_dict_val a on  a.code=t.DOC_STATUS and a.dict_code='DOC_STATUS'\r\n"
					+ "   left join sy_dict_val b on  b.code=t.is_urgent and b.dict_code='YOrN'\r\n"
					+ "   left join sy_dict_val c on  c.code=t.IS_UPLOAD_ERP and c.dict_code='YOrN'"
					+ "   where 1=1 and t.doc_type='DJ02' ";

			subSqlText = "  select  T1.DOC_NO \"入库单号\",T1.ITEM_SEQ \"项次\",T2.ITEM_CODE \"物料料号\", a.value \"状态\", "
					+ "   T1.CONNECT_DOC \"采购单号\",T4.AREA_NAME \"仓库\", T2.ITEM_NAME \"物料品名\",T2.ITEM_SPEC \"物料规格\", "
					+ "   T1.PLAN_QTY \"计划数量\", T1.RECEIVE_QTY \"入库数量\" ,T1.HANDOVER_QTY \"交接数量\",T1.UPLOAD_QTY \"回传数量\" "
					+ "   from T_WMS_RECEIVE_ITEM T1 "
					+ "   left join T_CO_ITEM T2 ON T1.ITEM_CODE_id = T2.id AND T1.DATA_AUTH=T2.DATA_AUTH "
					+ "   left join T_WMS_RECEIVE_DOC t3  on t3.id = T1.RECEIVE_DOC_id AND T1.DATA_AUTH=T3.DATA_AUTH "
					+ "   LEFT JOIN SY_DICT_VAL a on  a.code=T1.STATUS AND A.DICT_CODE='DOC_STATUS' "
					+ "   LEFT JOIN T_WMS_AREA T4 on  T4.id=T1.WH_id AND T4.DATA_AUTH=T1.DATA_AUTH "
					+ "   where 1=1  and t3.doc_type='DJ02' ";
			break;
		case "DJ14":
			// 其他出库
			sqlText = " SELECT DISTINCT SD.NAME AS \"组织机构\",T.DOC_NO AS \"出库单号\",t.DOC_NO \"单据明细\",TT.DISPATCH_NAME AS \"收发类型\",SDV.VALUE AS \"单据状态\",   \r\n"
					+ "T.IS_URGENT AS \"是否紧急\",T.IS_UPLOAD_ERP AS \"是否上传ERP\", \r\n"
					+ "TO_CHAR(T.PLAN_OUTSTOCK_DATE,'YYYY-MM-DD') AS \"计划出库时间\", \r\n"
					+ "TO_CHAR(T.OUTSTOCK_DATE,'YYYY-MM-DD HH24:MI:SS')AS \"出库时间\", \r\n"
					+ "SU.NAME AS \"开单人\",TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"开单时间\", \r\n"
					+ " T.MEMO AS \"备注\",SUU.NAME AS \"关结人\",\r\n"
					+ "TO_CHAR(T.CLOSE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"关结时间\" from T_WMS_OUTSTOCK_DOC t  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T.DOC_STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN SY_USER SU ON T.CREATE_USER=SU.ID LEFT JOIN SY_USER SUU ON T.CLOSE_EMP=SUU.ID   \r\n"
					+ "LEFT JOIN SY_DEPT SD ON T.DATA_AUTH= SD.ID LEFT JOIN T_WMS_DOC_DISPATCH_TYPE TT ON T.DISPATCH_SN = TT.DISPATCH_SN and t.data_auth = tt.data_auth\r\n"
					+ "LEFT JOIN SY_DEPT SDD ON T.DATA_AUTH_OUT= SDD.ID WHERE T.DOC_TYPE='DJ14' ";

			subSqlText = " SELECT SD.NAME AS \"组织机构\",T1.DOC_NO AS \"出库单号\", \r\n"
					+ "T1.CONNECT_DOC AS \"关联单号\",T1.ITEM_SEQ AS \"项次\",TI.ITEM_CODE AS \"物料料号\",TI.ITEM_NAME AS \"物料名称\",TI.ITEM_SPEC AS \"物料规格\", \r\n"
					+ "T1.PLAN_QTY AS \"计划数量\",T1.OUT_QTY AS \"出库数量\",T1.HANDOVER_QTY AS \"交接数量\",SDV.VALUE AS \"物料行状态\",SDC.VALUE AS \"属性管控类型\",T1.CONTROL_VALUE AS \"属性管控值\",\r\n"
					+ "TW.AREA_NAME AS \"仓库\",T1.UPLOAD_QTY AS \"回传数量\" FROM T_WMS_OUTSTOCK_ITEM T1  \r\n"
					+ "LEFT JOIN T_CO_ITEM TI ON T1.ITEM_CODE_id = TI.id  \r\n"
					+ "AND T1.DATA_AUTH = TI.DATA_AUTH LEFT JOIN SY_DEPT SD ON T1.DATA_AUTH =SD.ID  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T1.STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN T_WMS_AREA TW ON T1.WH_id = TW.id AND TW.AREA_TYPE='1'  AND T1.DATA_AUTH= TW.DATA_AUTH  \r\n"
					+ "LEFT JOIN  SY_DICT_VAL SDC ON T1.CONTROL_TYPE = SDC.CODE AND SDC.DICT_CODE='ATTR_CONTROL_TYPE' "
					+ "LEFT JOIN SY_DICT_VAL SDVV ON TW.WAREHOUSE_TYPE=SDVV.CODE AND SDVV.DICT_CODE='WAREHOUSE_TYPE' AND SDVV.CODE!='3'  WHERE 1=1 ";
			break;
		case "DJ11":
			// 生产领料
			sqlText = "SELECT DISTINCT SD.NAME AS \"组织机构\" ,T.DOC_NO as \"出库单号\" ,t.DOC_NO \"单据明细\",TQ.DISPATCH_NAME as \"收发类型\" , "
					+ " TW.VALUE AS \"单据状态\" ,T.IS_URGENT AS \"是否加急\" ,\r\n" + "T.IS_UPLOAD_ERP AS \"是否同步ERP\" , "
					+ " TO_CHAR(T.PLAN_OUTSTOCK_DATE,'yyyy-MM-dd') AS \"计划出库日期 \",\r\n"
					+ " TO_CHAR(T.OUTSTOCK_DATE,'yyyy-MM-dd') AS \"实际出库日期\"  , "
					+ " TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') AS \"创建时间\", \r\n"
					+ " SU.NAME AS \"创建人\" ,SUU.NAME AS \"关结人\" , \r\n"
					+ " TO_CHAR(T.CLOSE_TIME,'yyyy-MM-dd hh24:mi:ss') AS \"关结时间\" ,T.MEMO AS \"备注\"  "
					+ " from T_WMS_OUTSTOCK_DOC T \r\n" + "LEFT JOIN SY_DEPT SD ON SD.ID= T.DATA_AUTH \r\n"
					+ "LEFT JOIN SY_USER SU ON SU.ID = T.CREATE_USER AND SU.DATA_AUTH = T.DATA_AUTH \r\n"
					+ "LEFT JOIN SY_USER SUU ON SUU.ID = T.CLOSE_EMP AND SUU.DATA_AUTH = T.DATA_AUTH "
					+ " LEFT JOIN SY_DICT_VAL TW on TW.CODE = T.DOC_STATUS  AND TW.DICT_CODE='DOC_STATUS' "
					+ " LEFT JOIN T_WMS_DOC_DISPATCH_TYPE TQ ON T.DISPATCH_SN=TQ.DISPATCH_SN and T.data_auth=TQ.data_auth "
					+ " AND T.DATA_AUTH=TQ.DATA_AUTH " + "  WHERE 1=1 AND T.DOC_TYPE='DJ11' ";

			subSqlText = "SELECT SD.NAME AS \"组织机构\" ,T1.DOC_NO as \"出库单号\"  ,T1.CONNECT_DOC AS \"关联单号\" ,T1.ITEM_SEQ AS \"项次\" , "
					+ " TI.ITEM_CODE AS \"物料料号\" ,  TI.ITEM_NAME AS \"物料名称\" ,TI.ITEM_SPEC AS \"物料规格\" ,T1.PLAN_QTY AS \"计划数量\" , "
					+ " T1.OUT_QTY AS \"出库数量\" ,T1.HANDOVER_QTY AS \"交接数量\"  ,  TQ.VALUE AS \"状态\" ,TW.AREA_NAME AS \"仓库\"  , "
					+ " SDV.VALUE AS \"属性管控类型\" , T1.CONTROL_VALUE AS \"属性管控值\" , T1.UPLOAD_QTY AS \"回传数量\" , T1.MEMO AS \"备注\" "
					+ " FROM T_WMS_OUTSTOCK_ITEM T1 "
					+ " LEFT JOIN T_CO_ITEM TI ON T1.ITEM_CODE_id = TI.id AND T1.DATA_AUTH = TI.DATA_AUTH "
					+ " LEFT JOIN SY_DEPT SD ON T1.DATA_AUTH =SD.ID  "
					+ " LEFT JOIN SY_DICT_VAL SDV on SDV.CODE = T1.CONTROL_TYPE  AND SDV.DICT_CODE='ATTR_CONTROL_TYPE' "
					+ " LEFT JOIN SY_DICT_VAL TQ on TQ.CODE = T1.STATUS  AND TQ.DICT_CODE='DOC_STATUS' "
					+ " LEFT JOIN T_WMS_AREA TW ON TW.id =T1.WH_id AND T1.DATA_AUTH = TW.DATA_AUTH  "
					+ " WHERE 1=1 ";
			break;
		case "DJ10":
			// 返工出库
			sqlText = " SELECT DISTINCT SD.NAME AS \"组织机构\",T.DOC_NO AS \"出库单号\",t.DOC_NO \"单据明细\",TT.DISPATCH_NAME AS \"收发类型\",SDV.VALUE AS \"单据状态\",   \r\n"
					+ "T.IS_URGENT AS \"是否紧急\",T.IS_UPLOAD_ERP AS \"是否上传ERP\", \r\n"
					+ "TO_CHAR(T.PLAN_OUTSTOCK_DATE,'YYYY-MM-DD') AS \"计划出库时间\", \r\n"
					+ "TO_CHAR(T.OUTSTOCK_DATE,'YYYY-MM-DD HH24:MI:SS')AS \"出库时间\", \r\n"
					+ "SU.NAME AS \"开单人\",TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"开单时间\", \r\n"
					+ " T.MEMO AS \"备注\",SUU.NAME AS \"关结人\",\r\n"
					+ "TO_CHAR(T.CLOSE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"关结时间\" from T_WMS_OUTSTOCK_DOC t  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T.DOC_STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN SY_USER SU ON T.CREATE_USER=SU.ID LEFT JOIN SY_USER SUU ON T.CLOSE_EMP=SUU.ID   \r\n"
					+ "LEFT JOIN SY_DEPT SD ON T.DATA_AUTH= SD.ID LEFT JOIN T_WMS_DOC_DISPATCH_TYPE TT ON T.DISPATCH_SN = TT.DISPATCH_SN AND TT.DATA_AUTH = T.DATA_AUTH\r\n"
					+ "LEFT JOIN SY_DEPT SDD ON T.DATA_AUTH_OUT= SDD.ID WHERE T.DOC_TYPE='DJ10' ";

			subSqlText = " SELECT SD.NAME AS \"组织机构\",T1.DOC_NO AS \"出库单号\", \r\n" + 
					"T1.CONNECT_DOC AS \"工单号\",T1.ITEM_SEQ AS \"项次\",Tc.ITEM_CODE AS \"产品料号\",Tc.ITEM_NAME AS \"物料名称\",Tc.ITEM_SPEC AS \"物料规格\", \r\n" + 
					"T1.PLAN_QTY AS \"计划数量\",T1.OUT_QTY AS \"出库数量\",T1.HANDOVER_QTY AS \"交接数量\",SDV.VALUE AS \"物料行状态\",SDC.VALUE AS \"属性管控类型\",T1.CONTROL_VALUE AS \"属性管控值\",\r\n" + 
					"TW.AREA_NAME AS \"仓库\",T1.UPLOAD_QTY AS \"回传数量\" FROM T_WMS_OUTSTOCK_ITEM T1  \r\n" + 
					"LEFT JOIN T_CO_BOM TI ON T1.MODEL_CODE_ID = TI.id \r\n" + 
					"left join t_co_item tc on tI.item_code_id = tc.id \r\n" + 
					"AND T1.DATA_AUTH = TI.DATA_AUTH LEFT JOIN SY_DEPT SD ON T1.DATA_AUTH =SD.ID  \r\n" + 
					"LEFT JOIN SY_DICT_VAL SDV ON T1.STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n" + 
					"LEFT JOIN T_WMS_AREA TW ON T1.WH_id = TW.id  AND T1.DATA_AUTH= TW.DATA_AUTH  \r\n" + 
					"LEFT JOIN  SY_DICT_VAL SDC ON T1.CONTROL_TYPE = SDC.CODE AND SDC.DICT_CODE='ATTR_CONTROL_TYPE' LEFT JOIN SY_DICT_VAL SDVV ON TW.WAREHOUSE_TYPE=SDVV.CODE AND SDVV.DICT_CODE='WAREHOUSE_TYPE' WHERE 1=1 \r\n";
			break;
		case "DJ13":
			// 采购退料
			sqlText = " SELECT DISTINCT SD.NAME AS \"组织机构\",T.DOC_NO AS \"出库单号\",t.DOC_NO \"单据明细\",TT.DISPATCH_NAME AS \"收发类型\",SDV.VALUE AS \"单据状态\",   \r\n"
					+ "T.IS_URGENT AS \"是否紧急\",T.IS_UPLOAD_ERP AS \"是否上传ERP\", \r\n"
					+ "TO_CHAR(T.PLAN_OUTSTOCK_DATE,'YYYY-MM-DD') AS \"计划出库时间\", \r\n"
					+ "TO_CHAR(T.OUTSTOCK_DATE,'YYYY-MM-DD HH24:MI:SS')AS \"出库时间\", \r\n"
					+ "SU.NAME AS \"开单人\",TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"开单时间\", \r\n"
					+ " T.MEMO AS \"备注\",SUU.NAME AS \"关结人\",\r\n"
					+ "TO_CHAR(T.CLOSE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"关结时间\" from T_WMS_OUTSTOCK_DOC t  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T.DOC_STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN SY_USER SU ON T.CREATE_USER=SU.ID LEFT JOIN SY_USER SUU ON T.CLOSE_EMP=SUU.ID   \r\n"
					+ "LEFT JOIN SY_DEPT SD ON T.DATA_AUTH= SD.ID LEFT JOIN T_WMS_DOC_DISPATCH_TYPE TT ON T.DISPATCH_SN = TT.DISPATCH_SN and T.DATA_AUTH = TT.DATA_AUTH\r\n"
					+ "LEFT JOIN SY_DEPT SDD ON T.DATA_AUTH_OUT= SDD.ID WHERE T.DOC_TYPE='DJ13' ";

			subSqlText = " SELECT SD.NAME AS \"组织机构\",T1.DOC_NO AS \"出库单号\", \r\n"
					+ "T1.CONNECT_DOC AS \"关联单号\",T1.ITEM_SEQ AS \"项次\",TI.ITEM_CODE AS \"物料料号\",TI.ITEM_NAME AS \"物料名称\",TI.ITEM_SPEC AS \"物料规格\", \r\n"
					+ "T1.PLAN_QTY AS \"计划数量\",T1.OUT_QTY AS \"出库数量\",T1.HANDOVER_QTY AS \"交接数量\",SDV.VALUE AS \"物料行状态\",SDC.VALUE AS \"属性管控类型\",T1.CONTROL_VALUE AS \"属性管控值\",\r\n"
					+ "TW.AREA_NAME AS \"仓库\",T1.UPLOAD_QTY AS \"回传数量\" FROM T_WMS_OUTSTOCK_ITEM T1  \r\n"
					+ "LEFT JOIN T_CO_ITEM TI ON T1.ITEM_CODE_id = TI.id  \r\n"
					+ "AND T1.DATA_AUTH = TI.DATA_AUTH LEFT JOIN SY_DEPT SD ON T1.DATA_AUTH =SD.ID  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T1.STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN T_WMS_AREA TW ON T1.WH_id = TW.id  AND T1.DATA_AUTH= TW.DATA_AUTH AND TW.AREA_TYPE='1' \r\n"
					+ "LEFT JOIN  SY_DICT_VAL SDC ON T1.CONTROL_TYPE = SDC.CODE AND SDC.DICT_CODE='ATTR_CONTROL_TYPE' "
					+ "LEFT JOIN SY_DICT_VAL SDVV ON TW.WAREHOUSE_TYPE=SDVV.CODE AND SDVV.DICT_CODE='WAREHOUSE_TYPE'AND SDVV.CODE='1' WHERE 1=1 \r\n";
			break;
		case "DJ12":
			// 销售退货
			sqlText = " SELECT DISTINCT SD.NAME AS \"组织机构\",T.DOC_NO AS \"出库单号\",t.DOC_NO \"单据明细\",TT.DISPATCH_NAME AS \"收发类型\",SDV.VALUE AS \"单据状态\",   \r\n"
					+ "T.IS_URGENT AS \"是否紧急\",T.IS_UPLOAD_ERP AS \"是否上传ERP\", \r\n"
					+ "TO_CHAR(T.PLAN_OUTSTOCK_DATE,'YYYY-MM-DD') AS \"计划出库时间\", \r\n"
					+ "TO_CHAR(T.OUTSTOCK_DATE,'YYYY-MM-DD HH24:MI:SS')AS \"出库时间\", \r\n"
					+ "SU.NAME AS \"开单人\",TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"开单时间\", \r\n"
					+ " T.MEMO AS \"备注\",SUU.NAME AS \"关结人\",\r\n"
					+ "TO_CHAR(T.CLOSE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"关结时间\" from T_WMS_OUTSTOCK_DOC t  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T.DOC_STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN SY_USER SU ON T.CREATE_USER=SU.ID LEFT JOIN SY_USER SUU ON T.CLOSE_EMP=SUU.ID   \r\n"
					+ "LEFT JOIN SY_DEPT SD ON T.DATA_AUTH= SD.ID LEFT JOIN T_WMS_DOC_DISPATCH_TYPE TT ON T.DISPATCH_SN = TT.DISPATCH_SN and T.DATA_AUTH = TT.DATA_AUTH \r\n"
					+ "LEFT JOIN SY_DEPT SDD ON T.DATA_AUTH_OUT= SDD.ID WHERE T.DOC_TYPE='DJ12' ";

			subSqlText = " SELECT SD.NAME AS \"组织机构\",T1.DOC_NO AS \"出库单号\", \r\n"
					+ "T1.CONNECT_DOC AS \"销售单号\",T1.ITEM_SEQ AS \"项次\",tc.ITEM_CODE AS \"产品料号\",tc.ITEM_NAME AS \"产品名称\",tc.ITEM_SPEC AS \"产品规格\", \r\n"
					+ "T1.PLAN_QTY AS \"计划数量\",T1.OUT_QTY AS \"出库数量\" ,T1.HANDOVER_QTY AS \"交接数量\",SDV.VALUE AS \"产品行状态\",SDC.VALUE AS \"属性管控类型\",T1.CONTROL_VALUE AS \"属性管控值\",\r\n"
					+ "TW.AREA_NAME AS \"仓库\",T1.UPLOAD_QTY AS \"回传数量\" FROM T_WMS_OUTSTOCK_ITEM T1  \r\n"
					+ "LEFT JOIN T_CO_bom TI ON T1.model_code_id = TI.id  \r\n"
					+ "left join T_CO_ITEM tc on tc.id = tI.item_code_Id"
					+ " AND T1.DATA_AUTH = TI.DATA_AUTH LEFT JOIN SY_DEPT SD ON T1.DATA_AUTH =SD.ID  \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T1.STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN T_WMS_AREA TW ON T1.WH_id = TW.id  AND T1.DATA_AUTH= TW.DATA_AUTH  \r\n"
					+ "LEFT JOIN  SY_DICT_VAL SDC ON T1.CONTROL_TYPE = SDC.CODE AND SDC.DICT_CODE='ATTR_CONTROL_TYPE' "
					+ "LEFT JOIN SY_DICT_VAL SDVV ON TW.WAREHOUSE_TYPE=SDVV.CODE AND SDVV.DICT_CODE='WAREHOUSE_TYPE' WHERE 1=1 \r\n"
					+ "AND TW.AREA_TYPE='1' AND SDVV.CODE='1' ";

			break;
		case "poDoc":
			// 采购管理
			sqlText = " SELECT DISTINCT SD.NAME AS \"组织机构\",T.PO_DOC AS \"采购单号\",t.PO_DOC \"单据明细\", \r\n"
					+ "TS.SUPPLIER_NAME AS \"供应商\",SDV.VALUE AS \"单据状态\",    \r\n"
					+ "TO_CHAR(T.ARRIVAL_TIME,'YYYY-MM-DD') AS \"到货时间\",    \r\n"
					+ "SU.NAME AS \"开单人\",TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"开单时间\",  \r\n"
					+ " T.MEMO AS \"备注\",TO_CHAR(T.EDIT_TIME,'YYYY-MM-DD HH24:MI:SS') AS \"修改时间\"\r\n"
					+ "FROM T_WMS_PO_INFO t   \r\n"
					+ "LEFT JOIN SY_DICT_VAL SDV ON T.STATUS= SDV.CODE AND SDV.DICT_CODE='DOC_STATUS'  \r\n"
					+ "LEFT JOIN T_CO_SUPPLIER TS ON T.SUPPLIER_id = TS.id AND T.DATA_AUTH = TS.DATA_AUTH \r\n"
					+ "LEFT JOIN SY_USER SU ON T.CREATE_USER=SU.ID \r\n"
					+ "LEFT JOIN SY_DEPT SD ON T.DATA_AUTH= SD.ID  WHERE 1=1 ";

			subSqlText = " SELECT T2.PO_DOC AS \"采购单号\",T1.ITEM_SEQ AS \"项次\",Tc.Item_Code AS \"物料料号\",\r\n" + 
					"					 T1.plan_num AS \"计划数量\",T1.receive_num AS \"接收数量\",TC.ITEM_NAME AS \"物料名称\",\r\n" + 
					"					 TC.ITEM_SPEC AS \"物料规格\",TO_CHAR(T1.DELIVERY_DATE,'YYYY-MM-DD HH24:MI:SS') AS \"交货日期\" \r\n" + 
					"					 FROM  T_WMS_PO_DETAIL T1 LEFT JOIN T_CO_ITEM TC ON T1.ITEM_CODE_id = TC.id\r\n" + 
					"					 LEFT JOIN T_WMS_PO_INFO t2 on t1.po_id = t2.id\r\n" + 
					"					 AND T1.DATA_AUTH = TC.DATA_AUTH WHERE 1=1  ";

			break;
		case "DJ15":
			// 调拨管理
			sqlText = "   select DISTINCT t7.NAME \"组织机构\",t.DOC_NO \"调拨单号\",t.DOC_NO \"单据明细\",t8.DISPATCH_NAME \"收发类型\", "
					+ "         a.value \"单据状态\",b.value \"是否加急\",d.value \"是否不良品\",c.value \"是否回传ERP\", "
					+ "         TO_CHAR(t.PLAN_ALLOT_DATE,'yyyy-mm-dd') \"计划调拨日期\", "
					+ "         TO_CHAR(t.ALLOT_DATE,'yyyy-mm-dd hh24:mi:ss') \"实际调拨日期\", " + "         t4.name \"开单人\", "
					+ "         TO_CHAR(t.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') \"开单时间\", " + "         t.MEMO \"备注\" , "
					+ "         t5.name \"关结人\", " + "         TO_CHAR(t.CLOSE_TIME,'yyyy-mm-dd hh24:mi:ss') \"关结时间\"  "
					+ "         from T_WMS_ALLOT_DOC t" + "   left join sy_user t4 on t4.id=t.CREATE_USER "
					+ "   left join sy_user t5 on t5.id = t.CLOSE_EMP "
					+ "   left join SY_DEPT  t7 on t7.ID = t.DATA_AUTH "
					+ "   left join T_WMS_DOC_DISPATCH_TYPE  t8 on t8.DISPATCH_SN = t.DISPATCH_SN and  t8.DATA_AUTH = t.DATA_AUTH  "
					+ "   left join sy_dict_val a on  a.code=t.DOC_STATUS and a.dict_code='DOC_STATUS' "
					+ "   left join sy_dict_val b on  b.code=t.is_urgent and b.dict_code='YOrN' "
					+ "   left join sy_dict_val c on  c.code=t.IS_UPLOAD_ERP and c.dict_code='YOrN'"
					+ "   left join sy_dict_val d on  d.code=t.IS_BAD_ALLOT and d.dict_code='YOrN'"
					+ "   where 1=1 and t.doc_type='DJ15' ";

			subSqlText = "  select  t1.DOC_NO \"调拨单号\",tt.ITEM_SEQ \"项次\",T2.ITEM_CODE \"物料料号\", a.value \"状态\", "
					+ "   tt.CONNECT_NO \"关联单号\",T4.AREA_NAME \"调入仓库\",T5.AREA_NAME \"调出仓库\",T2.ITEM_NAME \"物料品名\",T2.ITEM_SPEC \"物料规格\", "
					+ "   tt.PLAN_QTY \"计划数量\", tt.RECEIVE_QTY \"调拨数量\" ,tt.HANDOVER_QTY \"交接数量\",tt.UPLOAD_QTY \"回传数量\" "
					+ "   from T_WMS_ALLOT_ITEM tt "
					+ "   left join T_CO_ITEM T2 ON tt.ITEM_CODE_id = T2.id AND tt.DATA_AUTH=T2.DATA_AUTH "
					+ "   left join T_WMS_ALLOT_DOC t1  on t1.id = tt.DOC_id AND tt.DATA_AUTH=t1.DATA_AUTH "
					+ "   LEFT JOIN SY_DICT_VAL a on  a.code=tt.STATUS AND A.DICT_CODE='DOC_STATUS' "
					+ "   LEFT JOIN T_WMS_AREA T4 on  T4.id=tt.IN_WH_ID AND T4.DATA_AUTH=t1.DATA_AUTH_IN "
					+ "   LEFT JOIN T_WMS_AREA T5 on  T5.id=tt.out_WH_ID AND T5.DATA_AUTH=t1.DATA_AUTH_OUT "
					+ "   where 1=1  and t1.doc_type='DJ15' ";

			break;
		default:
			break;
		}
		if (docType.equals("poDoc")) {
			sqlText += " AND T.PO_DOC={PO_DOC} AND T.DATA_AUTH={DATA_AUTH} ";
			subSqlText += " AND T2.PO_DOC={PO_DOC} AND T1.DATA_AUTH={DATA_AUTH} ";
		} else {
			sqlText += " AND T.DOC_NO={DOC_NO} AND T.DATA_AUTH={DATA_AUTH} ";
			subSqlText += " AND T1.DOC_NO={DOC_NO} AND T1.DATA_AUTH={DATA_AUTH} ";
		}

		resMap.put("sqlText", sqlText);
		resMap.put("subSqlText", subSqlText);
		return resMap;
	}
	
	/**
	 * 
	 * @MethodName: getSqlTextForQm
	 * @Description: 获取质检打印模板
	 * @author wangxiang
	 * @param docType
	 * @return Map<String,Object>
	 * @date 2023-05-26 15:02:35
	 */
	public static Map<String, Object> getSqlTextForQm(String docType) {
		StringBuffer sqlText = new StringBuffer(" SELECT T1.ID , ");
		sqlText.append(" T7.NAME  \"组织机构\", V1.VALUE AS \"检验阶别\" , ");
		sqlText.append(" T1.DOC_NO AS \"检验单号\",T1.IS_URGENT AS \"是否加急\" ,    ");
		sqlText.append(" V2.VALUE AS \"检验等级\" ,V3.VALUE AS \"单据状态\" ,    ");
		sqlText.append(" V4.VALUE AS \"检验结果\" ,V5.VALUE AS \"评审结果\" ,    ");
		sqlText.append(" T2.ITEM_CODE AS \"物料料号\" ,T2.ITEM_NAME AS \"物料名称\" , T2.ITEM_SPEC AS \"物料规格\" ,  ");
		sqlText.append(" T5.CUSTOMER AS \"客户\" , T6.SUPPLIER_NAME AS \"供应商\"  ,   ");
		sqlText.append(" T1.SEND_QTY AS \"送检数量\" ,T1.PLAN_QTY AS  \"应抽数量\" ,T1.REAL_QTY AS  \"实抽数量\" ,    ");
		sqlText.append(" T8.CONFIG_NAME AS \"检验规则\"  ,T3.NAME AS \"审核人\" , T4.NAME AS \"创建人\" ,   ");
		sqlText.append(" T1.SEND_END_TIME AS \"送检完成时间\",T1.TEST_START_TIME AS \"检验开始时间\" , T1.TEST_END_TIME AS \"检验结束时间\" ,  ");
		sqlText.append(" T1.AUDIT_TIME AS \"审核时间\" ,T1.CONNECT_DOC AS \"关联单号\" ,T1.CREATE_TIME \"创建时间\"    ");
		sqlText.append(" FROM  T_QM_INSPECT_INFO T1    ");
		sqlText.append(" LEFT JOIN T_CO_ITEM T2  ON T1.ITEM_CODE_ID= T2.ID     ");
		sqlText.append(" LEFT JOIN SY_USER T3 ON T3.ID = T1.AUDIT_USER    ");
		sqlText.append(" LEFT JOIN SY_USER T4   ON T4.ID = T1.CREATE_USER     ");
		sqlText.append(" LEFT JOIN T_CO_CUSTOMER T5   ON T5.ID= T1.CUST_ID     ");
		sqlText.append(" LEFT JOIN T_CO_SUPPLIER T6  ON T6.ID= T1.SUPPLIER_ID      ");
		sqlText.append(" LEFT JOIN SY_DEPT T7   ON T7.ID = T1.DATA_AUTH    ");
		sqlText.append(" LEFT JOIN T_QM_SAMPLE_CONFIG T8   ON T8.ID = T1.CONFIG_ID    ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL V1 ON T1.TEST_STEP = V1.CODE AND V1.DICT_CODE='TEST_STEP'    ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL V2 ON T1.INSEPCT_GRADE = V2.CODE AND V2.DICT_CODE='INSEPCT_GRADE'    ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL V3 ON T1.STATUS = V3.CODE AND V3.DICT_CODE='QM_DOC_STATUS'    ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL V4 ON T1.TEST_RESULT = V4.CODE AND V4.DICT_CODE='TEST_RESULT'    ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL V5 ON T1.REVIEW_RESULT = V5.CODE AND V5.DICT_CODE='REVIEW_RESULT'    ");
		sqlText.append(" WHERE 1 = 1");
		
		Map<String, Object> resMap = new HashMap<String, Object>();
		switch (docType) {
		case "IQC":
			sqlText.append(" AND T1.TEST_STEP = '1' ");
			break;
		case "FQC":
			sqlText.append(" AND T1.TEST_STEP = '2' ");
			break;
		case "OQC":
			sqlText.append(" AND T1.TEST_STEP = '3' ");
			break;
		default:
			break;
		}	
		sqlText.append("AND T1.DOC_NO ={DOC_NO} AND T1.DATA_AUTH ={DATA_AUTH}  ORDER BY T1.CREATE_TIME DESC "); 
		resMap.put("sqlText", sqlText.toString());
	    return resMap;
	}
	public static Map<String, Object> getSqlTextForPj(String docType){
		StringBuffer sqlText = new StringBuffer(" SELECT t.PROJECT_NO AS \"工单号\", ");
		sqlText.append(" t. MODEL_VER AS \"产品版本\", T4.VALUE  AS \"工单类型\" , ");
		sqlText.append(" t. PLAN_QTY  AS \"计划数量\",t.INPUT_QTY AS \"投入数量\" ,");
		sqlText.append(" t. OUTPUT_QTY AS \"产出数量\" ,T3.ITEM_CODE AS \"产品料号\" ,");
		sqlText.append(" T8.NAME  AS \"部门\",T9.NAME AS \"创建人\" ");
		
		
		sqlText.append(" FROM T_PM_PROJECT_BASE t   ");
		sqlText.append(" LEFT JOIN T_CO_BOM T2   ON t.MODEL_CODE_ID= T2.ID     ");
		sqlText.append(" LEFT JOIN T_CO_ITEM T3 ON T2.ITEM_CODE_ID =T3.ID  ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='PROJECT_TYPE' AND T4.CODE=t.PROJECT_TYPE ");
		sqlText.append(" LEFT JOIN SY_DEPT T8 ON T8.ID=T.DEPT_ID  ");
		sqlText.append(" LEFT JOIN SY_USER T9 ON T9.ID=T.CREATE_USER  ");
		sqlText.append(" WHERE 1 = 1");
		
		Map<String, Object> resMap = new HashMap<String, Object>();
			
		sqlText.append(" AND t.PROJECT_NO ={PROJECT_NO} AND t.DATA_AUTH ={DATA_AUTH}  "); 
		resMap.put("sqlText", sqlText.toString());
	    return resMap;
	}
	public static Map<String, Object> getSqlTextForMo(String docType){
		StringBuffer sqlText = new StringBuffer(" SELECT T.MO_NUMBER AS \"制令单号\", ");
		sqlText.append(" T2.PROJECT_NO AS \"工令单号\", T6.VALUE AS  \"状态\" , ");
		sqlText.append(" T3.AREA_NAME AS \"线别\",T5.ITEM_CODE AS \"产品料号\" ,");
		sqlText.append(" T7.VALUE AS \"生产面别\",T8.NAME AS \"部门\" ,");
		sqlText.append(" T9.NAME AS \"创建人\" ");
		
		sqlText.append(" FROM T_PM_MO_BASE T  ");
		sqlText.append(" LEFT JOIN T_PM_PROJECT_BASE T2 ON T.PROJECT_ID =T2.ID   ");
		sqlText.append(" LEFT JOIN T_CO_AREA T3 ON T3.ID=T.AREA_ID  ");
		sqlText.append(" LEFT JOIN T_CO_BOM T4   ON T.MODEL_CODE_ID= T4.ID    ");
		sqlText.append(" LEFT JOIN T_CO_ITEM T5 ON T4.ITEM_CODE_ID =T5.ID  ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE='MO_STATUS' AND T6.CODE=T.STATUS ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL T7 ON T7.DICT_CODE ='PRODUCT_SIDE' AND T7.CODE=T.PRODUCT_SIDE ");
		sqlText.append(" LEFT JOIN SY_DEPT T8 ON T8.ID=T.DEPT_ID ");
		sqlText.append(" LEFT JOIN SY_USER T9 ON T9.ID=T.CREATE_USER ");
		sqlText.append(" WHERE 1 = 1");
		
		Map<String, Object> resMap = new HashMap<String, Object>();
			
		sqlText.append(" AND T.MO_NUMBER ={MO_NUMBER} AND T.DATA_AUTH ={DATA_AUTH}  "); 
		resMap.put("sqlText", sqlText.toString());
	    return resMap;
	}
	

	public static Map<String, Object> getSqlTextForJY(String docType){
		StringBuffer sqlText = new StringBuffer(" SELECT T.DOC_NO AS \"检验单号\", ");
		sqlText.append(" T3.AREA_NAME \"线体SN\", T.MO_NUMBER \"在线制令单\" , ");
		sqlText.append(" T.ITEM_MODEL AS \"机型\",T2.ITEM_CODE AS \"产品料号\" ,");
		sqlText.append(" T4.GROUP_CODE AS \"抽检工序\",T.DOC_STATUS AS \"状态\" ,");
		sqlText.append(" T5.VALUE AS \"班别\" ");
	
		
		sqlText.append(" FROM T_QM_FAI_DOC_INFO T  ");
		sqlText.append(" LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID =T2.ID  ");
		sqlText.append(" LEFT JOIN T_CO_AREA T3  ON T.AREA_ID=T3.ID  ");
		sqlText.append(" LEFT JOIN  T_CO_GROUP T4 ON T.QC_GROUP =T4.ID   ");
		sqlText.append(" LEFT JOIN  SY_DICT_VAL T5 ON T5.DICT_CODE='CALW_GROUP' AND T5.CODE=T.WORK_CLASS ");
		sqlText.append(" WHERE 1 = 1");
		
		Map<String, Object> resMap = new HashMap<String, Object>();
			
		sqlText.append(" AND T.DOC_NO ={DOC_NO} AND T.DATA_AUTH ={DATA_AUTH}  "); 
		resMap.put("sqlText", sqlText.toString());
	    return resMap;
	}
	public static Map<String, Object> getSqlTextForMa(String docType){
		StringBuffer sqlText = new StringBuffer(" SELECT T.TABLE_NAME AS \"料站编码\", ");
		sqlText.append(" T.IS_VALID AS \"有效标识\", T3.ITEM_CODE AS  \"产品料号\" , ");
		sqlText.append(" T4.VALUE AS \"生产面别\",T5.VALUE AS \"料站表\" , ");
		sqlText.append(" T.ITEM_COUNT AS \"总贴数\",T7.NAME AS \"部门 \" , ");
		sqlText.append(" T8.NAME AS \"创建人\"  ");
	
		
		sqlText.append(" FROM T_CO_MATERIAL_TABLE  T ");
		sqlText.append(" LEFT JOIN T_CO_BOM T2   ON T.MODEL_CODE_ID= T2.ID     ");
		sqlText.append(" LEFT JOIN T_CO_ITEM T3 ON T2.ITEM_CODE_ID =T3.ID  ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE ='PRODUCT_SIDE' AND T4.CODE=T.PRODUCT_SIDE   ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL T5 ON  T5.DICT_CODE='MT_TYPE' AND T5.CODE =T.TABLE_TYPE ");
		sqlText.append(" LEFT JOIN SY_DICT_VAL T6 ON  T6.DICT_CODE='TRACK_TYPE' AND T6.CODE = T.TRACK_TYPE ");
		sqlText.append(" LEFT JOIN SY_DEPT T7 ON T7.ID=T.DEPT_ID ");
		sqlText.append(" LEFT JOIN SY_USER T8 ON T8.ID=T.CREATE_USER ");
		sqlText.append(" WHERE 1 = 1");
		
		Map<String, Object> resMap = new HashMap<String, Object>();
			
		sqlText.append(" AND T.ID ={T.ID} AND T.DATA_AUTH ={DATA_AUTH}  "); 
		resMap.put("sqlText", sqlText.toString());
	    return resMap;
	}
	public static Map<String, Object> getSqlTextForMRB(String docType){
		StringBuffer sqlText = new StringBuffer();
		sqlText.append("SELECT")
		  .append("  T1.CREATE_TIME AS \"创建时间\",")
		  .append("  T1.EDIT_USER AS \"修改人\",")
		  .append("  T1.DOC_NO AS \"评审单号\",")
		  .append("  T9.VALUE AS \"单据状态\",")
		  .append("  T10.VALUE AS \"评审结果\",")
		  .append("  T11.VALUE AS \"生成方式\",")
		  .append("  T1.AUDIT_TIME AS \"审核时间\",")
		  .append("  T1.EDIT_TIME AS \"修改时间\",")
		  .append("  T2.NAME AS \"组织机构\",")
		  .append("  T3.DOC_NO AS \"检验单号\",")
		  .append("  T12.VALUE AS \"检验阶别\",")
		  .append("  T3.TEST_END_TIME AS \"检验时间\",")
		  .append("  T4.NAME AS \"审核人\",")
		  .append("  T5.NAME AS \"创建人\",")
		  .append("  T7.ITEM_CODE AS \"物料料号\",")
		  .append("  T7.ITEM_NAME AS \"物料名称\",")
		  .append("  T7.ITEM_SPEC AS \"物料规格\",")
		  .append("  T8.SUPPLIER_NAME AS \"供应商名称\"")
		  .append(" FROM T_QM_MRB_INFO T1 ")
		  .append("  LEFT JOIN SY_DEPT T2 ON T1.DATA_AUTH = T2.ID")
		  .append("  LEFT JOIN T_QM_INSPECT_INFO T3 ON T1.DOC_ID = T3.ID")
		  .append("  LEFT JOIN SY_USER T4 ON T1.AUDIT_USER = T4.ID")
		  .append("  LEFT JOIN SY_USER T5 ON T1.CREATE_USER = T5.ID")
		  .append("  LEFT JOIN SY_USER T6 ON T1.EDIT_USER = T6.ID")
		  .append("  LEFT JOIN T_CO_ITEM T7 ON T3.ITEM_CODE_ID = T7.ID")
		  .append("  LEFT JOIN T_CO_SUPPLIER T8 ON T3.SUPPLIER_ID = T8.ID")
		  .append("  LEFT JOIN SY_DICT_VAL T9 ON T9.CODE = T1.STATUS")
		  .append("    AND T9.DICT_CODE = 'MRB_DOC_STATUS'")
		  .append("  LEFT JOIN SY_DICT_VAL T10 ON T10.CODE = T1.REVIEW_RESULT")
		  .append("    AND T10.DICT_CODE = 'REVIEW_RESULT'")
		  .append("  LEFT JOIN SY_DICT_VAL T11 ON T11.CODE = T1.DOC_SOURCE")
		  .append("    AND T11.DICT_CODE = 'DOC_SOURCE'")
		  .append("  LEFT JOIN SY_DICT_VAL T12 ON T12.CODE = T3.TEST_STEP")
		  .append("    AND T12.DICT_CODE = 'TEST_STEP'");
		
		Map<String, Object> resMap = new HashMap<String, Object>();
			
		sqlText.append("WHERE T1.ID ={ID} AND T1.DATA_AUTH ={DATA_AUTH}  "); 
		resMap.put("sqlText", sqlText.toString());
	    return resMap;
	}
	

	/**  
	* @Description:根据单据类型获取模板id
	* @param @param docType
	* @param @param dataAuth    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2023年5月12日 
	*/  
	public static LabelTemplate getLabelInfo(String labelTemplateId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T1.ID,T1.LABEL_NAME,T1.LABEL_TYPE,T1.EDIT_USER,T1.EDIT_TIME,T1.SAMPLE_MAP,T1.DOC_FLAG  "
				+ " FROM T_CO_LABEL_TEMPLATE T1 LEFT JOIN SY_USER U ON T1.EDIT_USER = U.ID WHERE T1.ID = ? OR T1.LABEL_NAME = ? AND T1.DATA_AUTH = ?";
		LabelTemplate labelInfo =  ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] {labelTemplateId,labelTemplateId,dataAuth},LabelTemplate.class);
		return labelInfo;
	}

}

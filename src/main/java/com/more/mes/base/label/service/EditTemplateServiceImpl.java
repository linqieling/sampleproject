
package com.more.mes.base.label.service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.templateconfiguration.CoLabelDataconfigure;
import com.more.buss.db.templateconfiguration.CoLabelDatasource;
import com.more.buss.db.templateconfiguration.CoLabelMoresource;
import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.exception.N2MachineException;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 修改保存
 * @Description 修改保存
 * @ClassName EditTemplateServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class EditTemplateServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			Map<String, Object> dataMap = DataUtils.getAddData(context);
			if (dataMap == null || dataMap.get("dataItems") == null) {
				return DataUtils.fail("必传参数为空");
			}
			String formId = DataUtils.getMapString(dataMap, "formId");
			if (StringUtils.isBlank(formId)) {
				formId = DataUtils.getMapString(dataMap, "formIds");
			}
			List<Map<String, Object>> addMapList = (List<Map<String, Object>>) dataMap.get("dataItems");

			String dataAuth = context.getUserPrincipal().getDataAuth();
			String tempId = DataUtils.getMapString(dataMap, "id");
			String userId = context.getUserPrincipal().getUserId();
			// 模板标签
			String labelName = DataUtils.getMapString(dataMap, "labelName");// 模板名称
			String labelSort = DataUtils.getMapString(dataMap, "labelSort");// 模板分类
			String isDocFlag = DataUtils.getMapString(dataMap, "isDocFlag");
			isDocFlag=StringUtils.isBlank(isDocFlag)?"N":isDocFlag;
			JdbcTransactionDefinition transactionDefinition = context.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = context.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			BussTemplateDao bussTemplate = new BussTemplateDao();
			if (isDocFlag.equals("N")) {
				String mess = bussTemplate.dellabelMoreSource(tempId, null);
				if(!mess.trim().equals("1")) {
					throw new Exception(mess);
				}
			}
			// 打印日志数据项
			String itemCode = DataUtils.getMapString(dataMap, "selItemCode");// 物料料号
			String itemQty = DataUtils.getMapString(dataMap, "selItemNum");// 物料数量
			String itemId = DataUtils.getMapString(dataMap, "itemid");// 待修改的id
			// 条码数据项
//			String dataItemsIdArry = DataUtils.getMapString(dataMap, "dataItemsId");//数据项
//			String[] dataItemsId = new String[] {};
//			if(StringUtils.isNotBlank(dataItemsIdArry)) {
//				if(dataItemsIdArry.indexOf(",") != -1) {
//					dataItemsId = dataItemsIdArry.split(",");
//				}else {
//					dataItemsId = new String[]{dataItemsIdArry};
//				}
//			}
//			Map<String, Object> paraMap1 = (Map<String, Object>) dataMap.get("paraMap1");
			String sqlText = DataUtils.getMapString(dataMap, "sql");

			if (!"".equals(sqlText)) {
				List<Map<String, Object>> mList = bussTemplate.analyseSql(sqlText);
				if (mList == null || mList.size() == 0) {
					throw new N2MachineException("sql执行失败");
				}
			}
			// 数据源
			DaoSupport daoSupport = context.getDaoSupport();
			Date date = new Date();
			// 修改模板
			LabelTemplate labelTemplate = new LabelTemplate();
			labelTemplate.setId(tempId);
			labelTemplate.setDataAuth(dataAuth);
			labelTemplate.setEditUser(userId);
			labelTemplate.setEditTime(date);
			labelTemplate.setLabelName(labelName);
			labelTemplate.setLabelSort(labelSort);
			labelTemplate.setDocFlag(isDocFlag);
			
			
			//模板名称唯一性校验
			boolean checkFalt = bussTemplate.checkLabelName(tempId,labelName,dataAuth);
			if(!checkFalt) {
				if (!Objects.isNull(transactionManager)) {
					transactionManager.rollback(transactionStatus);
				}
				return (T)Result.fail("模板名称重复");
			}
			
			
			bussTemplate.editMlTemplate(labelTemplate, context);
			// 保存模板数据源
			CoLabelDatasource labelDataSource = new CoLabelDatasource();
			labelDataSource.setTemplateId(tempId);
			labelDataSource.setNumAlias(itemQty);
			labelDataSource.setCodeAlias(itemCode);
			labelDataSource.setCreateUser(userId);
			labelDataSource.setCreateTime(date);
			labelDataSource.setSqlText(sqlText);
			if (StringUtils.isNotBlank(itemId)) {
				labelDataSource.setId(itemId);
				String sql = "update t_co_label_datasource set num_alias = ?,code_alias = ?,sql_text = ?,edit_user = ?,"
						+ "edit_time = ? where id = ?";
				daoSupport.executeSQL(sql, new Object[] { itemQty, itemCode, sqlText, userId, date, itemId });
			} else {
				labelDataSource.setId(IdKit.fastSimpleUUID());
				daoSupport.insert(labelDataSource);
			}
			String mess = "";
			mess = bussTemplate.delLabelDataconfigure(tempId, dataAuth);
			if (!mess.trim().equals("1")) {
				throw new Exception(mess);
			}
			mess = bussTemplate.delMoreSource(tempId, null);
			if (!mess.trim().equals("1")) {
				throw new Exception(mess);
			}
			String delAlia = DataUtils.getMapString(dataMap, "delId"); //数据项删除数据
			String[] delAlias = new String[] {};
			if (StringUtils.isNoneBlank(delAlia)) {
				if (delAlia.indexOf(",") != -1) {
					delAlias = delAlia.split(",");
				} else {
					delAlias = new String[] { delAlia };
				}
			}
			if (delAlias != null && delAlias.length > 0) {
				for (Object object : delAlias) {
					mess = bussTemplate.delDataItems(tempId, object.toString().trim());
					if (!mess.trim().equals("1")) {
						throw new Exception(mess);
					}
					mess = bussTemplate.delDataConfigure(tempId, object.toString().trim());
					if (!mess.trim().equals("1")) {
						throw new Exception(mess);
					}
					mess = bussTemplate.dellabelMoreSource(tempId, object.toString().trim());
					if (!mess.trim().equals("1")) {
						throw new Exception(mess);
					}
				}
			}
			// 模板数据项
			LabelDataItems labelDataItems = new LabelDataItems();
			labelDataItems.setDataAuth(dataAuth);
			labelDataItems.setCreateUser(userId);
			labelDataItems.setCreateTime(date);
			labelDataItems.setTemplateId(tempId);
			labelDataItems.setPictureFlag("N");
			// 模板数据项配置信息表
			CoLabelDataconfigure dataconfigure = new CoLabelDataconfigure();
			dataconfigure.setDataAuth(dataAuth);
			dataconfigure.setCreateUser(userId);
			dataconfigure.setCreateTime(date);
			dataconfigure.setTemplateId(tempId);

			CoLabelMoresource labelMoreSource = new CoLabelMoresource();
			labelMoreSource.setDataAuth(dataAuth);
			labelMoreSource.setCreateUser(userId);
			labelMoreSource.setCreateTime(date);
			labelMoreSource.setTemplateId(tempId);
			labelMoreSource.setEditUser(userId);
			labelMoreSource.setEditTime(date);
			String dataItemId;
			String itemsAlias;
			for (int i = 0; i < addMapList.size(); i++) {
				Map<String, Object> data = addMapList.get(i);
				// 模板数据项
				itemsAlias = "F" + (i + 1);
				dataItemId = StringUtils.isBlank(DataUtils.getMapString(data, "id")) ? IdKit.fastSimpleUUID()
						: DataUtils.getMapString(data, "id");
				String sourceFlag = DataUtils.getMapString(data, "sourceFlag");
				// 是否存在数据源
				if (StringUtils.isNotBlank(sourceFlag) && sourceFlag.trim().equals("Y") && 
						StringUtils.isNotBlank(isDocFlag) && isDocFlag.trim().equals("Y")) {
//					String sqlHtml= displayWay[i];
					List<Map<String, Object>> itemInfoList = (List<Map<String, Object>>) data.get("itemInfo");
					int columnAlia=1;
					for (Map<String, Object> object : itemInfoList) {
						String columnAlias="F"+columnAlia;
						List<String> delId = (List<String>) object.get("delId");
						for (String object2 : delId) {
							mess = bussTemplate.delMoreSourceById(object2.toString());
						}
						labelMoreSource.setItemAlias(itemsAlias);
						labelMoreSource.setColumnAlias(columnAlias);
						labelMoreSource.setColumnName(DataUtils.getMapString(object, "columnData"));
						labelMoreSource.setSqlText(DataUtils.getMapString(data, "displayWay"));
						labelMoreSource.setSourceName(DataUtils.getMapString(object, "controlValue"));
						labelMoreSource.setId(IdKit.fastSimpleUUID());
						daoSupport.insert(labelMoreSource);
						columnAlia++;
					}
				}

				labelDataItems.setDataItemsName(DataUtils.getMapString(data, "name"));
				labelDataItems.setDataItemsAlias(itemsAlias);
				labelDataItems.setSeq(new BigDecimal(i));
				labelDataItems.setAllowEdit("Y");
				labelDataItems.setAllowDisplay("Y");
				if (StringUtils.isBlank(DataUtils.getMapString(data, "id"))) {
					labelDataItems.setId(dataItemId);
					daoSupport.insert(labelDataItems);
				} else {
					String sql = "update t_co_label_data_items set picture_flag = ?,data_items_name = ?,data_items_alias = ?,"
							+ "seq = ?,allow_edit = ?,allow_display = ?,create_user = ?,create_time = ? where id = ?";
					daoSupport.executeSQL(sql, new Object[] { "N", DataUtils.getMapString(data, "name"), itemsAlias,
							new BigDecimal(i), "Y", "Y", userId, date, dataItemId });
				}

				// 模板数据项配置信息表
				dataconfigure.setItemAlias(itemsAlias);
				dataconfigure.setColumnName(DataUtils.getMapString(data, "item"));
				//zy ListSourceFlag 不应该固定为N
//				dataconfigure.setListSourceFlag("N");
				dataconfigure.setListSourceFlag(sourceFlag);
				dataconfigure.setId(IdKit.fastSimpleUUID());
				daoSupport.insert(dataconfigure);
			}
			transactionManager.commit(transactionStatus);
			return DataUtils.success("修改成功");
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("修改模板失败");
		}
	}
}

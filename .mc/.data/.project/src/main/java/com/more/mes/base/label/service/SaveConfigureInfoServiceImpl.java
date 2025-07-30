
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
import com.more.buss.db.templateconfiguration.CoLabelItemDatasource;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.fw.common.tools.IdKit;

/**
 * @Title 打印模板---修改模板分类
 * @Description 打印模板---修改模板分类
 * @ClassName SaveConfigureInfoServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class SaveConfigureInfoServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {

			// 获取前端传的数据 JSON格式
			String parStr = context.getRequestPostData(context.getRequest());
			if (StringUtils.isBlank(parStr)) {
				return DataUtils.fail("参数缺失");
			}
			Map<String, String> parMap = JsonKit.jsonToMap(parStr, String.class, String.class);
			if (parMap == null || parMap.size() == 0) {
				return DataUtils.fail("必传参数为空");
			}
			String infoId = DataUtils.getString(parMap, "dataId");
			String sql = DataUtils.getString(parMap, "sqlText");
			String oNames = DataUtils.getString(parMap, "oNames");
			String colVals = DataUtils.getString(parMap, "colVals");
			String codeAlias = DataUtils.getString(parMap, "codeAlias");
			String numAlias = DataUtils.getString(parMap, "numAlias");
			String isDocFlag = StringUtils.isBlank(DataUtils.getString(parMap, "docFlag")) ? "N"
					: DataUtils.getString(parMap, "docFlag");

			String itemSql = DataUtils.getString(parMap, "cldItemSql");
			String[] itemSqls = new String[] {};
			if (itemSql != null && !itemSql.equals("")) {
				if(itemSql.indexOf(",") != -1) {
					itemSqls = itemSql.split(",");
				}else {
					itemSqls = new String[]{itemSql};
				}
			}
			String displayWay = DataUtils.getString(parMap, "displayWay");
			String[] displayWays = new String[] {};
			if (displayWay != null && !displayWay.equals("")) {
				if(displayWay.indexOf(",") != -1) {
					displayWays = displayWay.split(",");
				}else {
					displayWays = new String[]{displayWay};
				}
			}
			String itemInfo = DataUtils.getString(parMap, "itemInfo");
			String[] itemInfos = new String[] {};
			if (itemInfo != null && !itemInfo.equals("")) {
				if(itemInfo.indexOf(",") != -1) {
					itemInfos = itemInfo.split(",");
				}else {
					itemInfos = new String[]{itemInfo};
				}
			}
			String listFlag = DataUtils.getString(parMap, "listFlags");
			String[] listFlags = new String[] {};
			if (listFlag != null && !listFlag.equals("")) {
				if(listFlag.indexOf(",") != -1) {
					listFlags = listFlag.split(",");
				}else {
					listFlags = new String[]{listFlag};
				}
			}

			String dataAuth = context.getUserPrincipal().getDataAuth();
//			String formId = DataUtils.getString(parMap, "formId");
//			String isCloseWin = DataUtils.getString(parMap, "isCloseWin");// 是否关闭窗口
//			if (StringUtils.isBlank(formId)) {
//				formId = DataUtils.getString(parMap, "formIds");
//			}
//			String iframeId = DataUtils.getString(parMap, "iframeId");
//			if (!CommMethod.isRepeatSubmit(request)) {
//				CommMethod.rmSessionMap(modelAction.getSession(), ConstantsMc.FORM_TOKEN);
//			} else {
//
//				return modelAction.alertParentInfo(modelAction.getText("请不要重复提交表单！"));
//			}

			CoLabelDataconfigure LabelDataconfigure;
			CoLabelItemDatasource LabelItemDatasource;
			CoLabelDatasource LabelDatasource;
			String isListSource;
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			BussTemplateDao bussTemplate = new BussTemplateDao();
			List<Map<String, Object>> tempList = bussTemplate.getLabelDataconfigureList(infoId, dataAuth, null, "1",
					context);
			if ((tempList == null) || tempList.isEmpty()) {
				// 新增

				String[] tempStrs = oNames.split(",", -1);
				String[] tempStrs2 = colVals.split(",", -1);

				for (int i = 0; i < tempStrs.length - 1; i++) {
					if (!tempStrs2[i].equals("") || listFlags[i].equals("Y")) {
						if ("Y".equals(listFlags[i])) {
							isListSource = "Y";
						} else {
							isListSource = "N";
						}

						LabelDataconfigure = getLabelDataConfigure(IdKit.fastSimpleUUID(), dataAuth, tempStrs2[i],
								isListSource, tempStrs[i], itemSqls[i], infoId, context.getUserPrincipal().getUserId(),
								new Date());
						context.getDaoSupport().insert(LabelDataconfigure);
					}

					// 保存
					if (!"".equals(displayWays[i])) {
						if ("Y".equals(listFlags[i])) {
							isListSource = "Y";
						} else {
							isListSource = "N";
						}
						LabelDataconfigure = getLabelDataConfigure(IdKit.fastSimpleUUID(), dataAuth, tempStrs2[i],
								isListSource, tempStrs[i], itemSqls[i], infoId, context.getUserPrincipal().getUserId(),
								new Date());
						context.getDaoSupport().insert(LabelDataconfigure);
						// 保存模板数据项数据源配置信息表数据
						// 先删除
						if (!"".equals(itemInfos[i])) {
							bussTemplate.dellabelItemDatasource(infoId, tempStrs[i], dataAuth);
						}
						if ("1".equals(displayWays[i])) {
							String[] itemInfoStrs = itemInfos[i].split("&&");
							for (int j = 0; j < itemInfoStrs.length; j++) {
								String[] tempStr = itemInfoStrs[j].split(",");
								String colName = tempStr[0];
								String colWidth = tempStr[1];
								LabelItemDatasource = getLabelItemDataSource(IdKit.fastSimpleUUID(), dataAuth, null, null,
										null, colName, StringUtils.isBlank(colWidth) ? null : new BigDecimal(colWidth),
										displayWays[i], tempStrs[i], null, null, infoId,
										context.getUserPrincipal().getUserId(), new Date());
								context.getDaoSupport().insert(LabelItemDatasource);
							}
						} else if ("2".equals(displayWays[i])) {
							String[] tempStr = itemInfos[i].split(",");
							String colName = tempStr[0];
							String colRow = tempStr[1];
							String colNum = tempStr[2];

							LabelItemDatasource = getLabelItemDataSource(IdKit.fastSimpleUUID(), dataAuth, null, null,
									StringUtils.isBlank(colNum) ? null : new BigDecimal(colNum), colName, null,
									displayWays[i], tempStrs[i], null,
									StringUtils.isBlank(colRow) ? null : new BigDecimal(colRow), infoId,
									context.getUserPrincipal().getUserId(), new Date());
							context.getDaoSupport().insert(LabelItemDatasource);
						}
					}
				}

				bussTemplate.dellabelDatasource(infoId, null, dataAuth, context);
				LabelDatasource = getLabelDataSource(IdKit.fastSimpleUUID(), dataAuth, codeAlias, numAlias, sql, infoId,
						context.getUserPrincipal().getUserId(), new Date());
				context.getDaoSupport().insert(LabelDatasource);
			} else {
				// 修改
				// 先删除 再新增
				bussTemplate.delLabelDataconfigure(infoId, dataAuth);

				String[] tempStrs = oNames.split(",", -1);
				String[] tempStrs2 = colVals.split(",", -1);
				for (int i = 0; i < tempStrs.length - 1; i++) {
					if (!tempStrs2[i].equals("") || listFlags[i].equals("Y")) {
						if ("Y".equals(listFlags[i])) {
							isListSource = "Y";
						} else {
							isListSource = "N";
						}

						LabelDataconfigure = getLabelDataConfigure(IdKit.fastSimpleUUID(), dataAuth, tempStrs2[i],
								isListSource, tempStrs[i], itemSqls[i], infoId, context.getUserPrincipal().getUserId(),
								new Date());
						context.getDaoSupport().insert(LabelDataconfigure);
					}

					// 保存
					if ("N".equals(listFlags[i])) {
						bussTemplate.dellabelItemDatasource(infoId, tempStrs[i], dataAuth);
					}

					if (!"".equals(displayWays[i])) {
						if ("Y".equals(listFlags[i])) {
							isListSource = "Y";
						} else {
							isListSource = "N";
						}

						LabelDataconfigure = getLabelDataConfigure(IdKit.fastSimpleUUID(), dataAuth, tempStrs2[i],
								isListSource, tempStrs[i], itemSqls[i], infoId, context.getUserPrincipal().getUserId(),
								new Date());
						context.getDaoSupport().insert(LabelDataconfigure);

						// 保存模板数据项数据源配置信息表数据
						// 先删除
						if (!"".equals(itemInfos[i])) {
							bussTemplate.dellabelItemDatasource(infoId, tempStrs[i], dataAuth);

						}

						if ("1".equals(displayWays[i])) {
							String[] itemInfoStrs = itemInfos[i].split("&&");
							for (int j = 0; j < itemInfoStrs.length; j++) {
								String[] tempStr = itemInfoStrs[j].split(",");
								String colName = tempStr[0];
								String colWidth = tempStr[1];

								LabelItemDatasource = getLabelItemDataSource(IdKit.fastSimpleUUID(), dataAuth, null, null,
										null, colName, StringUtils.isBlank(colWidth) ? null : new BigDecimal(colWidth),
										displayWays[i], tempStrs[i], null, null, infoId,
										context.getUserPrincipal().getUserId(), new Date());
								context.getDaoSupport().insert(LabelItemDatasource);

							}
						} else if ("2".equals(displayWays[i])) {
							String[] tempStr = itemInfos[i].split(",");
							String colName = tempStr[0];
							String colRow = tempStr[1];
							String colNum = tempStr[2];

							LabelItemDatasource = getLabelItemDataSource(IdKit.fastSimpleUUID(), dataAuth, null, null,
									StringUtils.isBlank(colNum) ? null : new BigDecimal(colNum), colName, null,
									displayWays[i], tempStrs[i], null,
									StringUtils.isBlank(colRow) ? null : new BigDecimal(colRow), infoId,
									context.getUserPrincipal().getUserId(), new Date());
							context.getDaoSupport().insert(LabelItemDatasource);

						}
					}
				}
				bussTemplate.dellabelDatasource(infoId, null, dataAuth, context);
				LabelDatasource = getLabelDataSource(IdKit.fastSimpleUUID(), dataAuth, codeAlias, numAlias, sql, infoId,
						context.getUserPrincipal().getUserId(), new Date());
				context.getDaoSupport().insert(LabelDatasource);

			}

			LabelTemplate labelTemplate = new LabelTemplate();
			labelTemplate.setId(infoId);
			labelTemplate.setEditUser(context.getUserPrincipal().getUserId());
			labelTemplate.setDocFlag(isDocFlag);
			labelTemplate.setDataAuth(dataAuth);
			labelTemplate.setCreateTime(new Date());
			bussTemplate.editMlTemplate(labelTemplate, context);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			log.error(e);
			return DataUtils.fail("配置失败" + e.getMessage());
		}
		return DataUtils.success("配置成功");
	}
	
	
	public CoLabelDataconfigure getLabelDataConfigure(String id, String dataAuth, String columName, String isListSource, String itemAlias,
			String sqlText, String templateId, String userId, Date createTime) {
		CoLabelDataconfigure labelDataConfigure = new CoLabelDataconfigure();
		labelDataConfigure.setId(id);
		labelDataConfigure.setDataAuth(dataAuth);
		labelDataConfigure.setColumnName(columName);
		labelDataConfigure.setListSourceFlag(isListSource);
		labelDataConfigure.setItemAlias(itemAlias);
		labelDataConfigure.setSqlText(sqlText);
		labelDataConfigure.setTemplateId(templateId);
		labelDataConfigure.setCreateUser(userId);
		labelDataConfigure.setCreateTime(createTime);
		return labelDataConfigure;
	}
	
	public CoLabelItemDatasource getLabelItemDataSource(String id, String dataAuth, String barcodeType, String borderFlag, BigDecimal columnCount,
			String columnName, BigDecimal columnWidth, String displayWay, String itemAlias, String printWay,
			BigDecimal rowCount, String templateId, String userId, Date createTime) {
		CoLabelItemDatasource labelItemDataSource = new CoLabelItemDatasource();
		labelItemDataSource.setId(id);
		labelItemDataSource.setDataAuth(dataAuth);
		labelItemDataSource.setBarcodeType(barcodeType);
		labelItemDataSource.setBorderFlag(borderFlag);
		labelItemDataSource.setColumnCount(columnCount);
		labelItemDataSource.setColumnName(columnName);
		labelItemDataSource.setColumnWidth(columnWidth);
		labelItemDataSource.setDisplayWay(displayWay);
		labelItemDataSource.setItemAlias(itemAlias);
		labelItemDataSource.setPrintWay(printWay);
		labelItemDataSource.setRowCount(rowCount);
		labelItemDataSource.setTemplateId(templateId);
		labelItemDataSource.setCreateUser(userId);
		labelItemDataSource.setCreateTime(createTime);
		return labelItemDataSource;
	}
	
	public CoLabelDatasource getLabelDataSource(String id, String dataAuth, String codeAlias, String numAlias, String sqlText,
			String templateId, String userId, Date createTime) {
		CoLabelDatasource labelDataSource = new CoLabelDatasource();
		labelDataSource.setId(id);
		labelDataSource.setDataAuth(dataAuth);
		labelDataSource.setCodeAlias(codeAlias);
		labelDataSource.setNumAlias(numAlias);
		labelDataSource.setSqlText(sqlText);
		labelDataSource.setTemplateId(templateId);
		labelDataSource.setCreateUser(userId);
		labelDataSource.setCreateTime(createTime);
		return labelDataSource;
	}
}

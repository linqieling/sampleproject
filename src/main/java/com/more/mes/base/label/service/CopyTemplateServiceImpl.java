
package com.more.mes.base.label.service;

import com.alibaba.fastjson.JSON;
import com.more.buss.db.templateconfiguration.*;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.configinfo.mobilefactory.moudleconfig.web.controller.AppMoudleController;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Title 摩尔打印--复制模板
 * @Description 摩尔打印--复制模板
 * @ClassName CopyTemplateServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class CopyTemplateServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
	private static final Logger LOGGER = LoggerFactory.getLogger(AppMoudleController.class);

    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			DaoSupport daoSupport = context.getDaoSupport();
			Map<String, Object> dataMap = new HashMap<String, Object>();// DataUtils.getAddData(context);
			try {
				// 获取前端传的数据 JSON格式
				String parStr = context.getRequestPostData(context.getRequest());
				if (StringUtils.isBlank(parStr)) {
					return DataUtils.fail("参数缺失");
				}
				// json格式转map
				dataMap = JsonKit.jsonToMap(parStr, String.class, Object.class);
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (dataMap == null) {
				return DataUtils.fail("必传参数为空");
			}
			String formId = DataUtils.getMapString(dataMap, "formId");
			if (StringUtils.isBlank(formId)) {
				formId = DataUtils.getMapString(dataMap, "formIds");
			}
			
			String dataAuth = context.getUserPrincipal().getDataAuth();
			String copyId = DataUtils.getMapString(dataMap, "dataId");////模板名称ID
			String tempId = IdKit.fastSimpleUUID();//生成ID
			String userId = context.getUserPrincipal().getUserId();//创建人id

			//模板标签
			String labelName = DataUtils.getMapString(dataMap, "labelName");// 模板名称
			//打印日志数据项
			String itemCode = DataUtils.getMapString(dataMap, "selItemCode");// 物料料号
			String itemQty = DataUtils.getMapString(dataMap, "selItemNum");//物料数量

			List<Map<String, Object>> dataItem = (List<Map<String, Object>>) dataMap.get("dataItems");
			
			String sqlText = DataUtils.getMapString(dataMap, "sql");
			
			String sql1 = "SELECT LABEL_NAME FROM t_co_label_template WHERE LABEL_NAME = :labelName";
			Map<String, Object> labelNameMap = new HashMap<String, Object>();
			labelNameMap.put("labelName", labelName);
			List<Map<String,Object>> labelNameList = daoSupport.queryForMapList(sql1,labelNameMap);
			if(labelNameList.size()==0) {//判断模板名称是否重复
				JdbcTransactionDefinition transactionDefinition = context.getTransactionSupport().getTransactionDefinition();
				transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
				transactionManager = context.getTransactionSupport().getTransactionManager();
				transactionStatus = transactionManager.getTransaction(transactionDefinition);
				String sql2 = "SELECT * FROM T_CO_LABEL_TEMPLATE WHERE ID = :ID";
				Map<String, Object> tagtemplateMap = new HashMap<String, Object>();
				tagtemplateMap.put("ID", copyId);
				List<Map<String,Object>> tagtemplateList = daoSupport.queryForMapList(sql2,tagtemplateMap);
				
				//复制模板
				LabelTemplate labelTemplate = new LabelTemplate();
				
				//String data_auth = String.valueOf(tagtemplateList.get(0).get("DATA_AUTH"));
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("STATUS")))) {
					String status = String.valueOf(tagtemplateList.get(0).get("STATUS"));
					labelTemplate.setStatus(status);
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("SAMPLE_MAP")))) {
					String sampleMap = String.valueOf(tagtemplateList.get(0).get("SAMPLE_MAP"));
					labelTemplate.setSampleMap(sampleMap);
				}
				
				//String deptId = String.valueOf(tagtemplateList.get(0).get("DEPT_ID"));
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("MODEL_FILE")))) {
					String modelFile = String.valueOf(tagtemplateList.get(0).get("MODEL_FILE"));
					labelTemplate.setModelFile(modelFile);
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("SHARE_SIGN")))) {
					String shareSign = String.valueOf(tagtemplateList.get(0).get("SHARE_SIGN"));
					labelTemplate.setShareSign(shareSign);
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("PRINT_NUM")))) {
					Integer printNum = Integer.parseInt(String.valueOf(tagtemplateList.get(0).get("PRINT_NUM")));
					labelTemplate.setPrintNum(new BigDecimal(printNum));
				}
				//StringUtils.isNotBlank(obj)//判断值不为空时
				//StringUtils.isBlank(obj)//判断值为空时
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("SAMPLE_MAP_S")))) {
					String sampleMapS = String.valueOf(tagtemplateList.get(0).get("SAMPLE_MAP_S"));
					labelTemplate.setSampleMapS(sampleMapS);
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("MODEL_FILE_S")))) {
					String modelFileS = String.valueOf(tagtemplateList.get(0).get("MODEL_FILE_S"));
					labelTemplate.setModelFileS(modelFileS);
				}
			
				//Integer labelLength =  Integer.parseInt(String.valueOf(tagtemplateList.get(0).get("LABEL_LENGTH")));//实体类中是double
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_LENGTH")))) {
					Integer labelLength =  Double.valueOf(String.valueOf(tagtemplateList.get(0).get("LABEL_LENGTH"))).intValue();//实体类中是double
					labelTemplate.setLabelLength(new BigDecimal(labelLength));
				}
				//double型值不能为0
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_LENGTH")))) {
					Double labelLength =  Double.valueOf(String.valueOf(tagtemplateList.get(0).get("LABEL_LENGTH")));//实体类中是double
					labelTemplate.setLabelLength(new BigDecimal(labelLength));
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_WIDTH")))) {
					Double labelWidth = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("LABEL_WIDTH")));
					labelTemplate.setLabelWidth(new BigDecimal(labelWidth));
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("SIZE_UNIT")))) {
					String sizeUnit = String.valueOf(tagtemplateList.get(0).get("SIZE_UNIT"));
					labelTemplate.setSizeUnit(sizeUnit);

				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABELCSS")))) {
					String labelcss = String.valueOf(tagtemplateList.get(0).get("LABELCSS"));
					labelTemplate.setLabelcss(labelcss);
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("BOX_LABEL_FLAG")))) {
					String boxLabelFlag = String.valueOf(tagtemplateList.get(0).get("BOX_LABEL_FLAG"));
					labelTemplate.setBoxLabelFlag(boxLabelFlag);
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("ALLOW_REPRINT")))) {
					String allowReprint = String.valueOf(tagtemplateList.get(0).get("ALLOW_REPRINT"));
					labelTemplate.setAllowReprint(allowReprint);
				}
			
//				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("ALLOW_EDIT_COPIES")))) {
//					String allowEditCopies = String.valueOf(tagtemplateList.get(0).get("ALLOW_EDIT_COPIES"));
//					labelTemplate.setAllowEditCopies(allowEditCopies);
//				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_TYPE")))) {
					String labelType = String.valueOf(tagtemplateList.get(0).get("LABEL_TYPE"));
					labelTemplate.setLabelType(labelType);
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_MD5")))) {
					String labelMd5 = String.valueOf(tagtemplateList.get(0).get("LABEL_MD5"));
					labelTemplate.setLabelMd5(labelMd5);
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("IS_SYCN_FLAG")))) {
					String isSycnFlag = String.valueOf(tagtemplateList.get(0).get("IS_SYCN_FLAG"));
					labelTemplate.setSyncFlag(isSycnFlag);
				}
				
				//String syngTime = String.valueOf(tagtemplateList.get(0).get("SYNG_TIME"));//时间格式
				//优先获取页面上的数据
				if(StrKit.isNotBlank(dataMap.get("labelSort"))){
					String labelSort = StrKit.toString(dataMap.get("labelSort"));
					labelTemplate.setLabelSort(labelSort);
				}else if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_SORT")))) {
					String labelSort = String.valueOf(tagtemplateList.get(0).get("LABEL_SORT"));
					labelTemplate.setLabelSort(labelSort);
				}

				//优先获取页面上的数据
				if (StrKit.isNotBlank(dataMap.get("isDocFlag"))) {
					String isDocFlag = StrKit.toString(dataMap.get("isDocFlag"));
					labelTemplate.setDocFlag(isDocFlag);
				} else if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("IS_DOC_FLAG")))) {
					String isDocFlag = String.valueOf(tagtemplateList.get(0).get("IS_DOC_FLAG"));
					labelTemplate.setDocFlag(isDocFlag);
				}

				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_ROW")))) {
					Double labelRow = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("LABEL_ROW")));
					labelTemplate.setLabelRow(new BigDecimal(labelRow));
				}
			
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("LABEL_COL")))) {
					Double labelCol = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("LABEL_COL")));//double型值不能为0
					labelTemplate.setLabelCol(new BigDecimal(labelCol));
				}
				//Integer horizontalSpacing = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("HORIZONTAL_SPACING"))).intValue();
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("HORIZONTAL_SPACING")))) {
					Double horizontalSpacing = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("HORIZONTAL_SPACING")));
					labelTemplate.setHorizontalSpacing(new BigDecimal(horizontalSpacing));
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("VERTICAL_SPACING")))) {
					Double verticalSpacing = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("VERTICAL_SPACING")));
					labelTemplate.setVerticalSpacing(new BigDecimal(verticalSpacing));
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("L_LENGTH")))) {
					Double length = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("L_LENGTH")));
					labelTemplate.setLLength(new BigDecimal(length));
				}
				
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("L_WIDTH")))) {
					Double width = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("L_WIDTH")));
					labelTemplate.setLWidth(new BigDecimal(width));
				}
				if(!"null".equals(String.valueOf(tagtemplateList.get(0).get("RULERL_WIDTH")))) {
					Double rulerlWidth = Double.valueOf(String.valueOf(tagtemplateList.get(0).get("RULERL_WIDTH")));
					labelTemplate.setRulerlWidth(new BigDecimal(rulerlWidth));
				}
				//String scmId = String.valueOf(tagtemplateList.get(0).get("SCM_ID"));//跟复制模板ID一样
				//String labelVersion = String.valueOf(tagtemplateList.get(0).get("LABEL_VERSION"));
				//是否远峰标签 
				String isYuanfeng = DataUtils.getMapString(dataMap, "isYuanfeng");
				LOGGER.info("【远峰模板标签】：isYuanfeng："+isYuanfeng);

				//复制模板
				labelTemplate.setIsYuanfeng(isYuanfeng);
				labelTemplate.setId(tempId);
				labelTemplate.setDataAuth(dataAuth);
				labelTemplate.setCreateUser(userId);
				labelTemplate.setCreateTime(new Date());
				labelTemplate.setLabelName(labelName);
				labelTemplate.setScmId(copyId);//跟复制模板ID一样
				daoSupport.insert(labelTemplate);
				
				//保存模板数据源
				CoLabelDatasource labelDatasource = new CoLabelDatasource();
				labelDatasource.setId(IdKit.fastSimpleUUID());
				labelDatasource.setTemplateId(tempId);
				labelDatasource.setNumAlias(itemQty);
				labelDatasource.setCodeAlias(itemCode);
				labelDatasource.setCreateUser(userId);
				labelDatasource.setCreateTime(new Date());
				labelDatasource.setSqlText(sqlText);
				labelDatasource.setDataAuth(dataAuth);
				daoSupport.insert(labelDatasource);
				//模板数据项
				LabelDataItems labelDataItems = new LabelDataItems();
				labelDataItems.setDataAuth(dataAuth);
				labelDataItems.setCreateUser(userId);
				labelDataItems.setCreateTime(new Date());
				labelDataItems.setTemplateId(tempId);
				labelDataItems.setPictureFlag("N");
				//模板数据项配置信息表
				CoLabelDataconfigure dataconfigure = new CoLabelDataconfigure();
				dataconfigure.setDataAuth(dataAuth);
				dataconfigure.setCreateUser(userId);
				dataconfigure.setCreateTime(new Date());
				dataconfigure.setTemplateId(tempId);
				
				CoLabelMoresource labelMoreSource = new CoLabelMoresource();
				labelMoreSource.setDataAuth(dataAuth);
				labelMoreSource.setCreateUser(userId);
				labelMoreSource.setCreateTime(new Date());
				labelMoreSource.setTemplateId(tempId);
				
				String DataItemId;
				String itemsAlias;
				for (int i = 0; i < dataItem.size(); i++) {
					//模板数据项
					DataItemId = IdKit.fastSimpleUUID();
					itemsAlias="F"+(i+1);
					labelDataItems.setId(DataItemId);
					labelDataItems.setDataItemsName(DataUtils.getMapString(dataItem.get(i), "name"));
					labelDataItems.setDataItemsAlias(itemsAlias);
					labelDataItems.setSeq(new BigDecimal(i));
					labelDataItems.setAllowEdit("Y");
					labelDataItems.setAllowDisplay("Y");
					daoSupport.insert(labelDataItems);
					//模板数据项配置信息表
					dataconfigure.setItemAlias(itemsAlias);
					dataconfigure.setColumnName(DataUtils.getMapString(dataItem.get(i), "item"));
					dataconfigure.setListSourceFlag("N");
					dataconfigure.setId(IdKit.fastSimpleUUID());
					daoSupport.insert(dataconfigure);
					//是否存在数据源
					if (DataUtils.getMapString(dataItem.get(i), "sourceFlag").equals("Y")) {
						List<Map<String, Object>> itemInfo = (List<Map<String, Object>>) dataItem.get(i)
								.get("itemInfo");
						int columnAlia=1;
						for (int j = 0; j < itemInfo.size(); j++) {
							String columnAlias="F"+columnAlia;
							labelMoreSource.setId(IdKit.fastSimpleUUID());
							labelMoreSource.setItemAlias(itemsAlias);
							labelMoreSource.setColumnAlias(columnAlias);
							labelMoreSource.setColumnName(DataUtils.getMapString(itemInfo.get(j), "columnData"));
							labelMoreSource.setSqlText(
									DataUtils.getMapString(dataItem.get(i), "displayWay").replaceAll("<br />", "\r\n"));
							labelMoreSource.setSourceName(DataUtils.getMapString(itemInfo.get(j), "controlValue"));
							daoSupport.insert(labelMoreSource);
							columnAlia++;
						}
					}
					
				}
				
			}else {
				return DataUtils.fail("复制失败：模板名称不能重复！");
			}	
			transactionManager.commit(transactionStatus);
			return DataUtils.success("复制成功");
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("复制模板失败,失败原因为：" + e.getMessage());
		}
	}
}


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
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 新建模板
 * @Description 新建模板
 * @ClassName AddSysExportTaskProgressServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-5-11 yuqian 创建类
 */
public class AddSysExportTaskProgressServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	//TODO待优化
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			Map<String, Object> dataMap = DataUtils.getAddData(context);
			if(dataMap == null || dataMap.get("dataItems") == null) {
				return (T)Result.fail("必传参数为空");
			}
			String userId = context.getUserPrincipal().getUserId();
			String dataAuth = context.getUserPrincipal().getDataAuth();
			String tempId = IdKit.fastSimpleUUID();
			List<Map<String, Object>> addMapList = (List<Map<String, Object>>) dataMap.get("dataItems");
			//模板标签
			String labelName = DataUtils.getMapString(dataMap, "labelName");//模板名称
			String labelSort = DataUtils.getMapString(dataMap, "labelSort");//模板分类
			String isDocFlag = DataUtils.getMapString(dataMap, "isDocFlag");//模板分类
			//打印日志数据项
			String itemCode = DataUtils.getMapString(dataMap, "selItemCode");//物料料号
			String itemQty = DataUtils.getMapString(dataMap, "selItemNum");//物料数量
			String sqlText = DataUtils.getMapString(dataMap, "sql");
			Date date = new Date();
			//新建模板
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
			
	    	DaoSupport daoSupport = context.getDaoSupport();
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			BussTemplateDao bussTemplate = new BussTemplateDao();
			//模板名称唯一性校验
			boolean checkFalt = bussTemplate.checkLabelName(labelName,dataAuth);
			if (!checkFalt) {
				if (!Objects.isNull(transactionManager)) {
					transactionManager.rollback(transactionStatus);
				}
				return (T) Result.fail("模板名称重复");
			}
			
			daoSupport.insert(labelTemplate);
			//保存模板数据源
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
			//模板数据项
			LabelDataItems labelDataItems = new LabelDataItems();
			labelDataItems.setDataAuth(dataAuth);
			labelDataItems.setCreateUser(userId);
			labelDataItems.setCreateTime(date);
			labelDataItems.setTemplateId(tempId);
			labelDataItems.setPictureFlag("N");
			//模板数据项配置信息表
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
			
			if(addMapList != null && addMapList.size() > 0) {
				for(int i = 0;i < addMapList.size();i++) {
					Map<String, Object> map = addMapList.get(i);
					//数据项名称不能为空，必填
					if(map.get("name")==null ||"".equals( map.get("name").toString().trim())) {
						if (!Objects.isNull(transactionManager)) {
							transactionManager.rollback(transactionStatus);
						}
						return (T)Result.fail("数据项名称不能为空");
					}
				}
				
			}
			
			if(addMapList != null && addMapList.size() > 0) {
				for(int i = 0;i < addMapList.size();i++) {
					Map<String, Object> map = addMapList.get(i);
					//TODO 缺失是否启用字段，之后再确认 模板数据项
					DataItemId = IdKit.fastSimpleUUID();
					itemsAlias="F"+(i+1);
					labelDataItems.setId(DataItemId);
					labelDataItems.setDataItemsName(DataUtils.getMapString(map, "name"));
					labelDataItems.setDataItemsAlias(itemsAlias);
					labelDataItems.setSeq(new BigDecimal(i));
					labelDataItems.setAllowEdit("Y");
					labelDataItems.setAllowDisplay("Y");
					
					daoSupport.insert(labelDataItems);
					//模板数据项配置信息表
					labelDataConfigure.setItemAlias(itemsAlias);
					labelDataConfigure.setColumnName(DataUtils.getMapString(map, "item"));
					labelDataConfigure.setListSourceFlag("N");
					labelDataConfigure.setId(IdKit.fastSimpleUUID());

					String sourceFlag = DataUtils.getMapString(map, "sourceFlag");
					// 是否存在数据源
					if (StringUtils.isNotBlank(sourceFlag) && sourceFlag.trim().equals("Y") && 
							StringUtils.isNotBlank(isDocFlag) && isDocFlag.trim().equals("Y")) {
						labelDataConfigure.setListSourceFlag("Y");
						List<Map<String, Object>> itemInfoList = (List<Map<String, Object>>) map.get("itemInfo");
						int columnAlia=1;
						for (Map<String, Object> object : itemInfoList) {
							String columnAlias="F"+columnAlia;
							List<String> delId = (List<String>) object.get("delId");
							for (String object2 : delId) {
								bussTemplate.delMoreSourceById(object2.toString());
							}
							labelMoreSource.setItemAlias(itemsAlias);
							labelMoreSource.setColumnAlias(columnAlias);
							labelMoreSource.setColumnName(DataUtils.getMapString(object, "columnData"));
							labelMoreSource.setSqlText(DataUtils.getMapString(map, "displayWay"));
							labelMoreSource.setSourceName(DataUtils.getMapString(object, "controlValue"));
							labelMoreSource.setId(IdKit.fastSimpleUUID());
							daoSupport.insert(labelMoreSource);
							columnAlia++;
						}
					}
					daoSupport.insert(labelDataConfigure);
				}
			}
			
			transactionManager.commit(transactionStatus);
			return (T)Result.success("新建模板成功," + tempId);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("新建模板失败，失败原因为：" + e.getMessage());
		}
	}
}

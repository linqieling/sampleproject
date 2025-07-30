
package com.more.mes.base.label.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 删除 标签模版
 * @Description 删除 标签模版
 * @ClassName DelTemplateServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 * @Description 
 */
public class DelTemplateServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		Map<String, String> dataMap = DataUtils.getDataByWeb(context);
		String dataAuth = context.getUserPrincipal().getDataAuth();
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "id"))) {
				return (T)Result.fail("必传参数为空");
			}
			String delId = DataUtils.getString(dataMap, "id");
			BussTemplateDao bussTemplate = new BussTemplateDao();
			//判断是否已使用
			int checkNum = bussTemplate.checkLabelId(delId,null,null);
			if(checkNum != 0) {
				return (T)Result.fail("该模板已经使用，不能删除");
			}
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			if (StringUtils.isNotBlank(delId)) {
				Map<String, Object> temMap = bussTemplate.getTemplateInfo(delId, context);
				if (null != temMap && !temMap.isEmpty()) {
					if (StringUtils.isNotBlank(DataUtils.getMapString(temMap, "sample_map"))) {
//						CommonMethod.deleteFile(context.getRequest().getSession().getServletContext().getRealPath(temMap.get("sample_map") + ""));
						CommonMethod.deleteFile(context.getRequest().getServletContext().getRealPath(temMap.get("sample_map") + ""));
					}
				}

				List<Map<String, Object>> dataItemLs = bussTemplate.getdataItemsInfo(delId, dataAuth);
				if (null != dataItemLs && !dataItemLs.isEmpty()) {
					for (Map<String, Object> dataItemMap : dataItemLs) {
						if ("Y".equals(dataItemMap.get("picture_flag"))) {
							// 删除标签模板数据项图
							bussTemplate.deleteFilePhoto(delId);
//                	  CommonMethod.deleteFile(modelAction.getRequest().getSession().getServletContext().getRealPath(MCConstants.TEMPLATE_IMG_PATH + dataItemMap.get("PICTURE_PATH")));
							// 删除标签模板数据项图 新版删除方法

						}
					}
				}

				Integer num = bussTemplate.delMlDataItems(delId, dataAuth); 

				if (num != 1) {
//					return DataUtils.fail("删除失败");
					throw new Exception("删除失败");
				}
				transactionManager.commit(transactionStatus);
			}
		} catch (Exception e) {
			log.error(e);
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			return (T)Result.fail("删除失败=================" + e.getMessage());
		}
		return (T)Result.success("删除成功");
	}
}

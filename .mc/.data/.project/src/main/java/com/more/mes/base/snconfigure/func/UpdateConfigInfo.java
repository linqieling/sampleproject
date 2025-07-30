
package com.more.mes.base.snconfigure.func;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.barcodeconfigura.CoSnConfigure;
import com.more.buss.db.barcodeconfigura.CoSnConfigureDetail;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.BeanKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.mes.base.snconfigure.func.config.ConfigOperation;
import com.more.mes.base.snconfigure.func.dto.BarcodeConfigDetailDto;
import com.more.mes.base.snconfigure.func.dto.BarcodeConfigDto;

import net.bytebuddy.asm.Advice.This;

public class UpdateConfigInfo implements FuncService {
	private final Log log = LogFactory.getLog(This.class);

	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {

		HttpServletRequest request = context.getRequest();
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;

		try {
			String jsonStr = context.getRequestPostData(request);
			if (StringUtils.isBlank(jsonStr)) {
				return (T) Result.fail("条码配置信息参数不得为空");
			}
			BarcodeConfigDto barcodeConfigDto = JsonKit.fromJson(jsonStr, BarcodeConfigDto.class);
			String dataAuth = context.getUserPrincipal().getDataAuth();
			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
			if (Objects.isNull(userDetails)) {
				return (T) Result.fail("未获取到当前登录人信息");
			}
			// 参数校验,判空,去重等
			String id = barcodeConfigDto.getId();
			String configureCode = barcodeConfigDto.getConfigureCode();
			String configureName = barcodeConfigDto.getConfigureName();
			String configureType = barcodeConfigDto.getConfigureType();
			String defaultFlag = barcodeConfigDto.getIsDefault();
			String controlFlag = barcodeConfigDto.getControlFlag();
			if (StringUtils.isAnyBlank(id, configureCode, configureName, configureType)) {
				return (T) Result.fail("条码配置主信息参数存在空值");
			}
			List<BarcodeConfigDetailDto> configDetailList = barcodeConfigDto.getConfigDetailList();
			if (CollectionUtils.isEmpty(configDetailList)) {
				return (T) Result.fail("条码配置明细信息不得为空");
			}

			DaoSupport daoSupport = context.getDaoSupport();
			ConfigOperation configOperation = new ConfigOperation(daoSupport);
			// 输入的配置编码是否重复
			boolean validaConfigCodeRepeat = configOperation.validConfigCodeRepeat(id, configureCode, dataAuth);
			if (!validaConfigCodeRepeat) {
				return (T) Result.fail("配置编码存在重复");
			}
			// 输入的配置名称是否重复
			boolean validaConfigNameRepeat = configOperation.validConfigNameRepeat(id, configureName, dataAuth);
			if (!validaConfigNameRepeat) {
				return (T) Result.fail("配置名称存在重复");
			}
			// 该配置类型下是否已经存在默认配置了,如果有则不允许再次增加默认配置
			if (Objects.deepEquals("Y", defaultFlag)) {
				boolean validConfigDefaultByType = configOperation.validHasConfigDefaultByType(id, configureType, "Y",
						dataAuth);
				if (validConfigDefaultByType) {
					return (T) Result.fail("该类型下已存在默认的条码配置，请更换");
				}
			}
			
			// 判断是否唯一管控
			if (Objects.deepEquals("Y", controlFlag)) {

				//不存在流水号为false，存在为true
				boolean flag = true;
				
				// 判断是否有配置流水号
				for (int i = 0; i < configDetailList.size(); i++) {
					
					BarcodeConfigDetailDto configDetailDto = configDetailList.get(i);
					if (Objects.deepEquals("4", configDetailDto.getCodeSegment())) {
						flag = false;
						break;
					}
					
				}
				
				if (flag) {
					return (T) Result.fail("未配置流水号");
				}
				
			}

			// 保存条码参数配置主信息
			CoSnConfigure copyProperties = BeanKit.copyProperties(barcodeConfigDto, CoSnConfigure.class);
			copyProperties.setId(id);
			copyProperties.setEditTime(new Date());
			copyProperties.setEditUser(userDetails.getId());
			copyProperties.setDeptId(userDetails.getDeptId());
			copyProperties.setDataAuth(dataAuth);

			JdbcTransactionDefinition transactionDefinition = context.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = context.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			for (BarcodeConfigDetailDto item : configDetailList) {
				// 起始长度
				BigDecimal itemLen = item.getItemLen();
				// 最大默认长度
				BigDecimal maxItemLen = item.getMaxItemLen();
				if (item.getCodeSegment().equals("4")) {
					if (itemLen.compareTo(maxItemLen) == 1) {
						if (!Objects.isNull(transactionManager)) {
							transactionManager.rollback(transactionStatus);
						}
						return (T) Result.fail("该设置长度应大于默认长度");
					}
				}
			}
			// 删除原有的配置明细
			String delSql = "DELETE FROM T_CO_SN_CONFIGURE_DETAIL WHERE CONFIGURE_ID = ? AND DATA_AUTH = ?";
			daoSupport.executeSQL(delSql, new Object[] { id, dataAuth });
			// 保存条码参数配置明细信息
			for (BarcodeConfigDetailDto item : configDetailList) {
				// 最大默认长度
				BigDecimal maxItemLen = item.getMaxItemLen();
				String configDetailId = IdKit.fastSimpleUUID();
				CoSnConfigureDetail barcodeConfigDetail = BeanKit.copyProperties(item, CoSnConfigureDetail.class);
				barcodeConfigDetail.setId(configDetailId);
				barcodeConfigDetail.setConfigureId(id);
				barcodeConfigDetail.setCreateUser(userDetails.getId());
				barcodeConfigDetail.setCreateTime(new Date());
				barcodeConfigDetail.setMaxItemLen(maxItemLen);
				barcodeConfigDetail.setDeptId(userDetails.getDeptId());
				barcodeConfigDetail.setIsControl(controlFlag);
				barcodeConfigDetail.setDataAuth(dataAuth);
				daoSupport.insert(barcodeConfigDetail);
			}

			daoSupport.update(copyProperties);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			log.error("【修改条码配置信息】修改失败，失败原因：" + e.getMessage(), e);
			return (T) Result.fail("条码配置信息修改失败");
		}
		return (T) Result.success("修改成功");
	}
}

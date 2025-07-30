package com.more.mes.base.snconfigure.func;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

/**
 * @Title 条码生成配置新增
 * @Description 条码生成配置新增保存类
 * @ClassName SaveConfigureInfo
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-16 wzy 创建类
 */
public class SaveConfigureInfo implements FuncService {
	private Logger log = LoggerFactory.getLogger(This.class);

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
			String configureCode = barcodeConfigDto.getConfigureCode();
			String configureName = barcodeConfigDto.getConfigureName();
			String configureType = barcodeConfigDto.getConfigureType();
			String defaultFlag = barcodeConfigDto.getIsDefault();
			String controlFlag = barcodeConfigDto.getControlFlag();

			if (StringUtils.isAnyBlank(configureCode, configureName, configureType)) {
				return (T) Result.fail("条码配置主信息参数存在空值");
			}
			List<BarcodeConfigDetailDto> configDetailList = barcodeConfigDto.getConfigDetailList();
			if (CollectionUtils.isEmpty(configDetailList)) {
				return (T) Result.fail("条码配置明细信息不得为空");
			}

			DaoSupport daoSupport = context.getDaoSupport();
			ConfigOperation configOperation = new ConfigOperation(daoSupport);
			// 输入的配置编码是否重复
			boolean validaConfigCodeRepeat = configOperation.validConfigCodeRepeat(configureCode, dataAuth);
			if (!validaConfigCodeRepeat) {
				return (T) Result.fail("配置编码存在重复");
			}
			// 输入的配置名称是否重复
			boolean validaConfigNameRepeat = configOperation.validConfigNameRepeat(configureName, dataAuth);
			if (!validaConfigNameRepeat) {
				return (T) Result.fail("配置名称存在重复");
			}
			// 该配置类型下是否已经存在默认配置了,如果有则不允许再次增加默认配置
			if (Objects.deepEquals("Y", defaultFlag)) {
				boolean validConfigDefaultByType = configOperation.validHasConfigDefaultByType(configureType, "Y",
						dataAuth);
				if (validConfigDefaultByType) {
					return (T) Result.fail("该类型下已存在默认的条码配置，请更换");
				}
			}

			// 判断是否唯一管控
			if (Objects.deepEquals("Y", controlFlag)) {

				// 不存在流水号为false，存在为true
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
			String configId = IdKit.fastSimpleUUID();
			CoSnConfigure copyProperties = BeanKit.copyProperties(barcodeConfigDto, CoSnConfigure.class);
			copyProperties.setId(configId);
			copyProperties.setCreateTime(new Date());
			copyProperties.setCreateUser(userDetails.getId());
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

			// 保存条码参数配置明细信息
			for (BarcodeConfigDetailDto item : configDetailList) {
				// 最大默认长度
				BigDecimal maxItemLen = item.getMaxItemLen();
				String configDetailId = IdKit.fastSimpleUUID();
				CoSnConfigureDetail barcodeConfigDetail = BeanKit.copyProperties(item, CoSnConfigureDetail.class);
				barcodeConfigDetail.setId(configDetailId);
				barcodeConfigDetail.setConfigureId(configId);
				barcodeConfigDetail.setCreateUser(userDetails.getId());
				barcodeConfigDetail.setCreateTime(new Date());
				barcodeConfigDetail.setDeptId(userDetails.getDeptId());
				barcodeConfigDetail.setMaxItemLen(maxItemLen);
				barcodeConfigDetail.setDataAuth(dataAuth);
				barcodeConfigDetail.setIsControl(controlFlag);

				daoSupport.insert(barcodeConfigDetail);
			}
			daoSupport.insert(copyProperties);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			log.error("【保存条码配置信息】保存失败，失败原因：" + e.getMessage(), e);
			return (T) Result.fail("条码配置信息保存失败" + e.getMessage());
		}
		return (T) Result.success("保存成功");
	}

}


package com.more.mes.base.barcodeconfig.rule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.buss.db.barcodeconfigura.CoBarcodeExplain;
import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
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
import com.more.mes.base.barcodeconfig.dto.BarCodeExplainDto;
import com.more.mes.base.barcodeconfig.dto.BarCodeRuleDto;
import com.more.mes.util.db.PostOraDbOperationUtil;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 条码管理--条码规则数据操作类
 * @Description 条码规则数据操作类
 * @ClassName RuleOperation
 * @Author luoqinghan
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-3-23 luoqinghan 创建类
 */
public class UpdateBarcodeRuleCopy918204 implements FuncService
{


    	private final Log log = LogFactory.getLog(This.class);

    	@Override
    	public <T> T exeFunc(ModelRequestContext context) {
    		HttpServletRequest request = context.getRequest();
    		JdbcTransactionManager transactionManager = null;
    		JdbcTransactionStatus transactionStatus = null;

    		try {
    			String jsonStr = context.getRequestPostData(request);
    			if (StringUtils.isBlank(jsonStr)) {
    				return (T) Result.fail("条码校验规则配置信息不得为空");
    			}
    			BarCodeRuleDto barCodeRuleDto = JsonKit.fromJson(jsonStr, BarCodeRuleDto.class);
    			List<BarCodeExplainDto> barCodeExplainList = barCodeRuleDto.getBarCodeExplainList();

    			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
    			String dataAuth = context.getUserPrincipal().getDataAuth();
    			if (Objects.isNull(userDetails)) {
    				return (T) Result.fail("未获取到当前登录人信息");
    			}

    			String deptId = userDetails.getDeptId();
    			String userId = userDetails.getId();

    			String id = barCodeRuleDto.getId();
    			String ruleName = barCodeRuleDto.getRuleName();
    			String analyticType = barCodeRuleDto.getAnalyticType();
    			String validFlag = barCodeRuleDto.getValidFlag();
    			String defaultFlag = barCodeRuleDto.getIsDefault();
    			String barcodeType = barCodeRuleDto.getBarcodeType();
    			String separator = barCodeRuleDto.getSeparator();
    			BigDecimal barcodeLength = barCodeRuleDto.getBarcodeLength(); 

    			if (StringUtils.isBlank(id)) {
    				return (T) Result.fail("未指定需要修改的校验规则");
    			}

    			if (StringUtils.isBlank(ruleName)) {
    				return (T) Result.fail("校验规则名称不得为空");
    			}
    			if (StringUtils.isBlank(barcodeType)) {
    				return (T) Result.fail("编码类型不得为空");
    			}

    			if (StringUtils.isBlank(analyticType)) {
    				return (T) Result.fail("请指定校验规则的解析类型");
    			}
    			List<String> asList = Arrays.asList("1", "2", "0");
    			if (!asList.contains(analyticType)) {
    				return (T) Result.fail("校验规则的解析类型无效，请重新指定");
    			}
    			if (!Objects.deepEquals("2", analyticType) && CollectionUtils.isEmpty(barCodeExplainList)) {
    				return (T) Result.fail("条码固定内容校验信息不得为空");
    			}

    			DaoSupport daoSupport = context.getDaoSupport();
    			RuleOperation ruleOperation = new RuleOperation(daoSupport);
    			// 检查规则名称是否重复
    			boolean validRuleNameRepet = ruleOperation.validRuleNameRepet(ruleName, id, dataAuth);
    			if (validRuleNameRepet) {
    				return (T) Result.fail("规则名称已经存在");
    			}

    			// 检查条码类型下是否已有默认配置
    			if (Objects.deepEquals("Y", defaultFlag)) {
    				boolean validBarcodeTypeHasDefaultRule = ruleOperation.validBarCodeTypeHasDefaultRule(barcodeType,
    						dataAuth, id);
    				if (validBarcodeTypeHasDefaultRule) {
    					return (T) Result.fail("该条码类型下已经存在默认标识");
    				}
    			}

    			// 获得即将要修改的规则原信息
    			CoBarcodeRule barCodeRule = ruleOperation.getBarcodeRuleByRuleId(id);
    			if (Objects.isNull(barCodeRule)) {
    				return (T) Result.fail("当前需要修改的条码校验信息不存在，修改失败");
    			}
    			// 开始插入条码校验规则主信息
    			barCodeRule.setId(id);
    			barCodeRule.setEditTime(new Date());
    			barCodeRule.setEditUser(userId);
    			barCodeRule.setDataAuth(dataAuth);
    			barCodeRule.setDeptId(deptId);
    			barCodeRule.setRuleName(ruleName);
    			barCodeRule.setAnalyticType(analyticType);
    			barCodeRule.setIsValid(validFlag);
    			barCodeRule.setIsDefault(defaultFlag);
    			barCodeRule.setSeparator(separator);
    			barCodeRule.setBarcodeType(barcodeType);
    			barCodeRule.setSeparator(separator);
    			barCodeRule.setBarcodeLength(barcodeLength);
    			barCodeRule.setCheckChar(barCodeRuleDto.getCheckChar());
    			barCodeRule.setStartPos(barCodeRuleDto.getStartPos());
    			barCodeRule.setMemo(barCodeRuleDto.getMemo());

    			// 开始插入条码校验规则固定内容解析信息 0：通配符 1:数据库 2：固定值
    			// 固定值没有内容解析信息只有 通配符和数据库才有
    			int colNum = 1;
    			List<CoBarcodeExplain> insertBarCodeExplains = new ArrayList<CoBarcodeExplain	>();
    			if (!Objects.deepEquals("2", analyticType)) {
    				for (BarCodeExplainDto item : barCodeExplainList) {
    					String tip = "";

    					String dataSource = item.getDataSource();
    					String methodName = item.getMethodName();

    					if (Objects.deepEquals("1", analyticType)) {
    						// 解析类型为数据库时的数据源列
    						String columnName = item.getColumnName();
    						if (StringUtils.isBlank(columnName)) {
    							tip = "第%s行对应列名数据请填写完整";
    							return (T) Result.fail(String.format(tip, colNum));
    						}
    						String filterColumn = item.getFilterColumn();
    						if (StringUtils.isBlank(filterColumn)) {
    							tip = "第%s行对应过滤字段请填写完整";
    							return (T) Result.fail(String.format(tip, colNum));
    						}
    						// 校验解析模式是数据库模式下填写的数据源是否有效,这里先默认使用n2Machine库
    						String dataBaseName = "n2Machine";
    						boolean tableExist = PostOraDbOperationUtil.tableExistInDataBase(dataSource, dataBaseName,
    								daoSupport);
    						if (!tableExist) {
    							tip = "第%s行对应行数据源对象不存在，请重新填写";
    							return (T) Result.fail(String.format(tip, colNum));
    						}
    						// 校验填写的列名字段、过滤字段是否有效
    						boolean clomnNameExist = PostOraDbOperationUtil.clomnNameExistInTable(columnName, dataSource,
    								dataBaseName, daoSupport);
    						if (!clomnNameExist) {
    							tip = "第%s行对应列名字段不存在，请重新填写";
    							return (T) Result.fail(String.format(tip, colNum));
    						}
    						boolean filterColumnExist = PostOraDbOperationUtil.clomnNameExistInTable(filterColumn,
    								dataSource, dataBaseName, daoSupport);
    						if (!filterColumnExist) {
    							tip = "第%s行对应过滤字段不存在，请重新填写";
    							return (T) Result.fail(String.format(tip, colNum));
    						}
    					} else {
    						// 处理解析类型为通配符的信息
    						if (StringUtils.isBlank(separator)) {
    							return (T) Result.fail("通配符解析类型未指定分隔符");
    						}
    					}

    					String explainId = IdKit.fastSimpleUUID();
    					CoBarcodeExplain barCodeExplain = BeanKit.copyProperties(item, CoBarcodeExplain.class);
    					barCodeExplain.setId(explainId);
    					barCodeExplain.setRuleId(id);
    					barCodeExplain.setCreateTime(new Date());
    					barCodeExplain.setCreateUser(userId);
    					barCodeExplain.setDataAuth(dataAuth);
    					barCodeExplain.setDeptId(deptId);
    					insertBarCodeExplains.add(barCodeExplain);
    				}
    			} else if (Objects.deepEquals("2", analyticType)) {
    				if (Objects.isNull(barcodeLength)) {
    					return (T) Result.fail("固定值解析类型未指定编码长度");
    				}
    			}

    			JdbcTransactionDefinition transactionDefinition = context.getTransactionSupport()
    					.getTransactionDefinition();
			// transactionDefinition.setIsolationLevel(IsolationLevel.SERIALIZABLE);
    			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
    			transactionManager = context.getTransactionSupport().getTransactionManager();
    			transactionStatus = transactionManager.getTransaction(transactionDefinition);
    			// 修改主校验规则信息
			daoSupport.update(barCodeRule, false);
    			// 删除条码校验规则明细信息
    			boolean deleteBarCodeExplainByRuleId = ruleOperation.deleteBarCodeExplainByRuleId(id);
    			if (!deleteBarCodeExplainByRuleId) {
    				throw new Exception("条码规则明细信息删除失败");
    			}
    			// 插入校验规则明细信息
    			if (!CollectionUtils.isEmpty(insertBarCodeExplains)) {
    				for (CoBarcodeExplain item : insertBarCodeExplains) {
    					// 插入校验规则明细信息
    					daoSupport.insert(item);
    				}
    			}
    			transactionManager.commit(transactionStatus);
    		} catch (Throwable e) {
    			if (!Objects.isNull(transactionManager)) {
    				transactionManager.rollback(transactionStatus);
    			}
    			log.error("【修改条码校验规则配置信息】修改失败，失败原因：" + e.getMessage(), e);
    			return (T) Result.fail("修改失败，失败原因：" + e.getMessage());
    		}
    		return (T) Result.success("修改成功");
    	}
	}


package com.more.mes.base.barcodeconfig.rule;

import java.sql.Types;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.barcodeconfig.vo.BarCodeExplainVo;
import com.more.mes.base.barcodeconfig.vo.BarCodeRuleVo;
import com.more.mes.common.production.scansn.ScanSnResult;
import com.more.mes.common.utils.exception.N2MachineException;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.mes.common.utils.tools.enums.WipBussEnumsContains.OrderResultEnum;
import com.more.mes.common.utils.tools.enums.WipBussEnumsContains.ProductWorkTypeEnum;
import com.more.mes.util.log.BussLogger;

/**
 * @Title 条码管理--条码规则数据操作类
 * @Description 条码规则数据操作类
 * @ClassName RuleOperation
 * @Author luoqinghan
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-9-18 luoqinghan 创建类
 */
public class RuleOperation {

	private DaoSupport daoSupport;

	private static final String DEFAULTLANG = "zh_CN";

	public RuleOperation(DaoSupport daoSupport) {
		super();
		this.daoSupport = daoSupport;
	}

	/**
	 * 校验规则名称是否重复
	 *
	 * @param ruleName 规则名称
	 * @return true: 存在 false: 不存在
	 */
	public boolean validRuleNameRepet(String ruleName, String dataAuth) {
		String sql = "SELECT count(1) FROM T_CO_BARCODE_RULE  WHERE RULE_NAME = ? AND DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { ruleName, dataAuth });
		return queryForInt > 0;
	}

	/**
	 * 校验规则指定的条码类型下是否已经存在默认规则
	 *
	 * @param barCodeType 条码规则（编码规则）
	 * @param dataAuth    组织机构
	 * @param excludId    需要排除不查询的ID
	 * @return true: 已存在默认规则 false: 不存在默认规则
	 */
	public boolean validBarCodeTypeHasDefaultRule(String barCodeType, String dataAuth, String excludId) {
		String sql = "SELECT count(1) FROM T_CO_BARCODE_RULE  WHERE BARCODE_TYPE = ? AND DATA_AUTH = ? AND IS_DEFAULT = 'Y' ";
		int queryForInt = 0;
		if (StringUtils.isNotBlank(excludId)) {
			sql += "AND ID != ?";
			queryForInt = daoSupport.queryForInt(sql, new Object[] { barCodeType, dataAuth, excludId });
		} else {
			queryForInt = daoSupport.queryForInt(sql, new Object[] { barCodeType, dataAuth });
		}

		return queryForInt > 0;
	}

	/**
	 * 校验规则名称是否重复
	 *
	 * @param ruleName  规则名称
	 * @param excludeId 排除ID
	 * @returntrue: 存在 false: 不存在
	 */
	public boolean validRuleNameRepet(String ruleName, String excludeId, String dataAuth) {
		String sql = "SELECT count(1) FROM T_CO_BARCODE_RULE  WHERE RULE_NAME = ? AND ID != ? AND DATA_AUTH = ? ";
		int queryForInt = daoSupport.queryForInt(sql, new Object[] { ruleName, excludeId, dataAuth });
		return queryForInt > 0;
	}

	/**
	 * 根据规则ID获得规则信息
	 * 
	 * @param ruleId
	 * @return
	 */
	public CoBarcodeRule getBarcodeRuleByRuleId(String ruleId) {
		String sql = "SELECT * FROM T_CO_BARCODE_RULE T WHERE T.ID = ? ";
		CoBarcodeRule queryForBean = daoSupport.queryForBean(sql, new Object[] { ruleId }, CoBarcodeRule.class);
		return queryForBean;
	}

	/**
	 * 删除指定条码规则下校验明细信息
	 *
	 * @param ruleId 条码规则ID
	 * @return
	 */
	public boolean deleteBarCodeExplainByRuleId(String ruleId) {
		String sql = "DELETE FROM T_CO_BARCODE_EXPLAIN WHERE RULE_ID = ?";
		int executeSQL = daoSupport.executeSQL(sql, new Object[] { ruleId });
		return true;
	}

	/**
	 * 通过ID获得条码校验规则明细信息
	 *
	 * @param id
	 * @param dataAuth
	 * @return
	 */
	public BarCodeRuleVo getBarCodeRuleDetailById(String id, String dataAuth) {
		String sql = "SELECT T.* FROM T_CO_BARCODE_RULE T WHERE T.ID = ? ";
		BarCodeRuleVo barCodeRuleVo = daoSupport.queryForBean(sql, new Object[] { id }, BarCodeRuleVo.class);
		if (Objects.isNull(barCodeRuleVo)) {
			return null;
		}
		// 获取明细信息
		sql = "SELECT T.* FROM T_CO_BARCODE_EXPLAIN T WHERE T.RULE_ID = ? ORDER BY COLUMN_CONTENT ";
		List<BarCodeExplainVo> barCodeExplainVos = daoSupport.queryForBeanList(sql, new Object[] { id },
				BarCodeExplainVo.class);
		if (CollectionUtils.isEmpty(barCodeExplainVos)) {
			barCodeExplainVos = Collections.emptyList();
		}
		barCodeRuleVo.setBarCodeExplainList(barCodeExplainVos);
		return barCodeRuleVo;
	}

	/**
	 * @Description: 获取某种类型默认条码贵州
	 * @Param: type 类型
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2020-9-3 wzy 创建方法
	 */
	public static List<Map<String, Object>> getBarCodeId(String type, String dataAuth) {
		String ruleSql = "SELECT T.ID " + " FROM T_CO_BARCODE_RULE T " + "  WHERE T.BARCODE_TYPE = ? "
				+ "  AND T.IS_DEFAULT = 'Y' " + "  AND T.DATA_AUTH = ?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(ruleSql,
				new Object[] { type, dataAuth });
		return list;
	}
	
	
	/**
	 * 校验条码规则
	 * 
	 * @param sn            条码
	 * @param barcodeRuleId 条码校验规则ID
	 * @param dataAuth      组织机构
	 * @return
	 */
	public ScanSnResult checkBarcode(String sn, String barcodeRuleId, UserDetail userInfo, String dataAuth) {
		String dataSource = "p_c_check_sn_rule";
		int[] outMap = new int[] { Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,
				Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,
				Types.VARCHAR };
		Object[] paramArray = new Object[] { dataAuth, sn, barcodeRuleId, DEFAULTLANG };

		long startTime = System.currentTimeMillis();
		Object[] executeProcedure = null;

		ProductWorkTypeEnum realProductWork = ProductWorkTypeEnum.SN_CHECK;
		String productWorkValue = realProductWork.getValue();

		String paramStr;
		try {
			paramStr = JsonKit.toJson(paramArray);
		} catch (JsonProcessingException e1) {
			throw new N2MachineException("校验条码时,参数格式错误");
		}
		String resultStr = "";
		String res = "";
		String validResult = "";
		try {
			executeProcedure = daoSupport.executeProcedure(dataSource, paramArray, outMap);
			if (outMap.length != executeProcedure.length) {
				throw new Exception("校验条码时调用存储过程返回值个数与实际需要个数不符");
			}
			resultStr = JsonKit.toJson(executeProcedure);
			res = Objects.isNull(executeProcedure[12]) ? "" : executeProcedure[12].toString();
			validResult = DataUtils.validOrderResultString(res);
		} catch (Exception e) {
			BussLogger.projectError(this.getClass(), "【%s指令调用】SN:%s指令操作执行异常，调用存储过程返回异常信息：%s", e, e.getMessage(), productWorkValue, sn);
			throw new N2MachineException("条码校验异常，异常原因：" + e.getMessage());
		} finally {
			// 生成调用日志记录
			BussLogger.projectInfo(this.getClass(), "【%s指令调用】SN:%s指令操作执行结束，调用存储过程返回信息：" + resultStr, productWorkValue, sn);
//			long endTime = System.currentTimeMillis();
//			WipOperationLogOperation logOperation = new WipOperationLogOperation();
//			BigDecimal runTime = BigDecimal.valueOf(endTime - startTime);
//			WipOperationLog wipOperationLog = logOperation.initWipOperationLog(userInfo, dataAuth, "", paramStr,
//					dataSource, BigDecimal.ONE, sn, validResult, resultStr, "", "", runTime, realProductWork);
//			logOperation.recodeWipOperationLog(wipOperationLog);
		}

		ScanSnResult scanSnResult = null;

		// 根据结果组装扫码返回参数
		if (Objects.deepEquals(validResult, OrderResultEnum.OK.getCode())) {
			scanSnResult = ScanSnResult.success(res);
		} else {
			scanSnResult = ScanSnResult.fail(res);
		}

		return scanSnResult;
	}

}
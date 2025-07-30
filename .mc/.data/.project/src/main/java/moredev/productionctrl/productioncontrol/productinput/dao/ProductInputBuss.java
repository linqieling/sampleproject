package moredev.productionctrl.productioncontrol.productinput.dao;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.cache.ValueWrapper;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.utils.foundation.CommonMethod;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.datacenter.production.model.entity.WipKeypInfoLog;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectSn;
import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;

/**
 * 
 * @ClassName: ProductInputBuss
 * @Description:产品投入业务类
 * @author wangxiang
 * @date 2023-04-03 19:35:57
 */
public class ProductInputBuss {
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	private static final Logger LOGGER = LoggerFactory.getLogger(ProductInputBuss.class);

	/**
	 * 
	 * @MethodName: queryTechItem
	 * @Description: 获取关键物料信息
	 * @author wangxiang
	 * @param modelCodeId
	 * @param groupId
	 * @return CoTechItem
	 * @date 2023-04-03 19:42:58
	 */
	public static CoTechItem queryTechItem(String modelCodeId, String groupId) {
		String sql = " SELECT * FROM T_CO_TECH_ITEM WHERE  MODEL_CODE_ID =? AND GROUP_ID = ? ";
		return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { modelCodeId, groupId }, CoTechItem.class);
	}

	/**
	 * 
	 * @MethodName: queryTechItemSubList
	 * @Description: 关键组件管控明细
	 * @author wangxiang
	 * @param groupId
	 * @param moNumber
	 * @param dataAuth
	 * @return List<CoTechItemSub>
	 * @date 2023-05-08 15:25:15
	 */
	public static List<CoTechItemSub> queryTechItemSubList(String groupId, String moNumber, String dataAuth) {
		String sql = " SELECT T1.* FROM T_CO_TECH_ITEM T  " + " LEFT JOIN T_CO_TECH_ITEM_SUB T1   ON T1.TI_ID = T.ID "
				+ " LEFT JOIN T_CO_TECH_ITEM_RULE T4   ON T1.ITEM_CODE_ID = T4.ITEM_CODE_ID "
				+ " LEFT JOIN T_PM_MO_BASE T2  ON T.MODEL_CODE_ID = T2.MODEL_CODE_ID   AND T.PRODUCT_STEP = T2.PRODUCT_STEP  AND T.DATA_AUTH = T2.DATA_AUTH"
				+ " LEFT JOIN T_CO_BOM T3  ON T2.MODEL_CODE_ID = T3.ID "
				+ " WHERE T.GROUP_ID = ?   AND T2.MO_NUMBER = ? AND T.DATA_AUTH = ?   AND T4.IS_ENABLED = 'Y' ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] { groupId, moNumber, dataAuth },
				CoTechItemSub.class);
	}

	/**
	 * 
	 * @MethodName: queryTechItemSub
	 * @Description: 关键组件管控物料
	 * @author wangxiang
	 * @param groupId
	 * @param moNumber
	 * @param dataAuth
	 * @return List<CoTechItemSub>
	 * @date 2023-05-08 15:25:15
	 */
	public static CoTechItemSub queryTechItemSub(String groupId, String moNumber, String dataAuth, String itemCodeId) {
		String sql = " SELECT T1.* FROM T_CO_TECH_ITEM T  " + " LEFT JOIN T_CO_TECH_ITEM_SUB T1   ON T1.TI_ID = T.ID "
				+ " LEFT JOIN T_CO_TECH_ITEM_RULE T4   ON T1.ITEM_CODE_ID = T4.ITEM_CODE_ID "
				+ " LEFT JOIN T_PM_MO_BASE T2  ON T.MODEL_CODE_ID = T2.MODEL_CODE_ID   AND T.PRODUCT_STEP = T2.PRODUCT_STEP  AND T.DATA_AUTH = T2.DATA_AUTH"
				+ " LEFT JOIN T_CO_BOM T3  ON T2.MODEL_CODE_ID = T3.ID "
				+ " WHERE T.GROUP_ID = ?   AND T2.MO_NUMBER = ? AND T.DATA_AUTH = ?   AND T4.IS_ENABLED = 'Y' and t1.ITEM_CODE_ID = ?  ";
		return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { groupId, moNumber, dataAuth, itemCodeId },
				CoTechItemSub.class);
	}

	/**
	 * 
	 * @MethodName: queryTechItemRuleList
	 * @Description: 获取关键管控物料，条码规则
	 * @author wangxiang
	 * @param groupId
	 * @param moNumber
	 * @param dataAuth
	 * @return List<CoTechItemRule>
	 * @date 2023-05-09 15:01:01
	 */
	public static List<CoTechItemRule> queryTechItemRuleList(String groupId, String moNumber, String dataAuth,
			String assySeq) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT T4.*");
		sql.append("  FROM T_CO_TECH_ITEM T");
		sql.append("  LEFT JOIN T_CO_TECH_ITEM_SUB T1");
		sql.append("    ON T1.TI_ID = T.ID");
		sql.append("  LEFT JOIN T_CO_TECH_ITEM_RULE T4");
		sql.append("    ON T1.ITEM_CODE_ID = T4.ITEM_CODE_ID");
		sql.append("  LEFT JOIN T_PM_MO_BASE T2");
		sql.append("    ON T.MODEL_CODE_ID = T2.MODEL_CODE_ID");
		sql.append("   AND T.PRODUCT_STEP = T2.PRODUCT_STEP");
		sql.append("   AND T.DATA_AUTH = T2.DATA_AUTH");
		sql.append("  LEFT JOIN T_CO_BOM T3");
		sql.append("    ON T2.MODEL_CODE_ID = T3.ID");
		sql.append(" WHERE T.GROUP_ID = ?");
		sql.append("   AND T2.MO_NUMBER = ?");
		sql.append("   AND T.DATA_AUTH = ?");
		sql.append("   AND T4.IS_ENABLED = 'Y'");
		if (StrKit.isNotBlank(assySeq)) {
			sql.append(" AND T1.ASSY_SEQ = " + assySeq);
		}
		sql.append(" ORDER BY T1.ASSY_SEQ");
		return ServiceFacade.getDaoSupport().queryForBeanList(sql.toString(),
				new Object[] { groupId, moNumber, dataAuth }, CoTechItemRule.class);
	}

	/**
	 * 
	 * @MethodName: countKeypByModelAndProSn
	 * @Description: 统计产品SN的物料组装次数
	 * @author wangxiang
	 * @param scanSn
	 * @param itemCodeId
	 * @return int
	 * @date 2023-04-03 19:57:33
	 */
	public static int countKeypByModelAndProSn(String scanSn, String itemCodeId, String gourpId, String dataAuth) {
		String sql = " SELECT SUM(KEYP_QTY)  FROM T_WIP_KEYP_INFO WHERE PRO_SN = ? AND ITEM_CODE_ID = ? AND GROUP_ID = ? AND DATA_AUTH = ?  AND  IS_VALID ='Y' ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { scanSn, itemCodeId, gourpId, dataAuth });
	}

	/**
	 * 
	 * @MethodName: getKeypListForProSn
	 * @Description: 根据产品获取对应的组装件列表
	 * @author wangxiang
	 * @param moNumberId
	 * @param modelCodeId
	 * @param groupId
	 * @param scanSn
	 * @return List<WipKeypInfoVo>
	 * @date 2023-04-06 10:03:02
	 */
	public static List<WipKeypInfo> getKeypListForProSn(String moNumberId, String modelCodeId, String groupId,
			String scanSn) {
		String sql = "  SELECT T.*  FROM T_WIP_KEYP_INFO T  "
				+ " WHERE T.PRO_SN = ? AND T.MO_NUMBER_ID = ? AND T.MODEL_CODE_ID = ?  AND T.GROUP_ID = ? ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql,
				new Object[] { scanSn, moNumberId, modelCodeId, groupId }, WipKeypInfo.class);
	}

	/**
	 * 
	 * @MethodName: countKeypByProSn
	 * @Description: 组件数量统计
	 * @author wangxiang
	 * @param keypSn
	 * @return int
	 * @date 2023-04-06 16:39:46
	 */
	public static int countKeypByProSn(String keypSn) {
		String sql = " SELECT SUM(KEYP_QTY) FROM  T_WIP_KEYP_INFO  WHERE IS_VALID ='Y' AND  KEYP_SN = ? ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { keypSn });
	}

	/**
	 * 
	 * @MethodName: countKeypByProSn
	 * @Description: 组件状态
	 * @author wangxiang
	 * @param keypSn
	 * @return int
	 * @date 2023-08-18 16:39:46
	 */
	public static int countCheckStatusByProSn(String keypSn) {
		String sql = " SELECT COUNT(1) FROM  T_WIP_KEYP_INFO  WHERE STATUS ='5' AND  KEYP_SN = ? ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { keypSn });
	}

	/**
	 * 
	 * @MethodName: replaceKeypSn
	 * @Description: 替换某条记录的组件SN
	 * @author wangxiang
	 * @param keypId
	 * @param newKeypSn void
	 * @date 2023-04-06 19:24:16
	 */
	public static void replaceKeypSn(String keypId, String newKeypSn) {
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		WipKeypInfo keypInfo = ServiceFacade.getDaoSupport().find(keypId, WipKeypInfo.class);
		// 新组件SN校验
		Map checkRes = checkKeypSn(newKeypSn, keypInfo.getDataAuth(), keypInfo.getMoNumber(), locale,
				keypInfo.getMoNumberId(), keypInfo.getModelCodeId(), keypInfo.getGroupId(), keypInfo.getProSn(),
				keypInfo.getWorkstationId());
		if (!"OK".equals(checkRes.get("res").toString())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), StrKit.toString(checkRes.get("msg")));
		}
		String itemCodeId = StrKit.toString(checkRes.get("itemCodeId"));
		BigDecimal itemQty = null == checkRes.get("itemQty") ? new BigDecimal(1)
				: new BigDecimal(checkRes.get("itemQty").toString());
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		if (!itemCodeId.equals(keypInfo.getItemCodeId())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("替换组件物料须与原组件一致", "default_module"));
		}
		if (itemQty.compareTo(keypInfo.getKeypQty()) != 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("替换组件物料数量须与原组件一致", "default_module"));
		}
		int count = ProductInputBuss.countTrackingByProSn(newKeypSn, keypInfo.getDataAuth());
		String itemSource = "1";// 1-采购；2-自制
		if (count > 0) {
			itemSource = "2";
		}
		// 获取料号信息
		// CoItemExtend coItemExtend = getCoItemExtendInfo(itemCodeId);
		String uuid = IdKit.fastSimpleUUID();
		// 原组件标记失效
		keypInfo.setIsValid("N");
		keypInfo.setStatus("4");
		keypInfo.setReplaceId(uuid);
		ServiceFacade.getDaoSupport().update(keypInfo);
		ProductInputBuss.insertLog(keypInfo, "2");// 替换
		// 新增组件记录
		keypInfo.setId(uuid);
		keypInfo.setCreateTime(DateKit.currentTime());
		keypInfo.setCreateUser(userPrincipal.getUserId());
		keypInfo.setIsValid("Y");
		keypInfo.setStatus("1");
		keypInfo.setKeypSn(newKeypSn);
		keypInfo.setItemCodeId(itemCodeId);
		keypInfo.setItemSource(itemSource);
		keypInfo.setItemType("4");
		keypInfo.setReplaceId(null);
		keypInfo.setKeypQty(itemQty);
		ServiceFacade.getDaoSupport().insert(keypInfo);
		ProductInputBuss.insertLog(keypInfo, "1");// 新增
	}

	private static Map replaceCheckKeypSn(String newKeypSn, String dataAuth, String moNumber, String locale,
			String moNumberId, String modelCodeId, String groupId, String proSn, String workstationId) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * 
	 * @MethodName: insertLog
	 * @Description: 记录组件履历
	 * @author wangxiang
	 * @param keyp
	 * @param operationType 操作类型
	 * @date 2023-04-07 14:48:22
	 */
	public static void insertLog(WipKeypInfo keyp, String operationType) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		WipKeypInfoLog log = new WipKeypInfoLog();
		log.setId(IdKit.fastSimpleUUID());
		log.setDataAuth(keyp.getDataAuth());
		log.setDeptId(keyp.getDeptId());
		log.setCreateTime(DateKit.currentTime());
		log.setCreateUser(userPrincipal.getUserId());
		log.setAssySeq(keyp.getAssySeq());
		log.setGroupCode(keyp.getGroupCode());
		log.setGroupId(keyp.getGroupId());
		log.setGroupSeq(keyp.getGroupSeq());
		log.setItemCodeId(keyp.getItemCodeId());
		log.setItemSource(keyp.getItemSource());
		log.setItemType("4");
		log.setKeypQty(keyp.getKeypQty());
		log.setKeypSn(keyp.getKeypSn());
		log.setKeypTime(DateKit.currentTime());
		log.setMemo(keyp.getMemo());
		log.setModelCodeId(keyp.getModelCodeId());
		log.setMoNumber(keyp.getMoNumber());
		log.setOperationType(operationType);// 操作类型
		log.setOperationUser(userPrincipal.getUserId());// 操作人
		log.setProductStep(keyp.getProductStep());
		log.setProSn(keyp.getProSn());
		log.setWorkstationId(keyp.getWorkstationId());
		log.setWorkstationSn(keyp.getWorkstationSn());
		log.setDataVersion(keyp.getDataVersion());
		ServiceFacade.getDaoSupport().insert(log);
	}

	/**
	 * 
	 * @MethodName: unbind
	 * @Description: 解绑组件
	 * @author wangxiang
	 * @param id void
	 * @date 2023-04-07 15:21:27
	 */
	public static void unbind(String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		WipKeypInfo keyp = ServiceFacade.getDaoSupport().find(id, WipKeypInfo.class);
		CoGroup coGroupInfo = ServiceFacade.getDaoSupport().find(keyp.getGroupId(), CoGroup.class);

		if (keyp.getStatus().equals("2")) {
			// 已组装完成的，若进行解除关键件，需要回流工序
			ProductInputBuss.editTrackingInfo(coGroupInfo.getGroupCode(), keyp.getProSn(), keyp.getDataAuth());
		}
		keyp.setIsValid("N");
		keyp.setStatus("3");
		keyp.setEditTime(DateKit.currentTime());
		keyp.setEditUser(userPrincipal.getUserId());
		ServiceFacade.getDaoSupport().update(keyp);
		insertLog(keyp, "3");// 解绑
	}

	/**
	 * 
	 * @MethodName: checkKeypSn
	 * @Description: 检验组装件SN
	 * @author wangxiang
	 * @param dataAuth
	 * @param loginName
	 * @param keypSn
	 * @param workStationId
	 * @param workStationSn
	 * @param locale
	 * @param workStationId
	 * @return String
	 * @date 2023-04-06 14:14:32
	 */
	public static Map<String, Object> checkKeypSn(String keypSn, String dataAuth, String moNumber, String locale,
			String moNumberId, String modelCodeId, String groupId, String proSn, String workStationId) {
		return checkKeypSn(keypSn, dataAuth, moNumber, locale, moNumberId, modelCodeId, groupId, proSn, workStationId,
				false);

	}

	/**
	 * 
	 * @MethodName: checkKeypSn
	 * @Description: 检验组装件SN
	 * @author wangxiang
	 * @param dataAuth
	 * @param loginName
	 * @param keypSn
	 * @param workStationId
	 * @param workStationSn
	 * @param locale
	 * @param workStationId
	 * @return String
	 * @date 2023-04-06 14:14:32
	 */
	public static Map<String, Object> checkKeypSn(String keypSn, String dataAuth, String moNumber, String locale,
			String moNumberId, String modelCodeId, String groupId, String proSn, String workStationId,
			boolean checkType) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		String snRuleId = "";
		String snRuleMsg = "";
		boolean snRuleFlat = false;
		resMap = getKeySnFromStock(keypSn, dataAuth);
		if (null != resMap && !resMap.isEmpty()) {
			resMap.put("res", "NG");
			resMap.put("msg", "组件为在库状态，需领料后使用");
			return resMap;
		}
		// 如果数据存在于产品在制表，则无需解析条码，直接返回在制表数据
		resMap = getKeypSnInfoFromTraking(keypSn, dataAuth);

		// 管控顺序时只要校验当前顺序的组件规则就可以
		String assy002 = StrKit.toString(CommonMethod.getParameterInfo("ASSY002", dataAuth).get(0).get("VR_VALUE"));
		ValueWrapper assySeqValue = ServiceFacade.getAppShareCachingService().get("pageProductInpput", "assySeq");
		String assySeq = assySeqValue.get(String.class);
		if (!"1".equals(assy002)) {
			assySeq = "";
		}
		List<CoTechItemRule> techItemRuleList = queryTechItemRuleList(groupId, moNumber, dataAuth, assySeq);
		if (null == resMap || resMap.isEmpty()) {
			for (int i = 0; i < techItemRuleList.size(); i++) {
				snRuleId = techItemRuleList.get(i).getRuleId();
				if (StrKit.isBlank(snRuleId)) {
					continue;
				}
				// 2、根据条码规则 检验组件SN
				Map<Integer, Object> inArgIndexValueMap2 = new HashMap<>();
				inArgIndexValueMap2.put(1, dataAuth);
				inArgIndexValueMap2.put(2, keypSn);
				inArgIndexValueMap2.put(3, snRuleId);
				inArgIndexValueMap2.put(4, locale);
				Map<Integer, Integer> outIndexTypeMap2 = new HashMap<>();
				outIndexTypeMap2.put(5, Types.VARCHAR);
				outIndexTypeMap2.put(6, Types.VARCHAR);
				outIndexTypeMap2.put(7, Types.VARCHAR);
				outIndexTypeMap2.put(8, Types.VARCHAR);
				outIndexTypeMap2.put(9, Types.VARCHAR);
				outIndexTypeMap2.put(10, Types.VARCHAR);
				outIndexTypeMap2.put(11, Types.VARCHAR);
				outIndexTypeMap2.put(12, Types.VARCHAR);
				outIndexTypeMap2.put(13, Types.VARCHAR);
				outIndexTypeMap2.put(14, Types.VARCHAR);
				outIndexTypeMap2.put(15, Types.VARCHAR);
				outIndexTypeMap2.put(16, Types.VARCHAR);
				outIndexTypeMap2.put(17, Types.VARCHAR);
				LOGGER.info("========P_C_CHECK_SN_RULE入参{}=========", inArgIndexValueMap2);
				Object[] out2 = ServiceFacade.getDaoSupport().executeProcedure("P_C_CHECK_SN_RULE", inArgIndexValueMap2,
						outIndexTypeMap2);
				LOGGER.info("========P_C_CHECK_SN_RULE返回值{}=========", out2);
				// 条码规则匹配成功 且 ,退出循环
				if ("OK".equals(out2[12].toString())) {
					// 判断若有解析出来的料号，则判断料号与规则中的料号是否一致
					if (null != out2[0] && StrKit.isNotBlank(out2[0].toString())) {
						CoItem coItem = daoSupport.queryForBean(
								"select id from T_CO_ITEM WHERE ITEM_CODE = ? AND DATA_AUTH = ?",
								new Object[] { out2[0].toString(), dataAuth }, CoItem.class);
						if (coItem != null) {
							if (!coItem.getId().equals(techItemRuleList.get(i).getItemCodeId())) {
								snRuleMsg = "解析出的料号不是组件料号";
							} else {
								resMap.put("itemCodeId", techItemRuleList.get(i).getItemCodeId());
								resMap.put("itemQty",
										null == out2[1] ? new BigDecimal(1) : new BigDecimal(out2[1].toString()));
								snRuleFlat = true;
								break;
							}
						} else {
							// 找不到物料料号，则解析出的不是料号，继续循环
							snRuleMsg = "解析出的料号不是组件料号";
						}
					} else {
						// 返回OK，但没有匹配料号，则直接找到对应规则Id 默认将itemCodeId赋值为条码Id对应的物料
						resMap.put("itemCodeId", techItemRuleList.get(i).getItemCodeId());
						resMap.put("itemQty", BigDecimal.ONE);
						snRuleFlat = true;
						break;
					}
				} else {
					snRuleMsg += "/" + out2[12].toString();
				}
			}
		} else {
			if (techItemRuleList != null && techItemRuleList.size() > 0) {
				String itemCodeId = StrKit.toString(resMap.get("itemCodeId"));
				if (techItemRuleList.stream().filter(n -> itemCodeId.equals(n.getItemCodeId())).count() == 0) {
					resMap.put("res", "NG");
					resMap.put("msg", "扫描组件非当前产品所需物料");
					return resMap;
				}
			}
			String isFreeze = StrKit.toString(resMap.get("isFreeze"));
			String routeEnd = StrKit.toString(resMap.get("routeEnd"));
			String erroFlag = StrKit.toString(resMap.get("errorFlag"));
			if ("Y".equals(isFreeze)) {
				resMap.put("res", "NG");
				resMap.put("msg", "组件被冻结，无法使用！");
				return resMap;
			} else if (!"Y".equals(routeEnd)) {
				resMap.put("res", "NG");
				resMap.put("msg", "组件流程未结束，无法使用！");
				return resMap;
			} else if (!"0".equals(erroFlag)) {
				resMap.put("res", "NG");
				resMap.put("msg", "组件状态不为正常状态，无法使用！");
				return resMap;
			}

		}
		BigDecimal itemQty = new BigDecimal(1);
		if (checkType && null != resMap && !resMap.isEmpty()) {
			String itemCodeId = StrKit.toString(resMap.get("itemCodeId"));
			BigDecimal residueItemQty = getResidueItemQty(itemCodeId, modelCodeId, proSn, workStationId, moNumber,
					groupId, dataAuth);
			itemQty = new BigDecimal(StrKit.toString(resMap.get("itemQty")));

			if (residueItemQty.compareTo(itemQty) < 0) {
				snRuleFlat = false;
				snRuleMsg = "组件数量超出最大可投入数量" + residueItemQty + "-" + itemQty;
			}
		}
		if (null != resMap) {
			itemQty = null == resMap.get("itemQty") ? new BigDecimal(1)
					: new BigDecimal(StrKit.toString(resMap.get("itemQty")));
		}
		int count = ProductInputBuss.countCheckStatusByProSn(keypSn);
		if (count > 0) {
			resMap.put("res", "NG");
			resMap.put("msg", "组件已报废");
			return resMap;
		}
		if ((null == resMap || resMap.isEmpty()) && StrKit.isBlank(snRuleId)) {
			resMap.put("res", "NG");
			resMap.put("msg", "未获取到条码规则");
			return resMap;
		}
		// 条码规则验证失败
		if (!snRuleFlat && StrKit.isNotBlank(snRuleId)) {
			resMap.put("res", "NG");
			resMap.put("msg", snRuleMsg);
			return resMap;
		}
		// 判断是否重复添加
		count = ProductInputBuss.countKeypByProSn(keypSn);
		if (count > 0) {
			resMap.put("res", "NG");
			resMap.put("msg", "组件条码已经绑定产品");
			return resMap;
		}

		/**
		 * 所有校验完成后 若产品SN已在其他工作中心组装，则删除另一个工作中心下的数据 若输入产品SN与当前组装的产品不一致，则删除当前组装产品信息
		 **/
		String deleteSql = "DELETE FROM T_WIP_KEYP_INFO T WHERE T.PRO_SN = ? AND T.WORKSTATION_ID <> ? AND T.DATA_AUTH = ? AND T.STATUS = '1'";
		daoSupport.executeSQL(deleteSql, new Object[] { proSn, workStationId, dataAuth });
		String deleteSql1 = "DELETE FROM T_WIP_KEYP_INFO T WHERE T.PRO_SN <> ? AND T.WORKSTATION_ID = ? AND T.DATA_AUTH = ? AND T.STATUS = '1'";
		daoSupport.executeSQL(deleteSql1, new Object[] { proSn, workStationId, dataAuth });
		// 1、获取条码规则
		resMap.put("res", "OK");
		resMap.put("itemQty", itemQty);
		return resMap;
	}

	private static Map<String, Object> getKeySnFromStock(String keypSn, String dataAuth) {
		IWrapper<WmsStockInfo> stockWrapper = WrapperBuilder.create(WmsStockInfo.class);
		stockWrapper.eq(WmsStockInfo::getItemSn, keypSn).eq(WmsStockInfo::getDataAuth, dataAuth);
		Map<String, Object> resMap = daoSupport.queryForMap(stockWrapper);
		resMap = daoSupport.convertMapKey(resMap, MapKeyCaseType.UPPER); 
		return resMap;
	}

	private static BigDecimal getResidueItemQty(String itemCodeId, String modelCodeId, String proSn,
			String workStationId, String moNumber, String groupId, String dataAuth) {
		BigDecimal residueItemQty = BigDecimal.ZERO;
		IWrapper<WipTracking> qWrapper = WrapperBuilder.create(WipTracking.class);
		qWrapper.eq(WipTracking::getProSn, proSn).eq(WipTracking::getDataAuth, dataAuth);
		WipTracking wipTracking = daoSupport.queryForBean(qWrapper);
		// 产品数量
		BigDecimal proQty = BigDecimal.ONE;
		if (null != wipTracking) {
			proQty = wipTracking.getProQty();
		}

		BigDecimal useQty = BigDecimal.ZERO;
		BigDecimal controlQty = BigDecimal.ZERO;
//			List<String> list = new ArrayList<String>();
//			list.add("0");
//			list.add("2");
		String selectSql = "SELECT T.CONTROL_QTY FROM T_CO_TECH_ITEM_SUB T LEFT JOIN T_CO_TECH_ITEM T1 ON T.TI_ID = T1.ID LEFT JOIN T_PM_MO_BASE T2 ON "
				+ " T1.MODEL_CODE_ID = T2.MODEL_CODE_ID   AND T1.PRODUCT_STEP = T2.PRODUCT_STEP  AND T1.DATA_AUTH = T2.DATA_AUTH "
				+ " WHERE T1.GROUP_ID = ? AND T2.MO_NUMBER = ? AND T1.MODEL_CODE_ID = ? AND T.ITEM_CODE_ID = ?";
		Map<String, Object> resMap = daoSupport.queryForMap(selectSql,
				new Object[] { groupId, moNumber, modelCodeId, itemCodeId });

		resMap = daoSupport.convertMapKey(resMap, MapKeyCaseType.UPPER); 
		if (null != resMap && !resMap.isEmpty()) {
			controlQty = new BigDecimal(StrKit.toString(resMap.get("CONTROL_QTY")));
		}
		String selectSql1 = "SELECT * FROM N2BASE.T_WIP_KEYP_INFO T WHERE T.GROUP_ID = ? AND T.MO_NUMBER = ? AND T.PRO_SN = ? AND T.WORKSTATION_ID = ? AND T.ITEM_CODE_ID = ? AND T.IS_VALID = 'Y'";
		List<Map<String, Object>> wipStationItemMap = daoSupport.queryForMapList(selectSql1,
				new Object[] { groupId, moNumber, proSn, workStationId, itemCodeId });

		wipStationItemMap = daoSupport.convertMapKey(wipStationItemMap, MapKeyCaseType.UPPER); 
//			IWrapper<WipStationItem> qWrapper1 = WrapperBuilder.create(WipStationItem.class);
//			qWrapper1.eq(WipStationItem::getMoNumber, moNumber).eq(WipStationItem::getIsOnline, "Y").eq(WipStationItem::getIsScUse, "Y")
//					.in(WipStationItem::getActionType, list);
//			List<WipStationItem> wipStationItemList = daoSupport.queryForBeanList(qWrapper1);
		for (int i = 0; i < wipStationItemMap.size(); i++) {
			Map<String, Object> wipStationItem = wipStationItemMap.get(i);
			useQty = useQty.add(new BigDecimal(StrKit.toString(wipStationItem.get("KEYP_QTY"))));
		}
		residueItemQty = proQty.multiply(controlQty).subtract(useQty);

		return residueItemQty;
	}

	private static Map<String, Object> getKeypSnInfoFromTraking(String keypSn, String dataAuth) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		IWrapper<WipTracking> qWrapper = WrapperBuilder.create(WipTracking.class);
		qWrapper.eq(WipTracking::getProSn, keypSn).eq(WipTracking::getDataAuth, dataAuth);
		WipTracking wipTracking = daoSupport.queryForBean(qWrapper);
		if (null != wipTracking) {
			CoBom coBom = daoSupport.find(wipTracking.getModelCodeId(), CoBom.class);
			if (null != coBom) {
				resMap.put("itemCodeId", coBom.getItemCodeId());
			} else {
				CoItem coItem = daoSupport.find(WrapperBuilder.create(CoItem.class)
						.eq(CoItem::getItemCode, wipTracking.getModelCode()).eq(CoItem::getDataAuth, dataAuth));
				if (null != coItem) {
					resMap.put("itemCodeId", coItem.getId());
				}
			}
			resMap.put("itemQty", wipTracking.getProQty());
			resMap.put("isFreeze", wipTracking.getIsFreeze());
			resMap.put("routeEnd", wipTracking.getRouteEnd());
			resMap.put("errorFlag", wipTracking.getErrorFlag());
		}

		return resMap;
	}

	/**
	 * 
	 * @MethodName: checkSn
	 * @Description: 校验产品SN
	 * @author wangxiang
	 * @param proSn
	 * @param workStationId
	 * @param workStationSn
	 * @return String res
	 * @date 2023-04-03 15:49:48
	 */
	public static Object[] checkSn(String dataAuth, String loginName, String proSn, String workStationId,
			String workStationSn, String locale) {
		Map<String, String> resMap = new HashMap<String, String>();
		String proc = "P_SC_CHECK_SN_ACT";
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, dataAuth);
		inArgIndexValueMap.put(2, proSn);
		inArgIndexValueMap.put(3, workStationId);
		inArgIndexValueMap.put(4, workStationSn);
		inArgIndexValueMap.put(5, loginName);
		inArgIndexValueMap.put(6, locale);
		inArgIndexValueMap.put(7, "");
		inArgIndexValueMap.put(8, "");
		inArgIndexValueMap.put(9, "");

		LOGGER.info("================checkSn方法,P_SC_CHECK_SN_ACT入参:{}====================", inArgIndexValueMap);
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(10, Types.VARCHAR);
		outIndexTypeMap.put(11, Types.VARCHAR);
		outIndexTypeMap.put(12, Types.VARCHAR);
		outIndexTypeMap.put(13, Types.VARCHAR);
		outIndexTypeMap.put(14, Types.VARCHAR);
		Object[] out = ServiceFacade.getDaoSupport().executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
		LOGGER.info("================checkSn方法,P_SC_CHECK_SN_ACT结果:{}====================", out);
		return out;
	}

	/**
	 * 
	 * @MethodName: bindProSn
	 * @Description: 组件绑定产品
	 * @author wangxiang
	 * @param keypSn
	 * @param proSn
	 * @param workStationId
	 * @param moNumberId
	 * @param modelCodeId
	 * @param groupId       void
	 * @date 2023-04-06 15:41:24
	 */
	public static String bindProSn(String keypSn, String proSn, String workStationId, String moNumberId,
			String modelCodeId, String groupId, String itemCodeId, String moNumber) {

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 判断管控数量是否超
		CoTechItemSub coTechItemSub = ProductInputBuss.queryTechItemSub(groupId, moNumber, userPrincipal.getDataAuth(),
				itemCodeId);
		if (coTechItemSub == null) {
			return "NG:扫描组件非当前所需物料";
		}
		// 已组装数量
		int keypQty = ProductInputBuss.countKeypByModelAndProSn(proSn, coTechItemSub.getItemCodeId(), groupId,
				userPrincipal.getDataAuth());
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		Map checkRes = checkKeypSn(keypSn, userPrincipal.getDataAuth(), moNumber, locale, moNumberId, modelCodeId,
				groupId, proSn, workStationId);
		if (!"OK".equals(checkRes.get("res").toString())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), StrKit.toString(checkRes.get("msg")));
		}
		int count = ProductInputBuss.countTrackingByProSn(keypSn, userPrincipal.getDataAuth());
		String itemSource = "1";// 1-采购；2-自制
		if (count > 0) {
			itemSource = "2";
		}
		if (StrKit.equals(keypSn, proSn)) {
			return "NG:产品SN和组件SN不能相同";
		}
		// 获取料号信息
		// CoItemExtend coItemExtend = getCoItemExtendInfo(itemCodeId);
		// 管控数量
		BigDecimal controlQty = coTechItemSub.getControlQty();
		BigDecimal usedKeyQty = new BigDecimal(keypQty);
		if (controlQty.compareTo(usedKeyQty) <= 0) {
			return "NG:组件绑定数量不能大于管控数量";
		}
		WipKeypInfo keyp = new WipKeypInfo();
		keyp.setId(IdKit.fastSimpleUUID());
		keyp.setDataAuth(userPrincipal.getDataAuth());
		keyp.setDeptId(userPrincipal.getDataAuth());
		keyp.setCreateTime(DateKit.currentTime());
		keyp.setCreateUser(userPrincipal.getUserId());
		keyp.setKeypSn(keypSn);
		BigDecimal itemQty = new BigDecimal(checkRes.get("itemQty").toString());
		keyp.setKeypQty(itemQty);
		keyp.setProSn(proSn);
		keyp.setModelCodeId(modelCodeId);
		keyp.setItemCodeId(itemCodeId);
		keyp.setItemSource(itemSource);
		keyp.setItemType("4");
		keyp.setMoNumberId(moNumberId);
		keyp.setMoNumber(moNumber);
		keyp.setGroupId(groupId);
		keyp.setOperationUser(userPrincipal.getUserId());
		keyp.setKeypTime(DateKit.currentTime());
		keyp.setWorkstationId(workStationId);
		keyp.setIsValid("Y");
		keyp.setStatus("1");
		ServiceFacade.getDaoSupport().insert(keyp);
		ProductInputBuss.insertLog(keyp, "1");// 新增
		return "OK";
	}

	/**
	 * 
	 * @MethodName: scSaveSnByProcedure
	 * @Description: 产品过站
	 * @author wangxiang
	 * @param dataAuth
	 * @param workStationId
	 * @param workStationSn
	 * @param proSn
	 * @param loginName
	 * @param moNumber
	 * @param sourceGroupId
	 * @param isInput
	 * @param local
	 * @return Map<String,Object>
	 * @date 2023-04-04 15:33:04
	 */
	public static Map<String, Object> scSaveSnByProcedure(String dataAuth, String workStationId, String workStationSn,
			String proSn, String loginName, String moNumber, String sourceGroupId, String isInput, String local) {
		// 构建参数
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", loginName);
		params.put("M_LANG", local);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_IS_INPUT", isInput);
		params.put("M_NEXT_GROUP_ID", sourceGroupId);
		Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_SC_SAVE_SN_ACT", params);
		return result;
	}

	/**
	 * 
	 * @MethodName: isFinishAssemble
	 * @Description: 判断产品是否完成组装
	 * @author wangxiang
	 * @param proSn
	 * @param modelCodeId
	 * @param groupId
	 * @param moNumber
	 * @return boolean
	 * @date 2023-04-10 19:54:02
	 */
	public static boolean isFinishAssemble(String proSn, String modelCodeId, String groupId, String moNumber) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 判断是否关键物料管控
		List<CoTechItemSub> itemSubList = ProductInputBuss.queryTechItemSubList(groupId, moNumber,
				userPrincipal.getDataAuth());
		for (int i = 0; i < itemSubList.size(); i++) {
			// 判断对应组件是否完成
			int keypQty = ProductInputBuss.countKeypByModelAndProSn(proSn, itemSubList.get(i).getItemCodeId(), groupId,
					userPrincipal.getDataAuth());
			BigDecimal controlQty = itemSubList.get(i).getControlQty();
//			/比较关键物料的组装数useQty > count  标示未组织完成
			if (NumberKit.isGreater(controlQty, new BigDecimal(keypQty))) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 
	 * @MethodName: queryProSnByKeypSn
	 * @Description:
	 * @author wangxiang
	 * @param keypSn
	 * @param moNumberId
	 * @param modelCodeId
	 * @param groupId
	 * @return String
	 * @date 2023-04-10 20:12:31
	 */
	public static String queryProSnByKeypSn(String keypSn, String dataAuth) {

		String sql = "  SELECT T.*  FROM T_WIP_KEYP_INFO T  "
				+ " WHERE T.KEYP_SN = ? AND T.DATA_AUTH = ?   AND IS_VALID ='Y' ";

		List<WipKeypInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] { keypSn, dataAuth },
				WipKeypInfo.class);
		if (list.size() > 0) {
			return list.get(0).getProSn();
		} else {
			return null;
		}
	}

	/**
	 * 
	 * @MethodName: cleanKeypEmpInfo
	 * @Description: 过站成功后清除组件SN和组装时间，组装人字段
	 * @author wangxiang
	 * @param proSn
	 * @param moNumberId
	 * @param groupId
	 * @param dataAuth   void
	 * @date 2023-04-21 17:50:11
	 */
	public static void cleanKeypEmpInfo(String proSn, String moNumberId, String groupId, String dataAuth) {

		String sql = " UPDATE  T_WIP_KEYP_INFO SET  OPERATION_USER = NULL , KEYP_TIME = NULL "
				+ " WHERE PRO_SN = ? AND GROUP_ID = ? AND MO_NUMBER_ID = ? AND DATA_AUTH = ?  ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { proSn, groupId, moNumberId, dataAuth });

	}

	/**
	 * 
	 * @MethodName: checkKeypSn
	 * @Description: 组件SN校验
	 * @author wangxiang
	 * @param dataAuth
	 * @param scanSn
	 * @param workStationId
	 * @param workStationSn
	 * @param locale
	 * @param loginName
	 * @return Map<String,Object>
	 * @date 2023-04-24 14:20:18
	 */
	public static Object[] checkKeypSn(String dataAuth, String proSn, String workStationId, String workStationSn,
			String locale, String loginName) {
		String proc = "P_ASSY_CHECK_SN_KEYP";
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, dataAuth);
		inArgIndexValueMap.put(2, proSn);
		inArgIndexValueMap.put(3, workStationId);
		inArgIndexValueMap.put(4, workStationSn);
		inArgIndexValueMap.put(5, locale);
		inArgIndexValueMap.put(6, loginName);

		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(7, Types.VARCHAR);
		outIndexTypeMap.put(8, Types.VARCHAR);
		outIndexTypeMap.put(9, Types.VARCHAR);
		outIndexTypeMap.put(10, Types.VARCHAR);
		outIndexTypeMap.put(11, Types.VARCHAR);
		outIndexTypeMap.put(12, Types.VARCHAR);
		outIndexTypeMap.put(13, Types.VARCHAR);
		outIndexTypeMap.put(14, Types.VARCHAR);
		outIndexTypeMap.put(15, Types.VARCHAR);
		Object[] out = ServiceFacade.getDaoSupport().executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
		return out;
	}

	/**
	 * 
	 * @MethodName: checkProSn
	 * @Description:
	 * @author wangxiang
	 * @param dataAuth
	 * @param scanSn
	 * @param workStationId
	 * @param workStationSn
	 * @param locale
	 * @param loginName     void
	 * @date 2023-04-26 14:26:47
	 */
	public static Object[] checkProSn(String dataAuth, String proSn, String workStationId, String workStationSn,
			String locale, String loginName) {

		return checkProSn(dataAuth, proSn, workStationId, workStationSn, locale, loginName, null);
	}

	/**
	 * 
	 * @MethodName: checkProSn
	 * @Description: 检验产品SN
	 * @author wangxiang
	 * @param dataAuth
	 * @param proSn
	 * @param workStationId
	 * @param workStationSn
	 * @param locale
	 * @param loginName
	 * @param errorCode
	 * @return Object[]
	 * @date 2023-05-09 15:42:47
	 */
	public static Object[] checkProSn(String dataAuth, String proSn, String workStationId, String workStationSn,
			String locale, String loginName, String errorCode) {
		String proc = "P_SC_CHECK_SN_ACT";
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, dataAuth);
		inArgIndexValueMap.put(2, proSn);
		inArgIndexValueMap.put(3, workStationId);
		inArgIndexValueMap.put(4, workStationSn);
		inArgIndexValueMap.put(5, loginName);
		inArgIndexValueMap.put(6, locale);
		inArgIndexValueMap.put(7, errorCode);
		inArgIndexValueMap.put(8, "");
		inArgIndexValueMap.put(9, "");
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(7, Types.VARCHAR);
		outIndexTypeMap.put(8, Types.VARCHAR);
		outIndexTypeMap.put(9, Types.VARCHAR);
		outIndexTypeMap.put(10, Types.VARCHAR);
		outIndexTypeMap.put(11, Types.VARCHAR);
		outIndexTypeMap.put(12, Types.VARCHAR);
		outIndexTypeMap.put(13, Types.VARCHAR);
		outIndexTypeMap.put(14, Types.VARCHAR);
//	    outIndexTypeMap.put(15, Types.VARCHAR);

		LOGGER.info("================checkSn方法,P_SC_CHECK_SN_ACT入参:{}====================", inArgIndexValueMap);
		Object[] out = ServiceFacade.getDaoSupport().executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
		LOGGER.info("================checkSn方法,P_SC_CHECK_SN_ACT结果:{}====================", out);

		return out;
	}

	/**
	 * 
	 * @MethodName: checkProSn
	 * @Description:
	 * @author wangxiang
	 * @param dataAuth
	 * @param scanSn
	 * @param workStationId
	 * @param workStationSn
	 * @param locale
	 * @param loginName     void
	 * @date 2023-04-26 14:26:47
	 */
	public static Map<String, Object> checkProSn2(String dataAuth, String proSn, String workStationId,
			String workStationSn, String locale, String loginName) {

		return checkProSn2(dataAuth, proSn, workStationId, workStationSn, locale, loginName, null);
	}

	public static Map<String, Object> checkProSn2(String dataAuth, String proSn, String workStationId,
			String workStationSn, String locale, String loginName, String errorCode) {
		// TODO Auto-generated method stub
		String proc = "P_SC_CHECK_SN_ACT";
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", loginName);
		params.put("M_LANG", locale);
		params.put("M_EC_STR", errorCode);
		params.put("M_POINT_STR", "");
		params.put("M_MO_NUMBER", "");
		LOGGER.info("======P_SC_CHECK_SN_ACT入参:{}======", params);
		Map<String, Object> result = daoSupport.executeProcedure("P_SC_CHECK_SN_ACT", params);
		LOGGER.info("======P_SC_CHECK_SN_ACT结果:{}======", result);
		return result;
	}

	/**
	 * 
	 * @MethodName: editKeypStatus
	 * @Description: 更新组装件状态
	 * @author wangxiang
	 * @param proSn
	 * @param moNumberId
	 * @param groupId
	 * @param dataAuth
	 * @param isVaild
	 * @param status     void
	 * @date 2023-04-27 15:03:28
	 */
	public static void editKeypStatus(String proSn, String moNumberId, String groupId, String dataAuth, String isVaild,
			String status) {

		String sql = " UPDATE  T_WIP_KEYP_INFO SET  STATUS = ?  "
				+ " WHERE PRO_SN = ? AND IS_VALID = ?  AND GROUP_ID = ? AND MO_NUMBER_ID = ? AND DATA_AUTH = ?   ";
		ServiceFacade.getDaoSupport().executeSQL(sql,
				new Object[] { status, proSn, "Y", groupId, moNumberId, dataAuth });

	}

	private static CoItemExtend getCoItemExtendInfo(String itemId) {
		// TODO Auto-generated method stub
		return ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_CO_ITEM_EXTEND WHERE  ITEM_ID =?",
				new Object[] { itemId }, CoItemExtend.class);
	}

	/**
	 * 
	 * @MethodName: countTrackingByProSn
	 * @Description: 是否是自制组件
	 * @author zxm
	 * @param keypSn
	 * @return int
	 * @date 2023-06-27 16:39:46
	 */
	public static int countTrackingByProSn(String proSn, String dataAuth) {
		String sql = " SELECT COUNT(1) FROM  T_WIP_TRACKING  WHERE PRO_SN = ? AND  DATA_AUTH = ? ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { proSn, dataAuth });
	}

	/**
	 * 
	 * @MethodName: editTrackingInfo
	 * @Description: 解除关键件后需要回流到该组装工序
	 * @author zxm
	 * @param proSn
	 * @param groupCode
	 * @param dataAuth  void
	 * @date 2023-06-21 17:50:11
	 */
	public static void editTrackingInfo(String groupCode, String proSn, String dataAuth) {

		String sql = " UPDATE T_WIP_TRACKING T\r\n" + "   SET NEXT_GROUP_CODE = ? \r\n" + " WHERE 1 = 1\r\n"
				+ "   AND T.PRO_SN = ? \r\n" + "   AND T.DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { groupCode, proSn, dataAuth });

	}

	/**
	 * 
	 * @MethodName: countProductSn
	 * @Description: 是否是工单号段
	 * @author zxm
	 * @param moNumber
	 * @return int
	 * @date 2023-07-4 16:39:46
	 */
	public static int countProductSn(String moNumber, String dataAuth) {
		String sql = "  SELECT COUNT(1)  FROM T_PM_MO_BASE T1\r\n" + "    LEFT JOIN T_PM_PROJECT_BASE T2\r\n"
				+ "      ON T1.PROJECT_ID = T2.ID\r\n" + "   WHERE T1.MO_NUMBER = ?  \r\n"
				+ "    AND T1.DATA_AUTH = ? AND T2.IS_CONTROL_SN = 'Y' ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { moNumber, dataAuth });
	}

	/**
	 * 
	 * @MethodName: queryProductSnByMo
	 * @Description: 获取工单号段管控的顺序产品SN
	 * @author zxm
	 * @param groupId
	 * @param moNumber
	 * @param dataAuth
	 * @param groupId
	 * @return String
	 * @date 2023-07-5 20:12:31
	 */
	public static String queryProductSnByMo(String moNumber, String groupId, String dataAuth) {

		String sql = "SELECT A.*\r\n" + "  FROM T_PM_PROJECT_SN A\r\n" + "  LEFT JOIN T_PM_MO_BASE B\r\n"
				+ "    ON B.PROJECT_ID = A.PROJECT_ID\r\n" + "  LEFT JOIN T_CO_GROUP T3\r\n"
				+ "    ON T3.GROUP_NAME = B.START_GROUP\r\n" + "   AND T3.DATA_AUTH = B.DATA_AUTH\r\n"
				+ " WHERE B.MO_NUMBER = ? \r\n" + "   AND B.DATA_AUTH =  ? AND T3.ID = ? \r\n" + " AND NOT EXISTS\r\n"
				+ "       (SELECT coalesce(C.PRO_SN, '')\r\n" + "          FROM T_WIP_KEYP_INFO C\r\n"
				+ "          LEFT JOIN T_PM_MO_BASE C1\r\n" + "            ON C.MO_NUMBER = C1.MO_NUMBER\r\n"
				+ "           AND C.DATA_AUTH = C1.DATA_AUTH\r\n" + "          LEFT JOIN T_PM_PROJECT_BASE C2\r\n"
				+ "            ON C2.ID = C1.PROJECT_ID\r\n" + "         WHERE 1 = 1\r\n"
				+ "           AND C.GROUP_ID =  ? \r\n" + "           AND C2.ID = A.PROJECT_ID\r\n"
				+ "           AND C.PRO_SN = A.PRO_SN\r\n" + "           AND C.DATA_AUTH = ? \r\n"
				+ "           AND C.IS_VALID = 'Y')\r\n" + "  ORDER BY A.PRO_SN ASC ";

		List<PmProjectSn> list = ServiceFacade.getDaoSupport().queryForBeanList(sql,
				new Object[] { moNumber, dataAuth, groupId, groupId, dataAuth }, PmProjectSn.class);
		if (list.size() > 0) {
			return list.get(0).getProSn();
		} else {
			return null;
		}
	}

	public static PmMoOnline getPmOnileInfo(String moid) {
		return ServiceFacade.getDaoSupport().find(moid, PmMoOnline.class);
	}

	public static boolean checkIsExtis(String techId, String groupId) {
		IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
		qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId).eq(CoTechnicsRouteGroup::getGroupId, groupId)
				.eq(CoTechnicsRouteGroup::getStartFlag, "Y");
		CoTechnicsRouteGroup routeGroup = ServiceFacade.getDaoSupport().queryForBean(qWrapper);

		return null != routeGroup ? true : false;

	}

	public static WipTracking getWipTrackingInfoByProSn(String proSn, String dataAuth) {
		IWrapper<WipTracking> qWrapper = WrapperBuilder.create(WipTracking.class);
		qWrapper.eq(WipTracking::getProSn, proSn).eq(WipTracking::getDataAuth, dataAuth);
		WipTracking wipTracking = daoSupport.find(qWrapper);
		return wipTracking;
	}
}

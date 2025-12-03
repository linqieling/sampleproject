package com.more.mes.base.wms.lockstock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;

import com.google.gson.Gson;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.lockstock.vo.LockStockAnalysisVo;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.util.log.TableOperateLoger;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.wmsinfo.wmsmanage.integratedmanagement.model.entity.WmsLockstockDetail;
import moredev.wmsinfo.wmsmanage.integratedmanagement.model.entity.WmsLockstockDoc;
import net.bytebuddy.asm.Advice.This;

/**
 *
 * @Title 齐套公共类
 * @description 齐套公共类
 * @ClassName BussLockStock.java
 * @author mkc
 * @version 1.0 developer 2023年4月3日 下午3:01:46 created
 * @see BussLockStock.java
 * @since 2023年4月3日 下午3:01:46
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class BussLockStock {
	private final Log log = LogFactory.getLog(This.class);

	/**
	 * 获取齐套分析列表
	 *
	 * @param dataAuth
	 * @param moNumber    制令单
	 * @param setStatus   齐套状态 1齐套 2未齐套
	 * @param setPriority 齐套优先级 1制令单开工时间从早到晚 2制令单单号从小到大
	 * @param whCode      仓库编码
	 * @return
	 */
	public List<LockStockAnalysisVo> getAnalysisList(String dataAuth, JSONArray moNumber, String setStatus,
			String setPriority, JSONArray whCode) {
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("dataAuth", dataAuth);
		paramMap.put("moNumber", moNumber);
		paramMap.put("setStatus", setStatus);
		paramMap.put("setPriority", setPriority);
		paramMap.put("whCode", whCode);
		// 2024年4月11日 lj #37139 将原本sql语句最外层判断是否齐套，齐套计算，排序删除，通过java代码实现  
		String sql = "SELECT C.*,(\r\n"
				+ "		SELECT CASE\r\n" +
				"                         WHEN C.WSI_ITEM_NUM -\r\n" +
				"                              COALESCE((SUM(D.LOCK_QTY) + SUM(COALESCE(D.PICK_QTY, 0))),\r\n" +
				"                                       0) < 0 THEN\r\n" +
				"                          0\r\n" +
				"                         ELSE\r\n" +
				"                          C.WSI_ITEM_NUM -\r\n" +
				"                          COALESCE((SUM(D.LOCK_QTY) +SUM(COALESCE(D.PICK_QTY, 0))),\r\n" +
				"                                   0)\r\n" +
				"                       END \r\n"
				+ "		FROM T_WMS_LOCKSTOCK_DETAIL D\r\n"
				+ "                 WHERE D.ITEM_CODE_ID = C.ITEM_CODE_ID\r\n"
				+ "                   AND D.DATA_AUTH = C.DATA_AUTH\r\n"
				+ "                   AND D.WH_ID = C.WH_ID AND D.DOC_STATUS = '1'\r\n" + "	) G_NUM\r\n"
				+ "	FROM(\r\n"
				+ "		SELECT A.*,ROUND(SUM(B.ITEM_QTY) / A.MAIN_QTY, 2) AS WSI_ITEM_NUM,B.WH_ID,T5.AREA_NAME AS WH_CODE\r\n"
				+ "		FROM(\r\n" + "			SELECT T.DATA_AUTH,T.MO_NUMBER,T2.ITEM_CODE,\r\n"
				+ "                               T2.ID ITEM_CODE_ID,\r\n"
				+ "                               T2.ITEM_NAME,\r\n"
				+ "                               T2.ITEM_SPEC,\r\n" + "                               T1.ITEM_QTY,\r\n"
				+ "                               T.PLAN_QTY * T1.ITEM_QTY NEED_NUM,\r\n"
				+ "                               T.PLAN_QTY,\r\n"
				+ "                               T.ACTUAL_START_TIME,\r\n"
				+ "                               COALESCE(T4.MAIN_QTY, 1) MAIN_QTY\r\n"
				+ "                          FROM T_PM_MO_BASE T\r\n"
				+ "                          LEFT JOIN T_PM_PROJECT_BASE T3\r\n"
				+ "                            ON T.PROJECT_ID = T3.ID\r\n"
				+ "                           AND T3.DATA_AUTH = T.DATA_AUTH\r\n"
				+ "                          LEFT JOIN T_PM_PROJECT_DETAIL T1\r\n"
				+ "                            ON T3.ID = T1.PROJECT_ID\r\n"
				+ "                            AND T3.DATA_AUTH = T1.DATA_AUTH\r\n"
				+ "                          LEFT JOIN T_CO_ITEM T2\r\n"
				+ "                            ON T2.ID = T1.ITEM_CODE_ID "
				+ "                            AND T2.DATA_AUTH = T1.DATA_AUTH "
				+ "                        LEFT JOIN T_CO_UNIT_GROUP_DETAIL T4 "
				+ "                          ON T1.UG_DETAIL_ID = T4.ID\r\n"
				+ "                          AND T1.DATA_AUTH = T4.DATA_AUTH\r\n"
				+ "			WHERE T.DATA_AUTH = :dataAuth AND T1.ITEM_CODE_ID IS NOT NULL\r\n";
		if (moNumber != null && !moNumber.isEmpty()) {
			sql += " AND MO_NUMBER IN ('" + StrKit.join("','", moNumber) + "') \r\n";
		}
		sql += "		) A\r\n" + "		LEFT JOIN T_WMS_STOCK_INFO B \r\n"
				+ "                    ON B.ITEM_CODE_ID = A.ITEM_CODE_ID\r\n"
				+ "                    AND B.DATA_AUTH = A.DATA_AUTH\r\n"
				+ "			AND (B.STATUS = '2' OR B.STATUS = '7' OR B.STATUS = '8')\r\n"
				+ "			AND B.QC_STATUS = '0' AND B.IS_INSPECT = 'Y' AND B.IS_FREEZE = 'N'\r\n"
				+ "		LEFT JOIN T_WMS_AREA T5 ON B.WH_ID = T5.ID AND T5.WAREHOUSE_TYPE <> '2' AND B.DATA_AUTH = T5.DATA_AUTH\r\n"
				+ "		WHERE 1 = 1\r\n";
		if (whCode != null && !whCode.isEmpty()) {
			sql += " 	AND B.WH_ID IN ('" + StrKit.join("','", whCode) + "') \r\n";
			sql += "	GROUP BY B.WH_ID,T5.AREA_NAME,T5.ID,A.DATA_AUTH,A.MO_NUMBER,A.ITEM_CODE,A.ITEM_CODE_ID,A.ITEM_NAME,A.ITEM_SPEC,A.ITEM_QTY,A.NEED_NUM,A.ACTUAL_START_TIME,A.PLAN_QTY,A.MAIN_QTY \r\n";
			for (int i = 0; i < whCode.length(); i++) {
				if (i == 0) {
					sql += " ORDER BY CASE WHEN B.WH_ID = '" + whCode.get(i) + "' THEN " + i + 1;
				} else {
					sql += "  WHEN T5.ID = '" + whCode.get(i) + "' THEN " + i + 1;
				}
			}
			sql += " END ";
		} else {
			sql += "		GROUP BY B.WH_ID,T5.AREA_NAME,T5.ID,A.DATA_AUTH,A.MO_NUMBER,A.ITEM_CODE,\r\n"
					+ "                          A.ITEM_CODE_ID,A.ITEM_NAME,A.ITEM_SPEC,A.ITEM_QTY,A.NEED_NUM,A.ACTUAL_START_TIME,A.PLAN_QTY,A.MAIN_QTY \r\n";
		}
		sql += "	) C\r\n";

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<LockStockAnalysisVo> lockStockAnalysisList = daoSupport.queryForBeanList(sql, paramMap, LockStockAnalysisVo.class);

		// 判断是否有数据
		if (lockStockAnalysisList.isEmpty()){
			return new ArrayList<>();
        }

        // 存储物料数量集合
        Map<String, Double> iTemMap = new HashMap<>();
		Comparator<LockStockAnalysisVo> lockStockAnalysisVoComparator;

		// 根据条件选择排序条件
		if("1".equals(setPriority)){
			lockStockAnalysisVoComparator = Comparator.comparing(LockStockAnalysisVo::getActualStartTime, Comparator.nullsLast(Comparator.naturalOrder())) // 实际开工时间升序 如果值为null，处理成最大值
					.thenComparing(LockStockAnalysisVo::getMoNumber, Comparator.nullsLast(Comparator.naturalOrder())) // 制令单号升序
					.thenComparing(LockStockAnalysisVo::getItemCode, Comparator.nullsLast(Comparator.naturalOrder())); // 物料料号升序
		}else {
			lockStockAnalysisVoComparator = Comparator.comparing(LockStockAnalysisVo::getMoNumber, Comparator.nullsLast(Comparator.naturalOrder())) // 制令单号升序
					.thenComparing(LockStockAnalysisVo::getItemCode, Comparator.nullsLast(Comparator.naturalOrder())); // 物料料号升序
		}

        // 根据条件进行排序
		lockStockAnalysisList = lockStockAnalysisList.stream()
				.sorted(lockStockAnalysisVoComparator)
				.collect(Collectors.toList());
		// 计算是否齐套
		// 循环处理数据
		List<LockStockAnalysisVo> reslutList = lockStockAnalysisList.stream()
				.peek(lockStockAnalysisVo -> {
					String key = lockStockAnalysisVo.getWhId() + "-" + lockStockAnalysisVo.getItemCode(); 
					// 可使用数量
					double usableNum = Optional.ofNullable(iTemMap.get(key))
							.orElseGet(() -> {
								double wsiItemNum = Double.parseDouble(Optional.ofNullable(lockStockAnalysisVo.getgNum()).orElse("0"));
								iTemMap.put(key, wsiItemNum);
								return wsiItemNum;
							});
					// 需求数量
					String needNumStr = Optional.ofNullable(lockStockAnalysisVo.getNeedNum()).orElse("0");
					long needNum;
					try {
					    needNum = Math.round(Double.parseDouble(needNumStr));
					} catch (NumberFormatException e) {
					    needNum = 0;
					}
					// 判断是否满足需求数量
					if (usableNum >= needNum) {
						lockStockAnalysisVo.setItemStatus("1"); // 状态为齐套
						// 更新剩余可使用数量
						iTemMap.put(key, usableNum - needNum);

					} else {
						lockStockAnalysisVo.setItemStatus("2"); // 状态为未齐套
					}

					// 计算齐套套数
					long completeNum = 0;
					double itemQty = Double.parseDouble(Optional.ofNullable(lockStockAnalysisVo.getItemQty()).orElse("0"));
					if (itemQty > 0) { 
						completeNum = (long) Math.floor(usableNum / itemQty);
					}
					lockStockAnalysisVo.setCompleteNum(String.valueOf(completeNum)); // 齐套数
					lockStockAnalysisVo.setgNum(String.valueOf(usableNum)); // 可锁定数量
				})
				.collect(Collectors.toList());

		// 判断查询条件是否为空
		if (StrKit.isNotBlank(setStatus)) {
			reslutList = reslutList.stream()
					.filter(lockStockAnalysisVo -> lockStockAnalysisVo.getItemStatus().equals(setStatus))
					.collect(Collectors.toList());
		}
		return reslutList;
	}

	/**
	 * 齐套分析锁定
	 *
	 * @param dataAuth
	 * @param userId
	 * @param projectIds 制令单号数组
	 * @param itemInfos  产品数据拼接数组
	 * @return
	 */
	public Response lock(String dataAuth, String userId, JSONArray projectIds, JSONArray itemInfos) {
		List<WmsLockstockDoc> stockList = new ArrayList<>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("dataAuth", dataAuth);
		String sql = "SELECT T.* FROM T_WMS_LOCKSTOCK_DOC T\r\n"
				+ "LEFT JOIN T_WMS_LOCKSTOCK_DETAIL T1 ON T1.DOC_NO = T.DOC_NO AND T1.DATA_AUTH = T.DATA_AUTH\r\n"
				+ "WHERE T1.MO_NUMBER = :moNumber  AND T.DATA_AUTH = :dataAuth ";
		try {
			for (int i = 0; i < projectIds.length(); i++) {
				paramMap.put("moNumber", projectIds.get(i).toString());
				stockList = daoSupport.queryForBeanList(sql, paramMap, WmsLockstockDoc.class);
				if (stockList.isEmpty()) {
					// 新增
					// 生成锁定单号
					GetSnService gss = new GetSnService();
					String docNum = gss.getSnForDocNum("DJ20", "", userId, dataAuth);
					if (docNum.indexOf("NG") != -1) {
						return Result.fail(docNum);
					}

					WmsLockstockDoc lockstockDoc = new WmsLockstockDoc();
					lockstockDoc.setDataAuth(dataAuth);
					lockstockDoc.setCreateUser(userId);
					lockstockDoc.setCreateTime(new Date());
					lockstockDoc.setDocNo(docNum);
					lockstockDoc.setDocStatus("1");
					daoSupport.insert(lockstockDoc);
					TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DOC", dataAuth, userId, "", "1",
							new Gson().toJson(lockstockDoc), "com.more.mes.base.wms.lockstock.BussLockStock",
							lockstockDoc.getId(), "1");

					// 插入锁定明细信息
					WmsLockstockDetail lockstockDetail = new WmsLockstockDetail();
					lockstockDetail.setDataAuth(dataAuth);
					lockstockDetail.setCreateUser(userId);
					lockstockDetail.setCreateTime(new Date());
					lockstockDetail.setDocNo(docNum);
					lockstockDetail.setDocStatus("1");
					String item = itemInfos.get(i).toString();
					String[] itemStrs = item.split("\\|");
					int length2 = itemStrs.length;
					for (int j = 0; j < length2; j++) {
						String[] tempStrs = itemStrs[j].split("/", -1);
						lockstockDetail.setItemCode(tempStrs[0]);
						// 直接去查一次物料ID
						CoItem coItem = daoSupport.queryForBean(
								"select id from T_CO_ITEM WHERE ITEM_CODE = ? AND DATA_AUTH = ?",
								new Object[] { tempStrs[0], dataAuth }, CoItem.class);
						if (coItem != null) {
							lockstockDetail.setItemCodeId(coItem.getId());
						}
						lockstockDetail.setLockQty(BigDecimal.valueOf(Double.valueOf(tempStrs[3])));
						lockstockDetail.setWhCode(tempStrs[2]);
						lockstockDetail.setMoNumber(projectIds.get(i).toString());
						lockstockDetail.setWhId(tempStrs[4]);
						daoSupport.insert(lockstockDetail);
						TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DETAIL", dataAuth, userId, "", "1",
								new Gson().toJson(lockstockDetail), "com.more.mes.base.wms.lockstock.BussLockStock",
								lockstockDetail.getId(), "1");
					}
				} else {
					// 修改
					// 修改锁定单信息
					String docId = stockList.get(0).getId();
					String docNum = stockList.get(0).getDocNo();
					WmsLockstockDoc lockstockDoc = new WmsLockstockDoc();
					lockstockDoc.setId(docId);
					lockstockDoc.setDataAuth(dataAuth);
					lockstockDoc.setEditUser(userId);
					lockstockDoc.setEditTime(new Date());
					lockstockDoc.setDocStatus("1");
					daoSupport.update(lockstockDoc);
					TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DOC", dataAuth, userId, "", "2",
							new Gson().toJson(lockstockDoc), "com.more.mes.base.wms.lockstock.BussLockStock",
							lockstockDoc.getId(), "1");

					String[] itemStrs = itemInfos.get(i).toString().split("\\|");
					int length2 = itemStrs.length;
					for (int j = 0; j < length2; j++) {

						// 修改锁定明细信息
						WmsLockstockDetail lockstockDetail = new WmsLockstockDetail();
						lockstockDetail.setDataAuth(dataAuth);
						lockstockDetail.setDocNo(docNum);
						lockstockDetail.setDocStatus("1");
						String[] tempStrs = itemStrs[j].split("/", -1);
						lockstockDetail.setItemCode(tempStrs[0]);
						// 直接去查一次物料ID
						CoItem coItem = daoSupport.queryForBean(
								"select id from T_CO_ITEM WHERE ITEM_CODE = ? AND DATA_AUTH = ?",
								new Object[] { tempStrs[0], dataAuth }, CoItem.class);
						if (coItem != null) {
							lockstockDetail.setItemCodeId(coItem.getId());
						}
						lockstockDetail.setLockQty(BigDecimal.valueOf(Double.valueOf(tempStrs[3])));
						lockstockDetail.setWhCode(tempStrs[2]);
						lockstockDetail.setMoNumber(projectIds.get(i).toString());
						lockstockDetail.setWhId(tempStrs[4]);
						paramMap.put("itemCodeId", lockstockDetail.getItemCodeId());
						paramMap.put("whCode", lockstockDetail.getWhId());
						String sql1 = "SELECT T1.* FROM T_WMS_LOCKSTOCK_DETAIL T1 WHERE T1.MO_NUMBER = :moNumber  AND T1.DATA_AUTH = :dataAuth ";

						List<WmsLockstockDetail> stockDetialList1 = daoSupport.queryForBeanList(sql1 + " AND T1.ITEM_CODE_ID = :itemCodeId AND T1.WH_ID = :whCode ",
								paramMap, WmsLockstockDetail.class);
						if (stockDetialList1.isEmpty()) {
							lockstockDetail.setCreateUser(userId);
							lockstockDetail.setCreateTime(new Date());
							daoSupport.insert(lockstockDetail);
							TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DETAIL", dataAuth, userId, "", "1",
									new Gson().toJson(lockstockDetail), "com.more.mes.base.wms.lockstock.BussLockStock",
									lockstockDetail.getId(), "1");
						} else {
							lockstockDetail.setEditUser(userId);
							lockstockDetail.setEditTime(new Date());
							lockstockDetail.setId(stockDetialList1.get(0).getId());
							daoSupport.update(lockstockDetail);
							TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DETAIL", dataAuth, userId, "", "2",
									new Gson().toJson(lockstockDetail), "com.more.mes.base.wms.lockstock.BussLockStock",
									lockstockDetail.getId(), "1");
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("齐套分析锁定异常：", e);
			return Result.fail("锁定失败");
		}
		return Result.success("锁定成功");
	}

	/**
	 *
	 * 齐套分析解锁
	 *
	 * @param dataAuth
	 * @param userId
	 * @param docNoStr    解锁的明细单据号数组
	 * @param docStr      解锁的明细单据号ID数组
	 * @param itemCodeStr 解锁的明细单据号对应的物料料号数组(使用ID就可以不用这个)
	 * @return
	 */
	public Response unlock(String dataAuth, String userId, JSONArray docNoStr, JSONArray docStr,
			JSONArray itemCodeStr) {
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("dataAuth", dataAuth);
		// 先判断单据状态
		try {
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			// 修改锁定单信息
			for (int i = 0; i < docStr.length(); i++) {
				String detailId = StrKit.toString(docStr.get(i));				
				WmsLockstockDetail wmsLockstockDetail = daoSupport.find(detailId,WmsLockstockDetail.class);
				wmsLockstockDetail.setDocStatus("2");
				wmsLockstockDetail.setEditUser(userId);
				wmsLockstockDetail.setEditTime(new Date());
				daoSupport.update(wmsLockstockDetail);
				TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DETAIL", dataAuth, userId, "", "2",
						new Gson().toJson(wmsLockstockDetail), "com.more.mes.base.wms.lockstock.BussLockStock",
						wmsLockstockDetail.getId(), "1");
				String docNo = wmsLockstockDetail.getDocNo();
				IWrapper<WmsLockstockDetail> wrapper = WrapperBuilder.create(WmsLockstockDetail.class);
				wrapper.eq(WmsLockstockDetail::getDocNo, docNo)
				.eq(WmsLockstockDetail::getDataAuth, dataAuth)
				.eq(WmsLockstockDetail::getDocStatus, "1");
				List<WmsLockstockDetail> wmsLockstockDetails = daoSupport.queryForBeanList(wrapper);
				if (wmsLockstockDetails.size() == 0) {
					IWrapper<WmsLockstockDoc> wrapper2 = WrapperBuilder.create(WmsLockstockDoc.class);
					wrapper2.eq(WmsLockstockDoc::getDocNo, docNo)
					.eq(WmsLockstockDoc::getDataAuth, dataAuth);
					WmsLockstockDoc wmsLockstockDoc = daoSupport.queryForBean(wrapper2);
					wmsLockstockDoc.setEditUser(userId);
					wmsLockstockDoc.setEditTime(new Date());
					wmsLockstockDoc.setDocStatus("2");
					wmsLockstockDoc.setUnlockEmp(userId);
					wmsLockstockDoc.setUnlockTime(new Date());
					daoSupport.update(wmsLockstockDoc);
					TableOperateLoger.SaveTablerOperateLog("T_WMS_LOCKSTOCK_DOC", dataAuth, userId, "", "2",
							new Gson().toJson(wmsLockstockDoc), "com.more.mes.base.wms.lockstock.BussLockStock",
							wmsLockstockDoc.getId(), "1");
				}
				
				
			}
		} catch (Exception e) {
			log.error("齐套分析解锁异常：", e);
			return Result.fail("解锁失败");
		}
		return Result.success("解锁成功");
	}

}

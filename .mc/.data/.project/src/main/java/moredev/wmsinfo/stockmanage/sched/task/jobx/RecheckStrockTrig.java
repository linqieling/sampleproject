
package moredev.wmsinfo.stockmanage.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.util.db.EnumDbType;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;

/**
 * @ClassName 库存复检触发器
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月15日下午1:48:48
 */
public class RecheckStrockTrig implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	private static final Logger LOGGER = LoggerFactory.getLogger(RecheckStrockTrig.class);
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		// TODO
		try {
			String itemCode = "";
			String itemId = "";
			String dataAuth = "";
			String whId = "";
			String itemLot = "";
			String isInspect = "";
			String qcStatus = "";
			String districtId = "";
			String storageId = "";
			String poDoc = "";
			String iqcDoc = "";
			String poDocId = "";
			String qty = "";
			String itemSn = "";
			BigDecimal sumQty = new BigDecimal(0);
			String userId = "";
			String loginName = "";
			String dept = "";
			List<Map<String, Object>> resultList = new ArrayList<>();
			// 库存超期物料
			List<Map<String, Object>> recheckItemList = getRecheckItemList();
			// 2023/10/10 psp 当一个物料SN已经存在检验单中，并且检验单未审核，则触发器不需要对该SN重复生成检验单
			// T_QM_INSPECT_INFO 检验单信息 ， T_QM_INSPECT_PARENT_INFO 检验样本信息
			// 1.查询已审核状态之前的IQC检验单下的所有SN信息
			String selectItemSnSql = "SELECT DISTINCT\r\n" +
			                          "item_sn \r\n" +
			                          "FROM\r\n" +
			                          "T_QM_INSPECT_PARENT_INFO \r\n" +
			                          "WHERE\r\n" +
			                          "doc_id IN ( SELECT id FROM T_QM_INSPECT_INFO WHERE TEST_STEP = '1' AND status IN ( '1', '2', '3', '4' ) )";

			List<Map<String, Object>> itemSnList = ServiceFacade.getDaoSupport().queryForMapList(selectItemSnSql);
			Iterator<Map<String, Object>> iterator = recheckItemList.iterator();
			while (iterator.hasNext()) {
			    Map<String, Object> recheckItem = iterator.next();
			    boolean exists = false;
			    for (Map<String, Object> itemSnMap : itemSnList) {
			        if (StrKit.toString(recheckItem.get("ITEM_SN")).equals(StrKit.toString(itemSnMap.get("ITEM_SN")))) {
			            exists = true;
			            break;
			        }
			    }
			    if (exists) {
			        iterator.remove();
			    }
			}
			resultList.addAll(recheckItemList);

			LOGGER.info("库存复检:" + this.getClass(), resultList.toString());
			if (CollKit.isNotEmpty(resultList)) {
				for (int i = 0; i < resultList.size(); i++) {
					qty = StrKit.toString(resultList.get(i).get("ITEM_QTY"));// 物料数量
					itemSn = StrKit.toString(resultList.get(i).get("ITEM_SN")); // 物料SN
					itemLot = StrKit.toString(resultList.get(i).get("ITEM_LOT")); // 物料
					isInspect = StrKit.toString(resultList.get(i).get("IS_INSPECT")); // 是否送检
					qcStatus = StrKit.toString(resultList.get(i).get("QC_STATUS")); // 品质状态
					districtId = StrKit.toString(resultList.get(i).get("DISTRICT_ID")); // 库区编码
					storageId = StrKit.toString(resultList.get(i).get("STORAGE_ID")); // 库位编码
					if (StrKit.isBlank(qty)) {
						qty="0";
					}	
					// psp 2023-9-27  注:估计写的统计复检单数量 - 当前方案复检次数 > -1  ,这段代码现在无用，逻辑不太对，后续优化复检方案看怎么做，在更改 
//					BigDecimal num = new BigDecimal(0);
//					Map<String, Object> numMap = BussRecheckTrigInfo.checkTimes(itemSn, dataAuthStr);
//					if (null != numMap) {
//						if (null != numMap.get("NUM")) {
//							num = (BigDecimal) numMap.get("NUM");
//							if (num.compareTo(new BigDecimal(0)) > -1) {
//								continue;
//							}
//						}
//					}
					if (StrKit.isBlank(dataAuth)) {
						// 复检单号id
						poDocId = IdKit.getSortedID();
						Map<String, Object> map = getUser(resultList.get(i).get("DATA_AUTH").toString());
						userId = map.get("USER_ID").toString();
						dept = map.get("DEPT_ID").toString();
						loginName = map.get("LOGIN_NAME").toString();
						GetSnService gss = new GetSnService();
						// 生成复检单据号
						poDoc = gss.getSnForDocNum("DJ25", null, userId, resultList.get(i).get("DATA_AUTH").toString());
						if (poDoc.substring(0, 2).equals("NG")) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), poDoc);
						}
						//生成检验批
						Object[] reslist = saveBatch(StrKit.toString(resultList.get(i).get("DATA_AUTH")),
								StrKit.toString(resultList.get(i).get("ITEM_CODE")),
								StrKit.toString(resultList.get(i).get("ITEM_CODE_ID")), itemSn, qty, poDoc, "1",
								StrKit.toString(resultList.get(i).get("WH_ID")), dept, loginName, "zh_CN");
						// 结果
						String res = (String) reslist[1]; 
						if (res.equals("OK")) {
							// 检验单号
							iqcDoc = (String) reslist[0]; 
						} else {
							throw new Exception(res);
						}
						sumQty = sumQty.add(new BigDecimal(qty));
						String uuid = IdKit.getSortedID();
						// 获取检验单信息
						QmInspectInfo info = getInspectInfo(iqcDoc, resultList.get(i).get("DATA_AUTH").toString());
						info.setSendQty(sumQty);
						ServiceFacade.getDaoSupport().update(info,true);
						// 添加的母本表信息
						//saveInspectParentInfo(uuid, info.getId(), itemSn, qty, userId, dept, resultList.get(i).get("DATA_AUTH").toString());
						// 添加库存复检单物料详情
						saverecheckDocDetail(uuid, poDocId, itemSn, qty,
								StrKit.toString(resultList.get(i).get("DATA_AUTH")), itemLot,
								StrKit.toString(resultList.get(i).get("WH_ID")), isInspect, qcStatus, districtId,
								storageId, userId, dept);
						// 根据物料sn 修改库存信息状态 13待检
						editItemSn("13", itemSn, StrKit.toString(resultList.get(i).get("DATA_AUTH")), userId);
					} else if (dataAuth.equals(StrKit.toString(resultList.get(i).get("DATA_AUTH")))
							&& whId.equals(StrKit.toString(resultList.get(i).get("WH_ID")))
							&& itemCode.equals(StrKit.toString(resultList.get(i).get("ITEM_CODE")))) {
						sumQty = sumQty.add(new BigDecimal(qty));
						String uuid = IdKit.getSortedID();
						// 获取检验单信息
						QmInspectInfo info = getInspectInfo(iqcDoc, dataAuth);
						info.setSendQty(sumQty);
						ServiceFacade.getDaoSupport().update(info,true);
//						Map<String, Object> map = getUser(dataAuthStr);
//						userId = StrKit.toString(map.get("USER_ID").toString());
//						dept = StrKit.toString(map.get("DEPT_ID").toString());
						// 添加的母本表信息
						saveInspectParentInfo(uuid, info.getId(), itemSn, qty, userId, dept, dataAuth);

						
						saverecheckDocDetail(uuid, poDocId, itemSn, qty, dataAuth, itemLot, whId, isInspect,
								qcStatus, districtId, storageId, userId, dept);// 添加库存复检单物料详情
						editItemSn("13", itemSn, dataAuth, userId); // 根据物料sn 修改库存信息状态 13待检
					} else {
						// 添加库存复检单据
						saveRecheckDoc(poDocId, poDoc, iqcDoc, "1", itemCode, sumQty, "1", userId, dept, dataAuth,
								itemId);
						//参数重置
						dataAuth = StrKit.toString(resultList.get(i).get("DATA_AUTH"));
						itemCode = StrKit.toString(resultList.get(i).get("ITEM_CODE"));
						whId = StrKit.toString(resultList.get(i).get("WH_ID"));
						itemId =StrKit.toString(resultList.get(i).get("ITEM_CODE_ID"));
						sumQty=new BigDecimal(0);
						poDocId = IdKit.getSortedID();
						Map<String, Object> map = getUser(StrKit.toString(resultList.get(i).get("DATA_AUTH")));
						userId = StrKit.toString(map.get("USER_ID").toString());
						loginName = StrKit.toString(map.get("LOGIN_NAME").toString());
						dept = StrKit.toString(map.get("DEPT_ID").toString());
						GetSnService gss = new GetSnService();
						// 生成复检单据号
						poDoc = gss.getSnForDocNum("DJ25", null, userId, dataAuth);	
						if (poDoc.substring(0, 2).equals("NG")) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), poDoc);
						}
						sumQty = sumQty.add(new BigDecimal(qty));
						Object[] reslist = saveBatch(dataAuth, itemCode, itemId, itemSn, qty, poDoc, "1", whId, dept,
								loginName, "zh_CN");
						String res = (String) reslist[1]; // 结果
						if (res.equals("OK")) {
							iqcDoc = (String) reslist[0]; // 检验单号
						}else {
							throw new Exception(res);
						}
						
						String uuid = IdKit.getSortedID();
						// 获取检验单信息
						QmInspectInfo info = getInspectInfo(iqcDoc, dataAuth);
						info.setSendQty(sumQty);
						ServiceFacade.getDaoSupport().update(info,true);
						// 添加的母本表信息
						//saveInspectParentInfo(uuid, info.getId(), itemSn, qty, userId, dept, dataAuth);
						// 添加库存复检单物料详情
						saverecheckDocDetail(uuid, poDocId, itemSn, qty, dataAuth, itemLot, whId, isInspect,
								qcStatus, districtId, storageId, userId, dept);
						// 根据物料sn 修改库存信息状态 13待检
						editItemSn("13", itemSn, dataAuth, userId); 
					}
					
					
					if (StrKit.isBlank(dataAuth)) {
						dataAuth = StrKit.toString(resultList.get(i).get("DATA_AUTH"));
					}
					if (StrKit.isBlank(itemCode)) {
						itemCode = StrKit.toString(resultList.get(i).get("ITEM_CODE"));
					}
					if (StrKit.isBlank(itemId)) {
						itemId = StrKit.toString(resultList.get(i).get("ITEM_CODE_ID"));
					}
					if (StrKit.isBlank(whId)) {
						whId = StrKit.toString(resultList.get(i).get("WH_ID"));
					}
				}
							
				if(!StrKit.isBlank(poDocId)) {
					// 添加库存复检单据
					saveRecheckDoc(poDocId, poDoc, iqcDoc, "1", itemCode, sumQty, "1", userId, dept, dataAuth, itemId);
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			LOGGER.error("操作失败:" + this.getClass(), e);
		}
	}

	public List<Map<String, Object>> getRecheckItemList() {
		// TODO Auto-generated method stub
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql = "select\r\n" + "	AA.*\r\n" + "from\r\n" + "	(\r\n" + "	select\r\n"
					+ "		distinct T3.ID,\r\n" + "		T3.ITEM_SN,\r\n" + "		T3.ITEM_QTY,\r\n"
					+ "		T3.DATA_AUTH,\r\n" + "		T3.STATUS,\r\n" + "		T3.WH_ID,\r\n"
					+ "		T3.DISTRICT_ID,\r\n" + "		T3.STORAGE_ID,\r\n" + "		T3.ITEM_LOT,\r\n"
					+ "		T3.IS_INSPECT,\r\n" + "		TT.ITEM_CODE,\r\n" + "		TT.ID as ITEM_CODE_ID,\r\n"
					+ "		TT.ITEM_NAME,\r\n" + "		T3.QC_STATUS,\r\n"
					+ "		TO_CHAR(coalesce(T3.INSPECT_TIME,\r\n"
					+ "		T3.INSTOCK_TIME)::TIMESTAMP + (T1.cycle || ' day')::interval,\r\n"
					+ "		'YYYY-MM-DD HH24:MI:SS') as INSPECTLIMIT,\r\n" + "		T3.SUPPLIER_ID,\r\n"
					+ "		T4.SUPPLIER_NAME,\r\n" + "		T3.CUST_ID,\r\n" + "		T5.CUSTOMER,\r\n"
					+ "		TO_CHAR(T3.INSPECT_TIME,\r\n" + "		'YYYY-MM-DD HH24:MI:SS') as INSPECT_TIME,\r\n"
					+ "		TO_CHAR(T3.INSTOCK_TIME,\r\n" + "		'YYYY-MM-DD HH24:MI:SS') as INSTOCK_TIME,\r\n"
					+ "		T6.AREA_NAME as WHNAME,\r\n" + "		T7.AREA_NAME as DISTRICTNAME,\r\n"
					+ "		T8.AREA_NAME as STORAGENAME,\r\n" + "		case\r\n"
					+ "			when (date_part('day', coalesce(T3.INSPECT_TIME,\r\n"
					+ "			T3.INSTOCK_TIME)-NOW())) + T1.cycle >= 0 then '0'\r\n"
					+ "			when (date_part('day', coalesce(T3.INSPECT_TIME,\r\n"
					+ "			T3.INSTOCK_TIME) - NOW())) + T1.cycle < 0 then '1'\r\n" + "		end as ISOVER \r\n"
					+ "	from\r\n" + "		T_WMS_RECHECK_SCHEME T1\r\n" + "	left join T_CO_ITEM_EXTEND T2 on\r\n"
					+ "		T1.ID = T2.RECHECK_ID\r\n" + "		and T2.DATA_AUTH = T1.DATA_AUTH\r\n"
					+ "	left join T_CO_ITEM TT on\r\n" + "		TT.ID = T2.ITEM_ID\r\n"
					+ "		and T2.DATA_AUTH = T1.DATA_AUTH\r\n" + "	left join T_WMS_STOCK_INFO T3 on\r\n"
					+ "		T3.ITEM_CODE_ID = T2.ITEM_ID\r\n" + "		and T2.DATA_AUTH = T3.DATA_AUTH\r\n"
					+ "	left join T_CO_SUPPLIER T4 on\r\n" + "		T3.SUPPLIER_ID = T4.ID\r\n"
					+ "		and T3.DATA_AUTH = T4.DATA_AUTH\r\n" + "	left join T_CO_CUSTOMER T5 on\r\n"
					+ "		T3.CUST_ID = T5.ID\r\n" + "		and T3.DATA_AUTH = T5.DATA_AUTH\r\n"
					+ "	left join T_WMS_AREA T6 on\r\n" + "		T3.WH_ID = T6.ID\r\n"
					+ "	left join T_WMS_AREA T7 on\r\n" + "		T3.DISTRICT_ID = T7.ID\r\n"
					+ "	left join T_WMS_AREA T8 on\r\n" + "		T3.STORAGE_ID = T8.ID\r\n" + "	where\r\n"
					+ "		T3.ITEM_SN is not null\r\n" + "		and T3.STATUS = '2'\r\n"
					+ "		and not exists (\r\n" + "		select\r\n" + "			1\r\n" + "		from\r\n"
					+ "			T_QM_RECHECK_DETAIL TI\r\n" + "		left join T_QM_RECHECK_DOC TT on\r\n"
					+ "			TI.DOC_ID = TT.ID\r\n" + "		left join T_QM_INSPECT_INFO TR on\r\n"
					+ "			TT.TEST_DOC = TR.DOC_NO\r\n" + "			and TT.DATA_AUTH = TR.DATA_AUTH\r\n"
					+ "		where\r\n" + "			TR.STATUS not in ('6', '5')\r\n"
					+ "				and TI.ITEM_SN = T3.ITEM_SN ) ) as AA\r\n" + "where\r\n" + "	AA.isover = '1' ORDER BY AA.DATA_AUTH, AA.ITEM_CODE, AA.WH_ID";
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql);
			return list;

		} else {
			String sql = "select *\n" + 
					"from (\n" + 
					"    SELECT DISTINCT T3.ID, T3.ITEM_SN, T3.ITEM_QTY, T3.DATA_AUTH, T3.STATUS,\n" + 
					"           T3.WH_ID, T3.DISTRICT_ID, T3.STORAGE_ID, T3.ITEM_LOT,\n" + 
					"           T3.IS_INSPECT, TT.ITEM_CODE, TT.ID ITEM_CODE_ID, TT.ITEM_NAME, T3.QC_STATUS, T1.CYCLE,\n" + 
					"           TO_CHAR(COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE, 'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT,\n" + 
					"           T3.SUPPLIER_ID, T4.SUPPLIER_NAME, T3.CUST_ID, T5.CUSTOMER,\n" + 
					"           TO_CHAR(T3.INSPECT_TIME, 'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,\n" + 
					"           TO_CHAR(T3.INSTOCK_TIME, 'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,\n" + 
					"           T6.AREA_NAME AS WHNAME, T7.AREA_NAME AS DISTRICTNAME, T8.AREA_NAME AS STORAGENAME,\n" + 
					"           CASE WHEN COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE - SYSDATE >= 0 THEN '0'\n" + 
					"                WHEN COALESCE(T3.INSPECT_TIME, T3.INSTOCK_TIME) + T1.CYCLE - SYSDATE < 0 THEN '1' END ISOVER\n" + 
					"    FROM T_WMS_RECHECK_SCHEME T1\n" + 
					"    LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID = T2.RECHECK_ID AND T2.DATA_AUTH = T1.DATA_AUTH\n" + 
					"    LEFT JOIN T_CO_ITEM TT ON TT.ID = T2.ITEM_ID AND T2.DATA_AUTH = T1.DATA_AUTH\n" + 
					"    LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID = T2.ITEM_ID AND T2.DATA_AUTH = T3.DATA_AUTH\n" + 
					"    LEFT JOIN T_CO_ITEM_SN_INFO snInfo ON T3.ITEM_SN=snInfo.ITEM_SN\n" + 
					"    LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID = T4.ID AND T3.DATA_AUTH = T4.DATA_AUTH\n" + 
					"    LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID = T5.ID AND T3.DATA_AUTH = T5.DATA_AUTH\n" + 
					"    LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID = T6.ID\n" + 
					"    LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID = T7.ID\n" + 
					"    LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID = T8.ID\n" + 
					"    WHERE T3.ITEM_SN IS NOT NULL \n" + 
					"		AND T3.STATUS = '2' \n" + 
					"		AND NOT EXISTS (\n" + 
					"				SELECT 1\n" + 
					"				FROM T_QM_RECHECK_DETAIL TI\n" + 
					"				LEFT JOIN T_QM_RECHECK_DOC TT ON TI.DOC_ID = TT.ID\n" + 
					"				LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC = TR.DOC_NO AND TT.DATA_AUTH = TR.DATA_AUTH\n" + 
					"				WHERE TR.STATUS NOT IN ('6', '5') AND TI.ITEM_SN = T3.ITEM_SN\n" + 
					"		)\n" + 
					"		AND T1.TIMES>NVL(snInfo.RECHECK_TIMES, 0)\n" + 
					") \n" + 
					"where isover = '1' ORDER BY DATA_AUTH, ITEM_CODE, WH_ID";
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql);
			return list;
		}
	}

	public Map<String, Object> getUser(String dataAuth) {
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT T2.LOGIN_NAME, T2.ID AS USER_ID, T2.DEPT_ID FROM T_SYS_PARAMETER_INI T "
					+ "LEFT JOIN SY_USER T2 ON T2.LOGIN_NAME = T.VR_VALUE "
					+ "WHERE T.VR_CLASS = 'WMS029' AND T.DATA_AUTH=? limit 1";
		} else {
			sql = "SELECT T2.LOGIN_NAME, T2.ID AS USER_ID, T2.DEPT_ID FROM T_SYS_PARAMETER_INI T "
					+ "LEFT JOIN SY_USER T2 ON T2.LOGIN_NAME = T.VR_VALUE "
					+ "WHERE T.VR_CLASS = 'WMS029' AND T.DATA_AUTH=? AND ROWNUM <= 1";
		}
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, dataAuth);
		return map;
	}

	public Object[] saveBatch(String dataAuth, String itemCode, String itemCodeId, String itemSn, String itemQty,
			String docNo, String testStep, String whcode, String deptId, String loginName, String languages) {
		// TODO Auto-generated method stub
		String proc = "P_QM_SAVE_BATCH"; // 存储过程名
		// 输入参数 inArgIndexValueMap
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, testStep);
		inArgIndexValueMap.put(2, deptId);
		inArgIndexValueMap.put(3, itemCode);
		inArgIndexValueMap.put(4, itemCodeId);
		inArgIndexValueMap.put(5, itemSn);
		inArgIndexValueMap.put(6, itemQty);
		inArgIndexValueMap.put(7, docNo);
		inArgIndexValueMap.put(8, loginName);
		inArgIndexValueMap.put(9, dataAuth);
		inArgIndexValueMap.put(10, whcode);
		//ztf 2023年9月22日  修改"1"->"3"
		inArgIndexValueMap.put(11, "3");
		inArgIndexValueMap.put(12, "3");
		inArgIndexValueMap.put(13, languages);
		// 输出参数outIndexTypeMap
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(14, Types.VARCHAR);
		outIndexTypeMap.put(15, Types.VARCHAR);
		Object[] res = ServiceFacade.getDaoSupport().executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
		return res;
	}

	public void saveInspectParentInfo(String uuid, String iqcDoc, String itemSn, String qty, String userId, String dept,
			String dataAuthStr) {
		QmInspectParentInfo qmInspectParentInfo = new QmInspectParentInfo();
		qmInspectParentInfo.setId(uuid);
		qmInspectParentInfo.setDocId(iqcDoc); // 检验单号
		qmInspectParentInfo.setItemSn(itemSn); // 物料号
		qmInspectParentInfo.setItemQty(new BigDecimal(qty)); // 物料数量
		qmInspectParentInfo.setCreateTime(DateKit.currentTime()); // 创建时间
		qmInspectParentInfo.setCreateUser(userId); // 创建人
		qmInspectParentInfo.setDeptId(dept);
		qmInspectParentInfo.setDataAuth(dataAuthStr);
		ServiceFacade.getDaoSupport().insert(qmInspectParentInfo);

	}

	public void saverecheckDocDetail(String uuid, String poDocId, String itemSn, String qty, String dataAuthStr,
			String itemLot, String whCodeStr, String isInspect, String qcStatus, String districtCode,
			String storageCode, String userId, String dept) {
		RecheckDetail recheckDetail = new RecheckDetail();
		recheckDetail.setId(uuid);
		recheckDetail.setDocId(poDocId);
		recheckDetail.setItemQty(new BigDecimal(qty));
		recheckDetail.setDataAuth(dataAuthStr);
		recheckDetail.setItemSn(itemSn);
		recheckDetail.setItemLot(itemLot);
		recheckDetail.setWhId(whCodeStr);
		recheckDetail.setIsInspect(isInspect);
		recheckDetail.setQcStatus(qcStatus);
		recheckDetail.setDistrictId(districtCode);
		recheckDetail.setStorageId(storageCode);
		recheckDetail.setCreateTime(DateKit.currentTime());
		recheckDetail.setCreateUser(userId);
		recheckDetail.setDeptId(dept);
		ServiceFacade.getDaoSupport().insert(recheckDetail);
	}

	public void editItemSn(String status, String itemSn, String dataAuthStr, String userId) {
		String sql = "UPDATE T_WMS_STOCK_INFO SET STATUS=?,EDIT_USER=?,EDIT_TIME = sysdate  WHERE ITEM_SN = ? AND DATA_AUTH = ? ";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "UPDATE T_WMS_STOCK_INFO SET STATUS=?,EDIT_USER=?,EDIT_TIME = now()  WHERE ITEM_SN = ? AND DATA_AUTH = ? ";
		}
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { status, userId, itemSn, dataAuthStr });

	}

	public void saveRecheckDoc(String poDocId, String poDoc, String iqcDoc, String testStep, String itemCode,
			BigDecimal sumQty, String docSource, String userId, String dept, String dataAuthStr, String itemId) {
		// TODO Auto-generated method stub
		RecheckDoc recheckDoc = new RecheckDoc();
		recheckDoc.setId(poDocId);
		recheckDoc.setDocNo(poDoc);
		recheckDoc.setTestDoc(iqcDoc);
		recheckDoc.setTestStep(testStep);
		// recheckDoc.setItemCode(itemCode);
		recheckDoc.setItemQty(sumQty);
		recheckDoc.setDocSource(docSource);
		recheckDoc.setDataAuth(dataAuthStr);
		recheckDoc.setCreateTime(DateKit.currentTime());
		recheckDoc.setCreateUser(userId);
		recheckDoc.setItemCodeId(itemId);
		recheckDoc.setMemo("库存复检触发器生成的");
		recheckDoc.setDeptId(dept);
		ServiceFacade.getDaoSupport().insert(recheckDoc);
	}

	public static QmInspectInfo getInspectInfo(String docNo, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT * FROM T_QM_INSPECT_INFO " + " WHERE 1=1 ";
		if (StrKit.isNotBlank(docNo)) {
			sql += " AND DOC_NO =:docNo";
			map.put("docNo", docNo);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH =:dataAuth";
			map.put("dataAuth", dataAuth);
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, map, QmInspectInfo.class);
	}

}

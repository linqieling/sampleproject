package moredev.suhpack;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.mesinfo.productionplan.productiontasks.model.entity.MidGroupStatistic;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhclass.equipment.model.entity.ScHbEm;
import moredev.suhclass.productclass.model.entity.ScEmBadLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;

/**
 *
 * 保存电测信息
 * 
 * @author 李帝光 2025-07-29 
 */
@RestController
public class SaveElectricalTestDataImpl implements IHttpService<Object> {
	Logger LOGGER = LoggerFactory.getLogger(this.getClass());
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String dataList = context.parseRequestBodyAsJson();
		// 数据库事务  
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();

			JSONObject jsonObject = (JSONObject) JSONObject.parse(dataList);
			List<ScHbEm> list = new ArrayList<ScHbEm>();
			JSONArray jsonArray = JSONArray.parseArray(jsonObject.getString("data"));
			ScHbEm em; 
			for (Object obj : jsonArray) {
				em = new ScHbEm();
				JSONObject content = (JSONObject) JSONObject.parse(obj.toString());
				em.setId(SyncBase.GetUUid());
				em.setDeptId("5f374e50f4b14de2b43227335901bbf2");
				em.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
				em.setCreateTime(new Date());
				em.setDataAuth("FA174AFF136D496A87B65443D22357E3");
				em.setDataVersion(new Long("0"));
				em.setTestId(new BigDecimal(content.getIntValue("ID")));
				em.setCounter(content.getString("COUNTER"));
				em.setDelSpaceSn(content.getString("del_space_sn"));
				em.setTestresult(content.getString("TestResult"));
				em.setOStest(content.getString("O_STest"));
				em.setCondtest(content.getString("CondTest"));
				em.setYuanjiantest(content.getString("YuanjianTest"));
				em.setIrTest(content.getString("IR_Test"));
				em.setAcwtest(content.getString("ACWTest"));
				em.setCondinttest(content.getString("CondIntTest"));
				em.setOsInttest(content.getString("OS_IntTest"));
				em.setIntopentest(content.getString("IntOpenTest"));
				em.setTestcontroler(content.getString("TestControler"));
				em.setTestdate(SyncBase.strParseDate(content.getString("TestDate")));
				em.setTestfilenumber(content.getString("TestFileNumber"));
				em.setTestfilename(content.getString("TestFileName"));
				em.setTemperature(content.getString("Temperature"));
				em.setEquipmentnumber(content.getString("EquipmentNumber"));
				em.setRepair(content.getString("Repair"));
				em.setAppearcheck(content.getString("AppearCheck"));
				em.setCustomname(content.getString("CustomName"));
				em.setOrdernum(content.getString("OrderNum"));
				em.setMaterialcode(content.getString("MaterialCode"));
				em.setItemsValue(content.getString("Items_Value"));
				em.setLeak(content.getString("Leak"));
				em.setHighfreq(content.getString("HighFreq"));
				list.add(em);

				// 检验是否需要电测过站
				String emSn = content.getString("COUNTER");
				String testResult = content.getString("TestResult");
				isVoltage(emSn, testResult, "9bcd35c44e074006a8d1e15e509f518c");
			}

			ServiceFacade.getDaoSupport().insertBatch(list);
			resultMap.put("code", "1");
			resultMap.put("msg", "保存成功");
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			resultMap.put("code", "-1"); 
			resultMap.put("msg", "保存出现异常，请联系MES人员！");
			transactionManager.rollback(transactionStatus);
			return Result.fail("1","保存出现异常，请联系MES人员！",null);
//			LOGGER.error("[保存电测信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
		}
		return Result.success(resultMap);
	}

	/**
	 * 林茄玲 检验是否需要电测过站
	 * 
	 * @param emSn 2025-09-26
	 * @return
	 */
	public boolean isVoltage(String emSn, String testResult, String userId) {
		LOGGER.info("[进入验证是否需要电测接口] emSn:------------------》" + emSn);

		// testResult：OK或者NG
		// 判断是否为制令单条码
		String sql = "SELECT t1.id,t3.mo_number,t3.model_code_id,t3.area_id as parent_id,t3.id as mo_id,t4.group_code,t4.pro_qty,t4.repair_status,t4.next_group_code,t5.tech_id,t5.group_real_seq,t5.tech_id,t6.id as last_area_id,t5.id as last_group_id "
				+ "FROM T_SC_EM_PRINT t1 " + "LEFT JOIN t_wip_tracking t4 on t1.em_sn = t4.pro_sn "
				+ "LEFT JOIN t_pm_mo_base t3 on t4.mo_number = t3.mo_number "
				+ "LEFT JOIN t_co_technics_route_group t5 on t5.tech_id = t3.tech_id and t5.group_code = t4.group_code "
				+ "LEFT JOIN t_co_area t6 on t6.group_code = t5.group_code " + "where t1.em_sn = ?";

		List<Map<String, Object>> scEmList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { emSn });

		if (scEmList != null && scEmList.size() > 0 && scEmList.get(0).get("mo_id") != null) {
			// 获取当前工序信息 group_id,area_id,area_sn
			BigDecimal groupRealSeqBigDecimal = (BigDecimal) scEmList.get(0).get("group_real_seq");
			// 贴对标打印产品标签
			int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
			String tech_id = (String) scEmList.get(0).get("tech_id");
			String last_group_id = (String) scEmList.get(0).get("last_group_id");
			String last_area_id = (String) scEmList.get(0).get("last_area_id");
			String parentId = (String) scEmList.get(0).get("parent_id");
			String sql1 = "SELECT t1.id as group_id,t1.group_code,t1.group_name,t2.id as area_id,t2.area_sn "
					+ "FROM t_co_technics_route_group t1 " + "LEFT JOIN t_co_area t2 on t1.group_code = t2.group_code "
					+ "where t1.group_real_seq = ? AND t1.tech_id = ? AND t2.PARENT_ID = ?";
			List<Map<String, Object>> groupList = ServiceFacade.getDaoSupport().queryForMapList(sql1,
					new Object[] { group_real_seq, tech_id, parentId });

			if (groupList != null && groupList.size() > 0) {
				String group_id = (String) groupList.get(0).get("group_id");// t_co_technics_route_group的ID
				String group_name = (String) groupList.get(0).get("group_name");
				String area_id = (String) groupList.get(0).get("area_id");
				String area_sn = (String) groupList.get(0).get("area_sn");

				LOGGER.info("[保存汇博电测信息接口] emSn: ------------------》" + emSn);
				LOGGER.info("[保存汇博电测信息接口] testResult: ------------------》" + testResult);
				LOGGER.info("[保存汇博电测信息接口] scEmList: ------------------》" + scEmList);
				LOGGER.info("[保存汇博电测信息接口] group_id ------------------》" + group_id);
				LOGGER.info("[保存汇博电测信息接口] area_id: ------------------》" + area_id);
				LOGGER.info("[保存汇博电测信息接口] area_sn: ------------------》" + area_sn);
				LOGGER.info("[保存汇博电测信息接口] last_group_id: ------------------》" + last_group_id);
				LOGGER.info("[保存汇博电测信息接口] last_area_id: ------------------》" + last_area_id);

				if (group_name.contains("包装")) {
					return true;
				}

				// 检测当前工序是电测或者电测重测并且是OK
//				String sql2 = "SELECT * FROM t_wip_tracking WHERE pro_sn = ? AND group_id = ? AND ng_qty = 1";
				String sql2 = "SELECT * FROM t_wip_tracking t "
						+ "LEFT JOIN t_co_technics_route_group t2 ON t2.id = t.group_id "
						+ "WHERE t.pro_sn = ? AND t.group_id = ? AND t.ng_qty = 1 AND t2.group_name LIKE '%电测%'  AND repair_status = '1' ";
				List<Map<String, Object>> wipLotList = ServiceFacade.getDaoSupport().queryForMapList(sql2,
						new Object[] { emSn, last_group_id });

				//如果当前工序是对标，上一道工序异常，这里再帮它过一下
				if (group_name.contains("电测") || (wipLotList != null && wipLotList.size() > 0 && testResult.equals("OK"))) {
					singlePassProce(emSn, testResult, scEmList, group_id, area_id, area_sn, last_group_id,
							last_area_id, userId);
				}

				if (group_name.contains("电测") || (wipLotList != null && wipLotList.size() > 0 && testResult.equals("OK"))) {
					singlePassProce(emSn, testResult, scEmList, group_id, area_id, area_sn, last_group_id,
							last_area_id, userId);
				}
			}
		}

		return true;

	}

	/**
	 * 林茄玲 单条电测过站
	 * 
	 * @param sn
	 * @param testResult
	 * @param list
	 * @return
	 */
	public Map<String, Object> singlePassProce(String sn, String testResult, List<Map<String, Object>> list,
			String group_id, String area_id, String area_sn, String last_group_id, String last_area_id, String user_id) {
		LOGGER.info("[单条电测过站接口] sn: ------------------》" + sn);
		LOGGER.info("[单条电测过站接口] testResult: ------------------》" + testResult);
		LOGGER.info("[单条电测过站接口] list: ------------------》" + list);
		LOGGER.info("[单条电测过站接口] group_id ------------------》" + group_id);
		LOGGER.info("[单条电测过站接口] area_id: ------------------》" + area_id);
		LOGGER.info("[单条电测过站接口] area_sn: ------------------》" + area_sn);
		LOGGER.info("[单条电测过站接口] last_group_id: ------------------》" + last_group_id);
		LOGGER.info("[单条电测过站接口] last_area_id: ------------------》" + last_area_id);

		// sn是否重新测
		String sql = "";
		sql = "SELECT count(1) FROM t_wip_tracking WHERE pro_sn = ? AND repair_status = '1' AND ng_qty > 0 ";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { sn });

		String moNumber = String.valueOf(list.get(0).get("mo_number"));

		// SN首测不良处理，加不良数量统计
		if (count == 0 && testResult.equals("NG")) {
			ngProcess(moNumber, group_id);
		}

		// 重测并且已经修好的产品，ng不需要处理
		if (count > 0 && testResult.equals("OK")) {
			LOGGER.info("[重测并且已经修好的产品，ng不需要处理]");
			group_id = last_group_id;
			area_id = last_area_id;
			retest(sn, list, moNumber, area_id, area_sn, group_id);
		}
		LOGGER.info("[单条电测过站接口] 过站处理前打印2: ------------------》");
		// 测试后自动过站
		WipTrackingLot lot = new WipTrackingLot();
		lot.setMoId(String.valueOf(list.get(0).get("mo_id")));
		lot.setGroupId(group_id);
		lot.setGroupName(String.valueOf(list.get(0).get("group_name")));
		lot.setWorkStationId(area_id);
		lot.setProSn(sn);
		lot.setReportUser(user_id);
		lot.setWorkTimes(new BigDecimal("0"));
		lot.setRemark("电测");

		if (testResult.equals("NG")) {
			lot.setErrorCode("dc");
			lot.setErrorName("电测不良");
			lot.setNgQty(new BigDecimal("1"));
			lot.setOkQty(new BigDecimal("0"));

		} else {
			lot.setOkQty(new BigDecimal("1"));
		}
		LOGGER.info("[单条电测过站接口] 过站处理前打印: ------------------》");
		// 过站处理
		return saveTracking(lot);

	}

	/**
	 * 首测不良处理
	 */
	public boolean ngProcess(String moNumber, String group_id) {
		String sql = "";
		String sql4 = "SELECT ng_qty FROM T_MID_GROUP_STATISTIC T WHERE T.MO_NUMBER = ? AND T.GROUP_ID = ? ORDER BY create_time DESC LIMIT 1";
		List<Map<String, Object>> groupList1 = ServiceFacade.getDaoSupport().queryForMapList(sql4,
				new Object[] { moNumber, group_id });
		// 判断是否有工序统计单
		if (groupList1 != null && groupList1.size() > 0) {
			int ngQty = 0;
			// 统计实际ok和ng数量
			// 直接获取工序统计表数据经常错误，直接获取过站表ng总数
			String sql5 = "SELECT COALESCE(SUM(ng_qty), 0) FROM T_WIP_TRACKING T WHERE T.MO_NUMBER = ? AND T.GROUP_ID = ?";
			ngQty = ServiceFacade.getDaoSupport().queryForInt(sql5, new Object[] { moNumber, group_id });
			ngQty = ngQty + 1;

			sql = "UPDATE T_MID_GROUP_STATISTIC \n" + "SET NG_QTY = ? \n" + "WHERE MO_NUMBER = ? \n"
					+ "AND GROUP_ID = ? ";
			ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { 0, moNumber, group_id });

			sql = "UPDATE T_MID_GROUP_STATISTIC \n" + "SET NG_QTY = ? \n" + "WHERE ID IN (  \n" + "    SELECT ID \n"
					+ "    FROM T_MID_GROUP_STATISTIC \n" + "    WHERE MO_NUMBER = ? \n" + "      AND GROUP_ID = ? \n"
					+ "    ORDER BY create_time DESC \n" + "    LIMIT 1\n" + ");";

			ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { ngQty, moNumber, group_id });
		} else {
			// 如果第一条为不良，需要创建工序统计记录
			String sql8 = "SELECT * FROM T_MID_GROUP_STATISTIC T WHERE T.MO_NUMBER = ? ORDER BY create_time DESC LIMIT 1";
			List<Map<String, Object>> groupStatisticList = ServiceFacade.getDaoSupport().queryForMapList(sql8,
					new Object[] { moNumber });

			if (groupStatisticList != null && groupStatisticList.size() > 0) {
				String sql9 = "SELECT * FROM T_CO_TECHNICS_ROUTE_GROUP T WHERE T.ID = ?";
				List<Map<String, Object>> groupList2 = ServiceFacade.getDaoSupport().queryForMapList(sql9,
						new Object[] { group_id });
				String groupCode = "";
				String groupName = "";
				if (groupList2 != null && groupList2.size() > 0) {
					groupCode = groupList2.get(0).get("group_code").toString();
					groupName = groupList2.get(0).get("group_name").toString();
				}

				// 当天00:00:00
				Calendar startCal = Calendar.getInstance();
				startCal.setTime(new Date());
				startCal.set(Calendar.HOUR_OF_DAY, 0);
				startCal.set(Calendar.MINUTE, 0);
				startCal.set(Calendar.SECOND, 0);
				startCal.set(Calendar.MILLISECOND, 0);
				Date dayStart = startCal.getTime();
				// 当天23:59:59
				Calendar endCal = Calendar.getInstance();
				endCal.setTime(new Date());
				endCal.set(Calendar.HOUR_OF_DAY, 23);
				endCal.set(Calendar.MINUTE, 59);
				endCal.set(Calendar.SECOND, 59);
				endCal.set(Calendar.MILLISECOND, 0);
				Date dayEnd = endCal.getTime();
//					UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
				String projectNo = groupStatisticList.get(0).get("project_no").toString();
				String areaSn = groupStatisticList.get(0).get("area_sn").toString();

				MidGroupStatistic midGroupStatistic = new MidGroupStatistic();
				midGroupStatistic.setId(SyncBase.GetUUid());
				midGroupStatistic.setDeptId("5f374e50f4b14de2b43227335901bbf2");
				midGroupStatistic.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
				midGroupStatistic.setCreateTime(new Date());
				midGroupStatistic.setDataAuth("FA174AFF136D496A87B65443D22357E3");
				midGroupStatistic.setDataVersion(new Long("0"));
				midGroupStatistic.setMoNumber(moNumber);
				midGroupStatistic.setProjectNo(projectNo);
				midGroupStatistic.setAreaSn(areaSn);
				midGroupStatistic.setGroupCode(groupCode);
				midGroupStatistic.setGroupName(groupName);
				midGroupStatistic.setGroupId(group_id);
				midGroupStatistic.setWorkDate(dayStart);
				midGroupStatistic.setNgQty(new BigDecimal(1));
				midGroupStatistic.setOkQty(new BigDecimal(0));
				midGroupStatistic.setWorkClass("时段1");
				midGroupStatistic.setWorkTime("1");
				midGroupStatistic.setBeginTime(dayStart);
				midGroupStatistic.setEndTime(dayEnd);
				daoSupport.insert(midGroupStatistic);
			}
		}

		return true;
	}

	/**
	 * 重测处理并且ok情况
	 */
	public boolean retest(String sn, List<Map<String, Object>> list, String moNumber, String area_id, String area_sn,
			String last_group_id) {
		LOGGER.info("[重测处理]-list：" + list);
		String sql = "";
		String group_id = "";
		// 自动维修，记录维修信息修改不良状态
		ScEmBadLog emBadLog = new ScEmBadLog();
		emBadLog.setId(SyncBase.GetUUid());
		emBadLog.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		emBadLog.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
		emBadLog.setCreateTime(new Date());
		emBadLog.setDataAuth("FA174AFF136D496A87B65443D22357E3");
		emBadLog.setDataVersion(0L);
		emBadLog.setMoNumber(moNumber);
		emBadLog.setProSn(sn);
		emBadLog.setProQty(String.valueOf(list.get(0).get("pro_qty")));
		emBadLog.setProStatus(String.valueOf(list.get(0).get("repair_status")));
		emBadLog.setWorkStationid(area_id);
		emBadLog.setWorkStationsn(area_sn);
		emBadLog.setErrerCode("dc");
		emBadLog.setModelCodeId(String.valueOf(list.get(0).get("model_code_id")));
		ServiceFacade.getDaoSupport().insert(emBadLog);

		// 删除待维修记录并将状态改回正常
//		sql = "UPDATE t_wip_tracking SET pro_qty = 1,error_flag='0',repair_status='-1',ng_qty = 0 WHERE pro_sn = ? ";
//		sql = "UPDATE t_wip_tracking SET error_flag='0',repair_status='-1' WHERE pro_sn = ? ";
		sql = "UPDATE t_wip_tracking SET error_flag='0',repair_status='-1' ,ng_qty = 0 WHERE pro_sn = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { sn });
		group_id = last_group_id;

		// 重测的良品，加不良品统计
		String sql2 = "SELECT ok_qty,ng_qty FROM T_MID_GROUP_STATISTIC T WHERE T.MO_NUMBER = ? AND T.GROUP_ID = ? ORDER BY create_time DESC LIMIT 1";
		List<Map<String, Object>> groupList = ServiceFacade.getDaoSupport().queryForMapList(sql2,
				new Object[] { moNumber, group_id });
		if (groupList != null && groupList.size() > 0) {
			int ngQty;
			Object val1 = groupList.get(0).get("ng_qty");
			ngQty = val1 == null ? 0 : Integer.parseInt(val1.toString().trim());

			String sql7 = "UPDATE T_MID_GROUP_STATISTIC \n" + "SET NG_QTY = ? \n" + "WHERE ID IN (  \n"
					+ "    SELECT ID \n" + "    FROM T_MID_GROUP_STATISTIC \n" + "    WHERE MO_NUMBER = ? \n"
					+ "      AND GROUP_ID = ? \n" + "    ORDER BY create_time DESC \n" + "    LIMIT 1\n" + ");";

			ServiceFacade.getDaoSupport().executeSQL(sql7, new Object[] { ngQty - 1, moNumber, group_id });

		}
		return true;
	}

	/**
	 * 林茄玲 保存过站信息
	 * 
	 * @param trackingLot
	 * @return
	 */
	public Map<String, Object> saveTracking(WipTrackingLot trackingLot) {
		Map<String, Object> resultMap = new HashMap<>();
		ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
		SaveElectricalMeasurementImpl saveElectricalMeasurementImpl = new SaveElectricalMeasurementImpl();
		String remark = trackingLot.getRemark();
		String userId = trackingLot.getReportUser();

		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
		Map<String, Object> resMap = new HashMap<String, Object>();

		String userSql="SELECT * FROM sy_user WHERE ID=?";
		List<Map<String, Object>> userList=ServiceFacade.getDaoSupport().queryForMapList(userSql,new Object[] {userId});

		String loginName = "admin";
		if (userList!=null && userList.size()>0) {
			loginName = userList.get(0).get("login_name").toString();
		}

		// 校验总数量不能超过前道工序报工良品总数量
		Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
				trackingLot.getGroupId(), dataAuth, trackingLot.getWorkStationId());

		if (groupMap == null || groupMap.size() == 0) {
			resultMap.put("code", "-1");
			resultMap.put("msg", "所选工作中心不属于当前制令单线别");
			return resultMap;
		}
		// 获取当前工序已过站数量
		BigDecimal scQtyTotal = new BigDecimal(0);
		Map<String, Object> sMap = null;
		sMap = productWorkReportDaoImpl.getPassQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(), dataAuth);
		if (sMap != null && !sMap.isEmpty()) {
			scQtyTotal = null == sMap.get("PASS_QTY") ? new BigDecimal(0)
					: new BigDecimal(sMap.get("PASS_QTY").toString());
		}
		BigDecimal lastOkQtyTotal = new BigDecimal(0);

		scQtyTotal = scQtyTotal.add((null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty())
				.add(null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty()));
		sMap = productWorkReportDaoImpl.getProductlastOkQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(),
				dataAuth);
		String lastGroupCode = "";
		if (sMap != null && !sMap.isEmpty()) {
			lastOkQtyTotal = null == sMap.get("TOTAL_QTY") ? new BigDecimal(0)
					: new BigDecimal(sMap.get("TOTAL_QTY").toString());
			lastGroupCode = sMap.get("group_code").toString();
		}

		Map<String, Object> sMap2 = null;
		sMap2 = productWorkReportDaoImpl.getMoInfo(trackingLot.getMoId(), dataAuth);
		String moNumber = "";
		if (sMap2 != null && !sMap2.isEmpty()) {
			moNumber = null == sMap2.get("MO_NUMBER") ? "" : sMap2.get("MO_NUMBER").toString();
		}

		if (remark != "对标标签") {
			String sql = "SELECT plan_qty FROM T_PM_MO_BASE WHERE ID = ?";
			List<Map<String, Object>> list11 = ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { trackingLot.getMoId() });
			BigDecimal planQty = (BigDecimal) list11.get(0).get("plan_qty");

			BigDecimal tempNum = lastOkQtyTotal.subtract(scQtyTotal);
			BigDecimal orderNum = planQty.subtract(scQtyTotal);

			if ((orderNum.compareTo(new BigDecimal(1)) == 0) || (orderNum.compareTo(new BigDecimal(0)) == -1)) {
				//多余贴对标标签结束流程
				if (!"".equals(lastGroupCode)) {
					String sql1 = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE group_code = ? AND mo_number = ? ";
					ServiceFacade.getDaoSupport().executeSQL(sql1, new Object[]{lastGroupCode, moNumber});
				}
			}

//			if ((tempNum.compareTo(new BigDecimal(0)) == -1) || (orderNum.compareTo(new BigDecimal(0)) == -1)) {
//				LOGGER.info("[当前工序过站数之和大于计划数之和]");
//				resultMap.put("code","-1");
//				resultMap.put("msg","当前工序过站数之和大于计划数之和"+ lastOkQtyTotal + "//" + scQtyTotal);
//				return resultMap;
//			}
		}

		// 保存过站信息
		sMap = productWorkReportDaoImpl.getAreaInfo(trackingLot.getWorkStationId(), dataAuth);
		String workStationSn = "";
		if (sMap != null && !sMap.isEmpty()) {
			workStationSn = null == sMap.get("AREA_SN") ? "" : sMap.get("AREA_SN").toString();
		}

		// 判断需要上道工序产品（电测）还是批次（拆标签）
		if (remark == "对标标签" || remark == "批次") {
			Map<String, Object> resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, trackingLot.getProSn(),
					trackingLot.getWorkStationId(), workStationSn, loginName, "zh_CN", moNumber,
					trackingLot.getOkQty() + "", "Y", trackingLot.getGroupId(), trackingLot.getErrorCode(), "",
					trackingLot.getNgQty() + "", "", "", "");
			String res = StrKit.toString(resArr.get("RES"));

			if (res.indexOf("NG") != -1) {
				resultMap.put("code", "-1");
				resultMap.put("msg", res);
				return resultMap;
			}

		} else {
			String res = saveElectricalMeasurementImpl.passSaveSnAct(dataAuth, trackingLot.getProSn(),
					trackingLot.getWorkStationId(), workStationSn, loginName, "zh_CN", moNumber, "N",
					trackingLot.getGroupId(), trackingLot.getErrorCode());

			// 原系统逻辑没有单根维修，维修记录wip_detail重复记录，需要删掉
			String sql = "DELETE FROM T_WIP_DETAIL WHERE PRO_QTY = '1' AND NG_QTY = '1' AND PRO_SN = ? AND DATA_AUTH = ?";
			daoSupport.executeSQL(sql, new Object[] { trackingLot.getProSn(), dataAuth });

			if (res.indexOf("NG") != -1) {
				resultMap.put("code", "-1");
				resultMap.put("msg", res);
				return resultMap;
			}

		}

		resultMap.put("code", "1");
		resultMap.put("msg", "过站成功");
		return resultMap;

	}

}

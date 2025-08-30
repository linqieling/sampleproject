package moredev.suhpack;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import moredev.suhclass.equipment.model.entity.ScHbEm;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;


import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhclass.productclass.model.entity.ScEmBadLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import com.more.fw.api.result.Result;
import sync.SyncBase;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * 保存电测信息
 * @author 李帝光 
 * 2025-07-29
 */
@RestController
public class SaveElectricalTestDataImpl implements IHttpService<Object> {
	Logger LOGGER = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String dataList = context.parseRequestBodyAsJson();
		try{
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

				//ljl 
				String emSn = content.getString("COUNTER");
				LOGGER.info("[保存电测信息接口] 旧数据信息 emSn:------------------》" + emSn);
				String testResult = content.getString("TestResult");//OK或者NG
				//判断是否为制令单条码
				String sql = "SELECT t1.id,t3.mo_number,t3.model_code_id,t3.area_id as parent_id,t3.id as mo_id,t4.group_code,t4.pro_qty,t4.repair_status,t4.next_group_code,t5.tech_id,t5.group_real_seq,t5.tech_id,t6.id as last_area_id,t5.id as last_group_id " +
						"FROM T_SC_EM_PRINT t1 " +
						"LEFT JOIN t_wip_tracking t4 on t1.em_sn = t4.pro_sn " +
						"LEFT JOIN t_pm_mo_base t3 on t4.mo_number = t3.mo_number " +
						"LEFT JOIN t_co_technics_route_group t5 on t5.tech_id = t3.tech_id and t5.group_code = t4.group_code " +
						"LEFT JOIN t_co_area t6 on t6.group_code = t5.group_code " +
						"where t1.em_sn = ?";

				List<Map<String, Object>> scEmList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {emSn});
				LOGGER.info("[保存电测信息接口] 旧数据信息  ------------------》" + scEmList);

				if (scEmList != null && scEmList.size() > 0 && scEmList.get(0).get("mo_id") != null) {
					//获取当前工序信息 group_id,area_id,area_sn
					BigDecimal groupRealSeqBigDecimal = (BigDecimal) scEmList.get(0).get("group_real_seq");
					//贴对标打印产品标签
					int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
					String tech_id = (String) scEmList.get(0).get("tech_id");
					String last_group_id = (String) scEmList.get(0).get("last_group_id");
					String last_area_id = (String) scEmList.get(0).get("last_area_id");
					String parentId = (String) scEmList.get(0).get("parent_id");
					String sql1 = "SELECT t1.id as group_id,t1.group_code,t2.id as area_id,t2.area_sn " +
							"FROM t_co_technics_route_group t1 " +
							"LEFT JOIN t_co_area t2 on t1.group_code = t2.group_code " +
							"where t1.group_real_seq = ? AND t1.tech_id = ? AND t2.PARENT_ID = ?";
					List<Map<String, Object>> groupList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {group_real_seq, tech_id, parentId});
					LOGGER.info("[保存电测信息接口] 新数据信息 ------------------》" + groupList);

					if (groupList != null && groupList.size() > 0) {
						String group_id = (String) groupList.get(0).get("group_id");//t_co_technics_route_group的ID
						String area_id = (String) groupList.get(0).get("area_id");
						String area_sn = (String) groupList.get(0).get("area_sn");
						String group_code = (String) groupList.get(0).get("group_code");

						//如果监测结果是ok，并且已过站，重复电测的不继续过站
						String sql2 = "SELECT * FROM t_wip_tracking WHERE pro_sn = ? AND group_code = ? AND ng_qty = 0";
						List<Map<String, Object>> wipLotList = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[] {emSn, group_code});
						if (wipLotList == null || wipLotList.size() == 0) {
							singlePassProce(emSn, testResult, scEmList, group_id, area_id, area_sn, last_group_id, last_area_id);
						}
					}

				}
			}


			ServiceFacade.getDaoSupport().insertBatch(list);
			resultMap.put("code","1");
			resultMap.put("msg","保存成功");

		}catch (Exception e){
			resultMap.put("code","-1");
			resultMap.put("msg","保存出现异常，请联系MES人员！");
//			LOGGER.error("[保存电测信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
		}
		return Result.success(resultMap);
	}



	/**
	 * 林茄玲
	 * @param sn
	 * @param testResult
	 * @param list
	 * @return
	 */
	public Map<String, Object> singlePassProce(String sn,String testResult, List<Map<String,Object>> list, String group_id, String area_id, String area_sn, String last_group_id, String last_area_id) {
		LOGGER.info("[111拆分保存报工]-222222222222");
		//判断是否不良重新测
		String sql = "SELECT count(1) FROM t_wip_tracking WHERE pro_sn = ? AND repair_status = '1' AND ng_qty > 0 ";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ sn });
		LOGGER.info("[11拆分保存报工]-"+count);
		if (count > 0 && testResult.equals("OK")) {
			//自动维修，记录维修信息修改不良状态
			ScEmBadLog emBadLog = new ScEmBadLog();
			emBadLog.setId(SyncBase.GetUUid());
			emBadLog.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			emBadLog.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
			emBadLog.setCreateTime(new Date());
			emBadLog.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			emBadLog.setDataVersion(0L);
			emBadLog.setMoNumber(String.valueOf(list.get(0).get("mo_number")));
			emBadLog.setProSn(sn);
			emBadLog.setProQty(String.valueOf(list.get(0).get("pro_qty")));
			emBadLog.setProStatus(String.valueOf(list.get(0).get("repair_status")));
			emBadLog.setWorkStationid(area_id);
			emBadLog.setWorkStationsn(area_sn);
			emBadLog.setErrerCode("dc");
			emBadLog.setModelCodeId(String.valueOf(list.get(0).get("model_code_id")));
			ServiceFacade.getDaoSupport().insert(emBadLog);

			//删除待维修记录并将状态改回正常
			sql = "UPDATE t_wip_tracking SET pro_qty = 1,error_flag='0',repair_status='-1',ng_qty = 0 WHERE pro_sn = ? ";
			ServiceFacade.getDaoSupport().executeSQL(sql,new Object[]{ sn });
			group_id = last_group_id;
			area_id = last_area_id;
		}

		//测试后自动过站 
		WipTrackingLot lot = new WipTrackingLot();
		lot.setMoId(String.valueOf(list.get(0).get("mo_id")));
		lot.setGroupId(group_id);
		lot.setGroupName(String.valueOf(list.get(0).get("group_name")));
		lot.setWorkStationId(area_id);
		lot.setProSn(sn);
		lot.setReportUser("92cb9e0ea164219de0530c05a0bec331");
		lot.setWorkTimes(new BigDecimal("0"));
		lot.setRemark("产品");

		if (testResult.equals("NG")){
			lot.setErrorCode("dc");
			lot.setErrorName("电测不良");
			lot.setNgQty(new BigDecimal("1"));
			lot.setOkQty(new BigDecimal("1"));
		}else {
			lot.setOkQty(new BigDecimal("1"));
		}
		return saveTracking(lot);

	}

	/**
	 * 林茄玲
	 * 保存过站信息-批次
	 * @param trackingLot
	 * @return
	 */
	public Map<String,Object> saveTracking(WipTrackingLot trackingLot) {
		LOGGER.info("[拆分保存报工-汇博-过站] ------》 进入过站方法1");
		LOGGER.info("[拆分保存报工]  ---------------------------------getMoId："+trackingLot.getMoId());
		LOGGER.info("[拆分保存报工]  ---------------------------------getGroupId："+trackingLot.getGroupId());
		LOGGER.info("[拆分保存报工]  ---------------------------------getWorkStationId："+trackingLot.getWorkStationId());
		LOGGER.info("[拆分保存报工]  ---------------------------------getOkQty："+trackingLot.getOkQty());


		Map<String,Object> resultMap = new HashMap<>();
		ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
		SaveElectricalMeasurementImpl saveElectricalMeasurementImpl = new SaveElectricalMeasurementImpl();

		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
		Map<String, Object> resMap = new HashMap<String, Object>();

		// 校验总数量不能超过前道工序报工良品总数量 
		Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
				trackingLot.getGroupId(), dataAuth, trackingLot.getWorkStationId());
		LOGGER.info("[拆分保存报工]  55555555555555555--------------------------------groupMap："+groupMap);

		if (groupMap == null || groupMap.size() == 0) {
			LOGGER.info("[保存电测-汇博-过站] ------》 所选工作中心不属于当前制令单线别！");
			resultMap.put("code","-1");
			resultMap.put("msg","所选工作中心不属于当前制令单线别");
			return resultMap;
		} else {
			LOGGER.info("[保存电测-汇博-过站] ------》 所选工作中心属于当前制令单线别！");
		}
		// 获取当前工序已过站数量
		BigDecimal scQtyTotal = new BigDecimal(0);
		Map<String, Object> sMap = null;
		sMap = productWorkReportDaoImpl.getPassQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(), dataAuth);
		if (sMap != null && !sMap.isEmpty()) {
			scQtyTotal = null == sMap.get("PASS_QTY") ? new BigDecimal(0)
					: new BigDecimal(sMap.get("PASS_QTY").toString());
		}
		LOGGER.info("[保存电测-汇博-过站] ------》 88888881111111111！");
		BigDecimal lastOkQtyTotal = new BigDecimal(0);
		LOGGER.info("[保存电测-汇博-过站] -----过站数量：" + trackingLot.getOkQty());

		LOGGER.info("[保存电测-汇博-过站] ------》  88888882222222222！");
		LOGGER.info("[保存电测-汇博-过站] ------》 88888883333333333！");
		scQtyTotal = scQtyTotal
				.add((null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty())
						.add(null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty()));
		LOGGER.info("[保存电测-汇博-过站] ------获取当前工序良品数之和33："+ scQtyTotal);
		sMap = productWorkReportDaoImpl.getProductlastOkQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(),
				dataAuth);
		LOGGER.info("[保存电测-汇博-过站] ------获取上一工序良品数之和11："+ sMap);
		if (sMap != null && !sMap.isEmpty()) {
			lastOkQtyTotal = null == sMap.get("TOTAL_QTY") ? new BigDecimal(0)
					: new BigDecimal(sMap.get("TOTAL_QTY").toString());
		}

		BigDecimal tempNum = lastOkQtyTotal.subtract(scQtyTotal);
		LOGGER.info("[保存电测-汇博-过站] ------获取上一工序良品数之和2222222："+ lastOkQtyTotal);
		LOGGER.info("[保存电测-汇博-过站] ------获取当前工序良品数之和2222222："+ scQtyTotal);
		if (tempNum.compareTo(new BigDecimal(0)) == -1) {
			resultMap.put("code","-1");
			resultMap.put("msg","当前工序过站数之和大于上一工序良品数之和"+ lastOkQtyTotal + "//" + scQtyTotal);
			return resultMap;
		}
		LOGGER.info("[拆分保存报工]  66666666"+trackingLot.getMoId());
		LOGGER.info("[拆分保存报工]  77777777"+trackingLot.getWorkStationId());

		// 保存过站信息
		sMap = productWorkReportDaoImpl.getMoInfo(trackingLot.getMoId(), dataAuth);
		LOGGER.info("[拆分保存报工]  999999999999"+sMap);
		String moNumber = "";
		if (sMap != null && !sMap.isEmpty()) {
			moNumber = null == sMap.get("MO_NUMBER") ? "" : sMap.get("MO_NUMBER").toString();
		}
		sMap = productWorkReportDaoImpl.getAreaInfo(trackingLot.getWorkStationId(), dataAuth);
		String workStationSn = "";
		if (sMap != null && !sMap.isEmpty()) {
			workStationSn = null == sMap.get("AREA_SN") ? "" : sMap.get("AREA_SN").toString();
		}
		LOGGER.info("[保存电测-汇博--过站信息----dataAuth--] ------"+dataAuth);
		LOGGER.info("[保存电测-汇博--过站信息---getProSn--] ------"+trackingLot.getProSn());
		LOGGER.info("[保存电测-汇博--过站信息---getWorkStationId--] ------"+trackingLot.getWorkStationId());
		LOGGER.info("[保存电测-汇博--过站信息---workStationSn--] ------"+workStationSn);
		LOGGER.info("[保存电测-汇博-过站信息---moNumber--] ------"+moNumber);
		LOGGER.info("[保存电测-汇博-过站信息--getOkQty()--] ------"+trackingLot.getOkQty());
		LOGGER.info("[保存电测-汇博-过站信息--getGroupId--] ------"+trackingLot.getGroupId());
		LOGGER.info("[保存电测-汇博-过站信息--getNgQty--] ------"+trackingLot.getNgQty());
		LOGGER.info("[保存电测-汇博-过站信息--getErrorCode--] ------"+trackingLot.getErrorCode());

		//判断需要上道工序产品还是批次
		String remark = trackingLot.getRemark();
		if (remark != "" && remark == "批次") {
			Map<String, Object> resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, trackingLot.getProSn(),
					trackingLot.getWorkStationId(), workStationSn, "admin",
					"zh_CN", moNumber, trackingLot.getOkQty() + "", "Y", trackingLot.getGroupId(),
					trackingLot.getErrorCode(), "", trackingLot.getNgQty() + "", "", "", "");
			String res = StrKit.toString(resArr.get("RES"));
			LOGGER.info("[保存电测-汇博-过站] ------》 {} res："+res);

			if (res.indexOf("NG") != -1) {
				resultMap.put("code","-1");
				resultMap.put("msg",res);
				return resultMap;
			}

		} else {
			String res = saveElectricalMeasurementImpl.passSaveSnAct(dataAuth, trackingLot.getProSn(),
					trackingLot.getWorkStationId(), workStationSn, "admin",
					"zh_CN", moNumber,  "N", trackingLot.getGroupId(),
					trackingLot.getErrorCode());
			LOGGER.info("[保存电测-汇博-过站] ------》 {} res："+res);

			if (res.indexOf("NG") != -1) {
				resultMap.put("code","-1");
				resultMap.put("msg",res);
				return resultMap;
			}

		}

		resultMap.put("code","1");
		resultMap.put("msg","过站成功");
		return resultMap;


	}


}


package moredev.suhpack;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.productionctrl.productioncontrol.productinput.dao.ProductInputBuss;
import moredev.productionctrl.productioncontrol.productinput.model.form.ProductInputForm;
import moredev.suhclass.equipment.model.entity.ScYjEm;
import moredev.suhclass.gatherinfo.model.entity.SuhAirtightInfo;
import moredev.suhclass.gatherinfo.model.entity.SuhElectricalMeasurement;
import moredev.suhclass.productclass.model.entity.ScEmBadLog;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;
import sync.SyncBase;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 保存电测信息
 * @author 苏航
 * 2025-01-07
 */
@RestController
public class SaveElectricalMeasurementImpl implements IHttpService<Object> {

    Logger LOGGER = LoggerFactory.getLogger(this.getClass());
    
    @Override
    public Object exeFunc(IHttpServiceContext context) {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String dataList = context.parseRequestBodyAsJson();
        LOGGER.info("[保存检测信息接口] 进入接口，参数信息 ---------------》"+dataList);
        // 数据库事务 
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try{
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();
            JSONObject jsonObject = JSONObject.parseObject(dataList);
            //JSONObject jsonObject = (JSONObject) JSONObject.parse(dataList);
            //检测类型
            String testType = String.valueOf(jsonObject.getString("testType"));
            switch (testType){
                //中襄电测
                case "1":
                    resultMap = saveElectricalMeasurementInfo(jsonObject);
                    break;
                //气密 
                case "2":
                    resultMap = saveAirtight(jsonObject);
                    break;
                //永捷电测
                case "3":
                    resultMap = saveElectricalMeasurementInfo_yj(jsonObject);
                    break;
                default:
                    resultMap.put("code","-1");
                    resultMap.put("msg","无效测试类型！");
                    break;
            }
            LOGGER.info("[保存电测信息接口] 返回信息 ------------------》" +resultMap);
            if (!resultMap.get("code").equals("1")){
                transactionManager.rollback(transactionStatus);
                resultMap.put("code",resultMap.get("code"));
                resultMap.put("msg",resultMap.get("msg"));
                return Result.fail(resultMap.get("code").toString(),"保存出现异常",resultMap);
            }
        }catch (Exception e){
            resultMap.put("code","-1");
            resultMap.put("msg","保存出现异常，请联系MES人员！");
            LOGGER.error("[保存电测信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
            transactionManager.rollback(transactionStatus);
            return Result.fail("-1","保存出现异常",resultMap);
        }
        transactionManager.commit(transactionStatus);
        return Result.success(resultMap);
    }

    /**
     * 保存气密信息
     * @param jsonObject
     * @return
     */
    public Map<String, Object> saveAirtight(JSONObject jsonObject) throws Exception {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        SuhAirtightInfo airtightInfo = new SuhAirtightInfo();
        String sn = String.valueOf(jsonObject.getString("sn"));
        sn = sn.replace(" ","");
        airtightInfo.setId(SyncBase.GetUUid());
        airtightInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2");
        airtightInfo.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
        airtightInfo.setCreateTime(new Date());
        airtightInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3");
        airtightInfo.setDataVersion(new Long("0"));
        airtightInfo.setTestType(String.valueOf(jsonObject.getString("testType")));
        airtightInfo.setTestTime(SyncBase.strParseDate(jsonObject.getString("startTime")));
        airtightInfo.setPassage(String.valueOf(jsonObject.getString("passage")));
        airtightInfo.setSn(sn);
        airtightInfo.setTestResult(String.valueOf(jsonObject.getString("testValue")));
        airtightInfo.setStressValue(String.valueOf(jsonObject.getString("stressValue")));
        airtightInfo.setTestResult(String.valueOf(jsonObject.getString("testResult")));
        airtightInfo.setUnit(String.valueOf(jsonObject.getString("unit")));
        airtightInfo.setDelay(String.valueOf(jsonObject.getString("delay")));
        airtightInfo.setAeration(String.valueOf(jsonObject.getString("aeration")));
        airtightInfo.setBalance(String.valueOf(jsonObject.getString("balance")));
        airtightInfo.setMeasure(String.valueOf(jsonObject.getString("measure")));
        airtightInfo.setVenting(String.valueOf(jsonObject.getString("venting")));
        airtightInfo.setBalanceMax(String.valueOf(jsonObject.getString("balanceMax")));
        airtightInfo.setBalanceMin(String.valueOf(jsonObject.getString("balanceMin")));
        airtightInfo.setTestMin(String.valueOf(jsonObject.getString("TEST_MIN")));
        ServiceFacade.getDaoSupport().insert(airtightInfo);
        resultMap.put("code","1");
        resultMap.put("msg","保存成功");
        return resultMap;
    }

    /**
     * 保存电测信息 - 永捷
     * @param jsonObject
     * @return
     * @throws ParseException
     */
    public Map<String, Object> saveElectricalMeasurementInfo_yj(JSONObject jsonObject) throws Exception {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        String testBatchNo = String.valueOf(jsonObject.getString("testBatchNo")).trim();//批次号
        String sn = String.valueOf(jsonObject.getString("testSn")).trim();//测试sn
        String testResult = String.valueOf(jsonObject.getString("testResult"));//测试结果
        String deviceNo = String.valueOf(jsonObject.getString("deviceNo"));//设备编号
        deviceNo = "192.168.10.29";
        JSONArray testList = JSONArray.parseArray(jsonObject.getString("testList"));//测试明细
        int isBatch = 0;//是否存在批次
        String sql = "";
        List<Map<String, Object>> list = new ArrayList<>();
        int okQty = 0;//批次数量
        if (StringUtils.isNotBlank(testBatchNo)){
            isBatch = 1;
            //校验批次码
            sql = "SELECT ok_qty,mo_id FROM t_wip_tracking_lot WHERE  pro_sn = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ testBatchNo });
            if (list==null || list.isEmpty()){
                resultMap.put("code","2");
                resultMap.put("msg","保存失败，不存在该批次信息，请检查批次条码是否存在！");
                return resultMap;
            }
            //扫描条码是否为制令单
            sql = "SELECT * FROM t_pm_mo_base WHERE mo_number = ? ";
            List list2 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ testBatchNo });
            if (list2!=null && !list2.isEmpty()){
                resultMap.put("code","2");
                resultMap.put("msg","保存失败，扫描条码为制令单，请扫批次码！");
                return resultMap;
            }
            
            //查询在线制令单
            String moId = list.get(0).get("mo_id").toString();
            sql = "SELECT\n" +
                    "\tCOUNT(1)\n" +
                    "FROM\n" +
                    "\tt_co_device t1 \n" +
                    "\tLEFT JOIN t_co_area_device t2 on t1.id = t2.device_id\n" +
                    "\tLEFT JOIN t_co_area t3 on t2.area_id = t3.id\n" +
                    "\tLEFT JOIN t_pm_mo_online t4 on t3.parent_id = t4.area_id\n" +
                    "WHERE\n" +
                    "\tt1.device_sn = ? \n" +
                    "\tAND t4.mo_number_id = ? ";
            int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ deviceNo, moId});
//            if (count == 0){
//                resultMap.put("code","2");
//                resultMap.put("msg","保存失败，该批次码不属于当前制令单，请检查批次码是否有误！");
//                return resultMap;
//            }
            //测试SN是否包含批次号
            if (testBatchNo.contains(sn)){
                resultMap.put("code","2");
                resultMap.put("msg","保存失败，批次码与测试SN不一致，请检查是否有误！");
                return resultMap;
            }
            sql = "SELECT COUNT(*) qty FROM t_sc_yj_em WHERE test_sn = ? ";
            count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{sn});
            if (count > 0){
                resultMap.put("code","2");
                resultMap.put("msg","保存失败，测试SN: "+sn+" 已上传过测试数据，请勿重复上传！");
                return resultMap;
            }
            //获取批次码数量
            okQty = Integer.parseInt(list.get(0).get("ok_qty").toString());
        }
        //保存测试信息
        ScYjEm em = new ScYjEm();
        em.setId(SyncBase.GetUUid());
        em.setDeptId("5f374e50f4b14de2b43227335901bbf2");
        em.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
        em.setCreateTime(new Date());
        em.setDataAuth("FA174AFF136D496A87B65443D22357E3");
        em.setDataVersion(new Long("0"));
        em.setDeviceNo(deviceNo);
        em.setTestBatchno(testBatchNo);
        em.setTestSn(sn);
        em.setTestResult(testResult);
        list = jsonArrayToListMap(testList);
        //按seq测试项次排序
        list.sort (Comparator.comparingInt (m -> (int) m.get ("seq")));
        StringBuffer sbf = new StringBuffer();
        list.forEach(res -> sbf.append(res.get("cond")+","+res.get("result")+"。"));
        em.setTestDetail(sbf.toString());
        ServiceFacade.getDaoSupport().insert(em);
        //是否存在批次条码，存在批次码则为批次过站，不存在则为单个过站
        if (isBatch == 0){
            //查询过站需要的信息
            sql = "SELECT\n" +
                    "\tt1.device_no,t4.device_name,t2.pro_sn,t2.mo_id,t3.mo_number,t3.model_code_id,t6.id area_id,t6.area_sn,t8.id group_id,t9.pro_qty,t9.repair_status\n" +
                    "FROM\n" +
                    "\tt_sc_em_print t1\n" +
                    "LEFT JOIN t_wip_tracking_lot t2 on t1.batch_no = t2.pro_sn\n" +
                    "LEFT JOIN t_pm_mo_base t3 on t2.mo_id = t3.id\n" +
                    "LEFT JOIN t_co_device t4 on t1.device_no = t4.device_sn\n" +
                    "LEFT JOIN t_co_area_device t5 on t4.id = t5.device_id\n" +
                    "LEFT JOIN t_co_area t6 on t5.area_id = t6.id\n" +
                    "LEFT JOIN t_co_group t7 on t7.group_code = t6.group_code\n" +
                    "LEFT JOIN t_co_technics_route_group t8 on t8.tech_id = t3.tech_id AND t8.group_id = t7.id\n" +
                    "LEFT JOIN t_wip_tracking t9 on t1.em_sn = t9.pro_sn \n" +
                    "WHERE " +
                    "\tt1.em_sn = ? ";
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ sn });
            return singlePassProcess(sn,testResult,list);
        }else{
            // 测试使用
            if ("PC-20250910112321".equals(testBatchNo)){
                return saveYjStation(testBatchNo,testResult);
            }

            // 跳过这些批次
//            String[] batchNos = {"PC-20251012135109","PC-20251013124614","PC-20251012122016"};
//            if (!Arrays.asList(batchNos).contains(testBatchNo)){
//                return saveYjStation(testBatchNo,testResult);
//            }

//            return saveYjStation(testBatchNo,testResult);

//            String bcSql;
//            if ("ng".equals(testBatchNo)){
//                //增加不良数
//                bcSql = "UPDATE t_wip_tracking SET ng_qty = ng_qty+1 WHERE pro_sn = ? ";
//                ServiceFacade.getDaoSupport().executeSQL(bcSql, new Object[]{testBatchNo});
//            }else {
//                bcSql = "SELECT COUNT(*) qty FROM t_sc_yj_em WHERE test_batchno = ? AND test_result = 'ok' ";
//                int okCount = ServiceFacade.getDaoSupport().queryForInt(bcSql, new Object[]{testBatchNo});
//                if (okQty == okCount){
//                    //查询过站需要的信息
//                    sql = "SELECT\n" +
//                            "t1.device_no,t4.device_name,t2.pro_sn,t2.mo_id,t3.mo_number,t3.model_code_id,t6.id area_id,t6.area_sn,t8.id group_id,t9.ok_qty\n" +
//                            "FROM\n" +
//                            "t_sc_yj_em t1\n" +
//                            "LEFT JOIN t_wip_tracking_lot t2 on t1.test_batchno = t2.pro_sn\n" +
//                            "LEFT JOIN t_pm_mo_base t3 on t2.mo_id = t3.id\n" +
//                            "LEFT JOIN t_co_device t4 on t1.device_no = t4.device_sn\n" +
//                            "LEFT JOIN t_co_area_device t5 on t4.id = t5.device_id\n" +
//                            "LEFT JOIN t_co_area t6 on t5.area_id = t6.id\n" +
//                            "LEFT JOIN t_co_group t7 on t7.group_code = t6.group_code\n" +
//                            "LEFT JOIN t_co_technics_route_group t8 on t8.tech_id = t3.tech_id AND t8.group_id = t7.id\n" +
//                            "LEFT JOIN t_wip_tracking_lot t9 on t1.test_batchno = t9.pro_sn \n" +
//                            "WHERE  \n" +
//                            "t1.test_sn = ? ";
//                    //满足条码数量，自动过站
//                    list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ sn });
//                    String workStationId = String.valueOf(list.get(0).get("area_id"));
//                    String workStationSn = String.valueOf(list.get(0).get("area_sn"));
//                    String moNumber = String.valueOf(list.get(0).get("mo_number"));
//                    String nextGroupId = String.valueOf(list.get(0).get("group_id"));

//                    ProductInputForm form = new ProductInputForm();
//                    form.setProSn(testBatchNo);
//                    form.setWorkStationId(workStationId);
//                    form.setWorkStationSn(workStationSn);
//                    form.setMoNumber(moNumber);
//                    form.setIsInput("N");
//                    form.setNextGroupId(nextGroupId);
//                    form.setErrorCode("");
//                    String res = passSaveSnAct(form).toString();
//                    if (res.contains("OK")){
//                        resultMap.put("code","1");
//                        resultMap.put("msg",res);
//                    }else {
//                        resultMap.put("code","2");
//                        resultMap.put("msg",res);
//                    }
//                    return resultMap;
//                }
//            }
        }
        resultMap.put("code","1");
        resultMap.put("msg","上传成功！");
        return resultMap;
    }

    /**
     * 单条码过站
     * @param sn
     * @param testResult
     * @return
     * @throws Exception
     */
    public Map<String, Object> singlePassProcess(String sn,String testResult,List<Map<String,Object>> list) throws Exception {
        String sql = "SELECT count(1) FROM t_wip_tracking WHERE pro_sn = ? AND repair_status = '1' and ng_qty > 0 ";
        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ sn });
        //是否为不良重新测试
        if (count > 0){
            //自动维修，记录维修信息修改不良状态
            if (testResult.equals("ok")){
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
                emBadLog.setWorkStationid(String.valueOf(list.get(0).get("area_id")));
                emBadLog.setWorkStationsn(String.valueOf(list.get(0).get("area_sn")));
                emBadLog.setErrerCode("dc");
                emBadLog.setModelCodeId(String.valueOf(list.get(0).get("model_code_id")));
                ServiceFacade.getDaoSupport().insert(emBadLog);
            }
            //删除待维修记录并将状态改回正常
            sql = "UPDATE t_wip_tracking SET pro_qty = 1,error_flag='0',repair_status='-1',ng_qty = 0 WHERE pro_sn = ? ";
            ServiceFacade.getDaoSupport().executeSQL(sql,new Object[]{ sn });
            Map<String,Object> resMap = new HashMap<>();
            resMap.put("code", "1");
            resMap.put("msg", "修复过站成功");
            return resMap;
        }
        //测试后自动过站
        WipTrackingLot lot = new WipTrackingLot();
        lot.setMoId(String.valueOf(list.get(0).get("mo_id")));
        lot.setGroupId(String.valueOf(list.get(0).get("group_id")));
        lot.setGroupName(String.valueOf(list.get(0).get("group_name")));
        lot.setWorkStationId(String.valueOf(list.get(0).get("area_id")));
        lot.setProSn(sn);
        lot.setReportUser("92cb9e0ea164219de0530c05a0bec331");
        lot.setWorkTimes(new BigDecimal("0"));
        if (testResult.equals("ng")){
            lot.setErrorCode("dc");
            lot.setErrorName("电测不良");
            lot.setNgQty(new BigDecimal("1"));
            lot.setOkQty(new BigDecimal("0"));
        }else {
            lot.setOkQty(new BigDecimal("1"));
        }
        return saveTrackingLot(lot);
    }


    /**
         * 转类型
         * @param jsonArray
         * @return
         */
    public static List<Map<String, Object>> jsonArrayToListMap(JSONArray jsonArray) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        if (jsonArray != null) {
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Map<String, Object> map = new HashMap<>();
                for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                    map.put(entry.getKey(), entry.getValue());
                }
                list.add(map);
            }
        }
        return list;
    }

    /**
     * 保存电测信息 - 中襄
     * @param jsonObject
     * @return
     */
    public Map<String, Object> saveElectricalMeasurementInfo(JSONObject jsonObject) throws Exception {
        Map<String, Object> resultMap = new HashMap<String, Object>();
        if (jsonObject.containsKey("snList")){
            LOGGER.info("[保存中襄电测信息接口] 开始保存 ------------------》");
            List<SuhElectricalMeasurement> list = new ArrayList<SuhElectricalMeasurement>();
            JSONArray snList = JSONArray.parseArray(jsonObject.getString("snList"));
            for (int i = 0; i < snList.size(); i++) {
                SuhElectricalMeasurement measurement = new SuhElectricalMeasurement();
                JSONObject content = (JSONObject) JSONObject.parse(snList.get(i).toString());
                String sn = content.getString("sn");
                if (StringUtils.isBlank(sn)) continue;
                sn = sn.replace(" ","");
                measurement.setSn(sn);
                measurement.setId(SyncBase.GetUUid());
                measurement.setDeptId("5f374e50f4b14de2b43227335901bbf2");
                measurement.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
                measurement.setCreateTime(new Date());
                measurement.setDataAuth("FA174AFF136D496A87B65443D22357E3");
                measurement.setDataVersion(new Long("0"));
                measurement.setTestType(String.valueOf(jsonObject.getString("testType")));
                measurement.setTestWorkbench(jsonObject.getString("testWorkbench"));
                measurement.setModel(jsonObject.getString("model"));
                measurement.setProductCode(jsonObject.getString("productCode"));
                measurement.setOpenShort(jsonObject.getString("openShort"));
                measurement.setConductanceMax(jsonObject.getString("conductanceMax"));
                measurement.setConductanceMin(jsonObject.getString("conductanceMin"));
                measurement.setStartTime(SyncBase.strParseDate(jsonObject.getString("startTime")));
                measurement.setEndTime(SyncBase.strParseDate(jsonObject.getString("endTime")));
                measurement.setAcSpec(jsonObject.getString("acSpec"));
                measurement.setAcFrequency(jsonObject.getString("acFrequency"));
                measurement.setAcTime(jsonObject.getString("acTime"));
                measurement.setAcParam(jsonObject.getString("acParam"));
                measurement.setDcSpec(jsonObject.getString("dcSpec"));
                measurement.setDctime(jsonObject.getString("dcTime"));
                measurement.setDcParam(jsonObject.getString("dcParam"));
                measurement.setTestResult(content.getString("testResult"));
                //气密
                JSONArray airtightList = JSONArray.parseArray(jsonObject.getString("airtightList"));
                if (i < airtightList.size() && null != airtightList.get(i)){
                    JSONObject airTightObj = (JSONObject) JSONObject.parse(airtightList.get(i).toString());
                    measurement.setAirtight(airTightObj.getString("code"));
                }
                //卡扣
                JSONArray claspList = JSONArray.parseArray(jsonObject.getString("claspList"));
                if (i < claspList.size() && null != claspList.get(i)){
                    JSONObject claspObj = (JSONObject) JSONObject.parse(claspList.get(i).toString());
                    measurement.setClasp(claspObj.getString("code"));
                }
                //学习网络
                JSONArray networkList = JSONArray.parseArray(jsonObject.getString("networkList"));
                if (claspList.size() > 0){
                    int index1 = i;
                    if (i > 0) index1 = i + i;
                    int index2 = index1 + 1;
                    JSONObject networkObj1 = (JSONObject) JSONObject.parse(networkList.get(index1).toString());
                    JSONObject networkObj2 = (JSONObject) JSONObject.parse(networkList.get(index2).toString());
                    String netWork = networkObj1.getString("port")+","+networkObj2.getString("port");
                    measurement.setNetwork(netWork);
                }
                list.add(measurement);

                //ljl 
                String emSn = content.getString("sn");
                emSn = (emSn == null) ? "" : emSn.replaceAll(" +", " "); 
//                String emSn = "FK0-00XP-0F30B-001 20250829-HR0974"; 
                LOGGER.info("[保存中襄电测信息接口] 旧数据信息 -----------------》emSn：" + emSn);
                String testResult = content.getString("testResult");//OK或者NG 
                testResult = "PASS".equals(testResult)?"OK":"NG";
                //判断是否为制令单条码
                String sql = "SELECT t1.id,t3.mo_number,t3.model_code_id,t3.area_id as parent_id,t3.id as mo_id,t4.group_code,t4.pro_qty,t4.repair_status,t4.next_group_code,t5.tech_id,t5.group_real_seq,t5.tech_id,t6.id as last_area_id,t5.id as last_group_id " +
                        "FROM T_SC_EM_PRINT t1 " +
                        "LEFT JOIN t_wip_tracking t4 on t1.em_sn = t4.pro_sn " +
                        "LEFT JOIN t_pm_mo_base t3 on t4.mo_number = t3.mo_number " +
                        "LEFT JOIN t_co_technics_route_group t5 on t5.tech_id = t3.tech_id and t5.group_code = t4.group_code " +
                        "LEFT JOIN t_co_area t6 on t6.group_code = t5.group_code " +
                        "where t1.em_sn = ?";

                List<Map<String, Object>> scEmList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {emSn});

                if (scEmList != null && scEmList.size() > 0 && scEmList.get(0).get("mo_id") != null) {
                    LOGGER.info("[保存中襄电测信息接口] 旧数据信息 ------------------》emSn:" + emSn);
                    LOGGER.info("[保存中襄电测信息接口] 旧数据信息 ------------------》" + scEmList);
                    //获取当前工序信息 group_id,area_id,area_sn
                    BigDecimal groupRealSeqBigDecimal = (BigDecimal) scEmList.get(0).get("group_real_seq");
                    //贴对标打印产品标签
                    int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
                    String tech_id = (String) scEmList.get(0).get("tech_id");
                    String last_group_id = (String) scEmList.get(0).get("last_group_id");
                    String last_area_id = (String) scEmList.get(0).get("last_area_id");
                    String parentId = (String) scEmList.get(0).get("parent_id");
                    String sql1 = "SELECT t1.id as group_id,t1.group_code,t1.group_name,t2.id as area_id,t2.area_sn " +
                            "FROM t_co_technics_route_group t1 " +
                            "LEFT JOIN t_co_area t2 on t1.group_code = t2.group_code " +
                            "where t1.group_real_seq = ? AND t1.tech_id = ? AND t2.PARENT_ID = ?";
                    List<Map<String, Object>> groupList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {group_real_seq, tech_id, parentId});
                    LOGGER.info("[保存中襄电测信息接口] 新数据信息 ------------------》" + groupList);


                    if (groupList != null && groupList.size() > 0) {
                        String group_id = (String) groupList.get(0).get("group_id");//t_co_technics_route_group的ID
                        String area_id = (String) groupList.get(0).get("area_id");
                        String area_sn = (String) groupList.get(0).get("area_sn");
                        String group_code = (String) groupList.get(0).get("group_code");
                        String group_name = (String) groupList.get(0).get("group_name");

                        LOGGER.info("[保存中襄电测信息接口] emSn: ------------------》" + emSn);
                        LOGGER.info("[保存中襄电测信息接口] testResult: ------------------》" + testResult);
                        LOGGER.info("[保存中襄电测信息接口] scEmList: ------------------》" + scEmList);
                        LOGGER.info("[保存中襄电测信息接口] group_id ------------------》" + group_id);
                        LOGGER.info("[保存中襄电测信息接口] area_id: ------------------》" + area_id);
                        LOGGER.info("[保存中襄电测信息接口] area_sn: ------------------》" + area_sn);
                        LOGGER.info("[保存中襄电测信息接口] last_group_id: ------------------》" + last_group_id);
                        LOGGER.info("[保存中襄电测信息接口] last_area_id: ------------------》" + last_area_id);

                        //检测当前工序是电测或者电测重测
                        String sql2 = "SELECT * FROM t_wip_tracking t " +
                                "LEFT JOIN t_co_technics_route_group t2 ON t2.id = t.group_id " +
                                "WHERE t.pro_sn = ? AND t.group_id = ? AND t.ng_qty = 1 AND t2.group_name LIKE '%电测%'";
                        List<Map<String, Object>> wipLotList = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[] {emSn, last_group_id});

                        if (group_name.contains("电测") || (wipLotList != null && wipLotList.size() > 0)) {
                            SaveElectricalTestDataImpl saveElectricalTestData = new SaveElectricalTestDataImpl();

                            saveElectricalTestData.singlePassProce(emSn, testResult, scEmList, group_id, area_id, area_sn, last_group_id, last_area_id, "5a11b46df9e345338c495309bc06ab45");
                        }


                    }
                }
            }
            ServiceFacade.getDaoSupport().insertBatch(list);
            resultMap.put("code","1");
            resultMap.put("msg","保存成功");
            LOGGER.info("[保存中襄电测信息接口] 保存成功 ------------------》");
        }else{
            resultMap.put("code","-1");
            resultMap.put("msg","没有要保存的信息！");
        }
        return resultMap;
    }

    /**
     * 产品过站
     * @param form
     * @return
     */
    public Object passSaveSnAct(ProductInputForm form) {
        // TODO Auto-generated method stub
        String dataAuth = "FA174AFF136D496A87B65443D22357E3";
        String loginName = "admin";
        String locale = "zh_CN";
        String printDeviceVal = StrKit.toString(form.getPrintDeviceVal());// 隐藏打印机下拉框值
        String PrintId = "";
        String res = "";
        try {
            LOGGER.info("[保存电测信息接口 --- passSaveSnAct ---- getWorkStationId:]"+ form.getWorkStationId());
            LOGGER.info("[保存电测信息接口 --- passSaveSnAct ---- getWorkStationSn:]"+ form.getWorkStationSn());
            LOGGER.info("[保存电测信息接口 --- passSaveSnAct ---- getMoNumber:]"+ form.getMoNumber());
            LOGGER.info("[保存电测信息接口 --- passSaveSnAct ---- getIsInput:]"+ form.getIsInput());
            LOGGER.info("[保存电测信息接口 --- passSaveSnAct ---- getErrorCode:]"+ form.getErrorCode());

            res = passSaveSnAct(dataAuth, form.getProSn(), form.getWorkStationId(), form.getWorkStationSn(),
                    loginName, locale, form.getMoNumber(), form.getIsInput(), form.getNextGroupId(),
                    form.getErrorCode());

            if (res.startsWith("NG")) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
            }

            // 获取自动打印模板id
            if (res.contains("##PRINT:")) {
                // 界面上是否已经选择了隐藏的打印机
                if (StrKit.isBlank(printDeviceVal)) {
                    res = "摩尔云打印客户端未安装, 请先下载安装,无法在线打印";
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
                            .getProText("摩尔云打印客户端未安装, 请先下载安装,无法在线打印", "default_module"));
                }
                String resSub = res.substring(res.indexOf("##PRINT:"));
                String[] printRes = resSub.split(",");
                if (printRes.length > 0) {
                    String[] printResId = printRes[0].split(":");
                    if (printResId.length > 1) {
                        PrintId = printResId[1];
                    }
                }
            }

            ProductInputBuss.editKeypStatus(form.getProSn(), form.getMoNumberId(), form.getGroupId(), dataAuth, "Y",
                    "2");
        } catch (Exception e) {
            // TODO: handle exception
            LOGGER.info("[保存电测-永捷] ------》] 报错："+SyncBase.printError(e));
            LOGGER.info("[保存电测-永捷] ------》] res："+res);
//            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//                    StrKit.isBlank(res) ? ServiceFacade.getMessageSource().getProText("过站失败", "default_module") : res);
            return Result.fail(res + ServiceFacade.getMessageSource().getProText("过站失败", "default_module"));
        }
        return Result
                .success(res + ServiceFacade.getMessageSource().getProText("过站成功", "default_module") + "," + PrintId);
    }

    private DaoSupport jdbcDaoSupport;

    public DaoSupport getJdbcDaoSupport() {
        if (ObjectKit.isNull(this.jdbcDaoSupport)) {
            this.jdbcDaoSupport = ServiceFacade.getDaoSupport();
        }

        return this.jdbcDaoSupport;
    }

    public String passSaveSnAct(String dataAuth, String proSn, String workStationId, String workStationSn,
                                String loginName, String locale, String moNumber, String isInput, String nextGroupId, String errorCode) {
        // TODO Auto-generated method stub
        Map<String, Object> params = new HashMap<>();
        params.put("M_DATA_AUTH", dataAuth);
        params.put("M_SN", proSn);
        params.put("M_WORK_STATIONID", workStationId);
        params.put("M_WORK_STATIONSN", workStationSn);
        params.put("M_EMP", loginName);
        params.put("M_LANG", locale);
        params.put("M_MO_NUMBER", moNumber);
        params.put("M_IS_INPUT", isInput);
        params.put("M_NEXT_GROUP_ID", nextGroupId);
        params.put("M_EC_STR", errorCode);
        Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_SC_SAVE_SN_ACT", params);
        // 获取结果 
        return String.valueOf(result.get("RES"));
    }

    /**
     * 批次过站  
     * @param trackingLot
     * @return
     */
    public Map<String,Object> saveTrackingLot(WipTrackingLot trackingLot) {
        LOGGER.info("[保存电测-永捷-过站] ------》 进入过站方法");
        Map<String,Object> resultMap = new HashMap<>();
        ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
        // 数据库事务
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        String dataAuth = "FA174AFF136D496A87B65443D22357E3";
        Map<String, Object> resMap = new HashMap<String, Object>();
        try {
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();
            //trackingLot = JsonKit.fromJsonI18n(JsonKit.toJson(map), WipTrackingLot.class);
//            PmMoOnline pmMoOnline = productWorkReportDaoImpl.getMoOnlineInfo(trackingLot.getMoId());
//
//            if (null == pmMoOnline) {
//                LOGGER.info("[保存电测-永捷-过站] ------》 当前制令单不在线，无法报工！");
//                transactionManager.rollback(transactionStatus);
//                resultMap.put("code","-1");
//                resultMap.put("msg","当前制令单不在线，无法报工！");
//                return resultMap;
//            }
            // 非投入站 后道工序报工需要校验总数量不能超过前道工序报工良品总数量
            Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
                    trackingLot.getGroupId(), dataAuth, trackingLot.getWorkStationId());
            String isInput = "Y";
            if (groupMap != null) {
                isInput = groupMap.get("START_FLAG") != null ? StrKit.toString(groupMap.get("START_FLAG")) : "";
            } else {
                LOGGER.info("[保存电测-永捷-过站] ------》 所选工作中心不属于当前制令单线别！");
                transactionManager.rollback(transactionStatus);
                resultMap.put("code","-1");
                resultMap.put("msg","所选工作中心不属于当前制令单线别");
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

            if (!"Y".equals(isInput)) {
                BigDecimal lastOkQtyTotal = new BigDecimal(0);
                scQtyTotal = scQtyTotal
                        .add((null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty())
                                .add(null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty()));
                sMap = productWorkReportDaoImpl.getlastOkQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(),
                        dataAuth);
                if (sMap != null && !sMap.isEmpty()) {
                    lastOkQtyTotal = null == sMap.get("TOTAL_QTY") ? new BigDecimal(0)
                            : new BigDecimal(sMap.get("TOTAL_QTY").toString());
                }
                BigDecimal tempNum = lastOkQtyTotal.subtract(scQtyTotal);
//				if (tempNum.compareTo(new BigDecimal(0)) == -1) {
//					transactionManager.rollback(transactionStatus);
//					return Result
//							.fail(ServiceFacade.getMessageSource().getProText("当前工序过站数之和大于上一工序良品数之和", "default_module")
//									+ lastOkQtyTotal + "//" + scQtyTotal);
//				}
            } else {
                // 投入站校验投入数是否大于制令单计划数
                // 获取制令单计划数
                BigDecimal okQty = (null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty());
                BigDecimal ngQty = null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty();
                scQtyTotal = scQtyTotal.add(okQty).add(ngQty);
                BigDecimal moPlanQty = new BigDecimal(0);
                sMap = productWorkReportDaoImpl.getMoPlanQty(trackingLot.getMoId(), dataAuth);
                if (sMap != null && !sMap.isEmpty()) {
                    moPlanQty = null == sMap.get("PLAN_QTY") ? new BigDecimal(0)
                            : new BigDecimal(sMap.get("PLAN_QTY").toString());
                }
                BigDecimal tempNum = moPlanQty.subtract(scQtyTotal);
                if (tempNum.compareTo(new BigDecimal(0)) == -1) {
                    transactionManager.rollback(transactionStatus);
                    //return Result.fail(ServiceFacade.getMessageSource().getProText("投入数大于制令单计划数", "default_module"));
                    resultMap.put("code","-1");
                    resultMap.put("msg","投入数大于制令单计划数");
                    return resultMap;
                }
            }
            productWorkReportDaoImpl.saveTrackingLot(IdKit.fastSimpleUUID(), dataAuth, DateKit.currentTime(),
                    "92cb9e0ea164219de0530c05a0bec331", trackingLot.getProSn(), trackingLot.getGroupId(),
                    null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty(),
                    null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty(), DateKit.currentTime(),
                    trackingLot.getReportUser(),
                    null == trackingLot.getWorkTimes() ? new BigDecimal(0) : trackingLot.getWorkTimes(),
                    trackingLot.getErrorCode(), trackingLot.getErrorName(), trackingLot.getGroupName(),
                    trackingLot.getMoId(),"");
            // 保存过站信息
            sMap = productWorkReportDaoImpl.getMoInfo(trackingLot.getMoId(), dataAuth);
            String moNumber = "";
            if (sMap != null && !sMap.isEmpty()) {
                moNumber = null == sMap.get("MO_NUMBER") ? "" : sMap.get("MO_NUMBER").toString();
            }
            sMap = productWorkReportDaoImpl.getAreaInfo(trackingLot.getWorkStationId(), dataAuth);
            String workStationSn = "";
            if (sMap != null && !sMap.isEmpty()) {
                workStationSn = null == sMap.get("AREA_SN") ? "" : sMap.get("AREA_SN").toString();
            }
            Map<String, Object> resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, trackingLot.getProSn(),
                    trackingLot.getWorkStationId(), workStationSn, "admin",
                    "zh_CN", moNumber, trackingLot.getOkQty() + "", "Y", trackingLot.getGroupId(),
                    trackingLot.getErrorCode(), "", trackingLot.getNgQty() + "", "", "", "");
            String res = StrKit.toString(resArr.get("RES"));
            LOGGER.info("[保存电测-永捷-过站] ------》 {} res："+res);
            if (res.indexOf("NG") != -1) {
                transactionManager.rollback(transactionStatus);
                resultMap.put("code","-1");
                resultMap.put("msg",res);
                return resultMap;
            }
            // 事务提交
            transactionManager.commit(transactionStatus);
            List<Map<String, Object>> infoVos = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
                    "FA174AFF136D496A87B65443D22357E3");
            if (StrKit.isNotBlank(infoVos) && infoVos.size() > 0) {
                for (Map<String, Object> groupMap2 : infoVos) {
                    String groupId = groupMap2.get("GROUP_ID").toString();
                    List<Map<String, Object>> userWorkList = productWorkReportDaoImpl
                            .getUserWork("92cb9e0ea164219de0530c05a0bec331", null, groupId, "FA174AFF136D496A87B65443D22357E3");
                    if (StrKit.isNotBlank(userWorkList) && userWorkList.size() > 0) {
                        groupMap2.put("haveCompetence", "Y");
                    } else {
                        groupMap2.put("haveCompetence", "N");
                    }

                }
            }
            // 获取投入，产出数
            String inputQty = "";
            String outputQty = "";
            sMap = productWorkReportDaoImpl.getMoInfo(trackingLot.getMoId(), dataAuth);
            if (sMap != null && !sMap.isEmpty()) {
                inputQty = null == sMap.get("INPUT_QTY") ? "" : sMap.get("INPUT_QTY").toString();
                outputQty = null == sMap.get("OUTPUT_QTY") ? "" : sMap.get("OUTPUT_QTY").toString();
            }

            resMap.put("infoVos", infoVos);
            resMap.put("inputQty", inputQty);
            resMap.put("outputQty", outputQty);
            resMap.put("isInput", isInput);
            resMap.put("proSn", trackingLot.getProSn());
        } catch (Exception e) {
            LOGGER.info("[批次过站]:==============>"+SyncBase.printError(e));
            // 事务回滚
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
        }
        resultMap.put("code","1");
        resultMap.put("msg","过站成功");
        return resultMap;
    }

    /**
     * 永捷电测过站
     * 2025-10-10
     * ldg
     */
    private  Map<String, Object> saveYjStation(String testBatchNo, String testResult) {
        Map<String, Object> res = new HashMap<>();
        String groupCode = "EPB-HD-007";
//        String groupCode = "FK-QD-015";

        String sql = "SELECT tl.pro_sn, tl.mo_id, mb.mo_number, mb.model_code_id, trg.id group_id, ca.id area_id, dcl.pro_sn dc_lot\n" +
                "FROM t_wip_tracking_lot tl \n" +
                "LEFT JOIN t_pm_mo_base mb ON mb.id = tl.mo_id \n" +
                "LEFT JOIN t_co_technics_route_group trg ON trg.tech_id = mb.tech_id\n" +
                "LEFT JOIN t_co_area ca ON ca.parent_id = mb.area_id AND ca.group_code = trg.group_code\n" +
                "LEFT JOIN t_wip_tracking_lot dcl ON dcl.mo_id = mb.id AND dcl.group_id = trg.id\n" +
                "WHERE tl.pro_sn = ?\n" +
                "AND trg.group_code = ?\n" +
                "ORDER BY dcl.create_time DESC LIMIT 1";
        Map<String, Object> resMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{ testBatchNo, groupCode });
        if (resMap == null || resMap.isEmpty()){
            res.put("code","2");
            res.put("msg","请检查制令单工序是否包含EPB-HD-007电测工序");
            return res;
        }
        String moId = resMap.get("mo_id").toString();
        String moNumber = resMap.get("mo_number").toString();
        String groupId = resMap.get("group_id").toString();
        String areaId = resMap.get("area_id").toString();
        String dcLot = resMap.get("dc_lot") == null ? "" : resMap.get("dc_lot").toString();

        // 数量校验
        if (testResult.equals("ok")){
            Map<String, Object> resQtyCheck = checkLotQty(resMap);
            // code不等于1，则返回错误信息
            if (!resQtyCheck.get("code").equals("1")){
                // 取消数量限制
//                    res.put("code", "1");
//                    res.put("msg","上传成功！");
//                    return res;

                // 大于计划数且未超出计划数20%时,不进行过站直接返回上传成功
                if (resQtyCheck.get("code").equals("11")){
                    res.put("code", "1");
                    res.put("msg","上传成功！");
                    return res;
                }

                // 其他返回错误信息
                return resQtyCheck;
            }
        }

        if (dcLot.isEmpty()) {
            // 电测批次为空，则就行报工
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String pcSn = "PC-" + sdf.format(new Date());
            WipTrackingLot lot = new WipTrackingLot();
            lot.setMoId(moId);
            lot.setGroupId(groupId);
            lot.setWorkStationId(areaId);
            lot.setProSn(pcSn);
            lot.setReportUser("92cb9e0ea164219de0530c05a0bec331");
            if (testResult.equals("ng")){
                lot.setErrorCode("dc");
                lot.setErrorName("电测不良");
                lot.setNgQty(new BigDecimal("1"));
                lot.setOkQty(new BigDecimal("0"));
            }else {
                lot.setOkQty(new BigDecimal("1"));
            }

            return saveTrackingLot(lot);
        }else {
            return updateLotQty(moNumber, moId, dcLot, testResult, groupCode);
        }
    }

    /**
     * 检查过站数量
     * 2025-10-10
     * ldg
     */
    private Map<String, Object> checkLotQty(Map<String, Object> resMap) {
        String allowRatio = "1.2";
        Map<String, Object> res = new HashMap<>();
        String moId = resMap.get("mo_id").toString();
        String groupId = resMap.get("group_id").toString();
        String workStationId = resMap.get("area_id").toString();
        ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
        String dataAuth = "FA174AFF136D496A87B65443D22357E3";
        // 非投入站 后道工序报工需要校验总数量不能超过前道工序报工良品总数量
        Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(moId,
                groupId, dataAuth, workStationId);
        String isInput;
        if (groupMap != null) {
            isInput = groupMap.get("START_FLAG") != null ? groupMap.get("START_FLAG").toString() : "";
        }else {
            res.put("code","2");
            res.put("msg","所选工作中心不属于当前制令单线别");
            return res;
        }
        // 查询电测OK数量
        String sql1 = "SELECT COUNT(*) \n" +
                "from t_sc_yj_em yj\n" +
                "LEFT JOIN t_wip_tracking_lot lot ON lot.pro_sn = yj.test_batchno\n" +
                "WHERE lot.mo_id = ?\n" +
                "AND yj.test_result = 'ok'";
        BigDecimal okQtyYj = (BigDecimal) ServiceFacade.getDaoSupport().queryForObject(sql1, new Object[]{moId}, BigDecimal.class);
        // ok数量加1
        okQtyYj = okQtyYj.add(new BigDecimal(1));

        // 获取当前工序已过站数量
        BigDecimal scQtyTotal = new BigDecimal(0);
        Map<String, Object> sMap;
        String sql = "SELECT SUM(T.PRO_QTY) PASS_QTY\n" +
                "  FROM T_WIP_DETAIL T\n" +
                "  LEFT JOIN T_WIP_TRACKING T8\n" +
                "    ON T.PRO_SN = T8.PRO_SN\n" +
                "   AND T8.DATA_AUTH = T.DATA_AUTH\n" +
                "  LEFT JOIN T_PM_MO_BASE T2\n" +
                "    ON T8.MO_NUMBER = T2.MO_NUMBER\n" +
                "   AND T.DATA_AUTH = T2.DATA_AUTH\n" +
                " WHERE T2.ID = ?\n" +
                "   AND T.GROUP_ID = ?\n" +
                "   AND T.DATA_AUTH = ?";
        sMap  = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { moId, groupId, dataAuth });
        if (sMap != null && !sMap.isEmpty()) {
            scQtyTotal = null == sMap.get("PASS_QTY") ? new BigDecimal(0)
                    : new BigDecimal(sMap.get("PASS_QTY").toString());
        }
        scQtyTotal = scQtyTotal.add(new BigDecimal(1));
        if (!"Y".equals(isInput)) {
            BigDecimal lastOkQtyTotal = new BigDecimal(0);
            sMap = productWorkReportDaoImpl.getlastOkQtyTotal(moId, groupId, dataAuth);
            if (sMap != null && !sMap.isEmpty()) {
                lastOkQtyTotal = null == sMap.get("TOTAL_QTY") ? new BigDecimal(0)
                        : new BigDecimal(sMap.get("TOTAL_QTY").toString());
            }
            BigDecimal tempNum = lastOkQtyTotal.subtract(scQtyTotal);
            if (tempNum.compareTo(new BigDecimal(0)) == -1) {
                // 校验电测数量是否超出20%
                BigDecimal maxQty = lastOkQtyTotal.multiply(new BigDecimal(allowRatio));
                if (okQtyYj.compareTo(maxQty) == 1) {
                    res.put("code","2");
                    res.put("msg","当前电测数量超出计划数20%!"+lastOkQtyTotal+"//"+scQtyTotal);
                    return res;
                }

                res.put("code","11");
                res.put("msg","当前电测数量大于上一工序良品数!"+lastOkQtyTotal+"//"+scQtyTotal);
                return res;
            }
            res.put("msg",lastOkQtyTotal+"//"+scQtyTotal);
        } else {
            // 投入站校验投入数是否大于制令单计划数
            // 获取制令单计划数
            BigDecimal moPlanQty = new BigDecimal(0);
            sMap = productWorkReportDaoImpl.getMoPlanQty(moId, dataAuth);
            if (sMap != null && !sMap.isEmpty()) {
                moPlanQty = null == sMap.get("PLAN_QTY") ? new BigDecimal(0)
                        : new BigDecimal(sMap.get("PLAN_QTY").toString());
            }
            BigDecimal tempNum = moPlanQty.subtract(scQtyTotal);
            if (tempNum.compareTo(new BigDecimal(0)) == -1) {
                // 校验电测数量是否超出20%
                BigDecimal maxQty = moPlanQty.multiply(new BigDecimal(allowRatio));
                if (okQtyYj.compareTo(maxQty) == 1) {
                    res.put("code","2");
                    res.put("msg","当前电测数量超出计划数20%!"+moPlanQty+"//"+scQtyTotal);
                    return res;
                }

                res.put("code","11");
                res.put("msg","电测数量大于制令单计划数!"+moPlanQty+"//"+scQtyTotal);
                return res;
            }
            res.put("msg", moPlanQty+"//"+scQtyTotal);
        }
        res.put("code","1");
        return res;
    }


    /**
     * 更新过站数量
     * 2025-10-10
     * ldg
     */
    private Map<String, Object> updateLotQty(String moNumber, String moId, String Lot, String testResult, String groupCode) {
        String sql;
        Map<String, Object> res = new HashMap<>();

        // 数据库事务
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try {
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction();
            // 存在电测批次，则更新批次数量
            String testResult1;
            if (testResult.equals("ok")){
                testResult1 = "pro";
            }else {
                testResult1 = "ng";
            }
            sql = "UPDATE t_wip_tracking\n" +
                    "SET " + testResult1 + "_qty = " + testResult1 + "_qty + 1\n" +
                    "WHERE mo_number = ?\n" +
                    "AND pro_sn = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ moNumber, Lot });

            sql = "UPDATE t_wip_tracking_lot\n" +
                    "SET " + testResult + "_qty = " + testResult + "_qty + 1\n" +
                    "WHERE mo_id = ?\n" +
                    "AND pro_sn = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ moId, Lot });

            sql = "UPDATE t_wip_detail\n" +
                    "SET " + testResult1 + "_qty = " + testResult1 + "_qty + 1\n" +
                    "WHERE mo_number = ?\n" +
                    "AND pro_sn = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ moNumber, Lot });

            sql = "SELECT id\n" +
                    "FROM t_mid_group_statistic\n" +
                    "WHERE mo_number = ?\n" +
                    "AND group_code = ?\n" +
                    "ORDER BY begin_time DESC LIMIT 1";
            Map<String, Object> resMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{ moNumber, groupCode });
            String gsId = resMap.get("id").toString();

            sql = "UPDATE t_mid_group_statistic\n" +
                    "SET " + testResult + "_qty = " + testResult + "_qty + 1\n" +
                    "WHERE id = ?";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ gsId });
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            LOGGER.info(e.getMessage());
            res.put("code", "-1");
            res.put("msg", "保存出现异常，请联系MES人员！");
            transactionManager.rollback(transactionStatus);
            return res;
        }
        res.put("code", "1");
        res.put("msg","上传成功！");
        return res;
    }

}

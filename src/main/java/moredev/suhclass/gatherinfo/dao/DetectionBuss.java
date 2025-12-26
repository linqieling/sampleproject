package moredev.suhclass.gatherinfo.dao;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.productionctrl.productioncontrol.productinput.model.form.ProductInputForm;
import moredev.productionctrl.productioncontrol.repairmanage.dao.IRepairDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipKeypScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.RepairHttpVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.WipKeypInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.service.IRepairService;
import moredev.productionctrl.productioncontrol.repairmanage.service.RepairServiceImpl;
import moredev.suhclass.gatherinfo.model.entity.SuhNetworkInfo;
import moredev.suhclass.productclass.model.entity.ScElectricalMeasurementPrint;
import moredev.suhpack.SaveElectricalMeasurementImpl;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 *
 * @ClassName: DetectionBuss
 * @Description:保存检测信息
 * @author suh
 * @date 2025-02-14 15:35:57
 */
@Service
public class DetectionBuss {

    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    private static final Logger LOGGER = LoggerFactory.getLogger(DetectionBuss.class);
    SaveElectricalMeasurementImpl measurement = new SaveElectricalMeasurementImpl();
    @Autowired
    private IRepairService repairServiceImpl;
    @Autowired
    IRepairDao repairDaoImpl;


    /**
     * 获取网分信息
     * @return
     */
    public Object saveNetWorkInfo(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception {
        LOGGER.info("[网分保存接口] -----------进入实现类-------------");
        Map<String, Object> resMap = new HashMap<String, Object>();
        String equipmentBrand = String.valueOf(map.get("equipmentBrand"));
        String snRule = String.valueOf(map.get("barCodeRule"));
        snRule = snRule.replace("[", "").replace("]", "");
        String sn = String.valueOf(map.get("sn"));

        //获取条码配置信息
        List<Map<String, Object>> list = getModelDisposition(snRule);
        if (list.size() <= 0){
            resMap.put("code","-1");
            resMap.put("msg","此产品未配置条码规则以及检验信息，请先配置！");
            return resMap;
        }

        //获取物料信息
        String sql = "select * from t_co_item where id = ? ";
        List<Map<String, Object>> itemList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ snRule  });
        String productCode = String.valueOf(itemList.get(0).get("item_code"));
        if (!sn.contains(productCode)){
            resMap.put("code","-1");
            resMap.put("msg","此条码不符合检验规则！请确认产品是否无误！");
            return resMap;
        }
        //区分不同厂家的网分设备
        switch (equipmentBrand){
            case "dy":
                resMap = saveDyNetWork(userPrincipal,map);
                break;
            case "sy":
                resMap = saveSyNetWork(userPrincipal,map);
                break;
            case "ks":

                break;
            default:
                return Result.fail("-1","无效网分设备！");
        }
        return Result.success(resMap);
    }

    /**
     * 保存鼎阳网分测试信息
     * @param userPrincipal
     * @param map
     * @return
     * @throws Exception
     */
    public Map<String, Object> saveDyNetWork(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{
        Map<String, Object> resMap = new HashMap<String, Object>();
        String serverAddress = "192.168.2.222"; // 仪器 IP 地址
        int port = 5025; // 仪器端口号
        String testResult = getNetWorkTestResult(":CALCulate1:TRACe1:LIMit:FAIL?",serverAddress,port);//测试结果
        String marker1 = getNetWorkTestResult(":CALCulate1:TRACe1:MARKer1:Y?",serverAddress,port);//marker1
        String marker2 = getNetWorkTestResult(":CALCulate1:TRACe1:MARKer2:Y?",serverAddress,port);//marker2
        String marker3 = getNetWorkTestResult(":CALCulate1:TRACe1:MARKer3:Y?",serverAddress,port);//marker3
        String marker4 = getNetWorkTestResult(":CALCulate1:TRACe1:MARKer4:Y?",serverAddress,port);//marker4
        //String testScreenshot = getNetWorkTestResult(":HCOPy:SDUMp:DATA:IMMediate?");//测试截图

        //填充测试数据
        SuhNetworkInfo network = new SuhNetworkInfo();
        network.setId(SyncBase.GetUUid());
        network.setDeptId(userPrincipal.getDeptId());
        network.setCreateUser(userPrincipal.getUserId());
        network.setCreateTime(new Date());
        network.setDataAuth(userPrincipal.getDataAuth());
        network.setDataVersion(new Long("0"));
        network.setDetectionType("3");
        network.setStation(String.valueOf(map.get("station")));
        network.setBarCodeRule(String.valueOf(map.get("barCodeRule")));
        network.setEquipmentBrand(String.valueOf(map.get("equipmentBrand")));
        network.setSn(String.valueOf(map.get("sn")));
        network.setMarker1(marker1);
        network.setMarker2(marker2);
        network.setMarker3(marker3);
        network.setMarker4(marker4);
        //network.setDetectionImg(testScreenshot);
        network.setDetectionStatus(testResult);
        network.setDetectionTime(new Date());
        //保存
        daoSupport.insert(network);

        resMap.put("code","200");
        resMap.put("msg", ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
        return resMap;
    }

    /**
     * 保存思仪网分测试信息
     * @param userPrincipal
     * @param map
     * @return
     * @throws Exception
     */
    public Map<String, Object> saveSyNetWork(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{
        Map<String, Object> resMap = new HashMap<String, Object>();
        String serverAddress = "192.168.2.223"; // 仪器 IP 地址
        int port = 5025; // 仪器端口号
        String testResult = "1";//测试结果
        String marker1 = getNetWorkTestResult(":calc1:meas1:marker1:Y?",serverAddress,port);//marker1
        String marker2 = getNetWorkTestResult(":calc1:meas1:marker2:Y?",serverAddress,port);//marker2
        String marker3 = getNetWorkTestResult(":calc1:meas1:marker3:Y?",serverAddress,port);//marker3
        String marker4 = getNetWorkTestResult(":calc1:meas1:marker4:Y?",serverAddress,port);//marker4
        //String testScreenshot = getNetWorkTestResult(":HCOPy:SDUMp:DATA:IMMediate?");//测试截图

        //填充测试数据
        SuhNetworkInfo network = new SuhNetworkInfo();
        network.setId(SyncBase.GetUUid());
        network.setDeptId(userPrincipal.getDeptId());
        network.setCreateUser(userPrincipal.getUserId());
        network.setCreateTime(new Date());
        network.setDataAuth(userPrincipal.getDataAuth());
        network.setDataVersion(new Long("0"));
        network.setDetectionType("3");
        network.setStation(String.valueOf(map.get("station")));
        network.setBarCodeRule(String.valueOf(map.get("barCodeRule")));
        network.setEquipmentBrand(String.valueOf(map.get("equipmentBrand")));
        network.setSn(String.valueOf(map.get("sn")));
        network.setMarker1(marker1);
        network.setMarker2(marker2);
        network.setMarker3(marker3);
        network.setMarker4(marker4);
        //network.setDetectionImg(testScreenshot);
        network.setDetectionStatus(testResult);
        network.setDetectionTime(new Date());
        //保存
        daoSupport.insert(network);

        resMap.put("code","200");
        resMap.put("msg", ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
        return resMap;
    }

    /**
     * 获取产品配置信息
     * @param modelCodeId
     * @return
     */
    public List<Map<String, Object>> getModelDisposition(String modelCodeId){
        String sql = "SELECT configure_id,package_total,small_package,is_airtight,is_voltage,is_network FROM T_SUH_PACKAGING_BARCODE WHERE item_id = ? ";
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ modelCodeId });
        return list;
    }

    /**
     * 获取网分测试信息
     * @param scpiCommand
     * @return
     * @throws Exception
     */
    public static String getNetWorkTestResult(String scpiCommand,String serverAddress,int port) throws Exception{
        try (Socket socket = new Socket(serverAddress, port)) {
            // 设置超时时间
            socket.setSoTimeout(5000); // 5 秒超时
            // 创建输出流（发送 SCPI 指令）
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            // 创建输入流（读取仪器响应）
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            // 发送目标 SCPI 指令
            out.println(scpiCommand);
            // 读取仪器响应
            String response = in.readLine();
            return response;
        } catch (SocketTimeoutException e) {
            throw new SocketTimeoutException(e.getMessage());
        } catch (IOException e) {
            throw new IOException(e.getMessage());
        }
    }

    /**
     * 强制关闭批次号
     * @param userPrincipal
     * @param batchNo
     * @return
     * @throws Exception
     */
    public Object closeBatch(UserPrincipal userPrincipal, String batchNo) throws Exception {
        Map<String, Object> resMap = new HashMap<>();
        String sql = "SELECT COUNT(*) qty,test_result FROM t_sc_yj_em WHERE test_batchno = ? GROUP BY test_result ";
        List<Map<String,Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
        AtomicReference<String> okQty = new AtomicReference<>("");
        AtomicReference<String> ngQty = new AtomicReference<>("");
        AtomicReference<String> okEmSn = new AtomicReference<>("");
        AtomicReference<String> ngEmSn = new AtomicReference<>("");
        //组装基础信息
        ScElectricalMeasurementPrint emPrint = new ScElectricalMeasurementPrint();
        emPrint.setDeptId(userPrincipal.getDeptId());
        emPrint.setCreateUser(userPrincipal.getUserId());
        emPrint.setCreateTime(new Date());
        emPrint.setDataAuth(userPrincipal.getDataAuth());
        emPrint.setDataVersion(0L);
        emPrint.setBatchNo(batchNo);
//        emPrint.setItemCode(String.valueOf(list.get(0).get("item_code")));
        emPrint.setDeviceNo("");

        for (Map<String, Object> lis : list) {
            String testResult = lis.get("test_result").toString();
            if ("ok".equals(testResult)){
                okEmSn.set(batchNo);
                okQty.set(lis.get("qty").toString());
                //修改批次码ok数量
                sql= "UPDATE t_wip_tracking SET pro_qty = ? WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{Integer.parseInt(okQty.get()),batchNo});
                sql= "UPDATE t_wip_tracking_lot SET ok_qty = ? WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{Integer.parseInt(okQty.get()),batchNo});
            }else {
                ngEmSn.set(batchNo + "-1");
                ngQty.set(lis.get("qty").toString());
                emPrint.setId(SyncBase.GetUUid());
                emPrint.setEmSn(ngEmSn.get());
                //保存
                ServiceFacade.getDaoSupport().insert(emPrint);
            }
        }

        WipTrackingLot lot = new WipTrackingLot();
        //拆成功批次码并过站
        if (Integer.parseInt(okQty.get()) > 0) {
            sql = "SELECT\n" +
                    "t1.device_no,t4.device_name,t2.pro_sn,t2.mo_id,t3.mo_number,t3.model_code_id,t6.id area_id,t6.area_sn,t8.id group_id,t9.ok_qty\n" +
                    "FROM\n" +
                    "(SELECT MAX(create_time),test_batchno,device_no FROM t_sc_yj_em GROUP BY test_batchno,device_no) t1\n" +
                    "LEFT JOIN t_wip_tracking_lot t2 on t1.test_batchno = t2.pro_sn\n" +
                    "LEFT JOIN t_pm_mo_base t3 on t2.mo_id = t3.id\n" +
                    "LEFT JOIN t_co_device t4 on t1.device_no = t4.device_sn\n" +
                    "LEFT JOIN t_co_area_device t5 on t4.id = t5.device_id\n" +
                    "LEFT JOIN t_co_area t6 on t5.area_id = t6.id\n" +
                    "LEFT JOIN t_co_group t7 on t7.group_code = t6.group_code\n" +
                    "LEFT JOIN t_co_technics_route_group t8 on t8.tech_id = t3.tech_id AND t8.group_id = t7.id\n" +
                    "LEFT JOIN t_wip_tracking_lot t9 on t1.test_batchno = t9.pro_sn \n" +
                    "WHERE  \n" +
                    "t1.test_batchno = ? ";
            //满足条码数量，自动过站
            list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
            String workStationId = String.valueOf(list.get(0).get("area_id"));
            String workStationSn = String.valueOf(list.get(0).get("area_sn"));
            String moNumber = String.valueOf(list.get(0).get("mo_number"));
            String nextGroupId = String.valueOf(list.get(0).get("group_id"));

            ProductInputForm form = new ProductInputForm();
            form.setProSn(batchNo);
            form.setWorkStationId(workStationId);
            form.setWorkStationSn(workStationSn);
            form.setMoNumber(moNumber);
            form.setIsInput("N");
            form.setNextGroupId(nextGroupId);
            form.setErrorCode("");
            String res = measurement.passSaveSnAct(form).toString();
            if (res.contains("OK")){
                resMap.put("code","200");
                resMap.put("msg",res);
            }else {
                resMap.put("code","500");
                resMap.put("msg",res);
                return resMap;
            }
            resMap.put("okSn",okEmSn);
        }
        //拆不良批次码并过站
        if (Integer.parseInt(ngQty.get()) > 0) {
            //查询过站需要的信息
            sql = "SELECT\n" +
                    "t1.device_no,t4.device_name,t2.pro_sn,t2.mo_id,t3.mo_number,t3.model_code_id,t6.id area_id,t6.area_sn,t8.id group_id,t9.ok_qty\n" +
                    "FROM\n" +
                    "t_sc_yj_em t1\n" +
                    "LEFT JOIN t_wip_tracking_lot t2 on t1.test_batchno = t2.pro_sn\n" +
                    "LEFT JOIN t_pm_mo_base t3 on t2.mo_id = t3.id\n" +
                    "LEFT JOIN t_co_device t4 on t1.device_no = t4.device_sn\n" +
                    "LEFT JOIN t_co_area_device t5 on t4.id = t5.device_id\n" +
                    "LEFT JOIN t_co_area t6 on t5.area_id = t6.id\n" +
                    "LEFT JOIN t_co_group t7 on t7.group_code = t6.group_code\n" +
                    "LEFT JOIN t_co_technics_route_group t8 on t8.tech_id = t3.tech_id AND t8.group_id = t7.id\n" +
                    "LEFT JOIN t_wip_tracking_lot t9 on t1.test_batchno = t9.pro_sn \n" +
                    "WHERE  \n" +
                    "t1.test_sn = ? ";
            list = getList(userPrincipal, sql, ngEmSn, lot);
            lot.setProSn(ngEmSn.get());
            lot.setErrorCode("dc");
            lot.setErrorName("电测不良");
            lot.setNgQty(new BigDecimal(ngQty.get()));
            lot.setOkQty(new BigDecimal("0"));
            Map<String,Object> map = measurement.singlePassProcess(ngEmSn.get(),"ng",list);
            if ("1".equals(map.get("code"))){
                resMap.put("code","200");
                resMap.put("msg",map.get("msg"));
            }else {
                resMap.put("code","500");
                resMap.put("msg",map.get("msg"));
                return resMap;
            }
            resMap.put("ngSn",ngEmSn);
        }
//        if (Integer.parseInt(okQty.get()) > 0 || Integer.parseInt(ngQty.get()) > 0) {
//	        //关闭原批次码流程
//	        sql = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE pro_sn = ? ";
//	        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ batchNo });
//        }
        resMap.put("code","200");
        return resMap;
    }

    /**
     * 批次维修
     * @param userPrincipal
     * @param data
     * @return
     * @throws Exception
     */
    public Object batchMaintenance(UserPrincipal userPrincipal, org.json.JSONObject data) {
        ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus status = null;
        Map<String, Object> resMap = new HashMap<String, Object>();
        String batchNo = data.getString("proSn");
        Integer scrapNum = data.getInt("scrapNum");
        String repairUser = data.getString("repairUser");
        String moldId = data.getString("mold");
        String splitSn = "";
        try {
            status = transactionManager.getTransaction();
            //获取批次码在制信息
            WipTracking wipTracking = ServiceFacade.getDaoSupport().queryForBean(WrapperBuilder.create(WipTracking.class)
                    .eq(WipTracking::getProSn, batchNo));
            BigDecimal proQty = wipTracking.getProQty();
            if (wipTracking==null){
                resMap.put("code","500");
                resMap.put("msg","不存在此批次");
                transactionManager.rollback(status);
                return resMap;
            }
            if (scrapNum > wipTracking.getProQty().intValue()){
                resMap.put("code","500");
                resMap.put("msg","报废数量不能大于批次数量");
                transactionManager.rollback(status);
                return resMap;
            }

            //报废数等于批次码数量直接报废不拆分
            if (scrapNum == proQty.intValue()){
                RepairHttpVo httpVo = new RepairHttpVo();
                httpVo.setDataAuth(userPrincipal.getDataAuth());
                httpVo.setProSn(wipTracking.getProSn());
                httpVo.setScarpNum(new BigDecimal(scrapNum));
                httpVo.setMoNumber(wipTracking.getMoNumber());
                httpVo.setWorkStationId(wipTracking.getWorkStationid());
                httpVo.setWorkStationSn(wipTracking.getWorkStationsn());
                httpVo.setScarpType("1");
                httpVo.setScarpReason("");
                List<WipKeypScarpRecord> list1=new ArrayList<>();
                httpVo.setScarpRecords(list1);
              //  JSONObject resObj = (JSONObject) repairServiceImpl.saveScrapInfo(httpVo);
                 repairServiceImpl.saveScrapInfo(httpVo);  
            }
            //报废数量大于0，拆分报废标签报废
            else if(scrapNum > 0 && scrapNum < proQty.intValue()){
                //拆分标签并过站
                int splitNum = wipTracking.getProQty().intValue() - scrapNum;
                splitSn = wipTracking.getProSn()+"-1";
                //制令单信息
                PmMoBase pmMoBase = ServiceFacade.getDaoSupport().queryForBean(WrapperBuilder.create(PmMoBase.class)
                        .eq(PmMoBase::getMoNumber, wipTracking.getMoNumber()));
                //工序信息
                CoGroup group = ServiceFacade.getDaoSupport().queryForBean(WrapperBuilder.create(CoGroup.class)
                        .eq(CoGroup::getGroupCode, wipTracking.getGroupCode()));

                WipTrackingLot lot = new WipTrackingLot();
                lot.setMoId(pmMoBase.getId());
                lot.setGroupId(wipTracking.getGroupId());
                lot.setGroupName(group.getGroupName());
                lot.setWorkStationId(wipTracking.getWorkStationid());
                lot.setProSn(splitSn);
                lot.setReportUser(userPrincipal.getUserId());
                lot.setWorkTimes(new BigDecimal("0"));
                lot.setErrorCode("er1");
                lot.setErrorName("测试异常");
                lot.setNgQty(new BigDecimal(scrapNum));
                lot.setOkQty(new BigDecimal("0"));
                
                //修改原标签数量，更新维修状态
                String sql = "UPDATE T_WIP_TRACKING SET ERROR_FLAG = '0',PRO_QTY = ?,NG_QTY = 0,SCRAP_QTY = 0,IS_SCRAP = 'N',REPAIR_STATUS = '3',REPAIR_END_TIME = NOW(),REPAIR_USER = ?,MOLD_ID = ? WHERE PRO_SN = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{splitNum,repairUser,moldId,batchNo });
                sql = "UPDATE t_wip_tracking_lot SET ok_qty = ?,ng_qty = ? WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{splitNum,0,batchNo });
                Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(pmMoBase.getId(),
                        wipTracking.getGroupId(), wipTracking.getDataAuth(), wipTracking.getWorkStationid());
                String isInput = "Y";
                if (groupMap != null) {
                    isInput = groupMap.get("START_FLAG") != null ? StrKit.toString(groupMap.get("START_FLAG")) : "";
                }
                if ("Y".equals(isInput)){
                    //修改制令单投入数量
                    sql = "UPDATE t_pm_mo_base SET input_qty = input_qty - ?  WHERE mo_number = ? ";
                    ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{splitNum,wipTracking.getMoNumber()});
                    //修改工单投入数量
                    sql = "UPDATE t_pm_project_base SET input_qty = input_qty - ?  WHERE id = ? ";
                    ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{splitNum,pmMoBase.getProjectId()});
                    //修改产品过站数量
                    sql = "UPDATE t_wip_detail SET pro_qty = pro_qty - ?  WHERE pro_sn = ? ";
                    ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{scrapNum,batchNo});
                }
                //报废条码过站
                Map<String,Object> res = measurement.saveTrackingLot(lot);
                if (res.get("code").toString().equals("-1")){
                    resMap.put("code","500");
                    resMap.put("msg","报废条码过站失败,失败原因："+res.get("msg"));
                    transactionManager.rollback(status);
                    return resMap;
                }
                //删除维修后良品在制信息
                sql = "DELETE FROM t_wip_tracking WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{batchNo});
                sql = "DELETE FROM t_wip_tracking_lot WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{batchNo});
                sql = "DELETE FROM T_WIP_DETAIL WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{batchNo}); 
                //良品条码过站
                lot.setProSn(batchNo);
                lot.setErrorCode(null);
                lot.setErrorName(null);
                lot.setNgQty(new BigDecimal("0"));
                lot.setOkQty(new BigDecimal(splitNum));
                //更新过站数量
                res = measurement.saveTrackingLot(lot);
                if (res.get("code").toString().equals("-1")){
                    resMap.put("code","500");
                    resMap.put("msg","良品条码过站失败,失败原因："+res.get("msg"));
                    transactionManager.rollback(status);
                    return resMap;
                }
                //报废
                sql = "UPDATE T_WIP_TRACKING SET ERROR_FLAG = '3',PRO_QTY = ?,SCRAP_QTY = ?,IS_SCRAP = 'Y',ROUTE_END = 'Y',SC_END= 'Y',REPAIR_STATUS = '3',REPAIR_END_TIME = NOW(),CREATE_USER = ?,REPAIR_USER = ?,MOLD_ID = ? WHERE PRO_SN = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{scrapNum,scrapNum,userPrincipal.getUserId(),repairUser,moldId,splitSn });
                sql = "UPDATE t_wip_tracking_lot SET ok_qty = ?,ng_qty = ? WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{0,scrapNum,splitSn });
            }
            //报废数量等于零，修复不拆分
            else if(scrapNum == 0){
                String sql = "UPDATE T_WIP_TRACKING SET ERROR_FLAG = '0',NG_QTY = 0,REPAIR_STATUS = '3',REPAIR_END_TIME = NOW(),REPAIR_USER = ?,MOLD_ID = ? WHERE PRO_SN = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{repairUser,moldId,batchNo });
                sql = "UPDATE t_wip_tracking_lot SET ok_qty = ?,ng_qty = ? WHERE pro_sn = ? ";
                ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{wipTracking.getProQty(),0,batchNo });
            }
            transactionManager.commit(status);
        }catch (Exception e){
        	e.printStackTrace();
            resMap.put("code","500");
            resMap.put("msg","报废条码过站失败,失败原因:"+e.getMessage());
            transactionManager.rollback(status);
            return resMap;
        }
        resMap.put("code","200");
        resMap.put("msg","维修完成");
        resMap.put("batchNo",batchNo);
        resMap.put("splitSn",splitSn);
        return resMap;
    }




    @NotNull
    private List<Map<String, Object>> getList(UserPrincipal userPrincipal, String sql, AtomicReference<String> ngEmSn, WipTrackingLot lot) {
        List<Map<String, Object>> list;
        list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ ngEmSn.get() });
        lot.setMoId(String.valueOf(list.get(0).get("mo_id")));
        lot.setGroupId(String.valueOf(list.get(0).get("group_id")));
        lot.setGroupName(String.valueOf(list.get(0).get("group_name")));
        lot.setWorkStationId(String.valueOf(list.get(0).get("area_id")));
        lot.setReportUser(userPrincipal.getUserId());
        lot.setWorkTimes(new BigDecimal("0"));
        return list;
    }


}

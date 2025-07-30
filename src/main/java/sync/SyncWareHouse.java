package sync;

import com.kingdee.bos.webapi.sdk.K3CloudApi;
import com.more.buss.db.common.workstation.WorkStation;
import com.more.buss.db.common.workstation.WorkStationCmd;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SyncWareHouse extends SyncBase implements Job {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncWareHouse.class);

    //表名
    final String tableName = "T_WMS_AREA";
    //金蝶连接对象
    K3CloudApi client = new K3CloudApi();

    /**
     * ExecutionWorkContext 任务执行上下文
     *  Map<String,Object> params 传人参数
     *  Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {
        // TODO
        LOGGER.info("【仓库信息同步定时任务】：同步仓库开始-------------》start");
        getWareHouse(1);
        //首次同步时一定要先把修改注释掉，首次同步完之后再放开修改。
        //getSupplier(2);
        LOGGER.info("【仓库信息同步定时任务】：同步仓库结束-------------》end");
    }

    public void getWareHouse(int type) throws JobExecutionException {
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> listInfo = new ArrayList<>();
        List<List<Object>> lists = null;
        try {
            do {
                int startPage = (pageIdx - 1) * pageSize;
                StringBuffer sbf = new StringBuffer();
                sbf.append("{ ");
                sbf.append("\"FormId\":\"BD_STOCK\",");
                sbf.append("\"FieldKeys\":\"FName,FNumber,FStockProperty,FCREATEDATE,FMODIFYDATE\",");
                if (1 == type) {
                    String maxCreateTime = getMaxTime(tableName, "ERP_CREATE_TIME", "ERP_CREATE_TIME");
                    sbf.append("\"FilterString\": \"FCREATEDATE >= '" + maxCreateTime + "' AND FForbidStatus = 'A'\",");
                } else {
                    String maxEditTime = getMaxTime(tableName, "ERP_EDIT_TIME", "ERP_EDIT_TIME");
                    sbf.append("\"FilterString\": \"FMODIFYDATE >= '" + maxEditTime + "' AND FForbidStatus = 'A'\",");
                }
                sbf.append("\"OrderString\":\"FCREATEDATE\",");
                sbf.append("\"TopRowCount\":0,");
                sbf.append("\"StartRow\":" + startPage + ",");
                sbf.append("\"Limit\":10000,");
                sbf.append("\"SubSystemId\":\"\"");
                sbf.append(" }");
                //调用接口
                lists = client.executeBillQuery(sbf.toString());
                listInfo.addAll(lists);
                pageIdx++;
            } while (lists != null && lists.size() > 0);
            //执行保存
            saveWareHouse(listInfo, type);
        } catch (Exception e) {
            LOGGER.error("【仓库同步定时任务】：同步仓库失败，失败报错：" + printError(e));
            throw new JobExecutionException(e.getMessage());
        }
    }
        /**
         * 保存仓库
         * @param listInfo
         * @param type
         */
        public void saveWareHouse(List<List<Object>> listInfo,int type){
            List<WmsArea> wmsAreas = new ArrayList<WmsArea>();
            List<WorkStation> workStations = new ArrayList<WorkStation>();
            List<WorkStationCmd> workStationCmds = new ArrayList<WorkStationCmd>();

            for (List<Object> item : listInfo) {
                String supId;
                String workStationId;
                String workStationCmdId;
                String wareHouseCode = String.valueOf(item.get(1));
                //新增时如果存在，则跳过
                if (type == 1 && StringUtils.isNotBlank(getOldId(tableName,"area_sn",wareHouseCode))) continue;

                if (type == 1){
                    supId = GetUUid();
                    workStationId = GetUUid();
                    workStationCmdId = GetUUid();
                }else {
                    supId = getOldId(tableName,"area_sn",wareHouseCode);
                    workStationId = getOldId("T_WORKSTATION","tw_stationsn",wareHouseCode);
                    workStationCmdId = getOldId("T_WORKSTATION_CMD","tw_stationsn",wareHouseCode);
                }
                WmsArea wmsArea = new WmsArea();
                WorkStation workStation = new WorkStation();
                WorkStationCmd workStationCmd = new WorkStationCmd();
                wmsArea.setId(supId);
                wmsArea.setCreateUser(createUser);
                wmsArea.setCreateTime(new Date());
                wmsArea.setDeptId(deptId);
                wmsArea.setDataAuth(dataAuth);
                wmsArea.setErpCreateTime(parseDate(String.valueOf(item.get(3))));
                wmsArea.setErpEditTime(parseDate(String.valueOf(item.get(4))));
                wmsArea.setAreaSn(wareHouseCode);
                wmsArea.setAreaName(String.valueOf(item.get(0)));
                wmsArea.setAreaType(String.valueOf(item.get(2)));
                wmsArea.setRelateOrderset("WMS");
                wmsArea.setWarehouseType("1");
                wmsArea.setDataVersion(new Long("0"));
                wmsAreas.add(wmsArea);

                workStation.setTwStationId(wareHouseCode);
                workStation.setTwStationSn(wareHouseCode);
                workStation.setTwStationName(String.valueOf(item.get(0)));
                workStation.setTwLanguage("A");
                workStation.setId(workStationId);
                workStation.setDeptId(deptId);
                workStation.setCreateUser(createUser);
                workStation.setCreateTime(new Date());
                workStation.setDataAuth(dataAuth);
                workStations.add(workStation);

                workStationCmd.setTwStationSn(wareHouseCode);
                workStationCmd.setTcsCode(wareHouseCode);
                workStationCmd.setCreateTime(new Date());
                workStationCmd.setCreateUser(createUser);
                workStationCmd.setDeptId(deptId);
                workStationCmd.setId(workStationCmdId);
                workStationCmd.setDataAuth(dataAuth);
                workStationCmds.add(workStationCmd);
            }
            if(type == 1){
                //批量保存
                ServiceFacade.getDaoSupport().insertBatch(wmsAreas);
                ServiceFacade.getDaoSupport().insertBatch(workStations);
                ServiceFacade.getDaoSupport().insertBatch(workStationCmds);
            }else {
                //批量修改
                ServiceFacade.getDaoSupport().updateBatch(wmsAreas);
                ServiceFacade.getDaoSupport().updateBatch(workStations);
                ServiceFacade.getDaoSupport().updateBatch(workStationCmds);
            }
        }
    }


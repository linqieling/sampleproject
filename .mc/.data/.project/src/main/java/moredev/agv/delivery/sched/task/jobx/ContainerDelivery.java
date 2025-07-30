
package moredev.agv.delivery.sched.task.jobx;

import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import moredev.agv.agvinfo.model.entity.AgvAttr;
import moredev.agv.agvinfo.model.entity.AgvHttpLog;
import moredev.agv.agvinfo.model.entity.AgvStorageStatus;
import moredev.agv.container.vo.WmsPickVo;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;


import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description:容器总仓到分仓触发器
 * @author 林伟捷
 * 2023-07-04
 */
public class ContainerDelivery implements Job {

    private final Log log = LogFactory.getLog(ContainerDelivery.class);
    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * ExecutionWorkContext 任务执行上下文
     * Map<String,Object> params 传人参数
     * Object result 返回内容
     */
    @Override
    public void execute(ExecutionWorkContext context) throws JobExecutionException {

        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;


        /* 先配送再返仓*/

        try {

            //获取系统配置：总仓到分仓的配送时间（系统设置天数）
            IWrapper<SysParameterIni> sysWrapper = WrapperBuilder.create(SysParameterIni.class);
            sysWrapper.eq(SysParameterIni::getVrClass, "AGV002").eq(SysParameterIni::getDataAuth, dataAuth);
            SysParameterIni sysParameterIni = daoSupport.queryForBean(sysWrapper);
            Integer deliveryDate = Integer.valueOf(sysParameterIni.getVrValue());//天数
            log.error("生产时间=" + deliveryDate);

            SimpleDateFormat format = new SimpleDateFormat("YYYY-MM-dd");
            Calendar startDate=Calendar.getInstance();
            String startDateStr = format.format(startDate.getTime());
            startDate.add(Calendar.DATE,deliveryDate);
            String endDateStr = format.format(startDate.getTime());


            List<Map<String, Object>> scheduleList = daoSupport.queryForMapList("SELECT T.ITEM_CODE_ID,SUM(T.COUNTVAL) AS COUNTVAL FROM (SELECT T2.ITEM_ID AS ITEM_CODE_ID,1 AS COUNTVAL FROM T_VPS_PRODUCT_SCHEDULE_DETAIL T1 LEFT JOIN T_VPS_PRODUCT_SCHEDULE \n" +
                    "T2 ON T1.SCHEDULE_ID =T2.ID WHERE T1.DATA_AUTH =? AND T1.PRODUCT_DATE >=? AND T1.PRODUCT_DATE<=? ) T GROUP BY T.ITEM_CODE_ID ",new Object[]{dataAuth,startDateStr,endDateStr});

            List<String> itemCodeIdList = new ArrayList<>();//已经进行排程的物料料号集合


            for (int i = 0; i < scheduleList.size(); i++) {
                itemCodeIdList.add(StrKit.toString(scheduleList.get(i).get("ITEM_CODE_ID")));
            }

            //总仓配送分仓(先按最高库存再按计划)

            //获取AGV配送基础信息
            List<Map<String, Object>> agvConfigInfoList = daoSupport.queryForMapList("SELECT ID,ITEM_CODE_ID, ,IN_WH_ID," +
                    "SECOND_IN_WH,DELIVERY_WH_ID,STORE_DELIVERY_LOGIC  FROM T_AGV_CONFIG WHERE DATA_AUTH =?", new Object[]{dataAuth});
            agvConfigInfoList.stream().forEach(x -> {
                String containerCodeId = StrKit.toString(x.get("CONTAINER_CODE_ID"));//容器ID
                String itemCodeId = StrKit.toString(x.get("ITEM_CODE_ID"));//物料ID
                String deliveryWhId = StrKit.toString(x.get("DELIVERY_WH_ID"));//配送仓ID
                String secondInWhId = StrKit.toString(x.get("SECOND_IN_WH"));//次优先入库仓ID
                String inWhId = StrKit.toString(x.get("IN_WH_ID"));//入库仓ID
                String storeDeliveryLogic = StrKit.toString(x.get("STORE_DELIVERY_LOGIC"));//总仓配送逻辑
                if ("1".equals(storeDeliveryLogic)) {
                    //按最高库存
                    List<Map<String, Object>> totalStockList = daoSupport.queryForMapList("SELECT ID,MAX_STOCK FROM T_AGV_WH_MAXSTOCK WHERE WH_ID =? " +
                            "AND ITEM_CODE_ID =? AND DATA_AUTH =?", new Object[]{deliveryWhId, itemCodeId,  dataAuth});
                    if (null != totalStockList && totalStockList.size() > 0) {
                        Integer maxNum = Integer.valueOf(StrKit.toString(totalStockList.get(0).get("MAX_STOCK")));
                        //验证
                        try {
                            checkLocation(containerCodeId, inWhId, secondInWhId, deliveryWhId, maxNum, dataAuth);
                        } catch (JobExecutionException e) {
                            throw new RuntimeException(e);
                        }
                        //开启配送流程
                        distributionFlow(containerCodeId,dataAuth,maxNum,inWhId,secondInWhId,deliveryWhId,"2");
                    }
                } else {
                    //判断基础信息配置的物料ID是否进行排程
                    Map<String, Object> scheduleMap = new HashMap<>();
                    Integer count = Integer.valueOf(StrKit.toString(scheduleMap.get("COUNTVAL")));//获取容器
                    //验证
                    try {
                        checkLocation(containerCodeId, inWhId, secondInWhId, deliveryWhId, count, dataAuth);
                    } catch (JobExecutionException e) {
                        throw new RuntimeException(e);
                    }
                    //开启配送流程
                    distributionFlow(containerCodeId,dataAuth,count,inWhId,secondInWhId,deliveryWhId,"2");
                }

            });

            //计划内不用的容器送回总仓(移位)

            //分仓的相关容器
            List<Map<String, Object>> subWareHouseList = daoSupport.queryForMapList("SELECT ID,ITEM_CODE_ID,CONTAINER_CODE_ID,DELIVERY_WH_ID," +
                    "IN_WH_ID,SECOND_IN_WH FROM T_AGV_CONFIG WHERE STORE_DELIVERY_LOGIC ='0' WHERE DATA_AUTH =?", new Object[]{dataAuth});

            List<Map> filterContainerList = subWareHouseList.stream().filter(x -> {
                return itemCodeIdList.indexOf(StrKit.toString(x.get("ITEM_CODE_ID"))) != -1;
            }).collect(Collectors.toList());

            Map<String, List<Map>> containerCodeIdGroup = filterContainerList.stream().collect(Collectors.groupingBy(x -> {
                return StrKit.toString(x.get("CONTAINER_CODE_ID"));
            }));//容器分组

            for (Map.Entry<String,  List<Map>> entry : containerCodeIdGroup.entrySet()) {
                String key = entry.getKey();
                List<Map> value = entry.getValue();
                value.stream().forEach(x -> {
                    String deliveryWhId = StrKit.toString(x.get("DELIVERY_WH_ID"));//配送仓ID
                    String secondInWhId = StrKit.toString(x.get("SECOND_IN_WH"));//次优先入库仓ID
                    String inWhId = StrKit.toString(x.get("IN_WH_ID"));//入库仓ID
                    try {
                        checkLocation(key, inWhId, secondInWhId, deliveryWhId, value.size(), dataAuth);
                    } catch (JobExecutionException e) {
                        throw new RuntimeException(e);
                    }
                    distributionFlow(key,dataAuth,value.size(),inWhId,secondInWhId,deliveryWhId,"1");
                });
            }
            transactionManager.commit(transactionStatus);
            // 事务提交
        } catch (Exception e) {

            // 事务回滚
            transactionManager.rollback(transactionStatus);
        }
    }

    /*
    *总仓到分仓配送流程
    */
    private void distributionFlow(String container,String dataAuth,Integer needNum,String inWhId,String secondWhId,String deliveryId,String type)
    {

        List<Map<String,Object>> warehouseList =new ArrayList<>();//对应库位集合

        //获取总仓或配送仓的拣货数据
        List<String> fromWarehouseList=new ArrayList<>();//最后拣货库位

        List<String> firstWarehouseList= getPickingByWareHouse(container, dataAuth,inWhId,needNum);//主仓

        List<String> secondWarehouseList = getPickingByWareHouse(container, dataAuth,secondWhId,needNum);//次优先仓

        firstWarehouseList.addAll(secondWarehouseList);//先出次优先仓


        if (secondWarehouseList.size()<needNum)
        {
            firstWarehouseList=firstWarehouseList.subList(0,(needNum-secondWarehouseList.size())-1);//次优先仓不满足的入库仓补
            fromWarehouseList.addAll(firstWarehouseList);
        }

        //获取需要配送的库位
        List<String>  toWarehouseList = getDeliveryByWareHouse(container, dataAuth, needNum,deliveryId);
        for (int i = 0; i <toWarehouseList.size() ; i++) {
            Map<String,Object>map=new HashMap();
            map.put("fromWhId",firstWarehouseList.get(i));
            map.put("toWhId",toWarehouseList.get(i));
            warehouseList.add(map);
        }
        //发送AGV
        warehouseList.stream().forEach(x->{
            setAgvTask(dataAuth,container,StrKit.toString(x.get("fromWhId")),StrKit.toString(x.get("toWhId")));
        });

    }




    /*
       按照容器优先级与是否专用找到对应库位
     */
    private List<String> getDeliveryByWareHouse(String container, String dataAuth, Integer needNum,String whId)
    {
        List<String> locationTypeStrList = new ArrayList<>();//库位类型集合

        List<String> wareHouseIdStrList = new ArrayList<>();//库位ID集合

        List<String> storageIdList = new ArrayList<>();//根据需求数量截断库位ID集合

        locationTypeStrList=matchPriory(container,dataAuth);

        //校验分仓是否有这么多库位
        List<Map<String, Object>> deliveryIdList = new ArrayList<>();

        List<String> deliveryIdStrList = new ArrayList<>();
        idsList(whId, deliveryIdList);//获取分仓下所有库位
        deliveryIdList = deliveryIdList.stream().filter(x -> {
            return "3".equals(x.get("AREA_TYPE"));
        }).collect(Collectors.toList());

        deliveryIdList.forEach(x->{
            deliveryIdStrList.add(StrKit.toString(x.get("ID")));
        });
        //确定库位ID在指定库位底下
        locationTypeStrList=locationTypeStrList.stream().filter(x->{
            return deliveryIdStrList.indexOf(x)!=-1;
        }).collect(Collectors.toList());

        //获取仓库属性对应的容器优先级的库位ID
        locationTypeStrList.stream().forEach(y->{
            IWrapper<AgvAttr> agvAttrIWrapper = WrapperBuilder.create(AgvAttr.class);
            agvAttrIWrapper.eq(AgvAttr::getAreaType, y).eq(AgvAttr::getDataAuth, dataAuth);
            List<AgvAttr> agvAttrList = daoSupport.queryForBeanList(agvAttrIWrapper);
            agvAttrList.stream().forEach(z -> {
                wareHouseIdStrList.add(StrKit.toString(z.getWhId()));
            });
        });

        if (null!=wareHouseIdStrList&&wareHouseIdStrList.size()>0)
        {
            storageIdList=wareHouseIdStrList.stream().limit(needNum).collect(Collectors.toList());
        }
        //根据专用和公用对库位进行排序
        List<String> sortWhIdList=new ArrayList<>();//最终排序好的库位
        List<String> monopolize=new ArrayList<>();//专用库位
        List<String> common=new ArrayList<>();//公用库位
        List<String> ordinary=new ArrayList<>();//普通库位



        storageIdList.stream().forEach(x->{
            List<Map<String, Object>> monopolizeList = daoSupport.queryForMapList("SELECT 1 FROM T_AGV_LINE_AREA " +
                    "WHERE IS_EXCLUSIVE ='1' AND WH_ID =? AND DATA_AUTH =? ",new Object[]{x});
            if (null!=monopolizeList&&monopolizeList.size()>0)
            {
                monopolize.add(x);
            }else {
                List<Map<String, Object>> commonList = daoSupport.queryForMapList("SELECT 1 FROM T_AGV_LINE_AREA " +
                        "WHERE IS_PUBLIC ='1'  AND WH_ID =? AND DATA_AUTH =? ", new Object[]{x});
                if (null!=commonList&&commonList.size()>0)
                {
                    common.add(x);
                }else {
                    ordinary.add(x);
                }
            }
        });
        sortWhIdList.addAll(monopolize);
        sortWhIdList.addAll(common);
        sortWhIdList.addAll(ordinary);

        return sortWhIdList;
    }

    private void checkLocation(String container, String inWhId, String secondWhId, String deliveryId, Integer needNum, String dataAuth) throws JobExecutionException {
        //校验入库仓是否有这么多容器
        String totalWareHouseSql = "SELECT ID,STORAGE_ID FROM T_WMS_STOCK_INFO WHERE ITEM_CODE_ID =? " +
                "AND WH_ID =? AND DATA_AUTH =?";
        List<Map<String, Object>> inWhIdList = daoSupport.queryForMapList(totalWareHouseSql, new Object[]{container, inWhId, dataAuth});
        List<Map<String, Object>> secondWhIdList = new ArrayList<>();
        Integer sumWhIdNum = inWhIdList.size();//总仓容器数量
        //是否存在次优先仓，存在：与入库仓一起计算，不存在：入库仓单独计算 先出次优先仓的容器
        if (StrKit.isNotBlank(secondWhId) && !"null".equals(secondWhId)) {
            secondWhIdList = daoSupport.queryForMapList(totalWareHouseSql, new Object[]{container, secondWhId, dataAuth});
            sumWhIdNum += secondWhIdList.size();
        }
        if (sumWhIdNum < needNum) {
            log.error("总仓配送分仓任务失败： 数量不足！");
            throw new JobExecutionException("总仓配送分仓任务失败：总仓的容器数量不足！");
        }
        //校验分仓是否有这么多库位
        List<Map<String, Object>> deliveryIdList = new ArrayList<>();
        idsList(deliveryId, deliveryIdList);//获取分仓下所有库位
        deliveryIdList = deliveryIdList.stream().filter(x -> {
            return "3".equals(x.get("AREA_TYPE"));
        }).collect(Collectors.toList());

        Integer deliveryNum = deliveryIdList.size();

        if (deliveryNum < needNum) {
            log.error("总仓配送分仓任务失败：分仓空闲库位数量不足！");
            throw new JobExecutionException("总仓配送分仓任务失败：分仓空闲库位数量不足！");
        }

        //是否有容器优先级
        List<Map<String, Object>> containerPrioryList = daoSupport.queryForMapList("SELECT 1 FROM T_AGV_CONTAINER_PRIORITY WHERE CONTAINER_CODE_ID =?", new Object[]{container});
        if (null==containerPrioryList||containerPrioryList.size()==0)
        {
            log.error("总仓配送分仓任务失败：容器尚未配置优先级！");
            throw new JobExecutionException("总仓配送分仓任务失败：容器尚未配置优先级！");
        }


        //满足容器优先级的库位是否大于所需库位
        List<String> typeList = matchPriory(container, dataAuth);
        //获取对应库位类型的仓库
        IWrapper<AgvAttr> agvAttrIWrapper = WrapperBuilder.create(AgvAttr.class);
        agvAttrIWrapper.in(AgvAttr::getAreaType, typeList).eq(AgvAttr::getDataAuth, dataAuth);
        List<AgvAttr> agvAttrList = daoSupport.queryForBeanList(agvAttrIWrapper);
        if (agvAttrList.size()<needNum)
        {
            log.error("总仓配送分仓任务失败：已配置容器优先级的库位数量不足！");
            throw new JobExecutionException("总仓配送分仓任务失败：已配置容器优先级的库位数量不足！");
        }


    }

    /*递归获取库位*/
    private List<String> idsList(Object value, List<Map<String, Object>> list) {
        String mainSql = "SELECT ID,AREA_TYPE  FROM T_WMS_AREA WHERE ID =?";
        List<Map<String, Object>> mainList = ServiceFacade.getDaoSupport().queryForMapList(mainSql, new Object[]{value});
        list.add(mainList.get(0));
        String sql = "SELECT ID,AREA_TYPE  FROM T_WMS_AREA WHERE SUPERIOR_ID =? ";
        List<Map<String, Object>> childList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{value});
        if (null == childList || childList.size() == 0) {
            return null;
        }
        childList.stream().forEach(x -> {
            idsList(x.get("ID"), list);
        });
        return null;
    }

    /*
     * @description:发生任务到AGV
     * @author: lwj
     * @date: 2023/7/11 下午 08:02
     * @param: [dataAuth, container, fromId, toId]
     * @return: void
     **/
    private void setAgvTask(String dataAuth, String container, String fromId, String toId) {
        //TODO 发送任务到AGV
        Map<String, String> tMap = new HashMap<>();
        tMap.put("TASKCODE", "TASKCODE" + IdKit.simpleUUID());
        tMap.put("REQUESTID", IdKit.simpleUUID());
        tMap.put("DOC_NUM", null);
        tMap.put("TASKTYPE", "2");//任务类型，暂不确定
        tMap.put("FROM", fromId);//源（起点）
        tMap.put("TO", toId);//目标（终点）
        tMap.put("ITEM_SN", container);
        tMap.put("TYPE", "AGV分仓配送回总仓");
        tMap.put("PRIORITY", "127");
        tMap.put("GROUPID", "GROUPID");
        tMap.put("DIRECTION", "In");

        //记录接口调用日志
        AgvHttpLog agvHttpLog = new AgvHttpLog();
        agvHttpLog.setId(IdKit.simpleUUID());
        agvHttpLog.setCreateTime(DateKit.currentTime());
        agvHttpLog.setDataAuth(dataAuth);
        agvHttpLog.setMethod("");
        try {
            agvHttpLog.setReqdata(JsonKit.toJson(tMap));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        agvHttpLog.setRes("");
        agvHttpLog.setType("AGV分仓配送回总仓");
        agvHttpLog.setUrl("");
        daoSupport.insert(agvHttpLog);

        //TODO 新增分配库位信息（表T_AGV_STORAGE_STATUS），状态为占用。
        AgvStorageStatus agvStorageStatus = new AgvStorageStatus();
        agvStorageStatus.setId(IdKit.simpleUUID());
        agvStorageStatus.setItemSn(Convert.toStr(container, ""));
        agvStorageStatus.setStatus("1");
        agvStorageStatus.setStorageId(Convert.toStr(toId, ""));
        agvStorageStatus.setCreateTime(DateKit.currentTime());
        agvStorageStatus.setDataAuth(dataAuth);
        daoSupport.insert(agvStorageStatus);
        agvStorageStatus = new AgvStorageStatus();
        agvStorageStatus.setId(IdKit.simpleUUID());
        agvStorageStatus.setItemSn(Convert.toStr(container, ""));
        agvStorageStatus.setStatus("1");
        agvStorageStatus.setStorageId(fromId);
        agvStorageStatus.setCreateTime(DateKit.currentTime());
        agvStorageStatus.setDataAuth(dataAuth);
        daoSupport.insert(agvStorageStatus);
    }

    /*获取拣货库位*/
    private List<String> getPickingByWareHouse(String container, String dataAuth, String whId, Integer needNum) {

        String mainSql="SELECT STORAGE_ID FROM T_WMS_STOCK_INFO T1 LEFT JOIN T_AGV_ATTR t2 ON T1.STORAGE_ID=T2.WH_ID \n" +
                "WHERE ITEM_CODE_ID =? AND ( WH_ID=? OR DISTRICT_ID=? OR STORAGE_ID=? ) AND STORAGE_ID  IS NOT NULL AND T2.AREA_TYPE =?  ";

        List<Map<String, Object>> storageIdList = daoSupport.queryForMapList("SELECT STORAGE_ID FROM T_WMS_STOCK_INFO" +
                " WHERE ITEM_CODE_ID =? AND ( WH_ID=? OR DISTRICT_ID=? OR STORAGE_ID=? ) AND STORAGE_ID  IS NOT NULL ", new Object[]{container,whId,whId,whId});
        storageIdList.stream().forEach(x->{
            List<Map<String, Object>> areaTypeList = daoSupport.queryForMapList("SELECT AREA_TYPE FROM T_AGV_ATTR WHERE WH_ID =?", new Object[]{x.get("STORAGE_ID")});
            if(null!=areaTypeList&&areaTypeList.size()>0)
            {
                x.put("AREA_TYPE",areaTypeList.get(0).get("AREA_TYPE"));
            }else {
                x.put("AREA_TYPE",null);
            }
        });
        //容器优先级集合
        List<String>  prioryList= matchPriory(container, dataAuth);
        Collections.reverse(prioryList);//反转 从第九级优先级库位类型开始

        List<Map> pickingList=new ArrayList<>();

        //不同库位类型对应的不同库位
        prioryList.stream().forEach(x->{
            Map<String,Object> map=new HashMap<>();
            List<Map<String, Object>> storageList = storageIdList.stream().filter(y -> {
                return x.equals(y.get("AREA_TYPE"));
            }).collect(Collectors.toList());
            map.put("areaType",x);
            map.put("storageList",storageList);
            pickingList.add(map);
        });

        List<String> storageIdStrList=new ArrayList<>();//最终获取的拣货库位

        for (Map x:pickingList
             ) {
            String areaType=StrKit.toString(x.get("areaType"));//库位类型
            //获取对应的拣货策略
            mainSql+=getPicking(areaType,dataAuth);
            //对应库位类型的库位进行拣货策略排序
            List<Map<String, Object>> wmsInfoList = daoSupport.queryForMapList(mainSql, new Object[]{container, whId, whId, whId, areaType});
            if (null!=wmsInfoList&&wmsInfoList.size()!=0) {
                if (wmsInfoList.size() > needNum) {//库位数量是否大于需求数量
                    wmsInfoList=wmsInfoList.subList(0,needNum-1);
                }
                wmsInfoList.stream().forEach(y->{
                    storageIdStrList.add(StrKit.toString(y.get("STORAGE_ID")));
                });
            }

        };

        return storageIdStrList;

    }


    /*容器优先级*/

    private List<String> matchPriory(String container,String dataAuth)
    {
        List<String> locationTypeStrList = new ArrayList<>();//库位类型集合
        List<Map<String, Object>> locationTypeList = daoSupport.queryForMapList("SELECT FIRST_STORAGE_TYPE,SECOND_STORAGE_TYPE,THREE_STORAGE_TYPE," +
                " FOUR_STORAGE_TYPE,FIVE_STORAGE_TYPE,SIX_STORAGE_TYPE,SEVEN_STORAGE_TYPE,EIGHT_STORAGE_TYPE,NINE_STORAGE_TYPE " +
                " FROM T_AGV_CONTAINER_PRIORITY WHERE CONTAINER_CODE_ID =? AND DATA_AUTH =? ", new Object[]{container, dataAuth});
        locationTypeList.stream().forEach(y -> {
            Collections.addAll(locationTypeStrList, StrKit.toString("FIRST_STORAGE_TYPE"),
                    StrKit.toString("SECOND_STORAGE_TYPE"), StrKit.toString("THREE_STORAGE_TYPE"),
                    StrKit.toString("FOUR_STORAGE_TYPE"), StrKit.toString("FIVE_STORAGE_TYPE"),
                    StrKit.toString("SIX_STORAGE_TYPE"), StrKit.toString("SEVEN_STORAGE_TYPE"),
                    StrKit.toString("EIGHT_STORAGE_TYPE"), StrKit.toString("NINE_STORAGE_TYPE"));
        });
        //获取容器优先级库位类型
        List<String> typeList = locationTypeStrList.stream().distinct().collect(Collectors.toList());
        return typeList;
    }

    /*
    *
    * 获取库位类型对应的拣货策略
    * */

    private String getPicking(String storageType,String dataAuth){

        String pickSql="SELECT TWPT.TACTICS_SN,TWPT.TACTICS_VALUE,TWPSD.FIFO_DAY,TWA.AREA_SN,TWA.AREA_NAME\r\n" +
                "FROM T_WMS_PICK_CONFIGURE TWPC\r\n" +
                "LEFT JOIN T_WMS_PICK_SCHEME TWPS ON TWPC.SCHEME_ID = TWPS.ID\r\n" +
                "LEFT JOIN T_WMS_PICK_SCHEME_DETAIL TWPSD ON TWPSD.SCHEME_ID = TWPS.ID\r\n" +
                "LEFT JOIN T_WMS_PICK_TACTICS TWPT ON TWPSD.TACTICS_SN = TWPT.TACTICS_SN AND TWPSD.DATA_AUTH = TWPT.DATA_AUTH\r\n" +
                "LEFT JOIN T_WMS_AREA TWA ON TWA.ID = TWPC.PICK_VALUE\r\n" +
                "WHERE TWPC.PICK_TYPE = '4'\r\n" +
                "AND TWPT.TACTICS_USE = '2'\r\n" +
                "AND TWPC.PICK_VALUE = ?\r\n" +
                "AND TWPC.DATA_AUTH=? "+
                "ORDER BY TWPSD.ORDER_BY,TWPT.TACTICS_SN ASC\r\n";
        //根据库位类型获取拣货策略
        List<WmsPickVo> areaPickList = daoSupport.queryForBeanList(pickSql,new Object[]{storageType,dataAuth},WmsPickVo.class);
        //拼接排序顺序
        List<String> tacticsValueList = new ArrayList<>();
        String orderStr = "";
        for (WmsPickVo wmsPickVo : areaPickList) {
            if (StrKit.isNotBlank(wmsPickVo.getTacticsValue())) {
                tacticsValueList.add(wmsPickVo.getTacticsValue());
            }
        }
        if (!tacticsValueList.isEmpty()) {
            orderStr = StringUtils.join(tacticsValueList.toArray(), ",");
        }
        String orderSql = "";
        if (StrKit.isNotBlank(orderStr)) {
            orderSql = " ORDER BY " + orderStr;
        } else {
            //默认按照入库时间升序
            orderSql = " ORDER BY T.INSTOCK_TIME ";
        }
        return orderSql;
    }


}

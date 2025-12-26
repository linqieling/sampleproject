
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.snconfigure.func.config.PackTacticsConnectDao;
import com.more.mes.common.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackSnInfo;
import moredev.productionctrl.packmanage.packtacticsset.dao.PackTacticsDao;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.*;
/**
 * @Title 包装逻辑校验并过站
 * @Description 包装逻辑校验并过站
 * @ClassName PackStationServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-4-19 yuqian 创建类
 * @Description old c1b8dfde4fd14b31ba4f54135a066c12  new  53c6a83260c64435a012c586291dc514
 */
public class PackStationServiceImpl2 implements FuncService
{
    private final Log log = LogFactory.getLog(this.getClass());
    String takePlaceWarnSn = "";//占位提示SN
    int takePlaceWarnIndex=0;//提示SN当前索引
    Map<String, Object> boxSnMap = new HashMap<String, Object>();//容器SN 信息
    String packtype="1";
    String resrult="OK";
    String[] sectionSn=null;//号段SN信息
    String unPackedSn=null;//要提示的未包装SN
    String[] allSn=null;//获取所有SN信息
    Boolean isTakeplace=false;
    String mIsInput="";//是否首次投入 Y是 N否
    String operaBoxSn="";//可用箱
    Boolean isSuc=true;//执行SN是否成功
    int snNum=1;//SN数量，默认1
    String level ="";
    String dataAuth;
    String rightPackQty;
    String rightCurContainer;
    String rightContainerCapacity;
    String rightContainerStatus;
    String isMixPack;//是否混单包装
    String autoprint="";
    String supSn="";//过站后-获取父级容器SN

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try {
            Map<String, Object> resultMsg = new HashMap<String, Object>();
            Map<String, Object> map = DataUtils.getAddData(context);
            if(map == null) {
                return (T)Result.fail("必传参数为空");
            }
            String packSn = DataUtils.getMapString(map, "packSn");// 产品SN
            String workStationSn = DataUtils.getMapString(map, "workStationSn");// 工作中心
            String workStationId = DataUtils.getMapString(map, "workStationId");// 工作中心ID
            String customerPn = DataUtils.getMapString(map, "customerPn");//零件号
            String moNumber = DataUtils.getMapString(map, "moNumber");// 制令单号
            String addType = DataUtils.getMapString(map, "addType");// 1.产品sn回车新增 /2.自定义容器新增，3.库内包装。4.车间包装
            Boolean isSelected = Boolean.valueOf(DataUtils.getMapString(map, "isContainer"));// 是否容器包装
            Map<String, Object> result = (Map<String, Object>) map.get("result");// 层级数据
            String tacticsId = DataUtils.getMapString(map, "tacticsCode");// 策略编码
            String actualWeiht = DataUtils.getMapString(map, "actualWeiht");// 实际重量
            String zTreeRightSn = DataUtils.getMapString(map, "zTreeRightSn");//容器SN
            String enclosureProSn = DataUtils.getMapString(map, "enclosureProSn");// 附件SN前的产品SN
            String docNo = DataUtils.getMapString(map, "docNo");// 单号
            String encActualWeiht = DataUtils.getMapString(map, "encActualWeiht");// 单根重量
            isMixPack = DataUtils.getMapString(map, "isMixPack");
            rightPackQty = StringUtils.isBlank(DataUtils.getMapString(map, "rightPackQty")) ? "0": DataUtils.getMapString(map, "rightPackQty");
            rightCurContainer = DataUtils.getMapString(map, "rightCurContainer");
            rightContainerCapacity = DataUtils.getMapString(map, "rightContainerCapacity");
            rightContainerStatus = DataUtils.getMapString(map, "rightContainerStatus");
            dataAuth = context.getUserPrincipal().getDataAuth();
            Map<String, Object> autoMap = new HashMap<String, Object>();
            String loginName = context.getUserPrincipal().getLoginName();
            JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
            transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction(transactionDefinition);
            UserDetail userDetails = context.getUserPrincipal().getUserDetails();
            switch (addType) {
                case "1":
                    packSn = StringUtils.isNotBlank(enclosureProSn) ? enclosureProSn : packSn;
                    actualWeiht = StringUtils.isNotBlank(encActualWeiht) ? encActualWeiht : actualWeiht;
                    resrult = checkBoxSn(result, dataAuth, workStationSn, moNumber, packSn, isSelected, workStationId,
                            tacticsId, actualWeiht, zTreeRightSn,loginName,context,customerPn,userDetails);
                    break;
                case "2":
                    String supBoxSn = "";
                    boolean isFlag = true;
                    List<Map<String, Object>> bonList = (List<Map<String, Object>>) map.get("boxInfo");// 容器信息
                    tacticsId = DataUtils.getMapString(map, "tacticsId");// 策略编码
                    JSONArray onlieList = new JSONArray(DataUtils.getMapString(map, "onlieList"));// 是否在线打印标识
                    // 便利所有自定义容器，校验是否符合条码规则
                    String boxSn;
                    String boxLevel;
                    if (!isSelected) {
                        String defaultBoxSn = DataUtils.getMapString(map, "defaultBoxSn");
                        String levelCount = DataUtils.getMapString(map, "levelCount");
                        for (int i = bonList.size() - 1; i >= 0; i--) {
                            Map<String, Object> bonInfo = bonList.get(i);
                            boxLevel = DataUtils.getMapString(bonInfo, "level");
                            boxSn = null;
                            List<Object> resList;
                            if(StringUtils.isNotBlank(DataUtils.getMapString(bonInfo, "boxSn")) &&
                                    DataUtils.getMapString(bonInfo, "boxSn").equals(defaultBoxSn)
                                    && ((i + 1) + "").equals(levelCount)) {
                                supBoxSn = defaultBoxSn;
                                continue;
                            }
                            // 是否在线打印
                            if ((StringUtils.isBlank(onlieList.get(i).toString())|| onlieList.get(i).toString().equals("N"))) {
                                boxSn = DataUtils.getMapString(bonInfo, "boxSn");
                                resList = new PackSnInfoDao().checkRule(dataAuth, tacticsId, boxSn, boxLevel,userDetails);
                                if (resList.get(0).toString().contains("NG")) {
                                    resrult = resList.get(0).toString();
                                    isFlag = false;
                                    throw new Exception(resList.get(0).toString());
                                }
                            }
                            // 生成容器SN
                            resList = new PackSnInfoDao().createBoxSnNew(dataAuth, tacticsId, boxLevel, boxSn,
                                    (i + 1) == bonList.size() ? "" : supBoxSn, moNumber,
                                    StringUtils.isBlank(workStationSn) || workStationSn.equals("null") ? "" : workStationSn,
                                    "", "",context.getUserPrincipal().getUserDetails().getLoginName(),userDetails);
                            if (resList.get(1).toString().contains("NG")) {
                                resrult = resList.get(1).toString();
                                isFlag = false;
                                throw new Exception(resrult);
                            }
                            // 将生成的容器SN 赋值到原先sn中，方便后续将其变为父级容器
                            supBoxSn = resList.get(0).toString();
                            if(StringUtils.isBlank(supBoxSn)) {
                                throw new Exception("生成父级容器失败");
                            }
                            bonInfo.put("boxSn", resList.get(0));
                            if (boxLevel.equals("1")) {
                                level = boxLevel;
                                operaBoxSn = resList.get(0).toString();
                            }
                        }

                    } else {
                        String checkLevel = DataUtils.getMapString(map, "checkLevel");
                        String defaultBoxSn = DataUtils.getMapString(map, "defaultBoxSn");
                        // 生成容器SN
                        String[] checklevels = checkLevel.split(",");
                        for (int i = checklevels.length; i > 0; i--) {
                            boxSn = null;
                            JSONObject bonInfo = new JSONObject(bonList.get(i - 1));
//						boxLevel = bonInfo.getString("level");
                            boxLevel = bonInfo.get("level").toString();
                            if (bonInfo.getString("boxSn").equals(defaultBoxSn)) {
                                supBoxSn = defaultBoxSn;
                                operaBoxSn = defaultBoxSn;
                                continue;
                            }
                            List<Object> resList;
                            // 是否在线打印
                            if (onlieList.get(i - 1) == null || onlieList.get(i - 1).toString().trim().equals("")
                                    || (onlieList.get(i - 1)).equals("N")) {
                                boxSn = bonInfo.getString("boxSn");
                                resList = new PackSnInfoDao().checkRule(dataAuth, tacticsId, boxSn, boxLevel,userDetails);

                                if (resList.get(0).toString().contains("NG")) {
                                    resrult = resList.get(0).toString();
                                    isFlag = false;
                                    throw new Exception(resrult);
                                }
                            }
                            // 生成容器SN
                            resList = new PackSnInfoDao().createBoxSnNew(dataAuth, tacticsId, boxLevel, boxSn,
                                    (i + 1) == bonList.size() ? "" : supBoxSn, moNumber,
                                    StringUtils.isBlank(workStationSn) || workStationSn.equals("null") ? "" : workStationSn,
                                    "", "",context.getUserPrincipal().getLoginName(),userDetails);
                            log.error("结果1"+resList);
                            if (resList.get(1).toString().contains("NG")) {
                                resrult = resList.get(1).toString();
                                isFlag = false;
                                throw new Exception(resrult);
                            }
                            // 将生成的容器SN 赋值到原先sn中，方便后续将其变为父级容器
                            supBoxSn = resList.get(0).toString();
                            bonInfo.put("boxSn", resList.get(0));
                            if (boxLevel.equals(checklevels[checklevels.length - 1])) {
                                level = boxLevel;
                                operaBoxSn = resList.get(0).toString();
                            }
                        }
                    }

                    if (isFlag) {
                        Boolean isCheckMinContiane = Boolean.valueOf(DataUtils.getMapString(map, "isCheckMinContiane"));
                        JSONArray checkIndex = new JSONArray(DataUtils.getMapString(map, "checkIndex"));
                        String nextSectionSn = DataUtils.getMapString(map, "nextSectionSn");
                        if (StringUtils.isBlank(workStationSn) || workStationSn.equals("null")) {
                            resrult = boxOrSnStation(dataAuth, null, moNumber, false, null, actualWeiht, false, checkIndex,
                                    packSn, "", loginName, userDetails);
                        } else {
                            resrult = boxOrSnStation(dataAuth,
                                    StringUtils.isBlank(workStationSn) || workStationSn.equals("null") ? "" : workStationSn,
                                    moNumber, isSelected, workStationId, actualWeiht, isCheckMinContiane, checkIndex,
                                    packSn, nextSectionSn, loginName, userDetails);
                        }
                        if (resrult.contains("NG")) {
                            throw new Exception(resrult);
                        }
                    }

                    break;
                case "3":
                    packSn = StringUtils.isNotBlank(enclosureProSn) ? enclosureProSn : packSn;
                    actualWeiht = StringUtils.isNotBlank(encActualWeiht) ? encActualWeiht : actualWeiht;
                    resrult = createBoxSn(result, dataAuth, moNumber, tacticsId, actualWeiht, packSn, isSelected,
                            zTreeRightSn,loginName,userDetails);
                    break;
                case "4":

                    String custCode = DataUtils.getMapString(map, "custCode");// 单号客户
                    String modelCodeId = DataUtils.getMapString(map, "modelCodeId");// 物料料号
                    String controlTypeValue = DataUtils.getMapString(map, "controlTypeValue");// 属性编码
                    String controlValue = DataUtils.getMapString(map, "controlValue");// 属性管控值
                    String planQty = DataUtils.getMapString(map, "planQty");// 计划数量
                    if (isSelected) {
                        packSn = StringUtils.isNotBlank(enclosureProSn) ? enclosureProSn : packSn;
                        actualWeiht = StringUtils.isNotBlank(encActualWeiht) ? encActualWeiht : actualWeiht;
                        resrult = createBoxSnByDocNo(result, docNo, tacticsId, actualWeiht, packSn, modelCodeId, zTreeRightSn,
                                planQty, custCode, isSelected, controlTypeValue, controlValue,context);

                    } else {
                        // 先校验产品SN 是否存在附件SN
                        packSn = StringUtils.isNotBlank(enclosureProSn) ? enclosureProSn : packSn;
                        actualWeiht = StringUtils.isNotBlank(encActualWeiht) ? encActualWeiht : actualWeiht;
                        resrult = createBoxSnByDocNo(result, docNo, tacticsId, actualWeiht, packSn, modelCodeId,
                                zTreeRightSn, planQty, custCode, isSelected, controlTypeValue, controlValue,context);
                    }
                    break;
                case "5":
                    supBoxSn = "";
                    isFlag = true;
                    bonList = (List<Map<String, Object>>) map.get("boxInfo");// 容器信息
                    tacticsId = DataUtils.getMapString(map, "tacticsId");// 策略编码
                    onlieList = new JSONArray(DataUtils.getMapString(map, "onlieList"));// 是否在线打印标识
                    // 便利所有自定义容器，校验是否符合条码规则
                    boxSn = "";
                    boxLevel = "";
                    String defaultBoxSn = DataUtils.getMapString(map, "defaultBoxSn");
                    String levelCount = DataUtils.getMapString(map, "levelCount");
                    for (int i = bonList.size() - 1; i >= 0; i--) {
                        Map<String, Object> bonInfo = bonList.get(i);
                        boxLevel = DataUtils.getMapString(bonInfo, "level");
                        boxSn = null;
                        List<Object> resList;
                        if (DataUtils.getMapString(bonInfo, "boxSn").equals(defaultBoxSn)
                                && ((i + 1) + "").equals(levelCount)) {
                            supBoxSn = defaultBoxSn;
                            continue;
                        }
                        // 是否在线打印
                        if (((onlieList.get(i) == null || onlieList.get(i).toString().trim().equals("")) || (onlieList.get(i)).equals("N"))) {
                            boxSn = DataUtils.getMapString(bonInfo, "boxSn");
                            resList = new PackSnInfoDao().checkRule(dataAuth, tacticsId, boxSn, boxLevel,userDetails);
                            if (resList.get(0).toString().contains("NG")) {
                                resrult = resList.get(0).toString();
                                isFlag = false;
                                throw new Exception(resrult);
                            }
                        }
                        // 生成容器SN
                        resList = new PackSnInfoDao().createBoxSnNew(dataAuth, tacticsId, boxLevel, boxSn,
                                (i + 1) == bonList.size() ? "" : supBoxSn, "",
                                StringUtils.isBlank(workStationSn) || workStationSn.equals("null") ? "" : workStationSn,
                                docNo, DataUtils.getMapString(map, "modelCodeId"),context.getUserPrincipal().getUserDetails().getLoginName(),userDetails);
                        if (resList.get(1).toString().contains("NG")) {
                            resrult = resList.get(1).toString();
                            isFlag = false;
                            throw new Exception(resrult);
                        }
                        // 将生成的容器SN 赋值到原先sn中，方便后续将其变为父级容器
                        supBoxSn = resList.get(0).toString();
                        bonInfo.put("boxSn", resList.get(0));
                        if (boxLevel.equals("1")) {
                            level = boxLevel;
                            operaBoxSn = resList.get(0).toString();
                        }
                    }
                    if (isFlag) {
                        saveCheckInfo(packSn, docNo, DataUtils.getMapString(map, "modelCodeId"), tacticsId, actualWeiht,
                                DataUtils.getMapString(map, "custCode"),context);
                    }
                    break;
                default:
                    break;
            }
            if (resrult.contains("NG")) {
                throw new Exception(resrult);
            }
            log.info("autoprint::" + autoprint);
            if (StringUtils.isNotBlank(autoprint)) {
                autoMap = new PackSnInfoDao().isAutoprint(autoprint, dataAuth,context);
            }
            List<PackContainerInfo> treeList = new ArrayList<PackContainerInfo>();
            log.info("supSn::" + supSn);
            if (StringUtils.isNotBlank(supSn)) {
                treeList = new PackSnInfoDao().getBoxSnBySub(dataAuth, supSn);
                Integer num = 0;
                for (PackContainerInfo packContainerInfo : treeList) {
                    num = new PackSnInfoDao().setSumPackByBoxSn(dataAuth,packContainerInfo.getContainerSn(),context.getUserPrincipal().getUserId());
                    if(num != 1) {
                        throw new Exception("过站失败");
                    }
                }
            }

            //修改父级包装总数
            updateTotalPack(supSn);

            log.info("1111::11111111");
            boxSnMap.put("treeList", treeList);
            boxSnMap.put("autoMap", autoMap);
            boxSnMap.put("modelCodeId", DataUtils.getMapString(map, "modelCodeId"));
            resultMsg.put("boxSnMap", boxSnMap);
            //resultMsg.put("list", (List) encMap.get("enclosureList"));
            transactionManager.commit(transactionStatus);



            return (T) Result.success(resrult, resultMsg);
        } catch (Exception e) {
            if (!Objects.isNull(transactionManager)) {
                transactionManager.rollback(transactionStatus);
            }
            e.printStackTrace();
            log.error(e);
            log.info(e);
            return (T) Result.fail("过站失败" + e.getMessage());
        }
    }

    private String saveCheckInfo(String packSn,String docNo,String modelCodeId,String tacticsId,String actualWeiht,String custCode,ModelRequestContext context) {
        Map<String, Object> proMap = new PackSnInfoDao().getProNumByTrack(dataAuth, packSn);
        snNum=0;
        if (null!=proMap && !proMap.isEmpty()) {
            snNum = Integer.parseInt(proMap.get("PRO_QTY").toString());
        }
        snNum=snNum==0?1:snNum;
        //修改容器
        new PackSnInfoDao().updateBoxSnByBoxSn(dataAuth, docNo, snNum, operaBoxSn, modelCodeId);
        saveInfo(packSn, snNum, docNo, actualWeiht, modelCodeId, custCode,context);
        //自动关结，并打印
        autoprint=new PackSnInfoDao().updateFlag(dataAuth,operaBoxSn,tacticsId);
        supSn = operaBoxSn;
        return "OK 容器信息:"+supSn;
    }

    /**
     *@Description: 库内包装 -- 保存产品包装信息
     * @param proSn 产品SN
     * @param proSnNum sn 数量
     * @param docNo 单号
     * @param actualWeiht 实际重量
     * @param modelCodeId 产品料号Id
     * @param custCode 客户
     * @return
     */
    private void saveInfo(String proSn,int proSnNum,String docNo,String actualWeiht,String modelCodeId,String custCode,ModelRequestContext context) {
        try {
            String packFirst = "";//一级容器
            String packSecond = "";//二级容器
            String packThird = "";//三级容器
            String packFourth = "";//四级容器
            String userId = context.getUserPrincipal().getUserId();
            String loginName = context.getUserPrincipal().getUserDetails().getLoginName();
            //保存包装产品信息
            PackSnInfo packSnInfo = new PackSnInfo();
            packSnInfo.setId(IdKit.fastSimpleUUID());
            packSnInfo.setCreateTime(new Date());
            packSnInfo.setCreateUser(userId);
            packSnInfo.setDataAuth(dataAuth);
            packSnInfo.setDeptId(dataAuth);
            packSnInfo.setProSn(proSn);
            packSnInfo.setProQty(new BigDecimal(proSnNum));
            //packSnInfo.setDocNo(docNo);
            packSnInfo.setActualWeight(new BigDecimal(actualWeiht));
            packSnInfo.setModelCodeId(modelCodeId);
            packSnInfo.setContainerSn(operaBoxSn);
            packSnInfo.setEmpNo(loginName);
            context.getDaoSupport().insert(packSnInfo);

            //生成中间表数据
            //获取容器信息（若容器层级大于4级，则只取到4级）
            List<Map<String, Object>> boxList = new PackSnInfoDao().getContainerInfo(dataAuth, operaBoxSn);
            for (int j = 0; j < boxList.size(); j++) {
                if (j == 0) {
                    packFirst = boxList.get(j).get("CONTAINER_SN").toString();
                }else if (j == 1) {
                    packSecond  = boxList.get(j).get("CONTAINER_SN").toString();
                }else if (j == 2) {
                    packThird = boxList.get(j).get("CONTAINER_SN").toString();
                }else {
                    packFourth = boxList.get(j).get("CONTAINER_SN").toString();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e);
        }
    }

    /**
     *@Description: 生成容器SN--库内包装
     * @param result 层级数据
     * @param dataAuth 组织机构
     * @param workStationSn 工作中心SN
     * @param moNumber 制令单号
     * @param packSn 产品/容器SN
     * @param isSelected 是否容器包装
     * @param workStationId 工作中心ID
     * @param tacticsId 策略编码
     * @param actualWeiht 实际重量
     * @return
     */
    private String createBoxSnByDocNo(Map<String, Object> result,String docNo, String tacticsId, String actualWeiht,
                                      String packSn,String modelCodeId, String zTreeRightSn,String planQty,String custCode,Boolean isSelected
            ,String controlTypeValue,String controlValue,ModelRequestContext context) {
        String checkLevels = DataUtils.getMapString(result, "checkLevels");//层级
        Boolean isCheckMinContiane = Boolean.valueOf(DataUtils.getMapString(result, "isCheckMinContiane"));//是否选择最上层容器
        List<Integer> checkIndex = (List<Integer>)result.get("checkIndex");
        //String msg="OK";
        if(StringUtils.isBlank(tacticsId)) {
            return "NG:未关联包装策略";
        }
        //容器包装
        if (isSelected) {
            int count = new PackSnInfoDao().getContainerSnStatus(dataAuth, packSn,"1");
            if (count==0) {
                return "NG:容器未关结11";
            }
            count = new PackSnInfoDao().getProSnNumByContainerSn(dataAuth, packSn);
        }

        Map<String, Object> resMap = new HashMap<String, Object>();
        //通过属性值  校验产品是否在库
        List<Map<String, Object>> resList=null;
        if (StringUtils.isNotBlank(controlTypeValue) && controlTypeValue.equals("3")) {
            resList= new PackSnInfoDao().checkTrackingByControlType(dataAuth, packSn, null, controlValue);
        }else if(StringUtils.isNotBlank(controlTypeValue) && controlTypeValue.equals("4")) {
            resList = new PackSnInfoDao().checkTrackingByControlType(dataAuth, packSn, controlValue, null);
        }
        if (StringUtils.isNotBlank(controlTypeValue) && (null==resList || resList.isEmpty())) {
            return "NG:属性值校验不存在";
        }

        //校验产品SN是否包装
        Integer count = new PackSnInfoDao().checkIsPack(dataAuth, packSn);
        if (count>0) {
            return "NG:产品SN已打包";
        }

        //校验包装数量是否达到单号计划数量
        Double sumPackQty;
        Map<String, Object> sumMap= new PackSnInfoDao().getSumProQty(dataAuth, docNo, modelCodeId);
        sumPackQty = Double.valueOf(sumMap .get("SUMPACKQTY") + "");
        if (Double.valueOf(planQty) == sumPackQty) {
            return "NG:单号已打包完毕";
        }else if(Double.valueOf(planQty) < sumPackQty+snNum) {
            return "NG:打包数量已超过单号数量";
        }
        //校验层级是否一致
        if (StringUtils.isBlank(checkLevels)) {
            level="4";
        }else {
            level= checkLevels.split(",")[checkLevels.split(",").length-1];
        }
        //最小层级
        String minLevel = checkIndex.get(0).toString();
        //最大层级
        String maxLevel = checkIndex.get(checkIndex.size()-1).toString();
        if(!minLevel.equals("1")) {
            return "NG:库内包装最小层级为1";
        }
        //判断是否选中了容器SN
        if(StringUtils.isBlank(zTreeRightSn)
                || (StringUtils.isNotBlank(zTreeRightSn)
                && Integer.parseInt(rightPackQty)>=Integer.parseInt(rightContainerCapacity))
                || rightContainerStatus.equals("1")){

            //获取还未关结得容器SN
            Map<String, Object> boxMap = new PackSnInfoDao().getBoxSn(dataAuth, modelCodeId, minLevel,maxLevel,docNo);
            if (null!=boxMap && !boxMap.isEmpty()) {
                operaBoxSn = boxMap.get("CONTAINER_SN").toString();
            }
            PackContainerInfo packContainerInfo = new PackSnInfoDao().getBoxSnCapacity(dataAuth, operaBoxSn,null);
            Boolean isShow = false;
            if(packContainerInfo != null && packContainerInfo.getPackLevel().equals(minLevel)){
                isShow = false;
            }else {
                for (int z = 0; z < checkIndex.size(); z++) {
                    Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,checkIndex.get(z).toString(), tacticsId);
                    if (StringUtils.isBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE")) ||
                            onileMap.get("SN_GEN_RULE").equals("N")) {
                        isShow = true;
                    }
                }
            }
            if (isShow) {//弹出自定义窗口
                if(StringUtils.isBlank(operaBoxSn)){//无可用箱
                    // Integer totalLv=Integer.parseInt(outList[2].toString());//策略总层级
                    Integer totalLv=Integer.parseInt(level);
                    setBoxSn(tacticsId,null,totalLv,
                            null,null,
                            isSelected, isCheckMinContiane,checkLevels,packSn,"1",null,
                            checkIndex,actualWeiht,docNo,modelCodeId,custCode);
                }else{
                    Integer boxLv= Integer.valueOf(packContainerInfo.getPackLevel());//策略层级
                    setBoxSn(tacticsId,operaBoxSn,boxLv,
                            null,null,
                            isSelected, false,checkLevels,packSn,"2",null,
                            checkIndex,actualWeiht,docNo,modelCodeId,custCode);
                }
                return "OPEN";
            }

        }else {
            operaBoxSn=zTreeRightSn;
            //校验指定容器 是否需要手动新增容器
            Map<String, Object> boxMap = new PackSnInfoDao().getBoxSn(dataAuth, zTreeRightSn);
            //获取未关结的容器SN
            String containerSn = boxMap.get("CONTAINER_SN").toString();
            int packLevel = Integer.parseInt(boxMap.get("PACK_LEVEL").toString());
            //前端指定的容器SN
            operaBoxSn=zTreeRightSn;
            //校验是否是1级包装，一级包装 不一定义生成容器
            if (packLevel==1) {
                operaBoxSn=containerSn;
            }else {
                //校验下一级是否是手动新增容器
                Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,(packLevel-1) + "", tacticsId);
                if (null!=onileMap && !onileMap.isEmpty() ) {
                    //手动新增容器 弹窗
                    if (StringUtils.isBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE")) ||
                            onileMap.get("SN_GEN_RULE").equals("N")) {
                        operaBoxSn=containerSn;
                        setBoxSn(tacticsId,operaBoxSn,packLevel,
                                null,null,
                                isSelected, false,checkLevels,packSn,"3",null,
                                checkIndex,actualWeiht,docNo,modelCodeId,custCode);
                        return "OPEN";
                    }else {
                        //前端指定的容器SN
                        operaBoxSn=zTreeRightSn;
                    }
                }
            }
        }
        String userId = context.getUserPrincipal().getUserId();
        if (StringUtils.isBlank(operaBoxSn)) {
            //1:创建容器SN
            resMap = new PackSnInfoDao().generateBoxSn("1",dataAuth,operaBoxSn,minLevel,maxLevel,tacticsId,docNo,modelCodeId,null,userId);
            if (!resMap.get("isFlag").toString().equals("OK")) {
                return resMap.get("resMsg").toString();
            }
            operaBoxSn = resMap.get("ruleSn").toString();
        }else {
            //判断容器是否为最小包装容器
            PackContainerInfo packContainerInfo = new PackSnInfoDao().getBoxSnCapacity(dataAuth, operaBoxSn,null);
            String boxLevel = packContainerInfo.getPackLevel() + "";
            if (!boxLevel.equals(minLevel)) {
                resMap = new PackSnInfoDao().generateBoxSn("1",dataAuth,operaBoxSn,minLevel,maxLevel,tacticsId,docNo,modelCodeId,null,userId);
                if (!resMap.get("isFlag").toString().equals("OK")) {
                    return resMap.get("resMsg").toString();
                }
                operaBoxSn = resMap.get("ruleSn").toString();
            }
        }

        return saveCheckInfo(packSn, docNo, modelCodeId, tacticsId, actualWeiht, custCode,context);
    }


    /**
     *@Description: 生成容器SN--车间包装
     * @param result 层级数据
     * @param dataAuth 组织机构
     * @param workStationSn 工作中心SN
     * @param moNumber 制令单号
     * @param packSn 产品/容器SN
     * @param isSelected 是否容器包装
     * @param workStationId 工作中心ID
     * @param tacticsId 策略编码
     * @param actualWeiht 实际重量
     * @return
     */
    private String createBoxSn(Map<String, Object> result,String dataAuth,String moNumber,
                               String tacticsId,String actualWeiht,String packSn,Boolean isSelected,String zTreeRightSn,
                               String loginName,UserDetail userDetails) {
        String checkLevels = DataUtils.getMapString(result, "checkLevels");//层级
        Boolean isCheckMinContiane = Boolean.valueOf(DataUtils.getMapString(result, "isCheckMinContiane"));//是否选择最上层容器
        List<String> levels =(List<String>)result.get("levels");
        List<Integer> checkIndex = (List<Integer>)result.get("checkIndex");
        List<Object> relist = new ArrayList<Object>();//存储返回结果
        String msg="OK";
        if(StringUtils.isBlank(tacticsId)) {
            return "NG:未关联包装策略";
        }
        //校验层级是否一致
        if (StringUtils.isBlank(checkLevels)) {
            level="4";
        }else {
            level= checkLevels.split(",")[checkLevels.split(",").length-1];
        }
        /*
        boolean isFlag = BussPack.checkLevel(dataAuth,level, moNumber);
        if (!isFlag) {
			return CommMethod.getText("NG:生成容器层级不同");
		}*/
        //校验产品SN
        boolean isFlag = new PackSnInfoDao().checkTracking(dataAuth, moNumber, packSn);
        if (!isFlag) {
            return "NG:产品SN为不良或报废";
        }
        //容器包装
        if (isSelected) {
            int count = new PackSnInfoDao().getContainerSnStatus(dataAuth, packSn,"1");
            if (count==0) {
                return "NG:容器未关结22";
            }
            count = new PackSnInfoDao().getProSnNumByContainerSn(dataAuth, packSn);
            return "OK:重量合格";
        }
        Map<String, Object> codeMap = new PackTacticsConnectDao().getTacticsInfoBySn(dataAuth, tacticsId);
        String isMixPack="N";
        if (null!=codeMap && codeMap.size()>0) {
            isMixPack = codeMap.get("mix_pack").toString();
            //是混单包装的话，判断当前sn 是否符合混单业务
            if (isMixPack.equals("Y")) {
                int count = new PackSnInfoDao().checkProSnByIsMixPaxk(dataAuth,moNumber, packSn, "");
                if (count==0) {
                    return "NG:当前SN不符合混单业务";
                }
            }
        }
        level = checkIndex.get(checkIndex.size()-1).toString();
        if(StringUtils.isBlank(zTreeRightSn)
                || (StringUtils.isNotBlank(zTreeRightSn) && Integer.parseInt(rightPackQty)>=Integer.parseInt(rightContainerCapacity))
                || rightContainerStatus.equals("1")
        ){
            String[] outList = null;
            try {
                outList = new PackSnInfoDao().getAvailableBoxBySn(dataAuth, moNumber, packSn, null, null, 3,
                        packtype,new PackSnInfoDao().isProductPack(false, false), checkLevels,mIsInput,userDetails);
            } catch (Exception e) {
                log.error(e);
                e.printStackTrace();
            }
            if(outList!=null){
                //判定是否获取成功
                if(!outList[3].toString().equals("OK")){

                    return outList[3];
                }
            }else{
                return "执行P_PACKING_GET_AVAILABLE_BOX_EX存储出错";
            }
            //获取成功后，给BoxSn赋值
            operaBoxSn=outList[0];//可用箱
            //若可用容器为空，则提示输入全层级容器SN/若可用容器不为空，则提示输入其下的所有层级的容器SN
            //获取层级（若层级为 1，则默认为最小包装层级；不进行新增容器操作）
            String doHand = outList[4];//是否需要手动创建容器SN（0：否 1：是）
            String lvobj = outList[1];//可用容器的层级
            //箱包装且可用容器层级等于勾选的最小层级不弹框
            Boolean isShow = false;
            if(!new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane)
                    && levels.size()!=0
                    && levels.get(0).equals(lvobj)){
                isShow = false;
            }else {
                for (int z = 0; z < levels.size(); z++) {
                    Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,levels.get(z), tacticsId);
                    if (StringUtils.isBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE")) ||
                            onileMap.get("SN_GEN_RULE").toString().equals("N")) {
                        isShow = true;
                    }
                }
            }

            //创建容器SN
            if(doHand!=null && doHand.equals("1") && isShow){
                if( lvobj==null || lvobj.equals("") || Integer.parseInt(lvobj)>1){
                    if(StringUtils.isBlank(operaBoxSn)){//无可用箱
                        // Integer totalLv=Integer.parseInt(outList[2].toString());//策略总层级
                        Integer totalLv=Integer.parseInt(level);
                        setBoxSn(tacticsId,null,totalLv,
                                moNumber,null,
                                isSelected, isCheckMinContiane,checkLevels,packSn,"1",null,
                                checkIndex,actualWeiht,null,null,null);
                    }else{
                        Integer boxLv=Integer.parseInt(outList[1].toString());//策略层级
                        setBoxSn(tacticsId,operaBoxSn,boxLv,
                                moNumber,null,
                                isSelected, isCheckMinContiane,checkLevels,packSn,"2",null,
                                checkIndex,actualWeiht,null,null,null);
                    }
                    msg="OPEN";
                }
            }
        }else {
            //校验指定容器 是否需要手动新增容器
            Map<String, Object> boxMap = new PackSnInfoDao().getBoxSn(dataAuth, zTreeRightSn);
            //获取未关结的容器SN
            String containerSn = boxMap.get("CONTAINER_SN").toString();
            int packLevel = Integer.parseInt(boxMap.get("PACK_LEVEL").toString());
            //前端指定的容器SN
            operaBoxSn=zTreeRightSn;
            //校验是否是1级包装，一级包装 不一定义生成容器
            if (packLevel==1) {
                operaBoxSn=containerSn;
            }else {
                //校验下一级是否是手动新增容器
                Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,(packLevel-1) + "", tacticsId);
                if (null!=onileMap && !onileMap.isEmpty() ) {
                    //手动新增容器 弹窗
                    if (StringUtils.isBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE")) ||
                            onileMap.get("SN_GEN_RULE").toString().equals("N")) {
                        operaBoxSn=containerSn;
                        setBoxSn(tacticsId,operaBoxSn,packLevel,
                                moNumber,null,
                                isSelected, isCheckMinContiane,checkLevels,packSn,"3",null,
                                checkIndex,actualWeiht,null,null,null);
                        msg="OPEN";
                    }else {
                        //前端指定的容器SN
                        operaBoxSn=zTreeRightSn;
                    }
                }
            }
        }
        Map<String, Object> snMap = new PackSnInfoDao().getProSnByContainerSn(dataAuth, operaBoxSn);
        //不为混单包装的情况下，校验SN是否匹配
        if(StringUtils.isNotBlank(operaBoxSn) && (StringUtils.isBlank(isMixPack) && isMixPack.equals("N")) ) {
            //获取当前容器的SN
            snMap = new PackSnInfoDao().getProSnByContainerSn(dataAuth, operaBoxSn);
            if (null!=snMap && !snMap.isEmpty()) {
                String sn = snMap.get("PRO_SN").toString();
                //当前容器的SN 和输入的SN做比较
                int count = new PackSnInfoDao().checkProSn(dataAuth, sn, packSn);
                if(count==0) {
                    return "NG:SN和容器下的SN产品料号/制令单号不匹配";
                }

            }
        }
        //。工序是否一致
        if (null!=snMap && !snMap.isEmpty()) {
            String sn = snMap.get("PRO_SN").toString();
            List<Map<String, Object>> list = CommonMethod.getParameterInfo("PACK001", dataAuth);
            if(null!=list && !list.isEmpty()) {
                String vrValue = list.get(0).get("VR_VALUE").toString();
                if(vrValue.equals("0")) {
                    int count = new PackSnInfoDao().checkGroupCode(dataAuth, sn, packSn);
                    if(count==0) {
                        return "NG:SN和容器下的SN工序不匹配";
                    }
                }
            }
        }
        if(msg.equals("OPEN")) {
            resrult=msg;
        }else {
            resrult = boxOrSnStation(dataAuth, null, moNumber, false, null, actualWeiht, false,
                    new JSONArray(checkIndex), packSn, "",loginName,userDetails);
        }
        return resrult;
    }

    /**
     *@Description: 过站
     * @param result 层级数据
     * @param dataAuth 组织机构
     * @param workStationSn 工作中心SN
     * @param moNumber 制令单号
     * @param isSelected 是否容器包装
     * @param workStationId 工作中心ID
     * @param tacticsId 策略编码
     * @param actualWeiht 实际重量
     * @return
     */
    private String boxOrSnStation(String dataAuth,String workStationSn,String moNumber,
                                  Boolean isSelected,String workStationId,String actualWeiht,Boolean isCheckMinContiane,
                                  JSONArray checkIndex,String sectionSn,String nextSectionSn,String loginName,UserDetail userDetails) {
        List<Object> scanList = new ArrayList<Object>();
        Map<String, Object> proMap = new PackSnInfoDao().getProNumByTrack(dataAuth, sectionSn);
        //Map<String, Object> relationMap = new PackSnInfoDao().getProNumByRelation(dataAuth, sectionSn);
        if (null!=proMap && !proMap.isEmpty()) {
            snNum = Integer.parseInt(proMap.get("PRO_QTY").toString());
        }
        snNum=snNum==0?1:snNum;
        try {
            if(!isTakeplace) {
                scanList=new PackSnInfoDao().checkScanSn(dataAuth,sectionSn,moNumber,null,snNum,actualWeiht,operaBoxSn,
                        workStationId,workStationSn,packtype,null,null,null,new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane),
                        checkIndex.toList(),loginName,userDetails);
            }else{
                scanList=new PackSnInfoDao().checkScanSn(dataAuth,null,moNumber,null,snNum,actualWeiht,operaBoxSn,
                        workStationId,workStationSn,packtype,null,sectionSn,nextSectionSn,
                        new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane),checkIndex.toList(),loginName,userDetails);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e);
        }
        log.info("scanList:::" + scanList.get(7));
        if(scanList.get(7).toString().indexOf("OK") == -1) {
            resrult = scanList.get(7).toString();
            return resrult;
        }
        supSn = scanList.get(2).toString();
        resrult = scanList.get(scanList.size()-1).toString();
        if(resrult.contains("##")) resrult=resrult.split("##")[0];
        if (scanList.get(2) != null) {
            resrult += " 容器信息:"+scanList.get(2);
        }
        autoprint = scanList.get(3) == null ? "" : scanList.get(3).toString();
        log.info("resrult:::" + resrult);
        return resrult;
    }

    /**
     *@Description: 生成容器SN
     * @param result 层级数据
     * @param dataAuth 组织机构
     * @param workStationSn 工作中心SN
     * @param moNumber 制令单号
     * @param packSn 产品/容器SN
     * @param isSelected 是否容器包装
     * @param workStationId 工作中心ID
     * @param tacticsId 策略编码
     * @param actualWeiht 实际重量
     * @return
     */
    public String checkBoxSn(Map<String, Object> result,String dataAuth,String workStationSn,String moNumber,
                             String packSn,Boolean isSelected,String workStationId,String tacticsId,String actualWeiht,
                             String zTreeRightSn,String loginName,ModelRequestContext context,String customerPn,
                             UserDetail userDetails) {
        String checkLevels = DataUtils.getMapString(result, "checkLevels");//层级
        Boolean isCheckMinContiane = Boolean.valueOf(DataUtils.getMapString(result, "isCheckMinContiane"));//是否选择最上层容器
        List<String> levels = (List<String>) result.get("levels");
        List<Integer> checkIndex = (List<Integer>)result.get("checkIndex");
        List<Object> relist = new ArrayList<Object>();//存储返回结果
        String msg="OK";
        //校验层级是否一致
        if (StringUtils.isBlank(checkLevels)) {
            level="4";
        }else {
            level= checkLevels.split(",")[checkLevels.split(",").length-1];
        }
        boolean isFlag = new PackSnInfoDao().checkLevel(dataAuth, workStationSn, level, moNumber);
        if (!isFlag) {
            return "NG:生成容器层级不同";
        }
        //校验产品SN
        isFlag = new PackSnInfoDao().checkTracking(dataAuth, moNumber, packSn);
        if (!isFlag) {
            return "NG:产品SN为不良或报废";
        }
        //单工序容器包装
        if (new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane) && isSelected) {
            int count = new PackSnInfoDao().getContainerSnStatus(dataAuth, packSn,"1");
            if (count==0) {
                return "NG:容器未关结33";
            }

            return "OK:重量合格";
        }
        //看不懂先注释
//		//TODO SN为退货或损坏数据 且已处理，则不需要做过站校验 2022-8-4 pan 的要求
//		List<WmsShipmentReturnDetail> checkList = new WmsShipmentReturnDao().checkWmsShipmentReturnStatus(packSn, dataAuth);
//		if(checkList != null && checkList.size() > 0) {
//			//校验该SN是否存在 未关结 或 已关结且已报废的数据
//			List<WmsShipmentReturnDetail> list = new WmsShipmentReturnDao().checkWmsShipmentReturn(packSn, dataAuth);
//			if(list != null && list.size() > 0) {
//				return "NG:该产品为退货未关结或已报废数据，不允许包装";
//			}
//		}else {
//	         //若是多工序且是箱SN包裝（没勾选最上层） 允许容器包装   是否选择最上层容器
//			if(!new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane)) {
//				 try {
//					relist = new PackSnInfoDao().packCheckBoxsn(dataAuth, packSn, workStationId,userDetails);
//				} catch (Exception e) {
//					e.printStackTrace();
//					log.error(e);
//				}
//				 resrult = relist.get(1).toString();
//			} else {
//				try {
//					// 判定制令单和工作中心是否匹配
//					ScanSnRequest scanSnRequest = new ScanSnRequest();
//					scanSnRequest.setWorkStationId(workStationId);
//					scanSnRequest.setWorkStationSn(workStationSn);
//					scanSnRequest.setMoNumber(moNumber);
//					scanSnRequest.setSn(packSn);
//					scanSnRequest.setCustomerPn(customerPn);
//					WipTrackingOperation wipTrackingOperation = new WipTrackingOperation(context.getDaoSupport());
//					//relist = new PackSnInfoDao().checkSnAct(dataAuth, packSn, workStationSn, workStationId, moNumber, loginName);
//					ScanSnResult scanSnResult = wipTrackingOperation.productionCheck(scanSnRequest,
//							context.getUserPrincipal().getUserDetails(), dataAuth, "zh_CN", ProductWorkTypeEnum.OUT, ProductWorkTypeEnum.CHECK_PACKAGE);
//					resrult = scanSnResult.getMsg();
//					mIsInput = scanSnRequest.getIsFirstInput();
//				} catch (Exception e) {
//					e.printStackTrace();
//					log.error(e);
//					return "判定制令单和工作中心是否匹配失败，失败原因：" + e.getMessage();
//				}
//
//			}
//
//			if(resrult.indexOf("OK")==-1) {
//				return resrult;
//			}
//		}


//		Map<String, Object> codeMap = new PackTacticsConnectDao().getTacticsInfoBySn(dataAuth, tacticsId);

        PackTacticsInfo info = PackTacticsDao.getTacticsInfoById(tacticsId);
        String isMixPack="N";
        if (null!=info) {
            isMixPack = info.getMixPack();
            //是混单包装的话，判断当前sn 是否符合混单业务
            if ("Y".equals(isMixPack)) {
                int count = new PackSnInfoDao().checkProSnByIsMixPaxk(dataAuth,moNumber, packSn, "");
                if (count==0) {
                    return "NG:当前SN不符合混单业务";
                }
            }
        }
        //连续多少个SN需要提示 --先固定为3，packtype先固定为1
        String[] returnResult = null;
        boolean a=new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane);
        try {
            returnResult = new PackSnInfoDao().checkSnOrder(dataAuth, moNumber, packSn, workStationSn, workStationId, 3,
                    packtype,new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane), checkLevels,mIsInput,userDetails);
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e);
        }
        resrult = returnResult[3].toString();
        if(!resrult.equals("OK")) {
            return resrult;
        }
        //获取号段SN信息
        sectionSn = returnResult[0].split(",");
        //获取要提示的未包装SN
        unPackedSn=StringUtils.isNotBlank(returnResult[1])?	returnResult[1]:"";
        //获取所有SN信息
        allSn=StringUtils.isNotBlank(returnResult[2])? returnResult[2].split(","):null;
        //若_sectionSn长度大于1，说明有新的占位SN产生，则清空原先的数据
        if(!unPackedSn.equals(takePlaceWarnSn)){
            takePlaceWarnSn=unPackedSn;
            takePlaceWarnIndex=0;
        }
        if (StringUtils.isNotBlank(zTreeRightSn)) {
            List<Map<String, Object>> boxList = new PackSnInfoDao().getContainerSn(dataAuth, zTreeRightSn);
            if (null!=boxList && boxList.size()>0) {
                rightContainerStatus = boxList.get(0).get("FLAG").toString();
                rightPackQty = boxList.get(0).get("PACK_QTY").toString();
                rightContainerCapacity = boxList.get(0).get("CAPACITY").toString();
            }
        }

        // for(int i=0,len=sectionSn.length;i<len;i++) {
        for(int i=0,len=1;i<len;i++) {
            //判定SN是否为占位SN ; i>=len-1 表示：为当前SN  i<len-1 表示：占位SN
            // isTakeplace=i>=len-1?false:true;
            if(StringUtils.isBlank(zTreeRightSn)|| (StringUtils.isNotBlank(zTreeRightSn) && Integer.parseInt(rightPackQty)>=Integer.parseInt(rightContainerCapacity)) || rightContainerStatus.equals("1")){
                String[] outList = null;
                try {
                    outList = new PackSnInfoDao().getAvailableBoxBySn(dataAuth, moNumber, sectionSn[i], workStationSn, workStationId, 3,
                            packtype,new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane),
                            checkLevels,mIsInput,userDetails);
                } catch (Exception e) {
                    log.error(e);
                    e.printStackTrace();
                }
                if(outList!=null){
                    //判定是否获取成功
                    if(!outList[3].toString().equals("OK")){

                        return outList[3];
                    }
                }else{
                    return "执行P_PACKING_GET_AVAILABLE_BOX_EX存储出错";
                }
                //获取成功后，给BoxSn赋值
                operaBoxSn=outList[0];//可用箱
                //若可用容器为空，则提示输入全层级容器SN/若可用容器不为空，则提示输入其下的所有层级的容器SN
                //获取层级（若层级为 1，则默认为最小包装层级；不进行新增容器操作）
                String doHand = outList[4];//是否需要手动创建容器SN（0：否 1：是）
                String lvobj = outList[1];//可用容器的层级
                //箱包装且可用容器层级等于勾选的最小层级不弹框
                Boolean isShow = false;
                if(!new PackSnInfoDao().isProductPack(isSelected, isCheckMinContiane)
                        && levels.size()!=0
                        && levels.get(0).equals(lvobj)){
                    isShow = false;
                }else {
                    for (int z = 0; z < levels.size(); z++) {
                        Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,levels.get(z), tacticsId);
                        if (onileMap != null && (StringUtils.isBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE")) ||
                                onileMap.get("SN_GEN_RULE").toString().equals("N"))) {
                            isShow = true;
                        }
                    }
                }

                //创建容器SN
                if(doHand!=null && doHand.equals("1") && isShow){
                    if( lvobj==null || lvobj.equals("") || Integer.parseInt(lvobj)>1){
                        if(StringUtils.isBlank(operaBoxSn)){//无可用箱
                            // Integer totalLv=Integer.parseInt(outList[2].toString());//策略总层级
                            Integer totalLv=Integer.parseInt(level);
                            setBoxSn(StringUtils.isNotBlank(tacticsId)?tacticsId:returnResult[4],null,totalLv,
                                    StringUtils.isNotBlank(moNumber)?moNumber:returnResult[5],workStationSn,
                                    isSelected, isCheckMinContiane,checkLevels,packSn,"1",workStationId,
                                    checkIndex,actualWeiht,null,null,null);
                        }else{
                            Integer boxLv=Integer.parseInt(outList[1].toString());//策略层级
                            setBoxSn(StringUtils.isNotBlank(tacticsId)?tacticsId:returnResult[4],operaBoxSn,boxLv,
                                    StringUtils.isNotBlank(moNumber)?moNumber:returnResult[5],workStationSn,
                                    isSelected, isCheckMinContiane,checkLevels,packSn,"2",workStationId,
                                    checkIndex,actualWeiht,null,null,null);
                        }
                        msg="OPEN";
                        break;
                    }

                }
            }else {
                //校验指定容器 是否需要手动新增容器
                Map<String, Object> boxMap = new PackSnInfoDao().getBoxSn(dataAuth, zTreeRightSn);
                if(boxMap == null || boxMap.size() == 0) {
                    return "未找到 " + zTreeRightSn + " 对应的容器信息";
                }
                //获取未关结的容器SN
                String containerSn = boxMap.get("CONTAINER_SN").toString();
                int packLevel = Integer.parseInt(boxMap.get("PACK_LEVEL").toString());
                //前端指定的容器SN
                operaBoxSn=zTreeRightSn;
                //校验是否是1级包装，一级包装 不一定义生成容器
                if (packLevel==1) {
                    operaBoxSn=containerSn;
                }else {
                    //校验下一级是否是手动新增容器
                    Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,(packLevel-1) + "", tacticsId);
                    if (null!=onileMap && !onileMap.isEmpty() ) {
                        //手动新增容器 弹窗
                        if (StringUtils.isBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE")) || onileMap.get("SN_GEN_RULE").toString().equals("N")) {
                            operaBoxSn=containerSn;
                            setBoxSn(StringUtils.isNotBlank(tacticsId)?tacticsId:returnResult[4],operaBoxSn,packLevel,
                                    StringUtils.isNotBlank(moNumber)?moNumber:returnResult[5],workStationSn,
                                    isSelected, isCheckMinContiane,checkLevels,packSn,"3",workStationId,
                                    checkIndex,actualWeiht,null,null,null);
                            msg="OPEN";
                            break;
                        }else {
                            //前端指定的容器SN
                            operaBoxSn=zTreeRightSn;
                        }
                    }
                }
            }
            msg=boxOrSnStation(dataAuth, workStationSn, moNumber, isSelected, workStationId, actualWeiht,isCheckMinContiane,new JSONArray(checkIndex), sectionSn[i], "",loginName,userDetails);
        }

        return msg;
    }
    /**
     *@Description: 生成容器SN
     * @param dataAuth 组织机构
     * @param tacticsId 包装策略id
     * @param operaBoxSn 可用箱
     * @param levelCount 策略总层级
     * @param moNumber 制令单号
     * @param workStationSn 工作中心SN
     * @param isSelected 是否容器包装
     * @param isCheckMinContiane 是否选择最上层容器
     * @param checkLevels 层级
     * @param proSn 产品SN
     * @param type 1:/2:
     * @param workStationId 工作中中心ID
     * @return
     */
    private void setBoxSn(String tacticsId,String operaBoxSn, int levelCount, String moNumber,String workStationSn,
                          Boolean isSelected,Boolean isCheckMinContiane,String checkLevel,String proSn,String type,
                          String workStationId,List<Integer> checkIndex,String actualWeiht,String docNo,String modelCodeId,String custCode) {
        switch (type) {
            case "1":
                //多工序的产品包装
                if(isSelected && isCheckMinContiane){
                    boxSnMap.put("levelCount", checkLevel.split(",").length);//总层级长度
                }else{
                    boxSnMap.put("levelCount", levelCount);//总层级长度
                }
                boxSnMap.put("proSn", proSn);//产品SN
                boxSnMap.put("defaultBoxSn", "");//可用箱
                boxSnMap.put("checkLevel", checkLevel);//策略总层级
                break;
            case "2":
                boxSnMap.put("defaultBoxSn", operaBoxSn);//可用箱
                boxSnMap.put("levelCount", levelCount);//总层级长度
                boxSnMap.put("checkLevel", checkLevel);//策略总层级
                boxSnMap.put("proSn", proSn);//产品SN
                break;
            case "3":
                //多工序的产品包装
                if(isSelected && isCheckMinContiane){
                    boxSnMap.put("levelCount", checkLevel.split(",").length);//总层级长度
                }else{
                    boxSnMap.put("levelCount", levelCount);//总层级长度
                }
                boxSnMap.put("proSn", proSn);//产品SN
                boxSnMap.put("defaultBoxSn", "");//可用箱
                boxSnMap.put("checkLevel", checkLevel);//策略总层级
                boxSnMap.put("defaultBoxSn", operaBoxSn);//可用箱
                break;
            default:
                break;
        }
        List<Object> onlieList = new ArrayList<Object>();
        String[] levelArr=checkLevel.split(",");
        for (int i = 0; i < levelArr.length; i++) {
            Map<String, Object> onileMap = new PackSnInfoDao().getOnlinePrint(dataAuth,levelArr[i], tacticsId);
            String snGenRule = "N";
            if(StringUtils.isNotBlank(DataUtils.getMapString(onileMap, "SN_GEN_RULE"))) {
                snGenRule = "Y";
            }
            onlieList.add(snGenRule);
        }

        //boxSnMap 共有數據
        boxSnMap.put("isEnter", true);//是否生成退出
        boxSnMap.put("moNumber", moNumber);//制令单号
        boxSnMap.put("workStationSn", workStationSn);//工作中心SN
        boxSnMap.put("workStationId", workStationId);//工作中心ID
        boxSnMap.put("tacticsId", tacticsId);//包装策略Id
        boxSnMap.put("isManyProcess", isSelected);//是否容器包装
        boxSnMap.put("isCheckMinContiane", isCheckMinContiane);//是否选择最上层容器
        boxSnMap.put("checkLevel", checkLevel);//策略总层级
        boxSnMap.put("actualWeiht", actualWeiht);//实际重量
        boxSnMap.put("checkIndex", checkIndex);//
        boxSnMap.put("onlieList", onlieList);
        boxSnMap.put("docNo", docNo);//单号
        boxSnMap.put("modelCodeId", modelCodeId);//单号
        boxSnMap.put("custCode", custCode);//单号
    }

    public String checkProSnRule(String dataAuth,String itemCodeId,String moNumber) {
        // 构建参数
        Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
        inArgIndexValueMap.put(1, dataAuth);
        inArgIndexValueMap.put(2, "3");
        inArgIndexValueMap.put(3, itemCodeId);
        inArgIndexValueMap.put(4, moNumber);
        inArgIndexValueMap.put(5, "zh_CN");
        Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
        outIndexTypeMap.put(6, Types.VARCHAR);
        outIndexTypeMap.put(7, Types.VARCHAR);
        String dataSource = "P_C_GET_SN_RULEID";
        Object[] result = ServiceFacade.getDaoSupport().executeProcedure(dataSource, inArgIndexValueMap,outIndexTypeMap);
        String res = (String) result[result.length-1]; // 结果
        String returnStr = "";
        if (!"OK".equals(res)) {
            returnStr = res;
        } else {
            String ruleId = StrKit.toString(result[0]);
            if (StrKit.isBlank(ruleId)) {
                returnStr="产品校验规则未配置";
            }
            String dataSourceName = "P_C_CHECK_SN_RULE";
            Map<Integer, Object> inArgIndexValueMap1 = new HashMap<>();
            inArgIndexValueMap1.put(1, dataAuth);
            inArgIndexValueMap1.put(2, itemCodeId);
            inArgIndexValueMap1.put(3, ruleId);
            inArgIndexValueMap1.put(4, "zh_CN");
            Map<Integer, Integer> outIndexTypeMap1 = new HashMap<>();
            outIndexTypeMap1.put(5, Types.VARCHAR);
            outIndexTypeMap1.put(6, Types.VARCHAR);
            outIndexTypeMap1.put(7, Types.VARCHAR);
            outIndexTypeMap1.put(8, Types.VARCHAR);
            outIndexTypeMap1.put(9, Types.VARCHAR);
            outIndexTypeMap1.put(10, Types.VARCHAR);
            outIndexTypeMap1.put(11, Types.VARCHAR);
            outIndexTypeMap1.put(12, Types.VARCHAR);
            outIndexTypeMap1.put(13, Types.VARCHAR);
            outIndexTypeMap1.put(14, Types.VARCHAR);
            outIndexTypeMap1.put(15, Types.VARCHAR);
            outIndexTypeMap1.put(16, Types.VARCHAR);
            outIndexTypeMap1.put(17, Types.VARCHAR);
            Object[] result1 = ServiceFacade.getDaoSupport().executeProcedure(dataSourceName, inArgIndexValueMap1,outIndexTypeMap1);
            String res2 = (String) result1[result1.length-1]; // 结果
            if (!"OK".equals(res2)) {
                returnStr = res2;
            }else {
                returnStr = "OK";
            }
        }
        return returnStr;
    }



    /**
     * 林茄玲
     * 过站成功，父级箱包的包装数更新和
     * @param supSn
     * @return
     */
    public boolean updateTotalPack(String supSn) {
        log.info("林茄玲-级箱包的包装数更新:supSn::" + supSn);
        String sql = "SELECT parent_sn,container_sn FROM t_pack_container_info WHERE container_sn = ?";
        List<Map<String, Object>> containerList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ supSn });
        if (containerList == null || containerList.size() == 0 ) {
            return false;
        }


        //更新父级箱包的包装数
        Object parentObj =  containerList.get(0).get("parent_sn");
        if (parentObj == null) {
            return false;
        }

        //父级sn
        String parentSn = parentObj.toString();

        String sql4 = "SELECT COALESCE(SUM(total_pack), 0) AS total_sum FROM t_pack_container_info WHERE parent_sn = ?";
        List<Map<String, Object>> parentList = ServiceFacade.getDaoSupport().queryForMapList(sql4, new Object[]{parentSn});
        int newTotalPack = 0;
        if (parentList != null && !parentList.isEmpty()) {
            Object totalPackObj = parentList.get(0).get("total_sum");
            if (totalPackObj == null) {
                return false;
            }
            newTotalPack = Integer.parseInt(totalPackObj.toString());
        }

        String sql2 = "UPDATE t_pack_container_info SET total_pack = ? WHERE container_sn = ?";
        ServiceFacade.getDaoSupport().executeSQL(sql2, new Object[]{newTotalPack, parentSn});

        return true;
    }
}

package moredev.productionctrl.technology.materialconfiguration.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.mesinfo.productionctrl.technology.materiallist.model.entity.CoMaterialDetail;
import moredev.mesinfo.productionctrl.technology.materiallist.model.entity.CoMaterialLine;
import moredev.mesinfo.productionctrl.technology.materiallist.model.entity.CoMaterialTable;
import moredev.productionctrl.technology.materialconfiguration.dao.CoMaterialTableDao;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialCoBomDao;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialCoItemDao;
import moredev.productionctrl.technology.materialconfiguration.dao.MaterialConfigurationCoAreaDao;
import moredev.productionctrl.technology.materialconfiguration.qo.MaterialProQo;
import moredev.productionctrl.technology.materialconfiguration.service.CoMaterialTableService;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.FeedTable;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.Feeder;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.ResultInfo;
import moredev.productionctrl.technology.materialconfiguration.util.file.fuji.FujiSeries;
import moredev.productionctrl.technology.materialconfiguration.util.file.juki.Jm20;
import moredev.productionctrl.technology.materialconfiguration.util.file.panasonic.CMSeries;
import moredev.productionctrl.technology.materialconfiguration.util.file.panasonic.NPMSeries;
import moredev.productionctrl.technology.materialconfiguration.util.file.philips.Ax201Series;
import moredev.productionctrl.technology.materialconfiguration.util.file.philips.Ax501Series;
import moredev.productionctrl.technology.materialconfiguration.util.file.sanyo.TCMSeries;
import moredev.productionctrl.technology.materialconfiguration.util.file.yamaha.YVYGSeries;
import org.apache.commons.collections.CollectionUtils;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @ClassName: CoMaterialTableServiceImpl //类名
 * @Description: CoMaterialTableService实现类 //描述
 * @Authour: fxy
 * @Data: 2023/3/21 16:04
 */
@Service
public class CoMaterialTableServiceImpl extends BaseServiceImpl<CoMaterialTable> implements CoMaterialTableService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CoMaterialTableServiceImpl.class);

    @Autowired
    CoMaterialTableDao coMaterialTableDao;
    @Autowired
    MaterialConfigurationCoAreaDao coAreaDao;
    @Autowired
    MaterialCoBomDao coBomDao;
    @Autowired
    MaterialCoItemDao coItemDao;

    /*
     * @description:查询是否有重复的料站编码
     * @param map
     * @param dataAuth
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:05
     */
    @Override
    @Transactional
    public Result querySameCode(Map<String, Object> map, String dataAuth) {
        String id = this.coMaterialTableDao.queryIdByCode(StrKit.toString(map.get("code")), StrKit.toString(map.get("id")), dataAuth);
        if (id == "未有数据") {
            return Result.success(ServiceFacade.getMessageSource().getProText("查询成功", "default_module"), null);

        }
        return Result.success(ServiceFacade.getMessageSource().getProText("查询成功", "default_module"), id);
    }

    /*
     * @description:将指定id的料站编码设置为无效
     * @param id
     * @param dataAuth
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 14:05
     */
    @Override
    @Transactional
    public Result setNoValidById(String id, String dataAuth) {
        CoMaterialTable coMaterialTable = coMaterialTableDao.find(id);
        coMaterialTable.setIsValid("N");
        coMaterialTableDao.update(coMaterialTable);
        if (coMaterialTableDao.find(id).getIsValid().equals("N")) {
            return Result.success(coMaterialTable);
        } else {
            coMaterialTable.setIsValid("Y");
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("修改失败", "default_module"), coMaterialTable);
        }
    }

    /*
     * @description:料站表设置保存校验数据
     * @param map
     * @param dataAuth
     * @return: com.more.fw.api.result.Result
     * @author: fxy
     * @time: 2023/3/24 13:58
     */
    @Override
    public Result dataCheck(Map<String, Object> map, String dataAuth) {
        // 料站主表信息
        Map<String, Object> mainObject = (Map<String, Object>) map.get("materialTable");
        String tableName = StrKit.toString(mainObject.get("tableNamev"));
        String modelCodeId = StrKit.toString(mainObject.get("modelCodeId"));
        String productSide = StrKit.toString(mainObject.get("productSide"));
        String tableType = StrKit.toString(mainObject.get("tableType"));
        String trackType = StrKit.toString(mainObject.get("trackType"));
        String isValid = StrKit.toString(mainObject.get("isValid"));
        String itemCount = StrKit.toString(mainObject.get("itemCount"));
        String modelVer = StrKit.toString(mainObject.get("modelVer"));
        String memo = StrKit.toString(mainObject.get("memo"));
        List<Map<String, Object>> areaArray = (List<Map<String, Object>>) map.get("areaList");
        List<Map<String, Object>> detailArray = (List<Map<String, Object>>) map.get("materialDetailList");

        //生产面别唯一性校验 zy 2023.09.01
        List<Map<String, Object>> proSideList;
        proSideList = this.coMaterialTableDao.getProSideByProID(modelCodeId);
        if (proSideList.size() > 0) {
            String proSide = StrKit.toString(proSideList.get(0).get("PRODUCT_SIDE"));
            String proSideName = StrKit.toString(proSideList.get(0).get("VALUE"));
            if (!StrKit.isBlank(proSide) && !StrKit.equals(proSide, productSide, true)) {//新增的和旧有的不相同

                if (!StrKit.equals(proSide, "1", true) && !StrKit.equals(proSide, "2", true)) {//如果已有的不是正反面中的一个，直接报错
                    return Result.fail("201", ServiceFacade.getMessageSource().getProText("该产品已存在生产面别只允许设置为:", "default_module") + proSideName, proSideList);
                } else if (!StrKit.equals(productSide, "1", true) && !StrKit.equals(productSide, "2", true)) {//如果已有的是正反面中的一个，但是新增的不是正反面中的一个，也报错
                    return Result.fail("201", ServiceFacade.getMessageSource().getProText("该产品已存在生产面别，只允许设置为:正面或反面", "default_module"), proSideList);
                }
            }
        }

        // 料表明细校验
        List<Map<String, Object>> areaMap;
        //该修改料站表为有效标识 且存在有效标识非当前id的料站表，则将对应料站表设为非有效（前端已经判断了将另外个设为无效）
        //2023.08.09 yy
        if (isValid.equals("Y")) {
            String sameId = this.coMaterialTableDao.queryIdByCode(tableName, "", dataAuth);
            if (StrKit.isNotBlank(sameId)) {
                setNoValidById(sameId, dataAuth);
            }

            for (int i = 0; i < areaArray.size(); i++) {
                areaMap = coMaterialTableDao.checkOnlyTable(StrKit.toString(areaArray.get(i).get("areaId")),
                        "Y", dataAuth, modelCodeId, modelVer, trackType,
                        "", productSide);
                if (null != areaMap && areaMap.size() > 0) {
                    // break;
                    return Result.fail("201", ServiceFacade.getMessageSource().getProText("新增的料站表信息已存在", "default_module"), areaMap);
                }
            }
        }

        // 校验当前料站表的设备序号 是否存在车间建模，Table序号和站位是否存在于设备台账
        Map<String, Object> mapCheckBookList = new HashMap<String, Object>();
        if (null != detailArray) {
            for (int i = 0; i < detailArray.size(); i++) {
                if (detailArray.get(i).get("deviceSeq") != null) {
                    String isExsitBookList = "N";
                    String tableNos = "";
                    String loadpoints = "";
                    for (int j = 0; j < areaArray.size(); j++) {
                        mapCheckBookList = coAreaDao.checkDeviceBookList(
                                StrKit.toString(areaArray.get(j).get("areaId")),
                                StrKit.toString(detailArray.get(i).get("deviceSeq")),
                                StrKit.toString(detailArray.get(i).get("tableNo")),
                                StrKit.toString(detailArray.get(i).get("loadpoint")), dataAuth);
                        tableNos = StrKit.toString(detailArray.get(i).get("tableNo"));
                        loadpoints = StrKit.toString(detailArray.get(i).get("loadpoint"));
                        if (!mapCheckBookList.get("LISTCOUNT").toString().equals("0")) {
                            isExsitBookList = "Y";
                            break;
                        }
                    }
                    if (!isExsitBookList.equals("Y")) {
                        return Result.fail("201", ServiceFacade.getMessageSource()
                                        .getProText("TABLE序号(%s)、站位(%s)不存在于该设备的台账下", "default_module", tableNos, loadpoints),
                                isExsitBookList);
                    }
                }
            }
        }
        Map<String, Object> checkBookList = new HashMap<String, Object>();
        for (int j = 0; j < detailArray.size(); j++) {

            checkBookList = coMaterialTableDao.checkBookList(StrKit.toString(detailArray.get(j).get("tableNo")),
                    StrKit.toString(detailArray.get(j).get("loadpoint")));

            if (checkBookList.get("LISTCOUNT").toString().equals("0")) {
                return Result.fail("201", ServiceFacade.getMessageSource().getProText("选择正确的料站", "default_module"), null);

            }

        }
        // 获取参数配置 SMT010
        List<SysParameterIni> list = ServiceFacade.getDaoSupport().queryForBeanList(
                WrapperBuilder.create(SysParameterIni.class)
                        .eq(SysParameterIni::getDataAuth, dataAuth)
                        .eq(SysParameterIni::getVrClass, "SMT010"));

        // 2021.04.22 yy 同个组别下,料号和对应点位必须一致
        Map<String, String> mapPointLocation = new HashMap<>();
        Map<String, String> mapItemCode = new HashMap<>();
        for (int i = 0; i < detailArray.size(); i++) {
            // if (groupSn[i]!="") {
            // 修改 使用equal() 方法进行比较
            String groupSn = StrKit.toString(detailArray.get(i).get("groupSn"));
            String pointLocation = StrKit.toString(detailArray.get(i).get("pointLocation"));
            String itemCode = StrKit.toString(detailArray.get(i).get("coItem#itemCode"));
            if (!"".equals(groupSn)) {
                if (mapPointLocation.get(groupSn) != null) {
                    if (mapPointLocation.get(groupSn).equals(pointLocation)
                            && mapItemCode.get(groupSn).equals(itemCode)) {
                    } else {
                        return Result.fail("201", ServiceFacade.getMessageSource().getProText("同个组别下,料号和对应点位必须一致", "default_module"), mapPointLocation);
                    }
                } else {
                    mapPointLocation.put(groupSn, pointLocation);
                    mapItemCode.put(groupSn, itemCode);
                }
            }

        }
        // 料站明细有效性校验
        int codeCount = 1;
        int checkItem = 1;
        List<Map<String, Object>> chanelList = new ArrayList<>();
        for (int i = 0; i < detailArray.size(); i++) {
            String itemCode = StrKit.toString(detailArray.get(i).get("coItem#itemCode"));
            String pointLocation = StrKit.toString(detailArray.get(i).get("pointLocation"));
            String chanelSn = StrKit.toString(detailArray.get(i).get("chanelSn"));
            if (null != list && list.size() > 0 && list.get(0).getVrValue().equals("1")) {
                List<Map<String, Object>> reslist = coBomDao.checkBomInfo(modelCodeId, modelVer, dataAuth);
                if (null != reslist && reslist.size() > 0) {
                    checkItem = coBomDao.checkBomItem(modelCodeId, modelVer, itemCode, pointLocation,
                            dataAuth);
                }
            }
            if (checkItem == 0) {
                break;
            }
            codeCount = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(CoItem.class)
                    .eq(CoItem::getItemCode, itemCode).eq(CoItem::getDataAuth, dataAuth)).size();
            if (codeCount == 0) {
                break;
            }
            Map<String, Object> chaneParamMap = new HashMap<>();
            chaneParamMap.put("DICT_CODE", "CHANEL_SN");
            chaneParamMap.put("Ivalue", chanelSn);
            chanelList = ServiceFacade.getDaoSupport().queryForMapList("select   value as value,code as code  " +
                    "from SY_DICT_VAL WHERE  DICT_CODE= :DICT_CODE and ( value= :Ivalue  or code = :Ivalue)", chaneParamMap);
            if (CollectionUtils.isEmpty(chanelList)) {
                break;
            }
        }
        if (checkItem == 0) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("物料料号，点位不在产品料号中", "default_module"), checkItem);
        }
        if (codeCount == 0) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("物料料号不存在", "default_module"), codeCount);
        }
        if (null == chanelList || chanelList.isEmpty()) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("通道不存在", "default_module"), chanelList);
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("校验成功", "default_module"), map);
    }

    /*
     * @description:料站信息Excel导入解析
     * @param multipartFile
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/24 13:57
     */
    @Override
    public Object fileParsing(MultipartFile multipartFile) {
        //组织机构
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        //表头
        String[] titleCN = {"贴片机型", "设备序号", "TABLE序号", "站位", "通道", "物料料号", "上料方向", "组别", "Feeder规格", "点位", "点数", "跳过标识", "Tray料站位"};
        String[] title = {"deviceType", "deviceSeq", "tableNo", "loadpoint", "chanelSn", "coItem#itemCode", "direction", "groupSn",
                "feederSpec", "pointLocation", "pointQty", "isSkip", "isTray"};
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            XSSFWorkbook xssfWorkbook = new XSSFWorkbook(multipartFile.getInputStream());
            XSSFSheet xssfSheet = xssfWorkbook.getSheetAt(0);
            int maxRow = xssfSheet.getLastRowNum();
            String cellVal = "";
            if (maxRow > 0) {
                //校验格式
                int titleRow = 0;//标题所在行
                int titleRol = xssfSheet.getRow(titleRow).getLastCellNum();//列数
                boolean isPassCheck = true;
                if (titleRol != titleCN.length) {
                    isPassCheck = false;
                }
                for (int i = 0; i < titleRol; i++) {
                    if (!titleCN[i].equals(StrKit.toString(xssfSheet.getRow(titleRow).getCell(i)))) {
                        isPassCheck = false;
                        break;
                    }
                }
                if (!isPassCheck) {
                    return Result.fail(ServiceFacade.getMessageSource().getProText("数据格式错误", "default_module"));
                }
                for (int i = 1; i <= maxRow; i++) {
                    int maxRol = xssfSheet.getRow(i).getLastCellNum();
                    Map<String, Object> map = new HashMap<>();
                    //"__data_grid_base_record_id"为wisform子表单id,留空为新增
                    map.put("__data_grid_base_record_id", "");
                    for (int j = 0; j < maxRol; j++) {
                        Optional.ofNullable(xssfSheet.getRow(i).getCell(j)).ifPresent(e -> e.setCellType(CellType.STRING));
                        cellVal = StrKit.toString(xssfSheet.getRow(i).getCell(j));
                        //2024.4.28 hesh 修复bug编号38721
                        if ("pointQty".equals(title[j]) && cellVal.endsWith(".0")) {
                            cellVal = cellVal.substring(0, cellVal.length() - 2);
                        }
                        if ("chanelSn".equals(title[j])) {
                            if ("单(左)通道".equals(cellVal)) {
                                cellVal = "1";
                            } else if ("中通道".equals(title[j])) {
                                cellVal = "2";
                            } else if ("右通道".equals(title[j])) {
                                cellVal = "3";
                            }
                        }
                        if ("feederSpec".equals(title[j])) {
                            if ("8mm双通道".equals(cellVal)) {
                                cellVal = "1";
                            } else if ("12".equals(title[j])) {
                                cellVal = "2";
                            } else if ("6".equals(title[j])) {
                                cellVal = "3";
                            }
                        }
                        map.put(StrKit.toString(title[j]), cellVal);
                    }
                    String id = coItemDao.getIdByCode(dataAuth, StrKit.toString(map.get("coItem#itemCode")));
                    if (StrKit.isBlank(id)) {
                        return Result.fail("201", ServiceFacade.getMessageSource().getProText("物料编码不存在！", "default_module"));
                    }
                    if (!(NumberKit.isInteger(StrKit.toString(map.get("pointQty"))))) {
                        return Result.fail("201", ServiceFacade.getMessageSource().getProText("点数应该为正整数！" + map.get("pointQty"), "default_module"));
                    }
                    map.put("ItemCodeId", id);
                    list.add(map);
                }
            } else {
                return (Result.fail(ServiceFacade.getMessageSource().getProText("最少有一条数据！", "default_module")));
            }
        } catch (IOException e) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("程式导入失败", "default_module"), e);
            //e.printStackTrace();
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("成功", "default_module"), list);
    }

    /*
     * @description:料站信息程式导入解析
     * @param materialProQo
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/24 13:57
     */
    @Override
    public Object materialPImport(MaterialProQo materialProQo, String dataAuth) {
        List<Map<String, Object>> resData = new ArrayList<Map<String, Object>>();
        try {
            MultipartFile multipartFile = materialProQo.getMultipartFile();
            String deviceSeq = "";
            String fileName = multipartFile.getOriginalFilename();
            List<Map<String, Object>> pList = new ArrayList<Map<String, Object>>();
            ResultInfo info = feedTablesReader(materialProQo.getDeviceType(), materialProQo.getMultipartFile());
            if (info == null) {
                return Result.fail(ServiceFacade.getMessageSource().getProText("不支持该贴片机型", "default_module"));
            }
            String res = info.getRes();
            if (res.startsWith("NG")) {
                return Result.fail(res.substring(3));
            }
            //获取参数配置 SMT010
            List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList("SELECT VR_CLASS,DEL_FLAG,PRG_NAME,VR_DESC,VR_FUNC,VR_ITEM,"
                    + "VR_TYPE,VR_VALUE FROM T_SYS_PARAMETER_INI WHERE VR_CLASS=? and data_auth=? ", new Object[]{"SMT010", dataAuth});
            boolean bomFlag = false;
            if (list != null && !list.isEmpty() && StrKit.equals(StrKit.toString(list.get(0).get("VR_VALUE")), "1")) {
                bomFlag = true;
            }
            FeedTable feedTable = info.getFeedTables().get(0);

            String newFileName = null;
            for (Feeder feeder : feedTable.getFeeders()) {
                Map<String, Object> map = new HashMap<String, Object>();
                String machine = feeder.getMachine();// 机器,设备代码
                if (!"NPM".equals(materialProQo.getDeviceType())) {
                    deviceSeq = checkDevice(materialProQo.getDevice(), machine);
                }
                //环球
                if (materialProQo.getDeviceType().equalsIgnoreCase("U62-63")) {
                    deviceSeq = "1";
                    newFileName = fileName + "-A";
                    pList = coItemDao.getitemName(newFileName, dataAuth);
                }
                //松下
                if (materialProQo.getDeviceType().equalsIgnoreCase("RL132")) {
                    deviceSeq = "1";
                    fileName = materialProQo.getMultipartFile().getOriginalFilename().substring(0,
                            (materialProQo.getMultipartFile().getOriginalFilename().length() - 4));
                    newFileName = fileName + "-A";
                    pList = coItemDao.getitemName(newFileName, dataAuth);
                }

                if (StrKit.isEmpty(deviceSeq) && !"NPM".equals(materialProQo.getDeviceType()))
                    continue;

                map.put("DEVICE_SEQ", deviceSeq);
                map.put("TABLE_NO", feeder.getTable());
                map.put("LOADPOINT", feeder.getSlot());
                map.put("CHANEL_SN", feeder.getSubSlot());
                map.put("CMD_PROGRAM_NAME", fileName);
                //組別
                map.put("GROUPSN", 11);
                if (pList != null && !pList.isEmpty()) {
                    map.put("ITEM_NAME", pList.get(0).get("ITEM_NAME"));
                    map.put("ITEM_SPEC", pList.get(0).get("ITEM_SPEC"));
                }
                map.put("IS_TRAY", "N");
                // 如果有-号 则将-号去掉
                //psql = "select CI_ITEM_CODE,CI_ITEM_NAME,CI_ITEM_SPEC from  t_co_item where CI_ITEM_CODE =? and DATA_AUTH=?";

                if (feeder.getPartCode().contains("-")) {
                    map.put("ITEM_CODE", feeder.getPartCode().split("-")[0]);
                    map.put("DIRECTION", "-");

                } else {
                    map.put("ITEM_CODE", feeder.getPartCode());
                    map.put("DIRECTION", "");
                }
                //物料名称和物料规格
                Map itemMap = coItemDao.getItemSpec(map.get("ITEM_CODE").toString(), dataAuth);
                if (itemMap != null && !itemMap.isEmpty()) {
                    map.put("ITEM_NAME", itemMap.get("ITEM_NAME"));
                    map.put("ITEM_SPEC", itemMap.get("ITEM_SPEC"));
                    map.put("ITEM_CODE_ID", itemMap.get("ID"));
                } else {
                    map.put("ITEM_NAME", null);
                    map.put("ITEM_SPEC", null);
                    map.put("ITEM_CODE_ID", null);
                }
                String locations = "";
                for (String Chips : feeder.getChips()) {
                    if ("".equals(locations)) {
                        locations = Chips;
                    } else {
                        locations += "," + Chips;
                    }
                }
                map.put("POINT_LOCATION", locations);
                if (StrKit.isBlank(locations)) {
                    map.put("POINT_QTY", 0);
                } else {
                    map.put("POINT_QTY", locations.split(",").length);
                }
                if (bomFlag) {
                    int countr = coBomDao.checkBomItem(materialProQo.getModelCode(), "Y", feeder.getPartCode(), dataAuth);
                    if (countr > 0) {
                        map.put("CMD_BOM_FLAG", "Y");
                    } else {
                        map.put("CMD_BOM_FLAG", "N");
                    }
                }
                map.put("FEEDER_SPEC", "");
                map.put("IS_SKIP", "N");
                map.put("DEVICE_TYPE", materialProQo.getDeviceType());
                resData.add(map);
            }
            if (resData == null || resData.isEmpty()) {
                return Result.fail(ServiceFacade.getMessageSource().getProText("未找到对应设备的有效数据", "default_module"));
            }
        } catch (Exception e) {
            //e.printStackTrace();
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("程式导入失败", "default_module"), e);
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("查询成功", "default_module"), resData);
    }

    /*
     * @description:料站表设置修改校验数据
     * @param map
     * @param dataAuth
     * @return: java.lang.Object
     * @author: fxy
     * @time: 2023/3/28 16:43
     */
    @Override
    public Object dataCheckForEdit(Map<String, Object> map, String dataAuth) {
        // 料站主表信息
        Map<String, Object> mainObject = (Map<String, Object>) map.get("materialTable");
        String tableName = StrKit.toString(mainObject.get("tableNamev"));
        String modelCodeId = StrKit.toString(mainObject.get("modelCodeId"));
        String productSide = StrKit.toString(mainObject.get("productSide"));
        String tableType = StrKit.toString(mainObject.get("tableType"));
        String trackType = StrKit.toString(mainObject.get("trackType"));
        String isValid = StrKit.toString(mainObject.get("isValid"));
        String itemCount = StrKit.toString(mainObject.get("itemCount"));
        String modelVer = StrKit.toString(mainObject.get("modelVer"));
        String memo = StrKit.toString(mainObject.get("memo"));
        String checkId = StrKit.toString(mainObject.get("checkId"));
        List<Map<String, Object>> areaArray = (List<Map<String, Object>>) map.get("areaList");
        List<Map<String, Object>> detailArray = (List<Map<String, Object>>) map.get("materialDetailList");

        //该修改料站表为有效标识 且存在有效标识非当前id的料站表，则将对应料站表设为非有效（前端已经判断了将另外个设为无效）
        //2023.08.09 yy
        String sameId = "";
        if (isValid.equals("Y")) {
            sameId = this.coMaterialTableDao.queryIdByCode(tableName, checkId, dataAuth);
            if (StrKit.isNotBlank(sameId)) {
                setNoValidById(sameId, dataAuth);
            }

            // 料表明细校验
            List<Map<String, Object>> areaMap;
            for (int i = 0; i < areaArray.size(); i++) {
                areaMap = coMaterialTableDao.checkOnlyTable(StrKit.toString(areaArray.get(i).get("areaId")),
                        "Y", dataAuth, modelCodeId, modelVer, trackType,
                        checkId, productSide);
                if (null != areaMap && areaMap.size() > 0) {
                    // break;
                    return Result.fail("201", ServiceFacade.getMessageSource().getProText("需要修改的料站表信息已存在", "default_module") + tableName + "," + sameId, areaMap);
                }
            }
        }
        // 校验当前料站表的设备序号 是否存在车间建模，Table序号和站位是否存在于设备台账
        Map<String, Object> mapCheckBookList = new HashMap<String, Object>();
        if (null != detailArray) {
            for (int i = 0; i < detailArray.size(); i++) {
                if (detailArray.get(i).get("deviceSeq") != null) {
                    String isExsitBookList = "N";
                    String tableNos = "";
                    String loadpoints = "";
                    for (int j = 0; j < areaArray.size(); j++) {
                        mapCheckBookList = coAreaDao.checkDeviceBookList(
                                StrKit.toString(areaArray.get(j).get("areaId")),
                                StrKit.toString(detailArray.get(i).get("deviceSeq")),
                                StrKit.toString(detailArray.get(i).get("tableNo")),
                                StrKit.toString(detailArray.get(i).get("loadpoint")), dataAuth);
                        tableNos = StrKit.toString(detailArray.get(i).get("tableNo"));
                        loadpoints = StrKit.toString(detailArray.get(i).get("loadpoint"));
                        if (!mapCheckBookList.get("LISTCOUNT").toString().equals("0")) {
                            isExsitBookList = "Y";
                            break;
                        }
                    }
                    if (!isExsitBookList.equals("Y")) {
                        return Result.fail("201", ServiceFacade.getMessageSource()
                                        .getProText("TABLE序号(%s)、站位(%s)不存在于该设备的台账下", "default_module", tableNos, loadpoints),
                                isExsitBookList);
                    }
                }
            }
        }


        // 获取参数配置 SMT010
        List<SysParameterIni> list = ServiceFacade.getDaoSupport().queryForBeanList(
                WrapperBuilder.create(SysParameterIni.class)
                        .eq(SysParameterIni::getDataAuth, dataAuth)
                        .eq(SysParameterIni::getVrClass, "SMT010"));

        // 2021.04.22 yy 同个组别下,料号和对应点位必须一致
        Map<String, String> mapPointLocation = new HashMap<>();
        Map<String, String> mapItemCode = new HashMap<>();
        for (int i = 0; i < detailArray.size(); i++) {
            // if (groupSn[i]!="") {
            // 修改 使用equal() 方法进行比较
            String groupSn = StrKit.toString(detailArray.get(i).get("groupSn"));
            String pointLocation = StrKit.toString(detailArray.get(i).get("pointLocation"));
            String itemCode = StrKit.toString(detailArray.get(i).get("coItem#itemCode"));
            if (!"".equals(groupSn)) {
                if (mapPointLocation.get(groupSn) != null) {
                    if (mapPointLocation.get(groupSn).equals(pointLocation)
                            && mapItemCode.get(groupSn).equals(itemCode)) {
                    } else {
                        return Result.fail("201", ServiceFacade.getMessageSource().getProText("同个组别下,料号和对应点位必须一致", "default_module"), mapPointLocation);
                    }
                } else {
                    mapPointLocation.put(groupSn, pointLocation);
                    mapItemCode.put(groupSn, itemCode);
                }
            }

        }
        // 料站明细有效性校验
        int codeCount = 1;
        int checkItem = 1;
        List<Map<String, Object>> chanelList = new ArrayList<>();
        for (int i = 0; i < detailArray.size(); i++) {
            String itemCode = StrKit.toString(detailArray.get(i).get("coItem#itemCode"));
            String pointLocation = StrKit.toString(detailArray.get(i).get("pointLocation"));
            String chanelSn = StrKit.toString(detailArray.get(i).get("chanelSn"));
            codeCount = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(CoItem.class)
                    .eq(CoItem::getItemCode, itemCode).eq(CoItem::getDataAuth, dataAuth)).size();
            if (codeCount == 0) {
                break;
            }
            Map<String, Object> chaneParamMap = new HashMap<>();
            chaneParamMap.put("DICT_CODE", "CHANEL_SN");
            chaneParamMap.put("Ivalue", chanelSn);
            chanelList = ServiceFacade.getDaoSupport().queryForMapList("select   value as value,code as code  " +
                    "from SY_DICT_VAL WHERE  DICT_CODE= :DICT_CODE and ( value= :Ivalue  or code = :Ivalue)", chaneParamMap);
            if (CollectionUtils.isEmpty(chanelList)) {
                break;
            }
            if (null != list && list.size() > 0 && list.get(0).getVrValue().equals("1")) {
                List<Map<String, Object>> reslist = coBomDao.checkBomInfo(modelCodeId, modelVer, dataAuth);
                if (null != reslist && reslist.size() > 0) {
                    /*判断POINT_LOCATION物料点位是否有','字符，如果有分割开，依次查找校验物料是否在产品料号中（传入的点位是否存在在POINT_LOCATION字段值中）*/
                    if (pointLocation.contains(",")) {
                        String[] pointLocations = pointLocation.split(",");
                        for (int j = 0; j < pointLocations.length; j++) {

                            checkItem = coBomDao.checkBomItem(modelCodeId, modelVer, itemCode, pointLocations[j],
                                    dataAuth);
                            /*若被分割的点位，一开始就若不包含则跳出循环*/
                            if (checkItem == 0) {
                                break;
                            }

                        }
                    } else {
                        checkItem = coBomDao.checkBomItem(modelCodeId, modelVer, itemCode, pointLocation,
                                dataAuth);
                    }
                }
            }
            if (checkItem == 0) {
                break;
            }
        }
        if (checkItem == 0) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("物料料号，点位不在产品料号中", "default_module"), checkItem);
        }
        if (codeCount == 0) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("物料料号不存在", "default_module"), codeCount);
        }
        if (null == chanelList || chanelList.isEmpty()) {
            return Result.fail("201", ServiceFacade.getMessageSource().getProText("通道不存在", "default_module"), chanelList);
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("校验成功", "default_module"), map);
    }

    /*
     * @description:打开复制页面时获取数据
     * @param checkId
     * @param dataAuth
     * @return: java.lang.Object
     * @author: Kira
     * @time: 2023/3/29 10:59
     */
    @Override
    public Object getCopyData(String checkId, String dataAuth) {
        //查询主表
        CoMaterialTable coMaterialTable = coMaterialTableDao.find(checkId);
        Map coMaterialTableMap = objectToMap(coMaterialTable);
        CoBom coBom = coBomDao.find(coMaterialTable.getModelCodeId());
        coMaterialTableMap.put("coBom", coBom);
        //查询料站线体表
        List<CoMaterialLine> materialLineList = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(CoMaterialLine.class)
                .eq(CoMaterialLine::getDataAuth, dataAuth).eq(CoMaterialLine::getMtId, checkId));
        List<Map> materialLineMapList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(materialLineList)) {
            for (CoMaterialLine coMaterialLine :
                    materialLineList) {
                Map coMaterialLineMap = objectToMap(coMaterialLine);
                CoArea coArea = coAreaDao.find(coMaterialLine.getAreaId());
                coMaterialLineMap.put("coArea", coArea);
                materialLineMapList.add(coMaterialLineMap);
            }
        }
        //查询料站表明细
        List<CoMaterialDetail> materialDetialList = ServiceFacade.getDaoSupport().queryForBeanList(WrapperBuilder.create(CoMaterialDetail.class)
                .eq(CoMaterialDetail::getDataAuth, dataAuth).eq(CoMaterialDetail::getMtId, checkId));
        List<Map> materialDetialMapList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(materialDetialList)) {
            for (CoMaterialDetail coMaterialDetail :
                    materialDetialList) {
                Map coMaterialDetailMap = objectToMap(coMaterialDetail);
                CoItem coItem = coItemDao.find(coMaterialDetail.getItemCodeId());
                coMaterialDetailMap.put("CoItem", coItem);
                materialDetialMapList.add(coMaterialDetailMap);
            }
        }
        //获取当前线体列表
        List<Map<String, Object>> coAreaList = coAreaDao.getAreaList("1", coMaterialTable.getTrackType() == "S" ? "S" : "Y", dataAuth);
        coAreaList.stream().forEach(map -> {
            map.put("value", map.remove("VALUE"));
            map.put("label", map.remove("LABEL"));
        });
        Map resultMap = new HashMap<>();
        resultMap.put("materialTable", coMaterialTableMap);
        resultMap.put("materialLine", materialLineMapList);
        resultMap.put("materialDetail", materialDetialMapList);
        resultMap.put("areaList", coAreaList);
        //System.out.println(resultMap);
        return Result.success("查询成功", resultMap);
    }


    private ResultInfo feedTablesReader(String deviceType, MultipartFile file) {
        ResultInfo info = null;
        // info.setFeedTables(arg0);
        if ("CM602".equalsIgnoreCase(deviceType) || "CM402".equalsIgnoreCase(deviceType)
                || "CM212".equalsIgnoreCase(deviceType) || "DT401".equalsIgnoreCase(deviceType)) {
            info = CMSeries.anylizeResult(file);
        } else if (deviceType.startsWith("NPM")) {
            info = NPMSeries.anylizeResult(file);
        } else if (deviceType.equalsIgnoreCase("AX201")) {
            info = Ax201Series.anylizeResult(file);
        } else if (deviceType.equalsIgnoreCase("AX501")) {
            info = Ax501Series.anylizeResult(file);
        } else if (deviceType.equalsIgnoreCase("JM20") || deviceType.equalsIgnoreCase("FX3")) {
            info = Jm20.anylizeResult(file);
        } else if (deviceType.equalsIgnoreCase("TCM3500") || deviceType.equalsIgnoreCase("TCMX210")
                || deviceType.equalsIgnoreCase("TCMS100F")) {
            info = TCMSeries.anylizeResult(file);
        } else if (deviceType.equalsIgnoreCase("YG100") || deviceType.equalsIgnoreCase("YV100")) {
            info = YVYGSeries.anylizeResult(file);
        } else if (deviceType.equalsIgnoreCase("NXT3") || deviceType.equalsIgnoreCase("XPF3")
                || deviceType.equalsIgnoreCase("XP143") || deviceType.equalsIgnoreCase("XP243")) {
            info = FujiSeries.anylizeResult(file);
        }
        return info;
    }

    @SuppressWarnings("unchecked")
    private String checkDevice(JSONArray deviceArr, String machine) {
        JSONObject dmap;
        for (int i = 0; i < deviceArr.size(); i++) {
            dmap = deviceArr.getJSONObject(i);
            if (StrKit.isNotBlank(machine)) {
                if (machine.equals(dmap.get("deviceSn")))
                    return StrKit.toString(dmap.get("deviceSeq"));
            }
        }
        return "";
    }

    public static Map<String, Object> objectToMap(Object object) {
        Map<String, Object> dataMap = new HashMap<>();
        Class<?> clazz = object.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                dataMap.put(field.getName(), field.get(object));
            } catch (IllegalAccessException e) {
                //e.printStackTrace();
            }
        }
        return dataMap;
    }
}

package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.dao;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import moredev.mesinfo.packagingproduction.model.entity.SuhPackWuma;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintInfo;
import moredev.wmsinfo.receivemanagement.service.WmsRecevicePrintInfoService;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SaveWmsDataDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(SaveWmsDataDao.class);
    private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    public Map<String, Object> saveWms(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{
        LOGGER.info("[保存初期 其他wms库存信息接口] -----------333333333333333333333333333-------------");
        String scan = String.valueOf(map.get("scan"));
        String wh_id = String.valueOf(map.get("wh_id"));
        Object numObj = map.get("num");
        double num_1 = (numObj != null) ? Double.parseDouble(String.valueOf(numObj)) : 0;
        DecimalFormat df = new DecimalFormat("#.###");
        double num = Double.parseDouble(df.format(num_1));


        //获取wms旧数据   
        String sql = "select * from t_wms_data where old_sn = ? ";
        List<Map<String, Object>> wmsData = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ scan  });
        String item_code = String.valueOf(wmsData.get(0).get("item_code"));
        String unit_name = String.valueOf(wmsData.get(0).get("item_unit"));
        Map<String, Object> row = wmsData.get(0);
        Object idObj = row.get("id");
        String item_lot = String.valueOf(wmsData.get(0).get("item_lot"));
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

        //获取最新数据的流水号create_time
        String sql9 = "SELECT * FROM t_wms_receive_print_info ORDER BY CREATE_TIME DESC LIMIT 1";
        List<Map<String, Object>> latestData = ServiceFacade.getDaoSupport().queryForMapList(sql9);
        Map<String, Object> record = latestData.get(0);
        String itemSn = (String) record.get("item_sn");
        String lastFive = itemSn.substring(itemSn.length() - 5);
        int num2 = Integer.parseInt(lastFive);
        int incremented = num2 + 1;
        String item_id = String.format("%05d", incremented % 100000);

        String item_sn = item_code + '#' + num  + '#' + item_lot + "#" + datePart + item_id;
        String sup_item_code = String.valueOf(wmsData.get(0).get("supplier_code"));

        String sql2 = "select * from t_co_item where item_code = ? ";
        List<Map<String, Object>> itemData = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[]{ item_code  });

        String item_code_id = String.valueOf(itemData.get(0).get("id"));

        LOGGER.info("[保存初期其他wms库存信息接口] " + item_sn); 
        LOGGER.info("[保存初期其他wms库存信息接口] -----------4444444444444444444444444444444444-------------");

        //判断是否存在一摸一样的标签，是的话不新增
        String sql3 = "select * from t_wms_receive_print_info where item_sn = ? ";
        List<Map<String, Object>> infoData = ServiceFacade.getDaoSupport().queryForMapList(sql3, new Object[]{ item_sn  });

        //保存
        if (infoData == null || infoData.isEmpty()) {
            LOGGER.info("[保存初期其他wms库存信息接口] -----------121212121212121-------------");

            LOGGER.info("[保存初期其他wms库存信息接口] -----------55555555555555555555555555555555-------------");
            //存入数据    
            WmsReceivePrintInfo reveivePrintInfo = new WmsReceivePrintInfo();
            reveivePrintInfo.setItemSn(item_sn);// 物料SN
            reveivePrintInfo.setTemporarySn(item_sn);// 物料SN
            reveivePrintInfo.setItemLot(item_lot);// 物料批次LOT
            reveivePrintInfo.setUnitName(unit_name);// 物料单位
            reveivePrintInfo.setItemCode(item_code);// 物料料号
            reveivePrintInfo.setSupItemCode(sup_item_code);// 供应商料号
            reveivePrintInfo.setOldSn(scan);// 旧wms的 sn
            reveivePrintInfo.setItemCodeId(item_code_id);// 物料ID
            reveivePrintInfo.setItemQty(new BigDecimal(num));// 物料数量
            reveivePrintInfo.setPrintTime(new Date());// 打印时间
            reveivePrintInfo.setPrintUser(userPrincipal.getUserId());// 打印人
            reveivePrintInfo.setTemplateId("0450a233d3074ed9bf8a00b422b5a325");// 打印模板id
            reveivePrintInfo.setEditTime(new Date());
            reveivePrintInfo.setDataAuth(userPrincipal.getDataAuth());
            reveivePrintInfo.setEditUser(userPrincipal.getUserId());
            reveivePrintInfo.setDeptId(userPrincipal.getDeptId());
            reveivePrintInfo.setCreateUser(userPrincipal.getUserId());
            reveivePrintInfo.setCreateTime(new Date());

            //查一下操作人是否有创建单据
            String sql5 = "select * from T_WMS_RECEIVE_DOC where create_user = ?  ORDER BY create_time DESC";
            List<Map<String, Object>> doc = ServiceFacade.getDaoSupport().queryForMapList(sql5, new Object[]{ userPrincipal.getUserId()  });
            LOGGER.info("[保存初期其他wms库存信息接口] -----------999999999999111111-------------");
            LOGGER.info("[保存初期其他wms库存信息接口] -----------" + doc.size());

            //存入出标签数据T_WMS_RECEIVE_DOC
            GetSnService gss = new GetSnService();
            String docNo = gss.getSnForDocNum("DJ06", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());

            if(StrKit.containsIgnoreCase(docNo,"NG")) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:", "default_module")+docNo);
            }

            // 获取当前日期时间  计划入库时间
            LocalDateTime now = LocalDateTime.now();
            Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());

            WmsReceiveDoc receiveDoc = null;
            receiveDoc = new WmsReceiveDoc();
            // 入库单号
            receiveDoc.setDocNo(docNo);
            receiveDoc.setDocType("DJ06");
            receiveDoc.setDocStatus("1");
            receiveDoc.setDocSource("1");
            receiveDoc.setDispatchSn("");
            receiveDoc.setIsUrgent("N");
            receiveDoc.setIsUploadErp("N");
            receiveDoc.setPlanReceiveDate(date);//计划入库时间
            receiveDoc.setDataAuth(userPrincipal.getDataAuth());
            receiveDoc.setCreateUser(userPrincipal.getUserId());
            receiveDoc.setCreateTime(new Date());
            receiveDoc.setId(IdKit.fastSimpleUUID());


            //创建其他入库单
            String docId = "";
            String docNo2 = "";
            String docStatus = "";
            //查一下操作人当天是否有创建单据,并且200整除，新建单据 
            if (doc.isEmpty()){ 
                daoSupport.insert(receiveDoc);
                docId = receiveDoc.getId();
                docNo2 = receiveDoc.getDocNo();

            } else {
                String sql7 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ?";
                List<Map<String, Object>> doc_item2 = ServiceFacade.getDaoSupport().queryForMapList(sql7, new Object[]{ String.valueOf(doc.get(0).get("doc_no"))  });
                docStatus = String.valueOf(doc.get(0).get("doc_status"));
                //整除新建单据
                if ((doc_item2.size() % 10 == 0) || "3".equals(docStatus)) {
                    daoSupport.insert(receiveDoc);
                    docId = receiveDoc.getId();
                    docNo2 = receiveDoc.getDocNo();
                } else {
                    docId = String.valueOf(doc.get(0).get("id"));;
                    docNo2 = String.valueOf(doc.get(0).get("doc_no"));
                }
            }

            //做完完工入库再打标签
            reveivePrintInfo.setDocNo(docNo2);// 入库单号
            daoSupport.insert(reveivePrintInfo);

            //查询项次 
            String sql6 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ?";
            List<Map<String, Object>> doc_item = ServiceFacade.getDaoSupport().queryForMapList(sql6, new Object[]{ docNo2  });
            int itemCount = 0;
            if (doc_item == null || doc_item.isEmpty()) {
                itemCount = 1;
            } else {
                itemCount = doc_item.size() + 1;
            }

            //创建其他入库明细表 
            //T_WMS_RECEIVE_ITEM
            WmsReceiveItem receiveItem = new WmsReceiveItem();

            receiveItem.setDocNo(docNo2);
            receiveItem.setReceiveDocId(docId);
            receiveItem.setStatus("1");
            receiveItem.setDataAuth(userPrincipal.getDataAuth());
            receiveItem.setCreateUser(userPrincipal.getUserId());
            receiveItem.setCreateTime(new Date());
            receiveItem.setId(IdKit.fastSimpleUUID());
            // 业务数据
            receiveItem.setItemCode(item_code); //物料料号
            receiveItem.setItemCodeId(item_code_id); //物料ID

            receiveItem.setItemSeq(BigDecimal.valueOf(itemCount)); // 项次
            receiveItem.setMemo("期初做入库单");// 备注
            receiveItem.setWhId(wh_id);  //仓库ID

            //查询单据详情是否有重复的物料，有的话叠加数量，不新增明细
            String sql8 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ? AND item_code_id = ?";
            List<Map<String, Object>> doc_item3 = ServiceFacade.getDaoSupport().queryForMapList(sql8, new Object[]{ docNo2, item_code_id });

            LOGGER.info("[保存初期其他wms库存信息接口] -----------888888888888888888888888-------------");

            if (doc_item3 != null && !doc_item3.isEmpty()) {
                // 计划入库量（采购计划下达量）
                BigDecimal num3 = new BigDecimal(num );
                Map<String, Object> firstItem = doc_item3.get(0);
                BigDecimal planQty = (BigDecimal) firstItem.get("plan_qty");
                BigDecimal num4 = num3.add(planQty);

                receiveItem.setPlanQty(num4);
                receiveItem.setId(String.valueOf(doc_item3.get(0).get("id")));
                daoSupport.update(receiveItem);
            } else {
                // 计划入库量（采购计划下达量）
                receiveItem.setPlanQty(new BigDecimal(num));
                daoSupport.insert(receiveItem);
            }

            LOGGER.info("[保存初期其他wms库存信息接口] -----------666666666666666666666666666666-------------");
        }

        Map<String, Object> resMap = new HashMap<String, Object>();//response
        resMap.put("code","200");
        resMap.put("data", item_sn);
        resMap.put("msg", "保存成功");
        return resMap;
    }

    public Map<String, Object> wmsData(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception{
        String scan = String.valueOf(map.get("scan"));

        //获取wms旧数据 
        String sql = "select * from t_wms_data where old_sn = ? ";
        List<Map<String, Object>> wmsData = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ scan  });
        String num = String.valueOf(wmsData.get(0).get("qty"));
        Map<String, Object> resMap = new HashMap<String, Object>();//response
        resMap.put("code","200");
        resMap.put("data", num);
        resMap.put("msg", "保存成功");
        return resMap; 
    }
 
    public Map<String, Object> saveOneWmsData(UserPrincipal userPrincipal, Map<String, Object> map) throws Exception
    {
        String item_code = String.valueOf(map.get("item_code"));
        String wh_id = String.valueOf(map.get("wh_id"));
        Object numObj = map.get("item_qty");
        double num_1 = (numObj != null) ? Double.parseDouble(String.valueOf(numObj)) : 0;
        DecimalFormat df = new DecimalFormat("#.###");
//        double num = Double.parseDouble(df.format(num_1));
        String num = df.format(num_1);
        String item_lot = String.valueOf(map.get("item_lot"));
        String sup_item_code = String.valueOf(map.get("supplier_code"));
        String supplier_id = String.valueOf(map.get("supplier_id"));

        String sql2 = "select * from t_co_item where item_code = ? ";
        List<Map<String, Object>> itemData = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[]{ item_code  });
        String unit_name = String.valueOf(itemData.get(0).get("unit"));

        String item_code_id = String.valueOf(itemData.get(0).get("id"));

        //获取最新数据的流水号create_time
        String sql = "SELECT * FROM t_wms_receive_print_info ORDER BY CREATE_TIME DESC LIMIT 1";
        List<Map<String, Object>> latestData = ServiceFacade.getDaoSupport().queryForMapList(sql);
        Map<String, Object> record = latestData.get(0);
        String itemSn = (String) record.get("item_sn");
        String lastFive = itemSn.substring(itemSn.length() - 5);
        int num2 = Integer.parseInt(lastFive);
        int incremented = num2 + 1;
        String item_id = String.format("%05d", incremented % 100000);

        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String item_sn = item_code + '#' + num  + '#' + item_lot + "#" + datePart + item_id;


        //存入出标签数据
        WmsReceivePrintInfo reveivePrintInfo = new WmsReceivePrintInfo();
        reveivePrintInfo.setTemporarySn(item_sn);// 物料SN
        reveivePrintInfo.setItemSn(item_sn);// 物料SN
        reveivePrintInfo.setItemLot(item_lot);// 物料批次LOT
        reveivePrintInfo.setUnitName(unit_name);// 物料单位
        reveivePrintInfo.setItemCode(item_code);// 物料料号
        reveivePrintInfo.setSupItemCode(sup_item_code);// 供应商料号
        reveivePrintInfo.setSupplierId(supplier_id);// 供应商ID
        reveivePrintInfo.setItemCodeId(item_code_id);// 物料ID
        reveivePrintInfo.setItemQty(new BigDecimal(num));// 物料数量
        reveivePrintInfo.setPrintTime(new Date());// 打印时间
        reveivePrintInfo.setPrintUser(userPrincipal.getUserId());// 打印人
        reveivePrintInfo.setTemplateId("0450a233d3074ed9bf8a00b422b5a325");// 打印模板id
        reveivePrintInfo.setEditTime(new Date());
        reveivePrintInfo.setDataAuth(userPrincipal.getDataAuth());
        reveivePrintInfo.setEditUser(userPrincipal.getUserId());
        reveivePrintInfo.setDeptId(userPrincipal.getDeptId());
        reveivePrintInfo.setCreateUser(userPrincipal.getUserId());
        reveivePrintInfo.setCreateTime(new Date());


        //查一下操作人是否有创建单据
        String sql5 = "select * from T_WMS_RECEIVE_DOC where create_user = ?  ORDER BY create_time DESC";
        List<Map<String, Object>> doc = ServiceFacade.getDaoSupport().queryForMapList(sql5, new Object[]{ userPrincipal.getUserId()  });
        LOGGER.info("[保存初期其他wms库存信息接口] -----------999999999999111111-------------");
        LOGGER.info("[保存初期其他wms库存信息接口] -----------" + doc.size());

        //存入出标签数据T_WMS_RECEIVE_DOC
        GetSnService gss = new GetSnService();
        String docNo = gss.getSnForDocNum("DJ06", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());

        if(StrKit.containsIgnoreCase(docNo,"NG")) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:", "default_module")+docNo);
        }

        // 获取当前日期时间  计划入库时间
        LocalDateTime now = LocalDateTime.now();
        Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());

        WmsReceiveDoc receiveDoc = null;
        receiveDoc = new WmsReceiveDoc();
        // 入库单号
        receiveDoc.setDocNo(docNo);
        receiveDoc.setDocType("DJ06");
        receiveDoc.setDocStatus("1");
        receiveDoc.setDocSource("1");
        receiveDoc.setDispatchSn("");
        receiveDoc.setIsUrgent("N");
        receiveDoc.setIsUploadErp("N");
        receiveDoc.setPlanReceiveDate(date);//计划入库时间

        receiveDoc.setSupplierId(supplier_id);//供应商id
        receiveDoc.setDataAuth(userPrincipal.getDataAuth());
        receiveDoc.setCreateUser(userPrincipal.getUserId());
        receiveDoc.setCreateTime(new Date());
        receiveDoc.setId(IdKit.fastSimpleUUID());


        //创建其他入库单
        String docId = "";
        String docNo2 = "";
        String docStatus = "";
        //查一下操作人当天是否有创建单据,并且200整除，新建单据
        if (doc.isEmpty()){
            daoSupport.insert(receiveDoc);
            docId = receiveDoc.getId();
            docNo2 = receiveDoc.getDocNo();

        } else {
            String sql7 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ?";
            List<Map<String, Object>> doc_item2 = ServiceFacade.getDaoSupport().queryForMapList(sql7, new Object[]{ String.valueOf(doc.get(0).get("doc_no"))  });

            docStatus = String.valueOf(doc.get(0).get("doc_status"));
            //整除新建单据 
            if ((doc_item2.size() % 10 == 0) || "3".equals(docStatus)) {
                daoSupport.insert(receiveDoc);
                docId = receiveDoc.getId();
                docNo2 = receiveDoc.getDocNo();
            } else {
                docId = String.valueOf(doc.get(0).get("id"));;
                docNo2 = String.valueOf(doc.get(0).get("doc_no"));
            }
        }

        //做完完工入库再打标签
        reveivePrintInfo.setDocNo(docNo2);// 入库单号
        daoSupport.insert(reveivePrintInfo);

        //查询项次
        String sql6 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ?";
        List<Map<String, Object>> doc_item = ServiceFacade.getDaoSupport().queryForMapList(sql6, new Object[]{ docNo2  });
        int itemCount = 0;
        if (doc_item == null || doc_item.isEmpty()) {
            itemCount = 1;
        } else {
            itemCount = doc_item.size() + 1;
        }

        //创建其他入库明细表   
        //T_WMS_RECEIVE_ITEM
        WmsReceiveItem receiveItem = new WmsReceiveItem();
        receiveItem.setDocNo(docNo2);
        receiveItem.setReceiveDocId(docId);
        receiveItem.setStatus("1");
        receiveItem.setDataAuth(userPrincipal.getDataAuth());
        receiveItem.setCreateUser(userPrincipal.getUserId());
        receiveItem.setCreateTime(new Date());
        receiveItem.setId(IdKit.fastSimpleUUID());
        // 业务数据
        receiveItem.setItemCode(item_code); //物料料号
        receiveItem.setItemCodeId(item_code_id); //物料ID
        receiveItem.setItemSeq(BigDecimal.valueOf(itemCount)); // 项次
        receiveItem.setMemo("期初做入库单");// 备注
        receiveItem.setWhId(wh_id);  //仓库ID

        //查询单据详情是否有重复的物料，有的话叠加数量，不新增明细
        String sql8 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ? AND item_code_id = ?";
        List<Map<String, Object>> doc_item3 = ServiceFacade.getDaoSupport().queryForMapList(sql8, new Object[]{ docNo2, item_code_id });
        if (doc_item3 != null && !doc_item3.isEmpty()) {
            // 计划入库量（采购计划下达量)
            BigDecimal num3 = new BigDecimal(num );
            Map<String, Object> firstItem = doc_item3.get(0);
            BigDecimal planQty = (BigDecimal) firstItem.get("plan_qty");
            BigDecimal num4 = num3.add(planQty);

            receiveItem.setPlanQty(num4);
            receiveItem.setId(String.valueOf(doc_item3.get(0).get("id")));
            daoSupport.update(receiveItem);
        } else {
            // 计划入库量（采购计划下达量)
            receiveItem.setPlanQty(new BigDecimal(num));
            daoSupport.insert(receiveItem);
        }

        Map<String, Object> resMap = new HashMap<String, Object>();//response
        resMap.put("code","200");
        resMap.put("data", item_sn);
        resMap.put("msg", "保存成功");
        return resMap; 
    }

    public Map<String, Object> delData(Map<String, Object> map) throws Exception
    {
        String id = String.valueOf(map.get("id"));
        LOGGER.info("[保存初期其他wms库存信息接口] -----------1111111111111-------------");
        //判断是否旧sn码 
        String sql4 = "select * from t_wms_receive_print_info where id = ? ";
        List<Map<String, Object>> infoData2  = ServiceFacade.getDaoSupport().queryForMapList(sql4, new Object[]{ id  });

        String item_code = String.valueOf(infoData2.get(0).get("item_code"));
        String doc_no = String.valueOf(infoData2.get(0).get("doc_no"));
        String item_sn = String.valueOf(infoData2.get(0).get("item_sn")); 
        LOGGER.info("[保存初期其他wms库存信息接口] -----------2222222222222-------------");
 

        //查询单据详情是否有重复的物料，有的话叠加数量，不新增明细  
        String sql8 = "select * from T_WMS_RECEIVE_ITEM where doc_no = ? AND item_code = ?";
        List<Map<String, Object>> doc_item3 = ServiceFacade.getDaoSupport().queryForMapList(sql8, new Object[]{ doc_no, item_code });
        LOGGER.info("[保存初期其他wms库存信息接口] -----------333333333333333333-------------");

        LOGGER.info("[保存初期其他wms库存信息接口] -----------doc_item3------------- :"+doc_item3);

//        String qtyStr = StringUtils.isBlank((String) doc_item3.get(0).get("receive_qty")) ? "0" :
//                String.valueOf(doc_item3.get(0).get("receive_qty"));
//        float qty = Float.parseFloat(qtyStr);
//        if (qty>0){
//            Map<String, Object> resMap = new HashMap<String, Object>();//response
//            resMap.put("code","302");
//            resMap.put("msg", "已入库，不允许删除"); 
//            return resMap;
//        }
        //判断是否已经入库，入库不让删，查询入库sn表是否有入库 
        String sql1 = "select * from t_wms_receive_detail where item_sn = ?";
        List<Map<String, Object>> receive_detail = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[]{ item_sn });
        if (!receive_detail.isEmpty()) {
            Map<String, Object> resMap = new HashMap<String, Object>();//response
            resMap.put("code","302");
            resMap.put("msg", "已入库，不允许删除");
            return resMap; 
        }

        LOGGER.info("[保存初期其他wms库存信息接口] -----------333333333355555-------------");

        //删除打错的旧标签 并减掉旧标签的数量
        if (!infoData2.isEmpty()) {
            LOGGER.info("[保存初期其他wms库存信息接口] -----------9999999999999999-------------");
            WmsReceivePrintInfo delReveivePrintInfo = new WmsReceivePrintInfo();
            delReveivePrintInfo.setId(id);
            daoSupport.delete(delReveivePrintInfo);
            LOGGER.info("[保存初期其他wms库存信息接口] -----------10101010101010-------------");

            WmsReceiveItem receiveItem = new WmsReceiveItem();
            receiveItem.setId(String.valueOf(doc_item3.get(0).get("id")));

            if (doc_item3 != null && !doc_item3.isEmpty()) {
                LOGGER.info("[保存初期其他wms库存信息接口] -----------4444444444444-------------");
                //计划入库量（采购计划下达量）
                BigDecimal num3 = new BigDecimal(String.valueOf(infoData2.get(0).get("item_qty")));
                Map<String, Object> firstItem = doc_item3.get(0);
                BigDecimal planQty = (BigDecimal) firstItem.get("plan_qty");
                Map<String, Object> firstItem2 = infoData2.get(0);
                BigDecimal planQty2 = (BigDecimal) firstItem2.get("item_qty");
                BigDecimal num4 = num3.add(planQty);
                BigDecimal num5 = num4.subtract(planQty2);
                LOGGER.info("[保存初期其他wms库存信息接口] -----------5555555555-------------");

                if (num5.compareTo(BigDecimal.ZERO) > 0) {
                    receiveItem.setPlanQty(num5);
                    receiveItem.setId(String.valueOf(doc_item3.get(0).get("id")));
                    daoSupport.update(receiveItem);
                } else {
                    daoSupport.delete(receiveItem);
                }

            } else {
                Map<String, Object> resMap = new HashMap<String, Object>();//response
                resMap.put("code","302");
                resMap.put("msg", "数据错误");
                return resMap;
            }
        }


        Map<String, Object> resMap = new HashMap<String, Object>();//response
        resMap.put("code","200");
        resMap.put("msg", "删除成功");
        return resMap;
    }
}


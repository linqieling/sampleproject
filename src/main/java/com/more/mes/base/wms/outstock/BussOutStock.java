package com.more.mes.base.wms.outstock;

import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.outstock.vo.OutStockDocVo;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.log.BussLogger;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.wmsinfo.logisticcenter.returnmanagement.port.vo.WmsOutstockItemVo;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author wangxiang
 * @ClassName: BussOutStock
 * @Description: 出库单公共类
 * @date 2022-10-18 10:58:36
 */
public class BussOutStock {
    private static final Logger log = LoggerFactory.getLogger(BussOutStock.class);

    /**
     * @param docNo    单据号,
     * @param dataAuth 组织机构
     * @return boolean 获取数据
     * @Description: 校验单据是否亮灯
     * @Author: tangweiqiang
     * @date 2022-09-15 10:04:36
     */
    public static boolean isDocLight(String docNo, String dataAuth) {
        boolean flag = false;
        List<Map<String, Object>> qList = null;
        String sql = "SELECT T.ID FROM T_WMS_MID_LIGHT_INFO T WHERE T.DOC_NO=? AND T.DATA_AUTH=?";
        qList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo, dataAuth});
        if (qList != null && !qList.isEmpty()) {
            flag = true;
        }
        return flag;

    }

    /**
     * @param id
     * @return boolean
     * @MethodName: isMeetEditCondition
     * @Description: 是否满足修改条件
     * @author wangxiang
     * @date 2022-10-12 11:21:31
     */
    public static boolean isMeetEditCondition(String id) {
        WmsOutstockDoc doc = ServiceFacade.getDaoSupport().queryForBean(
                "SELECT * FROM T_WMS_OUTSTOCK_DOC WHERE ID = ? ", new Object[]{id}, WmsOutstockDoc.class);
        //只能修改开立状态的出库单
        if ("1".equals(doc.getDocStatus())) {
            return true;
        }
        return false;
    }

    /**
     * @param id
     * @return boolean
     * @MethodName: isMeetDelCondition
     * @Description: 是否满足删除条件
     * @author wangxiang
     * @date 2022-10-12 11:22:10
     */
    public static boolean isMeetDelCondition(String id) {
        WmsOutstockDoc doc = ServiceFacade.getDaoSupport().queryForBean(
                "SELECT * FROM T_WMS_OUTSTOCK_DOC WHERE ID = ? ", new Object[]{id}, WmsOutstockDoc.class);
        //只能删除开立状态的出库单
        if ("1".equals(doc.getDocStatus())) {
            return true;
        }
        return false;
    }

    /**
     * @param id
     * @return boolean
     * @MethodName: isMeetCloseCondition
     * @Description: 是否满足关结条件
     * @author wangxiang
     * @date 2022-10-12 11:22:40
     */
    public boolean isMeetCloseCondition(String id) {
        WmsOutstockDoc doc = ServiceFacade.getDaoSupport().queryForBean(
                "SELECT * FROM T_WMS_OUTSTOCK_DOC WHERE ID = ? ", new Object[]{id}, WmsOutstockDoc.class);
        //已经关结状态无法关结
        if (!"3".equals(doc.getDocStatus())) {
            return true;
        }
        return false;
    }

    /**
     * @param id
     * @return WmsOutstockDoc
     * @MethodName: getWmsOutStockDocById
     * @Description: 根据Id获取 出库单
     * @author wangxiang
     * @date 2022-10-13 11:16:59
     */
    public static WmsOutstockDoc getWmsOutStockDocById(String id) {
        return ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_OUTSTOCK_DOC WHERE ID = ? ",
                new Object[]{id}, WmsOutstockDoc.class);
    }

    /**
     * @param docNum
     * @param dataAuth
     * @return WmsOutstockDoc
     * @MethodName: getOutStockDoc
     * @Description: 根据单号获取出库单
     * @author wangxiang
     * @date 2022-10-18 10:44:19
     */
    public static WmsOutstockDoc getOutStockDoc(String docNum, String dataAuth) {
        return ServiceFacade.getDaoSupport().queryForBean(
                "SELECT * FROM T_WMS_OUTSTOCK_DOC WHERE DOC_NO = ? AND DATA_AUTH=? ", new Object[]{docNum, dataAuth},
                WmsOutstockDoc.class);
    }

    /**
     * @param docNum
     * @param dataAuth
     * @return List<WmsOutstockItem>
     * @MethodName: getOutstockItem
     * @Description: 获取出库单物料列表
     * @author wangxiang
     * @date 2022-10-18 10:31:39
     */
    public static List<WmsOutstockItem> getOutstockItem(String docNum, String dataAuth) {
        List<WmsOutstockItem> docList = ServiceFacade.getDaoSupport().queryForBeanList(" SELECT * FROM T_WMS_OUTSTOCK_ITEM WHERE DOC_NO = ? AND DATA_AUTH=? ", new Object[]{docNum, dataAuth}, WmsOutstockItem.class);
        return docList;
    }

    /**
     * @param docNo
     * @param dataAuth
     * @return Map<String, Object>
     * @MethodName: getStockInfo
     * @Description: 获取单据的 库存信息
     * @author wangxiang
     * @date 2022-10-13 01:41:01
     */
    public static Map<String, Object> getStockInfo(String docNo, String dataAuth) {
        StringBuffer sb = new StringBuffer();
        sb.append("SELECT COUNT(1) AS CNUM FROM T_WMS_STOCK_INFO T WHERE EXISTS ( ");
        sb.append(" SELECT 1 FROM T_WMS_OUTSTOCK_ITEM T1 WHERE T1.DOC_NO = ? AND T1.DATA_AUTH=? ");
        sb.append(" AND T.T_CO_ITEM_ID = T1.T_CO_ITEM_ID AND T.OUT_DOC = ? AND T.DATA_AUTH=?  ) ");
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sb.toString(), docNo, dataAuth, docNo, dataAuth);
        return map;
    }

    /**
     * @param id void
     * @MethodName: closeOutStockDocById
     * @Description: 关结出库单
     * @author wangxiang
     * @date 2022-10-13 02:21:50
     */
    public static void closeOutStockDocById(String id) {
        //权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String upSql = " UPDATE T_WMS_OUTSTOCK_DOC  SET CLOSE_EMP = ? , CLOSE_TIME = ? , OUTSTOCK_DATE = ? , DOC_STATUS ='3' WHERE ID = ? ";
        ServiceFacade.getDaoSupport().executeSQL(upSql, userPrincipal.getUserId(), new Date(), new Date(), id);
        // 2024/09/30 lj #39628 增加关结时间和关结人，增加修改条件STATUS != '3' 
        String upsql1 = " UPDATE T_WMS_OUTSTOCK_ITEM SET  EDIT_USER =? ,EDIT_TIME =?, CLOSE_USER = ?, CLOSE_TIME= ?, STATUS ='3' WHERE OUTSTOCK_DOC_ID = ? AND STATUS != '3'";
        ServiceFacade.getDaoSupport().executeSQL(upsql1, userPrincipal.getUserId(), new Date(), userPrincipal.getUserId(), new Date(), id);

    }

    /**
     * 出库单erp回写基类
     * 1、未同步的工单信息
     * 2、按工单遍历查询未回写的物料，按汇总
     * 3、调接口
     * 4、根据接口的调用结果更新对应item表和detail表的数据
     *
     * @param type    单据类型 必填
     * @param doc_num 单据号 有值手动回写  无值触发器回写
     * @return
     */
    public static Map<String, String> sync(String docType, String docNo, String dataAuth, String itemId, String itemSn) {
        Map<String, String> result = new HashMap<String, String>();
        Map<String, Object> sqlMapWhere = new HashMap<String, Object>();
        StringBuffer sqlbufWhere = new StringBuffer();
        //1、获取未同步工单的集合信息  DOC_NO,DATA_AUTH
        List<Map<String, Object>> list = getDocNo(sqlMapWhere, sqlbufWhere, docType, docNo, dataAuth, itemId, itemSn);
        if (list.size() > 0) {
            //2、按工单遍历查询未回写的物料，按汇总
            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> temp = list.get(i);
                StringBuffer sqlbufDetail = new StringBuffer();
                sqlbufDetail.append(" SELECT T.DATA_AUTH,T.DOC_NO,T2.DOC_TYPE,T2.DISPATCH_SN,T3.CONNECT_DOC, ");
                sqlbufDetail.append(" T3.ITEM_SEQ,T3.ITEM_CODE, T3.WH_CODE,T.ITEM_QTY,T.ITEM_ID,T.ID, ");
                sqlbufDetail.append(" T.DATA_AUTH||T.DOC_NO|| T2.DOC_TYPE|| T2.DISPATCH_SN ||T3.CONNECT_DOC||T3.ITEM_SEQ||T3.ITEM_CODE||T3.WH_CODE|| T.ITEM_ID KEY ");
                sqlbufDetail.append(" FROM T_WMS_OUTSTOCK_DETAIL T ");
                sqlbufDetail.append(" LEFT JOIN T_WMS_OUTSTOCK_DOC T2 ON T.DOC_NO=T2.DOC_NO ");
                sqlbufDetail.append(" LEFT JOIN T_WMS_OUTSTOCK_ITEM T3 ON T.ITEM_ID=T3.ID WHERE 1=1 ");

                sqlbufDetail.append(sqlbufWhere.toString());
                sqlbufDetail.append(" AND T.DOC_NO=:DOC_NO");//在原来的条件的基础上添加单据查询的条件
                sqlMapWhere.put("DOC_NO", temp.get("DOC_NO"));
                sqlbufDetail.append(" AND T.DATA_AUTH=:DATA_AUTH");
                sqlMapWhere.put("DATA_AUTH", temp.get("DATA_AUTH"));
                sqlbufDetail.append(" AND T.DATA_AUTH=T3.DATA_AUTH");

                List<Map<String, Object>> listDetail = ServiceFacade.getDaoSupport().queryForMapList(sqlbufDetail.toString(), sqlMapWhere);
                //根据key值求和后的数据集合
                Map<String, Map<String, Object>> item = new HashMap<String, Map<String, Object>>();
                Map<String, List<String>> detail = new HashMap<String, List<String>>();//集合下detailId集合

                List<Map<String, Object>> realList = getData(listDetail, item, detail);
                List<Map<String, Object>> listDetailResult = dealData(realList); ////处理结果加res和msg字段
                dealResult(listDetailResult, item, detail, result);
            }

        } else {
            result.put("res", "NG");
            result.put("msg", "没有要回写的数据");
        }

        return result;
    }


    /**
     * @param listData
     * @param item
     * @param detail
     * @return List<Map < String, Object>>
     * @MethodName: getData
     * @Description: 数据整合处理
     * @author wangxiang
     * @date 2022-10-13 06:41:36
     */
    private static List<Map<String, Object>> getData(List<Map<String, Object>> listData, Map<String, Map<String, Object>> item, Map<String, List<String>> detail) {
        Set<String> key_exist = new HashSet<String>(); //key的集合
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();//处理后的集合

        int size = listData.size();
        List<String> list = new ArrayList<String>();

        for (int i = 0; i < size; i++) {
            Map<String, Object> temp = listData.get(i);
            String key = temp.get("KEY").toString();
            boolean isexist = key_exist.add(key);//判断key值是否存在，不存在加入到集合里面

            //第1次添加到集合
            if (isexist) {
                item.put(key, temp); //

                list.add(temp.get("ID").toString());
                detail.put(key, list);
            } else {
                //更新数量，更新detail_ID的集合
                Map<String, Object> itemMap = item.get(key);
                Float ITEM_QTY1 = Float.parseFloat(itemMap.get("ITEM_QTY").toString());
                Float ITEM_QTY2 = Float.parseFloat(temp.get("ITEM_QTY").toString());
                itemMap.put("ITEM_QTY", ITEM_QTY1 + ITEM_QTY2);

                List<String> deailList = detail.get(key);
                deailList.add(temp.get("ID").toString());
            }
        }
        for (Map<String, Object> value : item.values()) {
            result.add(value);
        }
        return result;
    }

    /**
     * @param listDetail 待回写erp的集合
     * @return 返回处理的集合，在原有的集合的里面添加两个字段（res，msg）表示处理回写成功或者失败以及信息
     * @see
     */
    public static List<Map<String, Object>> dealData(List<Map<String, Object>> listDetail) {
        int size = listDetail.size();
        for (int i = 0; i < size; i++) {
            Map<String, Object> temp = listDetail.get(i);
            temp.put("res", "OK");
            temp.put("msg", "处理成功");
        }
        return listDetail;
    }

    /**
     * @param docType
     * @param docNo
     * @param dataAuth
     * @param itemId
     * @param itemSn
     * @return List<Map < String, Object>>
     * @MethodName: getDocNo
     * @Description: 获取未同步工单的集合信息
     * @author wangxiang
     * @date 2022-10-13 05:38:26
     */
    public static List<Map<String, Object>> getDocNo(Map<String, Object> sqlMapWhere, StringBuffer sqlbufWhere, String docType, String docNo, String dataAuth, String itemId, String itemSn) {
        //查询sql
        StringBuffer sqlbuf = new StringBuffer();
        sqlbuf.append(" SELECT T.DOC_NO,T.DATA_AUTH FROM T_WMS_OUTSTOCK_DETAIL T ");
        sqlbuf.append(" LEFT JOIN T_WMS_OUTSTOCK_DOC T2 ON T.DOC_NO=T2.DOC_NO  WHERE 1=1 ");
        //条件sql
        //手动回写 状态为未回写或者回写失败
        if (StrKit.isNotBlank(docNo) || StrKit.isNotBlank(itemId) || StrKit.isNotBlank(itemSn)) {
            if (StrKit.isNotBlank(docNo)) {
                sqlbufWhere.append(" AND T.DOC_NO=:DOC_NO");
                sqlMapWhere.put("DOC_NO", docNo);
            }
            if (StrKit.isNotBlank(itemId)) {
                sqlbufWhere.append(" AND T.ITEM_ID=:ITEM_ID");
                sqlMapWhere.put("ITEM_ID", itemId);
            }
            if (StrKit.isNotBlank(itemSn)) {
                sqlbufWhere.append(" AND T.ITEM_SN=:ITEM_SN");
                sqlMapWhere.put("ITEM_SN", itemSn);
            }
            sqlbufWhere.append(" AND T.ERP_STATUS IN('1','3')");
        } else { // 自动回写
            int ERP_RETRY_TIMES = 0;
            try {
                // 获取参数配置的值(暂时无接口)
                //	                List<Map<String, Object>> listParam = CommonMethod.getParameterInfo("G006",dataAuth);
                //	                if (listParam.size() > 0) {
                //	                    ERP_RETRY_TIMES = Integer.parseInt(listParam.get(0).get("VR_VALUE").toString());
                //	                }
            } catch (Exception e) {
                //    BussLogger.productError(this.getClass(), "获取参数ERP回传失败次数失败" + e);
                //   e.printStackTrace();
            }
            sqlbufWhere.append(" AND (T.ERP_STATUS='1' OR (T.ERP_STATUS='3' AND T.ERP_RETRY_TIMES<=:ERP_RETRY_TIMES))");
            sqlMapWhere.put("ERP_RETRY_TIMES", ERP_RETRY_TIMES);
        }
        //单据类型必填
        if (StrKit.isNotBlank(docType)) {
            sqlbufWhere.append(" AND T2.DOC_TYPE=:DOC_TYPE");
            sqlMapWhere.put("DOC_TYPE", docType);
        } else {
            sqlbufWhere.append(" AND 1<> 1 ");
        }

        sqlbufWhere.append(" AND T.DATA_AUTH=T2.DATA_AUTH");
        sqlbufWhere.append(" AND T2.IS_UPLOAD_ERP='Y'"); //需要同步到ERP

        sqlbuf.append(sqlbufWhere.toString());
        sqlbuf.append("    GROUP BY T.DOC_NO,T.DATA_AUTH");
        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sqlbuf.toString(), sqlMapWhere);
        return list;
    }

    /**
     * 对业务处理的结果进行对应erp回写操作
     *
     * @param listDetailResult
     * @param item
     * @param detail
     */
    private static void dealResult(List<Map<String, Object>> listDetailResult, Map<String, Map<String, Object>> item, Map<String, List<String>> detail, Map<String, String> result) {
    }


    /**
     * @param dataAuth
     * @param docNo
     * @param docType
     * @param lightFlag void
     * @MethodName: updateLightFlag
     * @Description: 修改出库物料信息(亮灯 / 灭灯)
     * @author wangxiang
     * @date 2022-10-17 08:42:41
     */
    public static void updateLightFlag(String dataAuth, String docNo, String docType, String lightFlag) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String sql = " UPDATE T_WMS_OUTSTOCK_DOC SET EDIT_TIME = ? ,EDIT_USER =?, LIGHT_FLAG = ?  WHERE DATA_AUTH=? AND DOC_NO=? AND DOC_TYPE=? ";
        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{new Date(), userPrincipal.getUserId(), lightFlag, dataAuth, docNo, docType});
    }

    /**
     * @param docNum
     * @param dataAuth
     * @return List<Map < String, Object>>
     * @MethodName: getLightInfo
     * @Description:
     * @author wangxiang
     * @date 2022-10-17 08:50:20
     */
    public static List<Map<String, Object>> getLightInfo(String docNo, String dataAuth) {
        String sql = "SELECT T.CMD FROM T_WMS_BACKUP_MAT_CMD T WHERE T.DOC_NUM= ? AND T.DATA_AUTH=?";
        List<Map<String, Object>> cmdList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{docNo, dataAuth});
        return cmdList;
    }


    /**
     * @param DOC_NUM
     * @param dataAuth void
     * @MethodName: ExecuteLightOff
     * @Description: 根据单据号和组织机构获取灭灯命令
     * @author wangxiang
     * @date 2022-10-18 10:14:40
     */
    public static void ExecuteLightOff(String DOC_NUM, String dataAuth) {
        try {
            String sql = "SELECT T.CMD FROM T_WMS_BACKUP_MAT_CMD T WHERE T.DOC_NUM=? AND T.DATA_AUTH=? ";
            List<Map<String, Object>> cmdList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{DOC_NUM, dataAuth});
            String cmd = null;
            if (cmdList != null && cmdList.size() > 0) {
                int num = cmdList.size();
                String offCmd = "";// 灭灯
                for (int i = 0; i < num; i++) {
                    cmd = (String) cmdList.get(i).get("CMD");
                    if (StrKit.isNotBlank(cmd) && !"null".equals(cmd) && cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
                        String[] cmdStr = cmd.split("@@OFF");
                        offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
                    }
                }

                //LedShelfService shel = new LedShelfService();
                //shel.service(offCmd);

            }
        } catch (Exception e) {
            //	log.error("灭灯失败", e);
        }
    }


    /**
     * @param DOC_NUM
     * @param dataAuth void
     * @MethodName: ExecuteLightUp
     * @Description: 根据单据号和组织机构 获取单据亮灯的命令信息
     * @author wangxiang
     * @date 2022-10-18 10:15:51
     */
    public static void ExecuteLightUp(String DOC_NUM, String dataAuth) {
        try {
            String sql = "SELECT T.CMD FROM T_WMS_BACKUP_MAT_CMD T WHERE T.DOC_NUM=? AND T.DATA_AUTH=? ";
            List<Map<String, Object>> cmdList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{DOC_NUM, dataAuth});

            String cmd = null;
            if (cmdList != null && cmdList.size() > 0) {
                int num = cmdList.size();
                String offCmd = "";// 灭灯
                String ligCmd = "";// 亮灯
                String flaCmd = "";// 闪灯
                for (int i = 0; i < num; i++) {
                    cmd = (String) cmdList.get(i).get("CMD");
                    if (StrKit.isNotBlank(cmd) && !"null".equals(cmd)) {
                        if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
                            String[] cmdStr = cmd.split("@@OFF");
                            offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
                        }
                        if (cmd.indexOf("@@LIGHT") != -1) { // 有亮灯指令
                            String[] cmdStr = cmd.split("@@LIGHT");
                            ligCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
                        }
                        if (cmd.indexOf("@@FLASH") != -1) { // 有闪灯指令
                            String[] cmdStr = cmd.split("@@FLASH");
                            flaCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
                        }
                    }
                }
                String lightCmd = offCmd + ligCmd + flaCmd;
                //LedShelfService shel = new LedShelfService();
                // shel.service(lightCmd);
            }
        } catch (Exception e) {
            //log.error("亮灯失败", e);
//			throw new BussException(modelAction.getText("亮灯失败"), e);
        }
    }

    /**
     * @param outStockDocList
     * @param outstockDetailList
     * @param string
     * @return
     * @Description: ERP同步接口公共解析JSON保存(出库相关业务)
     */
    public static Map<String, Object> dealSaveData(List<OutStockDocVo> outStockDocList, String docType) {
        Map<String, Object> resMap = new HashMap<String, Object>();
        List<Object> resList = new ArrayList<Object>();
        //存放校验的放回结果
        List<Object> tResList = new ArrayList<Object>();
        //查询数据库是否已经存在出库文档的
        WmsOutstockDoc WmsOutstockDoc;
        //用来存储出库文档信息的
        WmsOutstockDoc tOutStockDoc = new WmsOutstockDoc();
        int count = 0;
        WmsOutstockItemVo wmsOutstockItemVo = new WmsOutstockItemVo();
        WmsOutstockItem wmsOutstockItem = new WmsOutstockItem();
        try {
            for (int i = 0; i < outStockDocList.size(); i++) {
                count = i + 1;
                try {
                    OutStockDocVo tempOutStockDoc = outStockDocList.get(i);
                    String docNo = tempOutStockDoc.getDocNo();
                    if (!docType.equals(tempOutStockDoc.getDocType())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行数据错误，单据类型错误", "default_module", count));
                        continue;
                    }
                    tResList = BussOutStock.checkInfo(tempOutStockDoc, count);
                    if (!tResList.isEmpty()) {
                        resList.add(tResList);
                        continue;
                    }
                    if (tempOutStockDoc.getIsUrgent() == null || StrKit.isEmpty(tempOutStockDoc.getIsUrgent())) {
                        tempOutStockDoc.setIsUrgent("N");
                    }
                    WmsOutstockDoc = getOutStockDoc(tempOutStockDoc.getDocNo(), tempOutStockDoc.getDataAuth());
                    //出入口单据状态默认为1
                    tempOutStockDoc.setDocStatus("1");
                    String userId = DBUtil.getErpUser(tempOutStockDoc.getDataAuth(), tempOutStockDoc.getDeptId());
                    if (null != WmsOutstockDoc) {
                        tempOutStockDoc.setId(WmsOutstockDoc.getId());
                        tempOutStockDoc.setDocSource("2");
                        tempOutStockDoc.setEditTime(DateKit.currentTime());
                        tempOutStockDoc.setEditUser(userId);
                        BeanUtils.copyProperties(tempOutStockDoc, tOutStockDoc);
                        ServiceFacade.getDaoSupport().update(tOutStockDoc);
                        List<WmsOutstockItem> delOutItems = BussOutStock.getDelItems(docNo);
                        ServiceFacade.getDaoSupport().delete(delOutItems.toArray());
                    } else {
                        //同步销售发货
                        if ("DJ12".equals(tempOutStockDoc.getDocType())) {
                            tempOutStockDoc.setCustId(BussOutStock.getCustId(tempOutStockDoc.getCustCode()));
                        }
                        //同步采购退料信息
                        if ("DJ13".equals(tempOutStockDoc.getDocType())) {
                            tempOutStockDoc.setSupplierId(BussOutStock.getSupplierId(tempOutStockDoc.getSupplierCode()));
                        }
                        tempOutStockDoc.setId(IdKit.simpleUUID());
                        tempOutStockDoc.setDocSource("2");
                        tempOutStockDoc.setCreateUser(userId);
                        tempOutStockDoc.setCreateTime(DateKit.currentTime());
                        BeanUtils.copyProperties(tempOutStockDoc, tOutStockDoc);
                        ServiceFacade.getDaoSupport().insert(tOutStockDoc);
                    }

                    for (int j = 0; j < outStockDocList.get(i).getOutStockItems().size(); j++) {
                        wmsOutstockItemVo = outStockDocList.get(i).getOutStockItems().get(j);
                        wmsOutstockItemVo.setId(IdKit.fastUUID());
                        wmsOutstockItemVo.setDocNo(docNo);
                        wmsOutstockItemVo.setOutstockDocId(tempOutStockDoc.getId());

                        wmsOutstockItemVo.setItemCodeId(
                                BussOutStock.getItemId(wmsOutstockItemVo.getItemCode(), tempOutStockDoc.getDataAuth()));
                        wmsOutstockItemVo.setDataAuth(tempOutStockDoc.getDataAuth());
                        if ("DJ13".equals(tempOutStockDoc.getDocType())) {
                            //同步采购退料信息
                            PurchaseOrderDetail purchaseOrderDetail = BussOutStock.getPoDetail(wmsOutstockItemVo.getConnectDoc(), tempOutStockDoc.getSupplierId());
                            wmsOutstockItemVo.setItemCodeId(purchaseOrderDetail.getItemCodeId());
                            wmsOutstockItemVo.setItemSeq(purchaseOrderDetail.getItemSeq());
                        } else {
                            wmsOutstockItemVo.setItemCodeId(BussOutStock.getItemId(wmsOutstockItemVo.getItemCode(),
                                    tempOutStockDoc.getDataAuth()));
                        }
                        if (tempOutStockDoc.getEditUser() == null) {
                            wmsOutstockItemVo.setCreateUser(tempOutStockDoc.getCreateUser());
                        } else {
                            wmsOutstockItemVo.setCreateUser(tempOutStockDoc.getEditUser());
                        }
                        wmsOutstockItem.setWhId(BussOutStock.getWhId(wmsOutstockItemVo.getAreaSn()));
                        wmsOutstockItem.setCreateTime(DateKit.currentTime());
                        BeanUtils.copyProperties(wmsOutstockItemVo, wmsOutstockItem);
                        ServiceFacade.getDaoSupport().insert(wmsOutstockItem);
                    }
                    resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行数据添加成功", "default_module", count));
                } catch (Exception e) {
                    BussLogger.productError(BussOutStock.class, e.toString());
                    BussLogger.productError(BussOutStock.class, BussLogger.getStackMsg(e));
                    resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行数据更新失败", "default_module", count));
                }
            }
            resMap.put("type", "1");
            resMap.put("msg", resList);
        } catch (Exception e) {
            // TODO: handle exception
            resMap.put("type", "2");
            resMap.put("msg", ServiceFacade.getMessageSource().getProText("FALSE: 更新失败", "default_module"));
        }
        return resMap;
    }

    private static String getWhId(String areaSn) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_WMS_AREA  WHERE AREA_SN = ? AND AREA_TYPE = \'1\' ";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{areaSn}, String.class);
    }

    private static String getCustId(String custCode) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_CO_CUSTOMER WHERE CUST_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{custCode}, String.class);
    }

    private static String getSupplierId(String supplierCode) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_CO_SUPPLIER WHERE SUPPLIER_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{supplierCode}, String.class);
    }

    /**
     * @param @param  docNo
     * @param @return 参数
     * @return List<ReceiveItem>    返回类型
     * @Description: 获得需要删除的物料id
     * @author chs
     * @date 2022年11月28日
     */
    private static List<WmsOutstockItem> getDelItems(String docNo) {
        // TODO Auto-generated method stub
        String sql = "SELECT * FROM T_WMS_OUTSTOCK_ITEM WHERE DOC_NO = ?";
        List<WmsOutstockItem> delItems = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{docNo}, WmsOutstockItem.class);
        return delItems;
    }

    /**
     * @param tempOutStockDoc
     * @param count
     * @return
     * @Description: 校验出库单参数
     * @author chs
     */
    private static List<Object> checkInfo(OutStockDocVo tempOutStockDoc, int count) {
        // TODO Auto-generated method stub
        List<Object> resList = new ArrayList<Object>();
        if (StrKit.isBlank(tempOutStockDoc.getDataAuth())) {
            resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空", "default_module", count));
            return resList;
        }
        if (StrKit.isBlank(tempOutStockDoc.getDocNo())) {
            resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行单号为空", "default_module", count));
            return resList;
        }
        //同步其他出库
        if ("DJ14".equals(tempOutStockDoc.getDocType())) {
            if (tempOutStockDoc.getPlanOutstockDate() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划出库时间为", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getOutStockItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择物料信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempOutStockDoc.getOutStockItems().size(); i++) {
                    WmsOutstockItem WmsOutstockItem = tempOutStockDoc.getOutStockItems().get(i);
                    if (WmsOutstockItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussOutStock.getItemId(WmsOutstockItem.getItemCode(), tempOutStockDoc.getDataAuth()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((WmsOutstockItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(WmsOutstockItem.getWhId())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //同步生产领料信息
        if ("DJ11".equals(tempOutStockDoc.getDocType())) {
            if (tempOutStockDoc.getPlanOutstockDate() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划出库时间为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getPickDocType() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行备料类型为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getPickDocAttr() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行领料单属性为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getOutStockItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择物料信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempOutStockDoc.getOutStockItems().size(); i++) {
                    WmsOutstockItem WmsOutstockItem = tempOutStockDoc.getOutStockItems().get(i);
                    if (WmsOutstockItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }

                    if (BussOutStock.getItemId(WmsOutstockItem.getItemCode(), tempOutStockDoc.getDataAuth()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((WmsOutstockItem.getItemSeq() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在项次为空", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getPlanQty() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //同步采购退料信息
        if ("DJ13".equals(tempOutStockDoc.getDocType())) {
            if (tempOutStockDoc.getPlanOutstockDate() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划退料时间为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getSupplierId() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行供应商为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getOutStockItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择物料信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempOutStockDoc.getOutStockItems().size(); i++) {
                    WmsOutstockItem WmsOutstockItem = tempOutStockDoc.getOutStockItems().get(i);
                    if (WmsOutstockItem.getConnectDoc() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行采购单号为空", "default_module", count));
                        return resList;
                    }
                    PurchaseOrderDetail t = BussOutStock.getPoDetail(WmsOutstockItem.getConnectDoc(), tempOutStockDoc.getSupplierId());
                    if (BussOutStock.getPoDetail(WmsOutstockItem.getConnectDoc(), tempOutStockDoc.getSupplierId()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行采购单号不存在", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getPlanQty() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getWhId() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //同步返工出库信息
        if ("DJ10".equals(tempOutStockDoc.getDocType())) {
            if (tempOutStockDoc.getOutStockItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择产品信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempOutStockDoc.getOutStockItems().size(); i++) {
                    WmsOutstockItem WmsOutstockItem = tempOutStockDoc.getOutStockItems().get(i);
                    if (WmsOutstockItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在产品料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussOutStock.getTCoBom(WmsOutstockItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在产品料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((WmsOutstockItem.getConnectDoc() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在工单号为", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getPlanQty() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getWhId() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //同步销售发货
        if ("DJ12".equals(tempOutStockDoc.getDocType())) {
            if (tempOutStockDoc.getPlanOutstockDate() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划出库时间为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getCustId() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行客户为空", "default_module", count));
                return resList;
            }
            if (tempOutStockDoc.getOutStockItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择产品信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempOutStockDoc.getOutStockItems().size(); i++) {
                    WmsOutstockItem WmsOutstockItem = tempOutStockDoc.getOutStockItems().get(i);
                    if (WmsOutstockItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussOutStock.getTCoBom(WmsOutstockItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((WmsOutstockItem.getItemSeq() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在项次为空", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getPlanQty() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getWhId() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                    if (WmsOutstockItem.getConnectDoc() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在单号为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }

        return resList;
    }


    /**
     * @param itemCode
     * @return
     * @Description: 判断物料料号是否存在产品bom中
     * @author chs
     */
    private static String getTCoBom(String itemCode) {
        // TODO Auto-generated method stub
        String sql = "select T.Id from T_CO_BOM T LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID WHERE ITEM_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{itemCode}, String.class);
    }


    /**
     * @param itemCode
     * @param supplierId
     * @return
     * @Description: 判断该供应商的物料料号是否存在T_WMS_PO_DETAIL中
     * @author chs
     */
    private static PurchaseOrderDetail getPoDetail(String connectDoc, String supplierId) {
        // TODO Auto-generated method stub
        String sql = "SELECT T.ID，T.ITEM_SEQ,T.ITEM_CODE_ID FROM T_WMS_PO_DETAIL T LEFT JOIN T_WMS_PO_INFO T2 ON  T.PO_id = T2.id  AND T.DATA_AUTH = T2.DATA_AUTH WHERE T2.PO_DOC = ? AND T2.SUPPLIER_ID = ?";
        return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{connectDoc, supplierId}, PurchaseOrderDetail.class);
    }

    /**
     * @param itemCode
     * @return
     * @Description: 获得物料id
     * @author chs
     */
    private static String getItemId(String itemCode, String dataAuth) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_CO_ITEM WHERE ITEM_CODE = ? AND DATA_AUTH = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{itemCode, dataAuth}, String.class);
    }

    /**
     * @param doc void
     * @MethodName: saveOtherOutStock
     * @Description: 保存出库单
     * @author wangxiang
     * @date 2022-11-11 15:29:38
     */
    public static void saveOtherOutStock(WmsOutstockDoc doc) {
        ServiceFacade.getDaoSupport().insert(doc);
    }

    /**
     * @param WmsOutstockItem 出库单物料实体
     * @return void
     * @Description: 保存其它出库物料信息
     * @Author: zf
     * @ChangeLog: 2020-3-16 zf 创建方法
     */
    public static void saveOtherOutStockItem(WmsOutstockItem item) {
        ServiceFacade.getDaoSupport().insert(item);
    }

    /**
     * @param OutstockDetail 出库明细实体
     * @return void
     * @Description: 保存出库明细
     * @Author: wzy
     * @ChangeLog: 2020-9-1 wzy 创建方法
     */
    public static void saveDetailItem(WmsOutstockDetail outstockDetail) {
        ServiceFacade.getDaoSupport().insert(outstockDetail);
    }

    public void checkItemSeq(List<? extends InsertFormDomain> children) {
        Map<BigDecimal, List<String>> dictMap = new HashMap<BigDecimal, List<String>>();
        for (InsertFormDomain insertFormDomain : children) {
            BaseDomain domain = insertFormDomain.getDomain();
            if (domain instanceof WmsOutstockItem) {
                WmsOutstockItem outstockItem = (WmsOutstockItem) domain;
                BigDecimal itemSeq = outstockItem.getItemSeq();
                String itemCodeId = outstockItem.getItemCodeId();
                // 存在对应项次
                if (dictMap.containsKey(itemSeq)) {
                    List<String> list = dictMap.get(itemSeq);
                    // 对应项次中存在对应料号
                    if (list.contains(itemCodeId)) {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("存在相同项次的物料料号", "default_module"));
                    } else {
                        list.add(itemCodeId);
                    }
                } else {
                    List<String> itemCodeList = new ArrayList<String>();
                    itemCodeList.add(itemCodeId);
                    dictMap.put(itemSeq, itemCodeList);
                }
            }
        }
    }

    public void checkUpdateItemSeq(List<? extends UpdateFormDomain> children, String docNo) {
        Map<BigDecimal, List<String>> dictMap = new HashMap<BigDecimal, List<String>>();
        for (UpdateFormDomain updateFormDomain : children) {
            BaseDomain domain = updateFormDomain.getDomain();

            if (domain instanceof WmsOutstockItem && !StrKit.equals(updateFormDomain.getSysAction(), "delete")) {
                WmsOutstockItem outstockItem = (WmsOutstockItem) domain;
                outstockItem.setDocNo(docNo);
                BigDecimal itemSeq = outstockItem.getItemSeq();
                String itemCodeId = outstockItem.getItemCodeId();
                if (dictMap.containsKey(itemSeq)) { // 存在对应项次
                    List<String> list = dictMap.get(itemSeq);
                    if (list.contains(itemCodeId)) { // 对应项次中存在对应料号
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText("存在相同项次的物料料号", "default_module"));
                    } else { // 不存在料号向列表中添加该料号
                        list.add(itemCodeId);
                    }
                } else { // 新增对应项次的map
                    List<String> itemCodeList = new ArrayList<String>();
                    itemCodeList.add(itemCodeId);
                    dictMap.put(itemSeq, itemCodeList);
                }
            }
        }
    }

    /**
     * @param id
     * @return List<Map < String, Object>>
     * @MethodName: queryPoDetailByOutId
     * @Description: 采购退料获取采购单相关数据(交接数 、 计划数)
     * @author wangxiang
     * @date 2022-12-27 15:21:11
     */
    public static List<Map<String, Object>> queryPoDetailByOutId(String id) {
        StringBuffer sb = new StringBuffer();
        sb.append(" SELECT T.ID,T.ITEM_SEQ,T.ITEM_CODE_ID,T1.ITEM_NAME,T1.ITEM_SPEC,T.CONNECT_DOC,T.WH_ID,T4.AREA_NAME,T.HANDOVER_QTY,T.PLAN_QTY,T3.PLAN_NUM ,T3.RECEIVE_NUM  ");
        sb.append(" FROM T_WMS_OUTSTOCK_ITEM T  ");
        sb.append(" LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID ");
        sb.append(" LEFT JOIN T_WMS_PO_INFO T2 ON T.CONNECT_DOC = T2.PO_DOC AND T.DATA_AUTH = T2.DATA_AUTH ");
        sb.append(" LEFT JOIN T_WMS_PO_DETAIL T3 ON T2.ID = T3.PO_ID AND T.ITEM_CODE_ID = T3.ITEM_CODE_ID AND T.ITEM_SEQ = T3.ITEM_SEQ ");
        sb.append(" LEFT JOIN T_WMS_AREA T4 ON T.WH_ID = T4.ID  ");
        sb.append(" WHERE T.OUTSTOCK_DOC_ID= ? ");
        sb.append(" ORDER BY T.ITEM_CODE_ID ,ITEM_SEQ  ");
        return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[]{id});
    }

    /**
     * @param connectDoc
     * @param dataAuth
     * @return PmProjectBase
     * @MethodName: queryPojectByNo
     * @Description: 工单获取
     * @author wangxiang
     * @date 2023-01-13 17:11:09
     */
    public static PmProjectBase queryPojectByNo(String connectDoc, String dataAuth) {

        PmProjectBase base = ServiceFacade.getDaoSupport().queryForBean(" SELECT * FROM T_PM_PROJECT_BASE  WHERE PROJECT_NO = ? AND DATA_AUTH =?", new Object[]{connectDoc, dataAuth}, PmProjectBase.class);

        return base;
    }

    public static void saveSupplierReturnItem(WmsOutstockItem outStockItem) {
        ServiceFacade.getDaoSupport().insert(outStockItem);
    }

    public static void saveoutstockDetail(WmsOutstockDetail outstockDetail) {
        ServiceFacade.getDaoSupport().insert(outstockDetail);
    }

    public static String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
                               String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang) {
        log.info("jc:whCode:{}", whCode);
        log.info("jc:storageSn:{}", storageSn);
        // TODO Auto-generated method stub

        Map<String, Object> inArgIndexValueMap = new HashMap<String, Object>();
        inArgIndexValueMap.put("M_DATA_AUTH", dataAuth);
        inArgIndexValueMap.put("M_DOC_NO", docNo);
        inArgIndexValueMap.put("M_WH_ID", whCode);
        inArgIndexValueMap.put("M_STORAGE_ID", storageSn);
        inArgIndexValueMap.put("M_SN", sn);
        inArgIndexValueMap.put("M_ITEM_CODE", itemCode);
        inArgIndexValueMap.put("M_ITEM_CODE_ID", itemCodeId);
        inArgIndexValueMap.put("M_LOT", lot);
        inArgIndexValueMap.put("M_CUSTOMER", customer);
        inArgIndexValueMap.put("M_MARK", mark);
        inArgIndexValueMap.put("M_EMP", loginName);
        inArgIndexValueMap.put("M_LANG", mLang);
        Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_W_STOCK_LIGHT",
                inArgIndexValueMap);
        return StrKit.toString(result.get("RES"));
    }

    public static List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
        // TODO Auto-generated method stub
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
        qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
        return daoSupport.queryForBeanList(qWrapper);
    }

    public static CoItem getCoItem(String itemId) {
        // TODO Auto-generated method stub
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        IWrapper<CoItem> qWrapper = WrapperBuilder.create(CoItem.class);
        qWrapper.eq(CoItem::getId, itemId);
        return daoSupport.queryForBean(qWrapper);
    }

    /**
     * 获取单据类型配置的接口
     *
     * @param docType
     * @param dataAuth
     * @return
     */
    public static WmsDocType getWmsDocTypeInfo(String docType, String dataAuth) {
        IWrapper<WmsDocType> wrapper = WrapperBuilder.create(WmsDocType.class);
        wrapper.eq(WmsDocType::getTypeSn, docType).eq(WmsDocType::getDataAuth, dataAuth);
        WmsDocType wmsDocType = ServiceFacade.getDaoSupport().queryForBean(wrapper);
        return wmsDocType;

    }

    /**
     * 判断该工单号是否存在
     *
     * @param projectNo
     * @param dataAuth
     * @return
     */
    public static int isExistProjectNo(String projectNo, String dataAuth) {
        IWrapper<PmProjectBase> wrapper = WrapperBuilder.create(PmProjectBase.class);
        wrapper.eq(PmProjectBase::getProjectNo, projectNo).eq(PmProjectBase::getDataAuth, dataAuth);
        int count = (int) ServiceFacade.getDaoSupport().count(wrapper);
        return count;

    }

    /**
     * 通过工单号查询工单信息
     *
     * @param projectNo
     * @param dataAuth
     * @return
     */
    public static PmProjectBase getPmProjectBaseInfo(String projectNo, String dataAuth) {
        IWrapper<PmProjectBase> wrapper = WrapperBuilder.create(PmProjectBase.class);
        wrapper.eq(PmProjectBase::getProjectNo, projectNo).eq(PmProjectBase::getDataAuth, dataAuth);
        PmProjectBase pmProjectBase = ServiceFacade.getDaoSupport().queryForBean(wrapper);
        return pmProjectBase;
    }

    /**
     * 获取单据类型配置的ERP开关状态
     *
     * @param typeSn
     * @param dataAuth
     * @return
     */
    public static String getIsUploadErp(String typeSn, String dataAuth) {
        String sql = "SELECT COUNT(1) FROM T_WMS_DOC_TYPE\n" +
                "WHERE TYPE_SN = ?\n" +
                "AND DATA_AUTH = ?\n" +
                "AND IS_UPLOAD_ERP = 'Y'";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        int count = Optional.ofNullable(daoSupport.queryForInt(sql, new Object[]{typeSn, dataAuth})).orElse(NumberUtils.INTEGER_ZERO);
        return count > 0 ? "Y" : "N";  
    }
}

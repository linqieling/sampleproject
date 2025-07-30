package com.more.mes.base.wms.receive;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.receive.vo.ReceiveDocVo;
import com.more.mes.base.wms.receive.vo.WmsReceiveItemVo;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.db.EnumDbType;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.*;


/**
 * @author wangxiang
 * @ClassName: BussReceive
 * @Description: 入库数据操作类
 * @date 2022-09-06 04:04:36
 */
public class BussReceive {

    private static final Logger LOGGER = LoggerFactory.getLogger(BussReceive.class);

    /**
     * @param id
     * @return WmsReceiveDoc
     * @MethodName: getWmsReceiveDocById
     * @Description: 根据主键id 获取入库单
     * @author wangxiang
     * @date 2022-09-16 02:58:16
     */
    public static WmsReceiveDoc getWmsReceiveDocById(String id) {
        WmsReceiveDoc doc = ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_RECEIVE_DOC WHERE ID =? ", new Object[]{id}, WmsReceiveDoc.class);
        return doc;
    }


    /**
     * @param docId
     * @return List<ReceiveItem>
     * @MethodName: getWmsReceiveItemListByDocId
     * @Description: 根据入库单ID, 获取物料列表
     * @author wangxiang
     * @date 2022-09-16 03:05:43
     */
    public static List<WmsReceiveItem> getWmsReceiveItemListByDocId(String docId) {

        List<WmsReceiveItem> list = ServiceFacade.getDaoSupport().queryForBeanList(
                " SELECT * FROM  T_WMS_RECEIVE_ITEM WHERE RECEIVE_DOC_ID = ?", new Object[]{docId},
                WmsReceiveItem.class);

        return list;
    }

    public static List<WmsReceiveItem> getWmsReceiveItemListByDocIdList(List<String> docIdList) {
        IWrapper<WmsReceiveItem> wrapper = WrapperBuilder.create(WmsReceiveItem.class).in(WmsReceiveItem::getReceiveDocId, docIdList);
        return ServiceFacade.getDaoSupport().queryForBeanList(wrapper);
    }


    /**
     * @param itemId
     * @return List<WmsReceiveDetail>
     * @MethodName: getWmsReceiveDetalListByItemIdS
     * @Description: 根据物料列表Id, 获取物料SN列表
     * @author wangxiang
     * @date 2022-09-16 03:09:50
     */
    public static List<WmsReceiveDetail> getWmsReceiveDetalListByItemIdS(String itemId) {

        List<WmsReceiveDetail> list = ServiceFacade.getDaoSupport().queryForBeanList(" SELECT * FROM  T_WMS_RECEIVE_DETAl WHERE ITEM_ID = ?", new Object[]{itemId}, WmsReceiveDetail.class);

        return list;
    }

    /**
     * @param doc             void
     * @param receiveItemList
     * @MethodName: addReceiveDoc
     * @Description: 添加入库单
     * @author wangxiang
     * @date 2022-09-06 04:06:08
     */
    public static void addReceiveDoc(WmsReceiveDoc doc, List<WmsReceiveItem> receiveItemList) {
        ServiceFacade.getDaoSupport().insert(doc);
        ServiceFacade.getDaoSupport().insert(receiveItemList.toArray());
    }


    /**
     * @param poId
     * @return List<WmsReceiveItemVo>
     * @MethodName: loadItemByPoId
     * @Description: 根据采购单Id, 加载可以添加的采购入库单 物料清单
     * @author wangxiang
     * @date 2022-09-08 10:37:40
     */
    public static List<WmsReceiveItemVo> loadItemByPoId(String poId) {

        StringBuffer sb = new StringBuffer();
        sb.append(" SELECT T1.ITEM_SEQ,T1.T_CO_ITEM_ID CO_ITEM_ID,T1.PLAN_NUM plan_Qty,T1.WMS_AREA_ID, ");
        sb.append(" T2.ITEM_CODE,T2.ITEM_SPEC,T3.AREA_SN WH_CODE,T4.PO_DOC ");
        sb.append(" FROM T_WMS_PO_DETAIL  T1 ");
        sb.append(" LEFT JOIN T_CO_ITEM T2 ON T1.T_CO_ITEM_ID = T2.ID  ");
        sb.append(" LEFT JOIN T_WMS_AREA T3 ON T1.WMS_AREA_ID = T3.ID ");
        sb.append(" LEFT JOIN T_WMS_PO_INFO T4 ON T1.PO_ID = T4.ID ");
        sb.append(" WHERE T1.PO_ID= ? ");

        return ServiceFacade.getDaoSupport().queryForBeanList(sb.toString(), new Object[]{poId}, WmsReceiveItemVo.class);
    }


    /**
     * @param id
     * @return boolean
     * @MethodName: isMeetDelCondition
     * @Description: 入库单是否满足删除条件
     * @author wangxiang
     * @date 2022-09-16 10:37:51
     */
    public static boolean isMeetDelOrCloseCondition(String id) {

        WmsReceiveDoc doc = ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_RECEIVE_DOC WHERE ID =? ", new Object[]{id}, WmsReceiveDoc.class);
        //状态满足开立状态
        if ("1".equals(doc.getDocStatus())) {
            return true;
        }
        return false;
    }

    /**
     * @param id
     * @return boolean
     * @MethodName: isMeetEditCondition
     * @Description: 入库单是否满足修改条件
     * @author wangxiang
     * @date 2022-10-12 03:19:07
     */
    public static boolean isMeetEditCondition(String id) {

        WmsReceiveDoc doc = ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_RECEIVE_DOC WHERE ID =? ", new Object[]{id}, WmsReceiveDoc.class);
        //状态满足开立状态
        if ("1".equals(doc.getDocStatus())) {
            return true;
        }
        return false;
    }


    /**
     * @param id
     * @return int
     * @MethodName: closeReceiveDocById
     * @Description: 关结入库单
     * @author wangxiang
     * @date 2022-09-16 11:01:11
     */
    public static int closeReceiveDocById(String id) {
        //权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        WmsReceiveDoc doc = ServiceFacade.getDaoSupport().find(id, WmsReceiveDoc.class);
        doc.setCloseEmp(userPrincipal.getUserId());
        doc.setCloseTime(new Date());
        //关结状态
        doc.setDocStatus("3");
        ServiceFacade.getDaoSupport().update(doc);
        return 1;
    }


    /**
     * @param id
     * @return boolean
     * @MethodName: receiveisHandover
     * @Description: 入库单是否完成交接
     * @author wangxiang
     * @date 2022-09-19 04:39:51
     */
    public static boolean receiveisHandover(String id) {
        //获取总物料SN数量
        //StringBuffer sb1 = "SELECT COUNT(1) AS NUM  FROM T_WMS_RECEIVE_DETAIL T WHERE  EXISTS (SELECT * FROM  T_WMS_RECEIVE_ITEM T1 WHERE T.ITEM_ID = T1.ID  AND T1.RECEIVE_DOC_ID ='?' )" ;
        StringBuffer sb1 = new StringBuffer(" SELECT COUNT(1) AS NUM  FROM T_WMS_RECEIVE_DETAIL T  ");
        sb1.append("  WHERE  EXISTS (SELECT * FROM  T_WMS_RECEIVE_ITEM T1 WHERE T.ITEM_ID = T1.ID  AND T1.RECEIVE_DOC_ID = ? ) ");

        //获取已交接物料SN数量
        StringBuffer sb2 = new StringBuffer(" SELECT COUNT(1) AS NUM  FROM T_WMS_RECEIVE_DETAIL T  ");
        sb2.append("  WHERE  EXISTS (SELECT * FROM  T_WMS_RECEIVE_ITEM T1 WHERE T.ITEM_ID = T1.ID  AND T1.RECEIVE_DOC_ID = ? ) ");
        sb2.append("  AND HANDOVER_TIME IS NOT NULL AND HANDOVER_EMP IS NOT NULL ");
        //总数
        int n = ServiceFacade.getDaoSupport().queryForInt(sb1.toString(), id);
        //已交接数
        int m = ServiceFacade.getDaoSupport().queryForInt(sb2.toString(), id);
        //当已交接数量为0，或者与物料总数相等时
//		if( m==0 || (m!=0 && m==n)) {
        if (m == n) {
            return true;
        }

        return false;
    }

    /**
     * 判断所有物料的交接数量都达到计划数量
     *
     * @param id 身份证件
     * @return boolean
     * @author ztf
     * @date 2024/04/15
     */
    public static boolean allReceiveisHandover(String id) {
        String sql = "SELECT CASE WHEN MIN(IS_HANDOVER) > 0 THEN 1 ELSE 0 END AS ALL_IS_HANDOVER\n" +
                "FROM (SELECT CASE WHEN COALESCE(HANDOVER_QTY, 0) >= COALESCE(PLAN_QTY, 0) THEN 1 ELSE 0 END AS IS_HANDOVER\n" +
                "      FROM T_WMS_RECEIVE_ITEM T1\n" +
                "      WHERE T1.RECEIVE_DOC_ID = ? ) T ";
        int allIsHandover = ServiceFacade.getDaoSupport().queryForInt(sql, id);
        if (1 == allIsHandover) {
            return true;
        }

        return false;
    }


    /**
     * @param docNo
     * @param dataAuth
     * @return boolean
     * @MethodName: getDocIsInspectDispatch
     * @Description: 根据收发类型获取检验标志(是否检验)
     * @author wangxiang
     * @date 2022-09-19 05:23:11
     */
    public static boolean getDocIsInspectDispatch(String docNo, String dataAuth) {
        StringBuffer sb = new StringBuffer();
        sb.append(" SELECT T.IS_INSPECTION FROM T_WMS_DOC_DISPATCH_TYPE T ");
        sb.append(" LEFT JOIN T_WMS_RECEIVE_DOC T3 ON T.DISPATCH_SN = T3.DISPATCH_SN ");
        sb.append(" AND T.DOC_TYPE_SN = T3.DOC_TYPE ");
        sb.append(" AND T.DATA_AUTH = T3.DATA_AUTH ");
        sb.append(" WHERE T3.DOC_NO = ?  ");
        sb.append(" AND T.DATA_AUTH = ? ");

        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sb.append(" LIMIT 1");
        } else {
            sb.append(" AND ROWNUM = 1 ");
        }
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sb.toString(), docNo, dataAuth);
        if (null != map && null != map.get("IS_INSPECTION") && "Y".equals(map.get("IS_INSPECTION").toString())) {
            return true;
        }
        return false;
    }


    /**
     * @param docNo
     * @param dataAuth
     * @return boolean
     * @MethodName: getDocIsInspect
     * @Description: 根据单据类型获取检验标志(是否检验)
     * @author wangxiang
     * @date 2022-09-19 05:39:57
     */
    public static boolean getDocIsInspect(String docNo, String dataAuth) {
        StringBuffer sb = new StringBuffer();
        sb.append(" SELECT T.IS_INSPECTION  FROM T_WMS_DOC_TYPE T");
        sb.append(" LEFT JOIN T_WMS_RECEIVE_DOC T3 ON T.TYPE_SN = T3.DOC_TYPE ");
        sb.append(" AND T.DATA_AUTH = T3.DATA_AUTH ");
        sb.append(" WHERE T3.DOC_NO = ?  ");
        sb.append(" AND T.DATA_AUTH = ? ");

        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            sb.append(" LIMIT 1");
        } else {
            sb.append(" AND ROWNUM = 1 ");
        }
        Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sb.toString(), docNo, dataAuth);
        if (map != null && "Y".equals(map.get("IS_INSPECTION").toString())) {
            return true;
        }
        return false;
    }


    /**
     * @param docNo
     * @param dataAuth
     * @return int
     * @MethodName: checkIsInspectFinish
     * @Description: 校验物料是否检验完成
     * @author wangxiang
     * @date 2022-09-19 05:48:50
     */
    public static int checkIsInspectFinish(String docNo, String dataAuth) {
        StringBuffer sb = new StringBuffer();
        sb.append("  SELECT  COUNT(1)   FROM T_WMS_RECEIVE_DETAIL T1    ");
        sb.append("  LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T1.ITEM_ID = T2.ID   ");
        sb.append("  LEFT JOIN T_WMS_RECEIVE_DOC T4  ON T2.RECEIVE_DOC_ID = T4.ID  ");
        sb.append("  WHERE T4.DOC_NO = ?   ");
        sb.append("  AND T4.DATA_AUTH = ?  ");
        sb.append("  AND EXISTS (SELECT A.ID FROM T_QM_INSPECT_PARENT_INFO A  ");
        sb.append("				 LEFT JOIN T_QM_INSPECT_INFO B ON A.DOC_ID = B.ID    ");
        sb.append("				 WHERE A.ITEM_SN = T1.ITEM_SN ");
        sb.append("				 AND B.CONNECT_DOC = T4.DOC_NO ");
        sb.append("				 AND A.DATA_AUTH = T4.DATA_AUTH ");
        sb.append("				 AND B.STATUS != '8' ");
        sb.append("				 AND (A.HANDLE = '2' OR A.HANDLE IS NULL))     ");
        sb.append("	 AND NOT EXISTS (   ");
        sb.append("				 SELECT A.ID  FROM T_QM_EXEMPTION_INFO A  ");
        sb.append("				 WHERE A.ITEM_CODE_ID = T2.ITEM_CODE_ID  ");
        sb.append("				 AND A.IS_CANCEL = '0'   ");
        sb.append("				 AND A.BEGIN_TIME <= T1.HANDOVER_TIME  ");
        sb.append("				 AND A.END_TIME > T1.HANDOVER_TIME   ");
        sb.append("				 AND (A.SUPPLIER_ID IS NULL OR A.SUPPLIER_ID = T4.SUPPLIER_ID))  ");

        return ServiceFacade.getDaoSupport().queryForInt(sb.toString(), docNo, dataAuth);
    }


    /**
     * @param id       入库单id
     * @param dataAuth void
     * @MethodName: closePoReceive
     * @Description: 关结采购入库单
     * @author wangxiang
     * @date 2022-10-18 02:33:50
     */
    public static void closePoReceive(String id, String dataAuth) {
        //用户
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
            //修改入库单状态
            String sql = " UPDATE T_WMS_RECEIVE_DOC SET  DOC_STATUS='3',CLOSE_TIME=now() ,CLOSE_EMP=?  WHERE ID=? AND DATA_AUTH=? ";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{userPrincipal.getUserId(), id, dataAuth});
            //修改物料状态
            String sql1 = " UPDATE T_WMS_RECEIVE_ITEM SET  STATUS='3'  WHERE RECEIVE_DOC_ID=? AND DATA_AUTH=? ";
            ServiceFacade.getDaoSupport().executeSQL(sql1, new Object[]{id, dataAuth});
        } else {
            //修改入库单状态
            String sql = " UPDATE T_WMS_RECEIVE_DOC SET  DOC_STATUS='3',CLOSE_TIME=SYSDATE ,CLOSE_EMP=?  WHERE ID=? AND DATA_AUTH=? ";
            ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{userPrincipal.getUserId(), id, dataAuth});
            //修改物料状态
            String sql1 = " UPDATE T_WMS_RECEIVE_ITEM SET  STATUS='3'  WHERE RECEIVE_DOC_ID=? AND DATA_AUTH=? ";
            ServiceFacade.getDaoSupport().executeSQL(sql1, new Object[]{id, dataAuth});
        }


    }

    /**
     * @param DocNo    单号
     * @param dataAuth 组织结构
     * @return List 获取数据
     * @Description:获取总物料SN数量
     * @Author: yuqian
     * @ChangeLog: 2022-11-04 yuqian 创建方法
     */
    public static int getItemSnCount(String itemId, String dataAuth) {
        // 获取单据信息
        String querySql = "SELECT  count(1) FROM T_WMS_RECEIVE_DETAIL  WHERE ITEM_ID =?  AND DATA_AUTH=?  ";
        return ServiceFacade.getDaoSupport().queryForInt(querySql, new Object[]{itemId, dataAuth});

    }

    /**
     * @param DocNo    单号
     * @param dataAuth 组织结构
     * @return List 获取数据
     * @Description: 获取已交接物料sn数量
     * @Author: yuqian
     * @ChangeLog: 2022-11-04 yuqian 创建方法
     */
    public static int getIsHandOver(String itemId, String dataAuth) {
        // 获取单据信息
        String querySql = "SELECT  count(1) FROM T_WMS_RECEIVE_DETAIL  WHERE ITEM_ID =?  AND DATA_AUTH=?  AND HANDOVER_TIME IS NOT NULL AND HANDOVER_EMP IS NOT NULL ";
        return ServiceFacade.getDaoSupport().queryForInt(querySql, new Object[]{itemId, dataAuth});

    }


    /**
     * @param receiveDocVoList
     * @return
     * @Description: ERP同步接口公共解析JSON保存(入库相关业务)
     */
    public static Map<String, Object> dealSaveData(List<ReceiveDocVo> receiveDocVoList, String docType) {
        Map<String, Object> resMap = new HashMap<String, Object>(6);
        List<Object> resList = new ArrayList<Object>();
        //存放校验的放回结果
        List<Object> tResList = new ArrayList<Object>();
        //查询数据库是否已经存在入库文档的
        WmsReceiveDoc wmsReceiveDoc;
        //用来存储入库文档信息的
        WmsReceiveDoc tWmsReceiveDoc = new WmsReceiveDoc();
        int count = 0;
        WmsReceiveItem receiveItem = new WmsReceiveItem();
        try {
            for (int i = 0; i < receiveDocVoList.size(); i++) {
                count = i + 1;
                try {
                    ReceiveDocVo tempReceiveDoc = receiveDocVoList.get(i);
                    String docNo = tempReceiveDoc.getDocNo();
                    if (!docType.equals(tempReceiveDoc.getDocType())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行单据类型错误", "default_module", count));
                        continue;
                    }
                    tResList = BussReceive.checkInfo(tempReceiveDoc, count);
                    if (!tResList.isEmpty()) {
                        resList.add(tResList);
                        continue;
                    }

                    wmsReceiveDoc = BussReceive.getEditDocInfo(tempReceiveDoc.getDocNo(), tempReceiveDoc.getDataAuth());
                    //出入口单据状态默认为1
                    tempReceiveDoc.setDocStatus("1");
                    if (tempReceiveDoc.getIsUrgent() == null || StrKit.isEmpty(tempReceiveDoc.getIsUrgent())) {
                        tempReceiveDoc.setIsUrgent("N");
                    }
                    String userId = DBUtil.getErpUser(tempReceiveDoc.getDataAuth(), tempReceiveDoc.getDeptId());
                    if (null != wmsReceiveDoc) {
                        tempReceiveDoc.setId(wmsReceiveDoc.getId());
                        tempReceiveDoc.setDocSource("2");
                        tempReceiveDoc.setEditUser(userId);
                        tempReceiveDoc.setEditTime(DateKit.currentTime());
                        BeanUtils.copyProperties(tempReceiveDoc, tWmsReceiveDoc);
                        ServiceFacade.getDaoSupport().update(tWmsReceiveDoc);
                        List<WmsReceiveItem> delReceiveItems = BussReceive.getDelItems(docNo);
                        ServiceFacade.getDaoSupport().delete(delReceiveItems.toArray());
                    } else {
                        //产品客退
                        if ("DJ04".equals(tempReceiveDoc.getDocType())) {
                            tempReceiveDoc.setCustId(BussReceive.getCustId(tempReceiveDoc.getCustCode()));
                        }
                        //采购入库
                        if ("DJ02".equals(tempReceiveDoc.getDocType())) {
                            tempReceiveDoc.setSupplierId(BussReceive.getSupplierId(tempReceiveDoc.getSupplierCode()));
                        }
                        tempReceiveDoc.setId(IdKit.simpleUUID());
                        tempReceiveDoc.setCreateUser(userId);
                        tempReceiveDoc.setDocSource("2");
                        tempReceiveDoc.setCreateTime(DateKit.currentTime());
                        BeanUtils.copyProperties(tempReceiveDoc, tWmsReceiveDoc);
                        ServiceFacade.getDaoSupport().insert(tWmsReceiveDoc);
                    }
                    for (int j = 0; j < receiveDocVoList.get(i).getReceiveItems().size(); j++) {
                        WmsReceiveItemVo tempReceiveItem = receiveDocVoList.get(i).getReceiveItems().get(j);
                        tempReceiveItem.setId(IdKit.fastUUID());
                        tempReceiveItem.setDocNo(docNo);

                        tempReceiveItem.setReceiveDocId(tempReceiveDoc.getId());
                        tempReceiveItem.setDataAuth(tempReceiveDoc.getDataAuth());
                        //完工入库和完工不良品入库
                        if ("DJ07".equals(tempReceiveDoc.getDocType()) || "DJ05".equals(tempReceiveDoc.getDocType())) {
                            tempReceiveItem.setItemCodeId(BussReceive.getItemId(tempReceiveItem.getItemCode()));
                            tempReceiveItem.setModelCodeId(BussReceive.getCoBom(tempReceiveItem.getItemCode()));
                        } else if ("DJ02".equals(tempReceiveDoc.getDocType())) {
                            //采购退料
                            PurchaseOrderDetail purchaseOrderDetail = BussReceive.getPoDetail(tempReceiveItem.getConnectDoc(), tempReceiveDoc.getSupplierId());
                            tempReceiveItem.setPoDetailId(purchaseOrderDetail.getId());
                            tempReceiveItem.setItemCodeId(purchaseOrderDetail.getItemCodeId());
                            tempReceiveItem.setItemSeq(purchaseOrderDetail.getItemSeq());
                        } else {
                            tempReceiveItem.setItemCodeId(BussReceive.getItemId(tempReceiveItem.getItemCode()));
                        }
                        tempReceiveItem.setDeptId(tempReceiveDoc.getDeptId());
                        if (tempReceiveDoc.getEditUser() == null) {
                            tempReceiveItem.setCreateUser(tempReceiveDoc.getCreateUser());
                        } else {
                            tempReceiveItem.setCreateUser(tempReceiveDoc.getEditUser());
                        }
                        tempReceiveItem.setWhId(BussReceive.getWhId(tempReceiveItem.getAreaSn()));
                        tempReceiveItem.setCreateTime(DateKit.currentTime());
                        BeanUtils.copyProperties(tempReceiveItem, receiveItem);
                        ServiceFacade.getDaoSupport().insert(receiveItem);
                    }
                    resList.add(ServiceFacade.getMessageSource().getProText("SUCCESS: 第%s行数据添加成功", "default_module", count));
                } catch (Exception e) {
                    resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行数据更新失败", "default_module", count));
                }
            }
            resMap.put("type", "1");
            resMap.put("msg", resList);
        } catch (Exception e) {
            LOGGER.error(e.toString());
            resMap.put("type", "2");
            resMap.put("msg", ServiceFacade.getMessageSource().getProText("FALSE: 更新失败", "default_module"));
        }
        return resMap;
    }


    /**
     * @param @param  supplierCode
     * @param @return 参数
     * @return String    返回类型
     * @Description: TODO(这里用一句话描述这个方法的作用)
     * @author chs
     * @date 2022年12月12日
     */
    private static String getSupplierId(String supplierCode) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_CO_SUPPLIER WHERE SUPPLIER_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{supplierCode}, String.class);
    }


    /**
     * @param @param  custCode
     * @param @return 参数
     * @return String    返回类型
     * @Description: 获得客户id
     * @author chs
     * @date 2022年12月12日
     */
    private static String getCustId(String custCode) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_CO_CUSTOMER WHERE CUST_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{custCode}, String.class);
    }


    /**
     * @param @param  docNo
     * @param @return 参数
     * @return List<ReceiveItem>    返回类型
     * @Description: 获得需要删除的物料id
     * @author chs
     * @date 2022年11月28日
     */
    private static List<WmsReceiveItem> getDelItems(String docNo) {
        String sql = "SELECT * FROM T_WMS_RECEIVE_ITEM WHERE DOC_NO = ?";
        List<WmsReceiveItem> delItems = ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[]{docNo},
                WmsReceiveItem.class);
        return delItems;
    }


    /**
     * @param @param  itemCode
     * @param @return 参数
     * @return String    返回类型
     * @Description: 获得物料id
     * @author chs
     * @date 2022年11月25日
     */
    private static String getItemId(String itemCode) {
        String sql = "select Id from T_CO_ITEM WHERE ITEM_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{itemCode}, String.class);
    }


    /**
     * @param @param tempReceiveDoc
     * @param @param resList
     * @param @param count    参数
     * @return void    返回类型
     * @Description: 校验erp接口传参是否正确
     * @author chs
     * @date 2022年11月24日
     */
    private static List<Object> checkInfo(ReceiveDocVo tempReceiveDoc, int count) {
        // TODO Auto-generated method stub
        List<Object> resList = new ArrayList<Object>();
        if (StrKit.isBlank(tempReceiveDoc.getDataAuth())) {
            resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空", "default_module", count));
            return resList;
        }
        if (StrKit.isBlank(tempReceiveDoc.getDocNo())) {
            resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行单号为空", "default_module", count));
            return resList;
        }
        if (null == tempReceiveDoc.getPlanReceiveDate()) {
            resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划入库日期为", "default_module", count));
            return resList;
        }

        //完工不良品入库校验
        if ("DJ07".equals(tempReceiveDoc.getDocType())) {
            if (tempReceiveDoc.getReceiveItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择产品信息", "default_module", count));
            } else {
                for (int i = 0; i < tempReceiveDoc.getReceiveItems().size(); i++) {
                    WmsReceiveItemVo receiveItem = tempReceiveDoc.getReceiveItems().get(i);
                    if (receiveItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussReceive.getCoBom(receiveItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getItemSeq() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在项次为空", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(receiveItem.getAreaSn())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //完工入库校验
        if ("DJ05".equals(tempReceiveDoc.getDocType())) {
            if (tempReceiveDoc.getPlanReceiveDate() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息计划入库时间为空", "default_module", count));
                return resList;
            }
            if (tempReceiveDoc.getReceiveItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息未选择产品信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempReceiveDoc.getReceiveItems().size(); i++) {
                    WmsReceiveItemVo receiveItem = tempReceiveDoc.getReceiveItems().get(i);
                    if (receiveItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussReceive.getCoBom(receiveItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(receiveItem.getAreaSn())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //生产退料校验
        if ("DJ03".equals(tempReceiveDoc.getDocType())) {
            if (tempReceiveDoc.getIsUrgent() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行是否加急为空", "default_module", count));
                return resList;
            }
            if (tempReceiveDoc.getReceiveItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择物料信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempReceiveDoc.getReceiveItems().size(); i++) {
                    WmsReceiveItemVo receiveItem = tempReceiveDoc.getReceiveItems().get(i);
                    if (receiveItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussReceive.getItemId(receiveItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getItemSeq() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在项次为空", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(receiveItem.getAreaSn())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //成品客退校验
        if ("DJ04".equals(tempReceiveDoc.getDocType())) {
            if (tempReceiveDoc.getCustCode() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行客户编码为空", "default_module", count));
                return resList;
            }
            if (tempReceiveDoc.getReceiveItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择物料信息", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempReceiveDoc.getReceiveItems().size(); i++) {
                    WmsReceiveItemVo receiveItem = tempReceiveDoc.getReceiveItems().get(i);
                    if (receiveItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料信息中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussReceive.getItemId(receiveItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(receiveItem.getAreaSn())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行产品信息中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }
        //采购入库校验
        if ("DJ02".equals(tempReceiveDoc.getDocType())) {
            if (tempReceiveDoc.getPlanReceiveDate() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划入库时间为空", "default_module", count));
                return resList;
            }
            if (tempReceiveDoc.getSupplierCode() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行供应商为空", "default_module", count));
                return resList;
            }
            if (tempReceiveDoc.getReceiveItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择产品料号", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempReceiveDoc.getReceiveItems().size(); i++) {
                    WmsReceiveItemVo receiveItem = tempReceiveDoc.getReceiveItems().get(i);
                    if (receiveItem.getConnectDoc() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行采购单号为空", "default_module", count));
                        return resList;
                    }
                    if (BussReceive.getPoDetail(receiveItem.getConnectDoc(), tempReceiveDoc.getSupplierId()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行采购单号不存在", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行采购单中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(receiveItem.getAreaSn())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行采购单中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }

        //其它入库校验
        if ("DJ06".equals(tempReceiveDoc.getDocType())) {
            if (tempReceiveDoc.getReceiveItems() == null) {
                resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未选择物料料号", "default_module", count));
                return resList;
            } else {
                for (int i = 0; i < tempReceiveDoc.getReceiveItems().size(); i++) {
                    WmsReceiveItemVo receiveItem = tempReceiveDoc.getReceiveItems().get(i);
                    if (receiveItem.getItemCode() == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在物料料号为空", "default_module", count));
                        return resList;
                    }
                    if (BussReceive.getItemId(receiveItem.getItemCode()) == null) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在物料料号不存在", "default_module", count));
                        return resList;
                    }
                    if ((receiveItem.getPlanQty() == null)) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在计划数量为空", "default_module", count));
                        return resList;
                    }
                    if (StrKit.isBlank(receiveItem.getAreaSn())) {
                        resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料料号单中存在仓库为空", "default_module", count));
                        return resList;
                    }
                }
            }
        }

        return resList;
    }


    /**
     * @param @param  whId
     * @param @return 参数
     * @return Object    返回类型
     * @Description: 获得仓库id
     * @author chs
     * @date 2022年12月12日
     */
    private static String getWhId(String areaSn) {
        // TODO Auto-generated method stub
        String sql = "select Id from T_WMS_AREA  WHERE AREA_SN = ? AND AREA_TYPE = \'1\' ";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{areaSn}, String.class);
    }


    /**
     * @param itemCode
     * @param supplierId
     * @return
     * @Description: 判断该供应商的物料料号是否存在T_WMS_PO_DETAIL中
     */
    private static PurchaseOrderDetail getPoDetail(String connectDoc, String supplierId) {
        // TODO Auto-generated method stub
        String sql = "SELECT * FROM T_WMS_PO_DETAIL T LEFT JOIN T_WMS_PO_INFO T2 ON  T.PO_id = T2.id  AND T.DATA_AUTH = T2.DATA_AUTH  WHERE T2.PO_DOC = ? AND T2.SUPPLIER_ID = ?";
        return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{connectDoc, supplierId}, PurchaseOrderDetail.class);
    }


    /**
     * @param itemCode
     * @return
     * @Description: 判断物料料号是否存在产品bom中
     */
    private static String getCoBom(String itemCode) {
        // TODO Auto-generated method stub
        String sql = "select T.Id from T_CO_BOM T LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID  WHERE T1.ITEM_CODE = ?";
        return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[]{itemCode}, String.class);
    }


    /*** @Description: 获取入库单信息
     * @param docNo
     * @param dataAuth
     * @return
     */
    public static WmsReceiveDoc getEditDocInfo(String docNo, String dataAuth) {
        // TODO Auto-generated method stub
        String sql = "select t.* from T_WMS_RECEIVE_DOC t "
                + "  LEFT JOIN  t_co_customer t1 on t1.ID = t.CUST_ID and t.data_auth=t1.data_auth "
                + "  left join t_co_supplier t2 on t2.id=t.SUPPLIER_ID and t.data_auth=t2.data_auth  "
                + "  where t.DOC_NO = ?"
                + "  AND t.DATA_AUTH= ?";
        return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[]{docNo, dataAuth}, WmsReceiveDoc.class);
    }


    /**
     * @param itemSn
     * @param dataAuth
     * @return
     * @Description:判断物料sn是否已存在在物料中间信息表
     * @author hqj
     * @date 2022年11月11日 下午8:40:47
     */
    public static List<Map<String, Object>> isMidItemExists(String itemSn, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT T.ID FROM T_WMS_MID_ITEM T WHERE T.ITEM_SN=? AND T.DATA_AUTH=? ";
        List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[]{itemSn, dataAuth});
        return list;

    }

    /**
     * @param receiveMidItem
     * @Description: WmsMidItem 保存
     * @author hqj
     * @date 2022年11月12日 上午9:43:01
     */
    public static void saveReceiveMidItem(WmsMidItem receiveMidItem) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        daoSupport.insert(receiveMidItem);
    }

    public static List<Map<String, Object>> getItemInfo(String itemCode, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT T.ID FROM T_CO_ITEM T WHERE T.ITEM_CODE=? AND T.DATA_AUTH=? ";
        List<Map<String, Object>> itemList = daoSupport.queryForMapList(sql,
                new Object[]{itemCode, dataAuth});
        return itemList;
    }

    public static void delReceiveItemByReceiveDocId(String recDocId) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String delSql = "DELETE FROM T_WMS_RECEIVE_ITEM WHERE RECEIVE_DOC_ID = ?";
        daoSupport.executeSQL(delSql, new Object[]{recDocId});
    }


    /**
     * @param id
     * @return int
     * @MethodName: queryAlreadyNumByPoDetailId
     * @Description: 获取采购明细项的已下达数量
     * @author wangxiang
     * @date 2022-12-08 14:28:51
     */
    public static int queryAlreadyNumByPoDetailId(String id) {

        int alreadyNum = ServiceFacade.getDaoSupport().queryForInt("SELECT COALESCE(SUM(T.PLAN_QTY),0) AS ALREADY_NUM FROM T_WMS_RECEIVE_ITEM T WHERE PO_DETAIL_ID = ?", id);

        return alreadyNum;
    }


    /**
     * @param supplierId
     * @param docNo
     * @return boolean
     * @MethodName: receiveDocSupCheck
     * @Description: 采购入库明细供应商验证
     * @author wangxiang
     * @date 2022-12-20 19:04:28
     */
    public static boolean poInfoSupCheck(String supplierId, String docNo) {

        String sql = " SELECT COUNT(1) FROM  T_WMS_PO_INFO T1 WHERE SUPPLIER_ID = ? AND PO_DOC = ?   ";

        int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{supplierId, docNo});

        if (count > 0) {
            return true;
        } else {
            return false;
        }
    }


    /**
     * @param planQty
     * @param poDetailId
     * @return boolean
     * @MethodName: poDetailPlanNumCheck
     * @Description: 采购入库单计划数量验证, 新增入库单计划数量 <=采购单明细的计划数量 - 已经下达的数量
     * @author wangxiang
     * @date 2023-01-05 14:19:30
     */
    public static boolean poDetailPlanNumCheck(BigDecimal planQty, String poDetailId) {

        //采购单明细
        PurchaseOrderDetail poDetail = ServiceFacade.getDaoSupport().find(poDetailId, PurchaseOrderDetail.class);
        //采购计划量
        BigDecimal planNum = poDetail.getPlanNum();
        //已下达数量
        int alreadyNum = ServiceFacade.getDaoSupport().queryForInt(" SELECT SUM(PLAN_QTY) FROM T_WMS_RECEIVE_ITEM WHERE PO_DETAIL_ID = ? ", new Object[]{poDetailId});
        //采购单明细 计划数量 》= 本次新增入库计划量 + 已经下达数量
        if (NumberKit.isGreaterOrEqual(planNum, NumberKit.add(planQty, alreadyNum))) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * @param planQty
     * @param poDetailId
     * @return boolean
     * @MethodName: poDetailPlanNumCheck
     * @Description: 采购入库单计划数量验证, 新增入库单计划数量 <=采购单明细的计划数量 - 已经下达的数量
     * @author wangxiang
     * @date 2023-01-05 14:19:30
     */
    public static boolean poDetailPlanNumCheck(BigDecimal planQty, String connectDoc, String itemCodeId,
                                               BigDecimal itemSeq) {
        // TODO Auto-generated method stub
        return false;
    }

    public static boolean poDetailPlanNumCheck(BigDecimal planQty, String connectDoc, String itemCodeId,
                                               BigDecimal itemSeq, String receiveItemId, String dataAuth) {

        IWrapper<PurchaseOrder> qWrapper = WrapperBuilder.create(PurchaseOrder.class);
        qWrapper.eq(PurchaseOrder::getPoDoc, connectDoc).eq(PurchaseOrder::getDataAuth, dataAuth);
        PurchaseOrder purchaseOrder = ServiceFacade.getDaoSupport().find(qWrapper);
        // 采购单明细
        IWrapper<PurchaseOrderDetail> Wrapper = WrapperBuilder.create(PurchaseOrderDetail.class);
        Wrapper.eq(PurchaseOrderDetail::getPoId, purchaseOrder.getId())
                .eq(PurchaseOrderDetail::getItemCodeId, itemCodeId).eq(PurchaseOrderDetail::getItemSeq, itemSeq);
        PurchaseOrderDetail poDetail = ServiceFacade.getDaoSupport().find(Wrapper);

        //采购计划量
        BigDecimal planNum = poDetail.getPlanNum();
        //已下达数量
        // 2024/08/19 lj #39081 更改已下达数量计算 
        int alreadyNum = ServiceFacade.getDaoSupport().queryForInt( 
                " " + "SELECT SUM(PLAN_QTY) FROM T_WMS_RECEIVE_ITEM WHERE "
                        + " CONNECT_DOC =? AND ITEM_CODE_ID =? AND ITEM_SEQ =?  AND ID != ? ", 
                new Object[]{connectDoc, itemCodeId, itemSeq, StrKit.isNotBlank(receiveItemId) ? receiveItemId : "-"});
        //采购单明细 计划数量 》= 本次新增入库计划量 + 已经下达数量
        if (NumberKit.isGreaterOrEqual(planNum, NumberKit.add(planQty, alreadyNum))) {
            return true;
        } else {
            return false;
        }
    }


    /**
     * @param @param  docNo
     * @param @param  dataAuth
     * @param @return 参数
     * @return Map<String, Object>    返回类型
     * @Description: //获取入库的单据类型
     * @author chs
     * @date 2023年5月11日
     */
    public static Map<String, Object> getdocType(String docNo, String dataAuth) {
        Map<String, Object> map = null;
        String querySql = "SELECT  DOC_TYPE FROM T_WMS_RECEIVE_DOC  WHERE DOC_NO =?  AND DATA_AUTH=?  ";
        map = ServiceFacade.getDaoSupport().queryForMap(querySql, new Object[]{docNo, dataAuth});
        return map;

    }

    /**
     * 送检完成
     *
     * @param dataAuth      组织机构
     * @param docNum
     * @param itemCodeId    物料id
     * @param userPrincipal 用户信息
     * @return {@link Object}
     */
    public static Object sendOver(String dataAuth, String docNum, String itemCodeId, UserPrincipal userPrincipal) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        IWrapper<QmInspectInfo> wrapper = WrapperBuilder.create(QmInspectInfo.class)
                .eq(QmInspectInfo::getDataAuth, dataAuth)
                .eq(QmInspectInfo::getConnectDoc, docNum)
                .eq(QmInspectInfo::getItemCodeId, itemCodeId)
                .eq(QmInspectInfo::getStatus, "1");
        List<QmInspectInfo> qmInspectInfos = daoSupport.queryForBeanList(wrapper);
        if (qmInspectInfos.size() <= 0) {
            return Result.fail("此单号没有关联送检中状态检验单");
        } else {
            String docNo = (String) qmInspectInfos.get(0).getDocNo();
            QmInspectInfo qmInspectInfo = new QmInspectInfo();
            qmInspectInfo.setDocNo(docNo);
            qmInspectInfo.setDataAuth(dataAuth);

            qmInspectInfo.setStatus("2");
            AppToolService appToolService = ServiceFacade.getAppToolService();
            appToolService.editSysDefCol(qmInspectInfo, userPrincipal);
            qmInspectInfo.setCancelUser(userPrincipal.getUserId());
            IWrapper<QmInspectInfo> updateWrapper = WrapperBuilder.create(QmInspectInfo.class)
                    .eq(QmInspectInfo::getDocNo, docNo)
                    .eq(QmInspectInfo::getDataAuth, dataAuth);
            daoSupport.update(qmInspectInfo, updateWrapper);
        }
        return Result.success("送检完成成功");
    }

    public static int getOutDocInfo(String docNo, String itemCodeId, String docType, String dataAuth) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = " SELECT count(1) FROM T_WMS_OUTSTOCK_DOC T" + " LEFT JOIN T_WMS_OUTSTOCK_ITEM T1 "
                + " ON T1.OUTSTOCK_DOC_ID = T.ID " + " " + " LEFT JOIN T_CO_BOM T2 ON T1.MODEL_CODE_ID = T2.ID "
                + " WHERE T1.CONNECT_DOC =? AND T.DOC_TYPE =? "
                + " AND T.DATA_AUTH = ? AND (T1.ITEM_CODE_ID = ? OR T2.ITEM_CODE_ID = ?) ";
        return daoSupport.queryForInt(sql, new Object[]{docNo, docType, dataAuth, itemCodeId, itemCodeId});
    }

    public static void updatePoDetailAlreadyNum(String poDetailId, BigDecimal planQty) {
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        PurchaseOrderDetail detail = daoSupport.find(poDetailId, PurchaseOrderDetail.class);
        LOGGER.info("[采购入库单删除] -----------------》 param1:"+poDetailId);
        LOGGER.info("[采购入库单删除] -----------------》 param2:"+planQty);
        BigDecimal alreadyNum = ObjectKit.defaultIfNull(detail.getAlreadyNum(), BigDecimal.ZERO).subtract(planQty).max(BigDecimal.ZERO);
        detail.setAlreadyNum(alreadyNum);
        daoSupport.update(detail);
    }
}

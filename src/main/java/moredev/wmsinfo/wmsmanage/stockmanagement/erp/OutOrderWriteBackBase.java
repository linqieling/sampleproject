package moredev.wmsinfo.wmsmanage.stockmanagement.erp;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.CommonMethod;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.log.BussLogger;

/**
 * 
 * @Title 出库单回写
 * @description 出库单回写
 * @ClassName OutOrderWriteBackBase
 * @author lqh
 * @version 1.0 developer 2020年6月1日 created
 * @see OutOrderWriteBackBase
 * @since 2020年6月1日
 * @Copyright: Copyright (c) 2020
 * @Company: morelean
 */
public abstract class OutOrderWriteBackBase {
	
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	 /**
     * 出库单erp回写基类
    *1、未同步的工单信息
    *2、按工单遍历查询未回写的物料，按汇总
    *3、调接口
    *4、根据接口的调用结果更新对应item表和detail表的数据
    *
    * @param type 单据类型 必填
    * @param doc_num 单据号 有值手动回写  无值触发器回写
    * @return
    */
    public Map<String,String> sync(String docType,String dataAuth){
        return this.sync(docType, "", dataAuth, "", "");
    }

    /**
         * 出库单erp回写基类
    *1、未同步的工单信息
    *2、按工单遍历查询未回写的物料，按汇总
    *3、调接口
    *4、根据接口的调用结果更新对应item表和detail表的数据
    *
    * @param type 单据类型 必填
    * @param doc_num 单据号 有值手动回写  无值触发器回写
    * @return
    */
    public Map<String,String> sync(String docType,String docNo,String dataAuth){
        return this.sync(docType, docNo, dataAuth, "", "");
    }
    
    /**
     * 出库单erp回写基类
     *1、未同步的工单信息
     *2、按工单遍历查询未回写的物料，按汇总
     *3、调接口
     *4、根据接口的调用结果更新对应item表和detail表的数据
     *
     * @param type 单据类型 必填
     * @param doc_num 单据号 有值手动回写  无值触发器回写
     * @return
     */
    @SuppressWarnings("unchecked")
    public Map<String,String> sync(String docType,String docNo,String dataAuth,String itemId,String itemSn){
    	Map<String,String> result=new HashMap<String,String>();
    	Map<String,Object> sqlMapWhere=new HashMap<String,Object>();
    	StringBuffer sqlbufWhere=new StringBuffer();
    	List<Map<String,Object>> list=this.getDocNo(sqlMapWhere, sqlbufWhere, docType, docNo, dataAuth,itemId,itemSn);
    	if(list.size()>0) {
    		int size=list.size();
    		for(int i=0;i<size;i++) {
    			Map<String,Object> temp=list.get(i);
    			StringBuffer sqlbufDetail=new StringBuffer("SELECT T.DATA_AUTH,T.DOC_NO,T2.DOC_TYPE,T2.DISPATCH_SN,T3.CONNECT_DOC,"
    					+ "T3.ITEM_SEQ,T3.ITEM_CODE, T3.WH_ID,T.ITEM_QTY,T.ITEM_ID,T.ID,"
    					+ "T.DATA_AUTH||T.DOC_NO|| T2.DOC_TYPE|| T2.DISPATCH_SN ||T3.CONNECT_DOC||T3.ITEM_SEQ||T3.ITEM_CODE||T3.WH_ID|| T.ITEM_ID KEY");
    			sqlbufDetail.append(" FROM T_WMS_OUTSTOCK_DETAIL T");
    			sqlbufDetail.append(" LEFT JOIN T_WMS_OUTSTOCK_DOC T2 ON T.DOC_NO=T2.DOC_NO");
    			sqlbufDetail.append(" LEFT JOIN T_WMS_OUTSTOCK_ITEM T3 ON T.ITEM_ID=T3.ID WHERE 1=1");
    			sqlbufDetail.append(sqlbufWhere.toString());
    			sqlbufDetail.append(" AND T.DOC_NO=:DOC_NO");//在原来的条件的基础上添加单据查询的条件
    			sqlMapWhere.put("DOC_NO", temp.get("DOC_NO"));
    			sqlbufDetail.append(" AND T.DATA_AUTH=:DATA_AUTH");
    			sqlMapWhere.put("DATA_AUTH", temp.get("DATA_AUTH"));
        
    			sqlbufDetail.append(" AND T.DATA_AUTH=T3.DATA_AUTH");
        
    			List<Map<String,Object>> listDetail = daoSupport.queryForMapList(sqlbufDetail.toString(),sqlMapWhere);
        
    			//根据key值求和后的数据集合
    			Map<String,Map<String,Object>> item=new HashMap<String,Map<String,Object>>();
    			Map<String,List<String>> detail=new HashMap<String,List<String>>();//集合下detailId集合
      
    			List<Map<String,Object>> realList=this.getData(listDetail, item, detail);
        
    			List<Map<String,Object>> listDetailResult=this.dealData(realList); ////处理结果加res和msg字段
    			dealResult(listDetailResult,item,detail,result);
    		}
    	}else {
    		result.put("res", "NG");
    		result.put("msg", "没有要回写的数据");
    	}
    	return result;
    }
    
    /**
     * 
             *   数据整合处理
     *
     * @param listData
     * @param item
     * @param detail
     */
    private List<Map<String,Object>> getData(List<Map<String,Object>> listData
                         ,Map<String,Map<String,Object>> item ,Map<String,List<String>> detail){
        Set<String> key_exist = new HashSet<String>(); //key的集合
        List<Map<String,Object>> result=new ArrayList<Map<String,Object>>();//处理后的集合
        
        int size=listData.size();
        List<String> list=new ArrayList<String>();
        for(int i=0;i<size;i++) {
            Map<String,Object> temp=listData.get(i);
            String key=temp.get("KEY").toString();
            boolean isexist=key_exist.add(key);//判断key值是否存在，不存在加入到集合里面
            
            //第1次添加到集合
            if(isexist) {
                item.put(key, temp); //
                
                list.add(temp.get("ID").toString());
                detail.put(key, list);
            }else {
                //更新数量，更新detail_ID的集合
                Map<String,Object> itemMap=item.get(key);
                Float ITEM_QTY1=Float.parseFloat(itemMap.get("ITEM_QTY").toString());
                Float ITEM_QTY2=Float.parseFloat(temp.get("ITEM_QTY").toString());
                itemMap.put("ITEM_QTY", ITEM_QTY1+ITEM_QTY2);
                
                List<String> deailList=detail.get(key);
                deailList.add(temp.get("ID").toString());
            }
        }
        
        for(Map<String,Object> value :item.values()) {
            result.add(value);
        }
        return result;
    }
    
    /**
     * 
     * 对业务处理的结果进行对应erp回写操作
     *
     * @param listDetailResult
     * @param item
     * @param detail
     */
    private void dealResult(List<Map<String,Object>> listDetailResult,Map<String,Map<String,Object>> item
                            ,Map<String,List<String>> detail,Map<String,String> result) {
        int sucessFlag=0;
        int failFlag=0;
        int exceptionFlag=0;
        int resultSize=listDetailResult.size();
        for(int j=0;j<resultSize;j++) {
            Map<String,Object> detailResult=listDetailResult.get(j);
            //处理结果一定加res和msg
            if(detailResult.containsKey("msg")&&detailResult.containsKey("res")
                &&StringUtils.isNotBlank(detailResult.get("res").toString()) ) {
                try {
                    String res=detailResult.get("res").toString();
                    String key=detailResult.get("KEY").toString();
                    String msg=detailResult.get("msg").toString();
                    List<String> details=detail.get(key);
                    //处理成功
                    if(res.equals("OK")) {
                        sucessFlag=1;
                        //更新item的回传数量
                        Map<String,Object> itemMap=item.get(key);
                        String updateItem="UPDATE T_WMS_OUTSTOCK_ITEM T SET UPLOAD_QTY=UPLOAD_QTY + ? WHERE T.ID=?";
                        daoSupport.executeSQL(updateItem, new Object[] {new BigDecimal(StrKit.toString(detailResult.get("ITEM_QTY"))),StrKit.toString(itemMap.get("ITEM_ID"))});
                        //更新detail表的回写时间，回写成功标识，回写消息
                        String upsql ="";
                        if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                        	upsql = "UPDATE T_WMS_OUTSTOCK_DETAIL T SET ERP_STATUS ='2' ,ERP_TIME=SYSDATE,ERP_MSG=? WHERE ID=?";
                        }else {
                        	upsql = "UPDATE T_WMS_OUTSTOCK_DETAIL T SET ERP_STATUS ='2' ,ERP_TIME=NOW(),ERP_MSG=? WHERE ID=?";
                        }
                        for (int i = 0; i < details.size(); i++) {
                      	  daoSupport.executeSQL(upsql, new Object[] {msg,detail.get(i)});
                        }
                    }else { //处理失败
                        failFlag=1;
                      //更新detail表的回写时间，回写标识，回写消息，回写失败次数
                        String upsql ="";
                        if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
                        	upsql = "UPDATE T_WMS_OUTSTOCK_DETAIL T SET T.ERP_STATUS ='3' ,T.ERP_TIME=SYSDATE,T.ERP_MSG=?"
                                    + ",T.ERP_RETRY_TIMES=T.ERP_RETRY_TIMES+1 WHERE ID=?";
                        }else {
                        	upsql = "UPDATE T_WMS_OUTSTOCK_DETAIL T SET ERP_STATUS ='3' ,ERP_TIME=NOW(),ERP_MSG=?"
                                    + ",ERP_RETRY_TIMES=ERP_RETRY_TIMES+1 WHERE ID=?";
                        }
                        for (int i = 0; i < details.size(); i++) {
                      	  daoSupport.executeSQL(upsql, new Object[] {msg,detail.get(i)});
						} 
                    }
                }catch(Exception e) {
                    exceptionFlag=1;
                    e.printStackTrace();
                    BussLogger.productError(this.getClass(), "出库单ERP接口回写失败"+e);
                }
            }else {
                exceptionFlag=2;
            }
        }
        String msg="";
        String res="";
        if(sucessFlag==1||failFlag==1) {
            res="OK";
            msg="部分处理成功";
        }else if(sucessFlag==1||failFlag==0) {
            res="OK";
            msg="处理成功";
        }else if(sucessFlag==0||failFlag==1) {
            res="NG";
            msg="处理失败";
        }else if(exceptionFlag==1) {
            res="NG";
            msg="处理异常";
        }else if(exceptionFlag==2) {
            res="NG";
            msg="业务处理结果返回不对";
        }
        result.put("res", res);
        result.put("msg", msg);
    }
    
    /**
     * 
             *  由业务端去处理具体的接口调用，处理完成后listDetail的map对象添加字段标识(flag)是否处理成功
     *
     * @param listDetail
     * @return
     */
    public abstract List<Map<String,Object>> dealData(List<Map<String,Object>> listDetail);
    
    /**
     * 
             * 获取未同步工单的集合信息
     *
     * @param sqlMapWhere 涉及查询的参数  带到下个查询具体信息时使用
     * @param sqlbufWhere 涉及查询的条件 带到下个查询具体信息时使用
     * @param docType 单据类型
     * @param docNo 单据编号
     * @param dataAuth 组织机构
     * @return
     */
    @SuppressWarnings("unchecked")
    private List<Map<String,Object>> getDocNo(Map<String,Object> sqlMapWhere,StringBuffer sqlbufWhere
                                ,String docType,String docNo,String dataAuth,String itemId,String itemSn) {
        StringBuffer sqlbuf=new StringBuffer("SELECT T.DOC_NO,T.DATA_AUTH FROM T_WMS_OUTSTOCK_DETAIL T "
            + " LEFT JOIN T_WMS_OUTSTOCK_DOC T2 ON T.DOC_NO=T2.DOC_NO  WHERE 1=1");
        //手动回写 状态为未回写或者回写失败
        if (StringUtils.isNotBlank(docNo)||StringUtils.isNotBlank(itemId)||StringUtils.isNotBlank(itemSn)) {
            if(StringUtils.isNotBlank(docNo)) {
                sqlbufWhere.append(" AND T.DOC_NO=:DOC_NO");
                sqlMapWhere.put("DOC_NO", docNo);
            }
            if(StringUtils.isNotBlank(itemId) ) {
                sqlbufWhere.append(" AND T.ITEM_ID=:ITEM_ID");
                sqlMapWhere.put("ITEM_ID", itemId);
            }
            if(StringUtils.isNotBlank(itemSn) ) {
                sqlbufWhere.append(" AND T.ITEM_SN=:ITEM_SN");
                sqlMapWhere.put("ITEM_SN", itemSn);
            }
            sqlbufWhere.append(" AND T.ERP_STATUS IN('1','3')");
        }
        else { // 自动回写
            int ERP_RETRY_TIMES = 0;
            try {
                // 获取参数配置的值
                List<Map<String, Object>> listParam = CommonMethod.getParameterInfo("G006",dataAuth);
                if (listParam.size() > 0) {
                    ERP_RETRY_TIMES = Integer.parseInt(listParam.get(0).get("VR_VALUE").toString());
                }
            }
            catch (Exception e) {
                BussLogger.productError(this.getClass(), "获取参数ERP回传失败次数失败" + e);
                e.printStackTrace();
            }
            sqlbufWhere.append(" AND (T.ERP_STATUS='1' OR (T.ERP_STATUS='3' AND T.ERP_RETRY_TIMES<=:ERP_RETRY_TIMES))");
            sqlMapWhere.put("ERP_RETRY_TIMES", ERP_RETRY_TIMES);
        }
        //单据类型必填
        if (StringUtils.isNotBlank(docType)) {
            sqlbufWhere.append(" AND T2.DOC_TYPE=:DOC_TYPE");
            sqlMapWhere.put("DOC_TYPE", docType);
        }
        else {
            sqlbufWhere.append(" AND 1<> 1 ");
        }

        sqlbufWhere.append(" AND T.DATA_AUTH=T2.DATA_AUTH");
        sqlbufWhere.append(" AND T2.IS_UPLOAD_ERP='Y'"); //需要同步到ERP
        sqlbuf.append(sqlbufWhere.toString());
        sqlbuf.append("    GROUP BY T.DOC_NO,T.DATA_AUTH");
        List<Map<String, Object>> list = daoSupport.queryForMapList(sqlbuf.toString(),sqlMapWhere);
        return list;
    }
}

package com.more.mes.common.cloud;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.cloud.base.CloudBase;
import com.more.mes.util.http.CloudUtil;
import com.more.mes.util.http.HttpUtil;
import com.more.mes.util.log.BussLogger;

public abstract class CloudSupplySyncBase extends CloudBase {
	
    /**
     * 
     * 供应商上传成功后的回调方法
     *
     * @param result 
     * @param materialList
     * @return
     */
    public abstract boolean deal(JSONObject jsonObject,List<Map<String, Object>> dealSupplyList);
    
    
    /**
     * 
     * 查询需要同步到云标签的SQL语句，为空时为默认为查询未同步到云标签的sql语句
     *
     * @return
     */
    public abstract String getSql();
    
    
    
    @SuppressWarnings("unchecked")
    public void execService(String dataAuth) {
        CloudUtil cloudUtil= new CloudUtil(dataAuth);
        BussLogger.cloudInfo(this.getClass(), "供应商上传云标签基类开始时间："+System.currentTimeMillis());
            
        String addItemInforUrl = cloudUtil.getURL()+ cloudUtil.ADD_SUPPLYINFO_URL;
        // 获取所有的供应商信息
        String sqlSupply =getSql();//获取重写的sql语句
        if(StrKit.isBlank(sqlSupply)) {
            sqlSupply="SELECT ID,SUPPLIER_CODE,SUPPLIER_NAME,SUPPLIER_SHORTNAME,SUPPLIER_CONPEOPLE,SUPPLIER_PHONE,SUPPLIER_ADDRESS FROM T_CO_SUPPLIER T " +
                "  where IS_SYNC_ML='N'  ";
        }
        List<Map<String, Object>> supplyList = ServiceFacade.getDaoSupport().queryForMapList(sqlSupply);
        
        int intLength = supplyList.size();//总共的记录数
        int everynumber=1000;//每次1000条
        if (intLength>0) {
            if (login(dataAuth)) {
                int forsize=intLength%everynumber==0?intLength/everynumber:intLength/everynumber+1;//大循环次数 
               
                //多少次1000的循环
                for (int i = 0; i < forsize; i++ ) {
                    // 每次大循环里面的记录数
                    int record = intLength - i * everynumber > everynumber ? everynumber : intLength - i * everynumber;
                    Map<String, Object> mapAddSupplyInfor2 = new LinkedHashMap<String, Object>();// json数据集合
                    List<Map<String, Object>> listSupply = new ArrayList<Map<String, Object>>();// 数据集合
                    List<Map<String, Object>> dealSupplyList = new ArrayList<Map<String, Object>>();//处理的数据集合
                    for (int s = 0; s < record; s++ ) {

                        Map<String, Object> mapSupplyInfo = new LinkedHashMap<String, Object>();//拼的每条记录的报文
                        String supplyCode = supplyList.get(i * everynumber + s).get("SUPPLIER_CODE").toString();// 供应商编码
                        String supplyName = supplyList.get(i * everynumber + s).get("SUPPLIER_NAME").toString();// 供应商名称
                        String abbreviation = supplyList.get(i * everynumber + s).get("SUPPLIER_SHORTNAME").toString();// 简称
                        String supplier_conpeople = supplyList.get(i * everynumber + s).get("SUPPLIER_CONPEOPLE").toString();// 联系人
                        String supplier_phone = supplyList.get(i * everynumber + s).get("SUPPLIER_PHONE").toString();// 联系电话
                        String supplier_address = supplyList.get(i * everynumber + s).get("SUPPLIER_ADDRESS").toString();// 供应商地址
                        if (supplyCode == null ||   "".equals(supplyCode)) {
                            supplyCode = " ";
                        }
                        if (supplyName == null ||   "".equals(supplyName)) {
                            supplyName = " ";
                        }
                        if (abbreviation == null ||  "".equals(abbreviation)) {
                            abbreviation = " ";
                        }
                        if (supplier_conpeople == null ||   "".equals(supplier_conpeople)) {
                            supplier_conpeople = " ";
                        }
                        if (supplier_phone == null ||   "".equals(supplier_phone)) {
                            supplier_phone = " ";
                        }
                        if (supplier_address == null ||   "".equals(supplier_address)) {
                            supplier_address = " ";
                        }
                        
                        dealSupplyList.add(supplyList.get(i * everynumber + s));
                        mapSupplyInfo.put("SEQ", supplyList.get(i * everynumber + s).get("ID"));
                        mapSupplyInfo.put("SupplyCode", supplyCode);// 供应商代号
                        mapSupplyInfo.put("SupplyName", supplyName);// 供应商名称
                        mapSupplyInfo.put("Abbreviation", abbreviation);// 简称
                        mapSupplyInfo.put("Contacts", supplier_conpeople);// 联系人
                        mapSupplyInfo.put("MobileNumber", supplier_phone);//手机号
                        mapSupplyInfo.put("E-mail", "");//Mail
                        mapSupplyInfo.put("Address", supplier_address);//详细地址
                        mapSupplyInfo.put("LoginAccount", supplyCode);//供应商账号
                        listSupply.add(mapSupplyInfo);
                    }

                    mapAddSupplyInfor2.put("ReplaceFlag", "Y");
                    mapAddSupplyInfor2.put("Datas", listSupply);
                    String parameterItem = HttpUtil.map2json(mapAddSupplyInfor2);

                    // 供应商物料信息接口
                    List<String> results = HttpUtil.exec(getSessionId(), addItemInforUrl, parameterItem);
                    setSessionId(results.get(1));
                    BussLogger.cloudInfo(this.getClass(),"供应商上传云标签接口请求信息：" + parameterItem);
                    BussLogger.cloudInfo(this.getClass(),"供应商上传云标签接口返回信息：" + results.get(0));
                    JSONObject jsonObject = new JSONObject(results.get(0));
                    if ((jsonObject.get("IsSuccess") != null && jsonObject.get("IsSuccess").toString().equals("True"))) {
//                        MsHTranMan tran = BussService.getHbTran();
                        try {
                            boolean dealResult = deal(jsonObject, dealSupplyList);
                            if (dealResult && dealSupplyList.size() > 0) {
                                String upsql = "update T_CO_SUPPLIER set IS_SYNC_ML='Y' where  ID=?";
                                ServiceFacade.getDaoSupport().executeSQL(upsql, dealSupplyList.get(i).get("ID"));
//                                ServiceFacade.getDaoSupport().executeBatch(upsql, 
//                                    new BatchPreparedStatementSetter()
//                                    {
//                                        @Override
//                                        public void setValues(PreparedStatement ps, int i)
//                                            throws SQLException {
//                                            ps.setString(1, dealSupplyList.get(i).get("ID"));
//                                        }
//
//                                        @Override
//                                        public int getBatchSize() {
//                                            return dealSupplyList.size();
//                                        }
//                                    });
//                                tran.commit();
                            }else {
//                                tran.rollback();
                            }
                        }
                        catch (Exception e) {
                            BussLogger.cloudError(this.getClass(), e);
//                            tran.rollback();
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        BussLogger.cloudInfo(this.getClass(), "供应商上传云标签基类结束时间："+System.currentTimeMillis());
    }

}

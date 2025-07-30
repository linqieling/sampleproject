package moredev.common.cls.print;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.split.PrintLog;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.BussCodePrint;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import net.sf.json.JSONObject;

public class SaveReprintCodeInfo {
	 public void getLabelDetailInfo(String labelId,String itemCode,String itemSn,String dataAuth,String userId,
             String userName,String itemNum,String addType,String labelVal,String splitSource){
		 DaoSupport daoSupport=ServiceFacade.getDaoSupport();
Map<String, Object> labelMap=new HashMap<String, Object>();
try {
String uuid= StrKit.uuid();
//料号为空
if(StrKit.isBlank(itemCode)) {
JSONObject jsonValue=JsonKit.fromJson(labelVal, JSONObject.class);//CommMethod.toJsonObj(labelVal);
Map tempalteInfo = BussCodePrint.getLabelSourceInfo(labelId, dataAuth);
if (StrKit.isNotBlank(tempalteInfo)) {

String NUM_ALIAS =StrKit.isBlank((String)(tempalteInfo.get("NUM_ALIAS")))?"":tempalteInfo.get("NUM_ALIAS").toString();
String CODE_ALIAS = StrKit.isBlank((String)(tempalteInfo.get("CODE_ALIAS")))?"":tempalteInfo.get("CODE_ALIAS").toString();
List<Map<String, Object>> tempItemList= BussCodePrint.getLabelDataInfo(labelId, dataAuth);
if(StrKit.isNotBlank(NUM_ALIAS)) {
for(int i=0;i<tempItemList.size();i++) {
Map<String, Object> temp= tempItemList.get(i);
if(temp.get("COLUMN_NAME").equals(NUM_ALIAS)) {
NUM_ALIAS=temp.get("DATA_ITEMS_NAME").toString();
break;
}
}
}
if(StrKit.isNotBlank(CODE_ALIAS)) {
for(int i=0;i<tempItemList.size();i++) {
Map<String, Object> temp= tempItemList.get(i);
if(temp.get("COLUMN_NAME").equals(CODE_ALIAS)) {
CODE_ALIAS=temp.get("DATA_ITEMS_NAME").toString();
break;
}
}
}

if(jsonValue.containsKey(NUM_ALIAS)){
itemNum=jsonValue.getString(NUM_ALIAS);
}
if(jsonValue.containsKey(CODE_ALIAS)){
itemCode=jsonValue.getString(CODE_ALIAS);
}
}
}

double tempNum = 0;
try {
if (!StrKit.isBlank(itemNum)){
tempNum = Double.valueOf(itemNum);
}
}catch(Exception e) {

}

PrintLog printLog = new PrintLog();
printLog.setDataAuth(dataAuth);
printLog.setCreateUser(userId);
printLog.setId(uuid);
printLog.setPrintSource("1");
printLog.setPrintType(addType);
printLog.setTemplateId(labelId);    
printLog.setItemSn(itemSn);
/**
* 2021-1.7 zwm 增加物料料号
*/
printLog.setItemCode(itemCode);
printLog.setItemQty(new BigDecimal(tempNum));
printLog.setPrintConteent(labelVal);

daoSupport.insert(printLog);

if(StrKit.isNotBlank(itemSn)) {
	CoItemSnLog itemSnLog = new CoItemSnLog();
	itemSnLog.setDataAuth(dataAuth);
	itemSnLog.setCreateUser(userId);
	itemSnLog.setEmpName(userName);
	itemSnLog.setId(uuid);
	itemSnLog.setItemSn(itemSn);
	itemSnLog.setItemQty(new BigDecimal(tempNum));
List<Map> list;
// addType 1 条码重打  3 自定义打印
list=CommonMethod.getDictVal("PRINT_TYPE",addType);

itemSnLog.setOperateType(list.get(0).get("VAL").toString());
itemSnLog.setItemCode(itemCode);
//保存物料SN操作记录表
daoSupport.insert(itemSnLog);
}



} catch (Exception e) {
//BussLogger.productError(this.getClass(),e);
e.printStackTrace();
}
}
}

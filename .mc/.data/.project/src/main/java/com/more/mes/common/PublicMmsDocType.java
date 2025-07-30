package com.more.mes.common;

import com.more.buss.db.doctype.WmsDocType;

public class PublicMmsDocType extends WmsDocType {
	
	
	
	
	

	
public PublicMmsDocType(String dataAuth, String typeSn, String typeName, String docPrefix, String operateType,
        String erpDocType, String isInspection, String testStep, String sampLeType, String isHandover,
        String handoverWays, String isForbidDel, String isUpLoadErp, String isPdaDisplay,
        String isCrossAyth, String docSnRule, String isExcessReceive, String isExcessPick,
        String userId, String userName) {
	    // 调用父类的默认构造函数
	 super(); 
	    // 对父类的成员变量进行初始化
	 dataAuth = dataAuth;
	 typeSn = typeSn;
	 typeName = typeName;
	 docPrefix = docPrefix;
	 operateType = operateType;
	 erpDocType = erpDocType;
	 isInspection = isInspection;
	 testStep = testStep;
	 sampLeType = sampLeType;
	 isHandover = isHandover;
	 handoverWays = handoverWays;
	 isForbidDel = isForbidDel;
	 isUpLoadErp = isUpLoadErp;
	 isPdaDisplay = isPdaDisplay;
	 isCrossAyth = isCrossAyth;
	 docSnRule = docSnRule;
	 isExcessReceive = isExcessReceive;
	 isExcessPick = isExcessPick;
	 userId = userId;
	 userName = userName;
	    
	}
	
	
	
}



package com.more.mes.base.wms.stockmateria;



import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: BussStockMateria
 * @Description: 冻结解冻公共类
 * @author lgh
 * @date 2022-10-19 09:58:25
 */
public class BussStockMateria {

	@Transactional
	public Object removeInventoryItemSn(String dataAuth, String ItemSn,String emp) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String proc = "P_W_INVENTORY_REMOVE_SN"; //存储过程名
		//输入参数  inArgIndexValueMap
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, dataAuth); //组织机构
		inArgIndexValueMap.put(2, ItemSn);  //物料SN
		inArgIndexValueMap.put(3, emp); //获取语种
		inArgIndexValueMap.put(4, userPrincipal.getLocale()); 
		//输出参数outIndexTypeMap
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(5,Types.VARCHAR);
		Object[] res=ServiceFacade.getDaoSupport().executeProcedure(proc,inArgIndexValueMap,outIndexTypeMap);
		return res;		
	}
}

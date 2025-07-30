package com.more.mes.base.snconfigure.func;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.snconfigure.BussSnConfig;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 编码生成配置---获取所需的下拉框
 * @Description 编码生成配置---获取所需的下拉框
 * @ClassName AjaxGetNeedSel
 * @Author wzy
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2022-9-5 wzy 创建类
 * 
 */
public class AjaxGetNeedSel implements FuncService {
	
	private Logger logging = LoggerFactory.getLogger(This.class);

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		Map<Object, Object> map = new HashMap<Object, Object>();
		// 获取组织机构
		String requestPostData = context.getRequestPostData();
		Map<String, String> requsetMap = JsonKit.jsonToMap(requestPostData, String.class, String.class);
		// String dataAuth = context.getUserPrincipal().getDataAuth();
		String dataAuth = requsetMap.get("dataAuth");
		if (StrKit.isBlank(dataAuth)) {
			dataAuth = context.getUserPrincipal().getDataAuth();
		}
		try {
			List<Map<String, Object>> codeSegmentList = DBUtil.getDictVal("CODE_SEGMENT", "");
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				codeSegmentList = MapKeyToUpperCase.upperCaseMapList(codeSegmentList);
			}
			
			// FILL_TYPE
			List<Map<String, Object>> fillTypeList = DBUtil.getDictVal("FILL_TYPE", "");
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				fillTypeList = MapKeyToUpperCase.upperCaseMapList(fillTypeList);
			}
			
			// 获取条码生成变量进制类型数据
			List radixVariableList = BussSnConfig.getBarcodeVariables(1, dataAuth);
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				radixVariableList = MapKeyToUpperCase.upperCaseMapList(radixVariableList);
			}
			
			// 获取条码生成变量日期类型数据
			List nonRadixVariableList = BussSnConfig.getBarcodeVariables(2, dataAuth);
			if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
				nonRadixVariableList =  MapKeyToUpperCase.upperCaseMapList(nonRadixVariableList);
			}
			
			map.put("codeSegmentList", codeSegmentList);
			map.put("radixVariableList", radixVariableList);
			map.put("nonRadixVariableList", nonRadixVariableList);
			map.put("fillTypeList", fillTypeList);
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("获取下拉框信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取下拉框信息失败", "default_module"));
		}

		return (T) Result.success(map);
	}

}

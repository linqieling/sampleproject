
package com.more.mes.base.label.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 获取btw数据同步到客户端
 * @Description 获取btw数据同步到客户端
 * @ClassName GetBartenderFileServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetBartenderFileServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		String jsoStr = context.getRequestPostData(request);
		JSONObject jsonObject = new JSONObject(jsoStr);
		String type = jsonObject.optString("type");
		String base64 = null;
		Map<String, String> map1 =new HashMap<String, String>();
		try {
			
		
		if(type.equals("1")) {
			//单个btw数据同步
			String id = jsonObject.optString("dataId");
			//获取单个数据
			String sql="select MODEL_FILE,LABEL_NAME from T_CO_LABEL_TEMPLATE where id = ?";
			Map<String, Object> map = context.getDaoSupport().queryForMap(sql, new Object[] {id});
			//将文件转换为base64字符串
			base64 = getBase(map);
			map1.put("base64",base64);
			map1.put("labelName",(String) map.get("LABEL_NAME"));
			map1.put("returnMsg", "addSucc");	
		}			
		} catch (Exception e) {
			map1.put("returnMsg", "addError" + e.getMessage());
			log.error(e);
			return DataUtils.fail(new JSONObject(map1).toString());
		}
		
		String alertMsg = "同步btw模板成功";
		map1.put("alertMsg", (String) CommonMethod.msgPopData(alertMsg).get("alertMsg"));
		map1.put("title", (String) CommonMethod.msgPopData(alertMsg).get("title"));
		map1.put("width", (String) CommonMethod.msgPopData(alertMsg).get("width"));
		map1.put("height", (String) CommonMethod.msgPopData(alertMsg).get("height"));
		map1.put("time", (String) CommonMethod.msgPopData(alertMsg).get("time"));
		return DataUtils.success(new JSONObject(map1).toString());
	}
    
	public String getBase(Map<String, Object> map) {
		String  base64 = null;
		try {
			String filePath= map.get("MODEL_FILE") + "";
			
//			InputStream inputStream = new FileInputStream(new File(filePath));
			InputStream inputStream  = ServiceFacade.getStorageService().openPublicInputStream(filePath);
		       //byte数组用于存放图片字节数据
	        byte[] buff = new byte[inputStream.available()];
	        inputStream.read(buff);
	        inputStream.close();
	       
	        base64 = Base64.getEncoder().encodeToString(buff);
	         if ( base64.indexOf(";base64,")!=-1) {
		    	  base64=StringUtils.substring(base64, base64.indexOf(";base64,") + 8);
			  }
		} catch (Exception e) {
			log.error(e);
			return DataUtils.fail("同步btw模板失败" + e.getMessage());
		}
		return base64;
	}
}


package moredev.wisapp.mobilefactorymode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
 * 用户设置数据
 * @author 李长斌
 * 2023-05-29
 */
public class UserMessageFactory implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		Map<String, Object> resMap = new HashMap<String, Object>();
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String selectedId =StrKit.toString(requestMap.get("selectedId")); //  一、初始化  二、点击车间带出线别
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		try {
			Map<String, Object> dataMap = new HashMap<String, Object>();
			
			if(StrKit.isBlank(selectedId)) {  //初始化返回车间，检测阶别，仓库
			    List<Map> listWorkShop = new ArrayList<Map>();
			    List<Map> listTestStep = new ArrayList<Map>();
			    List<Map> listWms = new ArrayList<Map>();
	
			    
			    List<Map<String, Object>> sqlForWorkShop=dataBaseUtils.selectAllWorkShop(dataAuth); //获取当前组织机构下所有车间
			    List<Map<String, Object>> sqlForTestStep=dataBaseUtils.selectAllTestStep(); //获取检测阶别
			    List<Map<String, Object>> sqlForWms=dataBaseUtils.selectAllWms(dataAuth); //获取仓库
	
	
				if(sqlForWorkShop.size()!=0) {
				     Map mMapWork=new HashMap();
                     
				     mMapWork.put("text","请选择"); 
				     mMapWork.put("value","");
			    	 listWorkShop.add(mMapWork);
                     
	
					for(int i=0;i<sqlForWorkShop.size();i++) {
						mMapWork=new HashMap();
						String areaName=sqlForWorkShop.get(i).get("AREA_NAME").toString();
						String id=sqlForWorkShop.get(i).get("ID").toString();
						mMapWork.put("text",areaName); 
						mMapWork.put("value",id);
						listWorkShop.add(mMapWork);
					}
				}
				
				
				if(sqlForTestStep.size()!=0) {
				     Map mMapStep=new HashMap();
                     
				     mMapStep.put("text","请选择"); 
				     mMapStep.put("value","");
				     listTestStep.add(mMapStep);
                     
	
					for(int i=0;i<sqlForTestStep.size();i++) {
						mMapStep=new HashMap();
						String testStep=sqlForTestStep.get(i).get("VALUE").toString();
						String id=sqlForTestStep.get(i).get("CODE").toString();
						mMapStep.put("text",testStep); 
						mMapStep.put("value",id);
						listTestStep.add(mMapStep);
					     
					}
				}
				
				if(sqlForWms.size()!=0) {
				     Map mMapWms=new HashMap();
                     
				     mMapWms.put("text","请选择"); 
				     mMapWms.put("value","");
			    	 listWms.add(mMapWms);
                     
					for(int i=0;i<sqlForWms.size();i++) {
						mMapWms=new HashMap();
						String wms=sqlForWms.get(i).get("AREA_NAME").toString();
						String id=sqlForWms.get(i).get("ID").toString();
						mMapWms.put("text",wms); 
						mMapWms.put("value",id);
						listWms.add(mMapWms);
					}
				}
				dataMap.put("areaCar", listWorkShop); 
				dataMap.put("checkRank", listTestStep);
				dataMap.put("storage", listWms);
			
			}else if(selectedId!=null) {  //返回对应车间下的线体
				List<Map> listLine = new ArrayList<Map>();
				List<Map<String, Object>> sqlForLine=dataBaseUtils.selectLineByWorkGroupId(dataAuth,selectedId); //获取仓库
				
				if(sqlForLine.size()!=0) {
				     Map mMapLine=new HashMap();
                     
				     mMapLine.put("text","请选择"); 
				     mMapLine.put("value","");
				     listLine.add(mMapLine);
                     
					for(int i=0;i<sqlForLine.size();i++) {
						mMapLine=new HashMap();
						String line=sqlForLine.get(i).get("AREA_NAME").toString();
						String id=sqlForLine.get(i).get("ID").toString();
						mMapLine.put("text",line); 
						mMapLine.put("value",id);
						listLine.add(mMapLine);
					}
				}
				dataMap.put("line", listLine); 
			}
			List<Map> indexList=new ArrayList();
			
			indexList.add(dataMap);
			
			Map resultMap = new HashMap();
			
//			resultMap.put("json", "{\"data\":{\"indexList\":" + CommMethod.toJson(indexList) + "}}");
			resultMap.put("indexList",indexList);
			return Result.success(resultMap);
		}catch(Exception e) {
//			e.printStackTrace();
			logging.error("用户设置数据接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户设置数据")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
	}
}

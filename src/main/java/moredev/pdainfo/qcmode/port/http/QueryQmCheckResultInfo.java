
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import net.bytebuddy.asm.Advice.This;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
  * 根据SN查检验项目结果
 * @author lcb
 * @Date 2022年11月2日
 */
public class QueryQmCheckResultInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		HttpServletRequest request = context.getRequest();
		String requestInfo = CommonMethod.paramsString(request, logging);
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 单据Id
		String docId = context.getRequest().getParameter("docId");
        String docNo = context.getRequest().getParameter("docNo");
        String itemSn = context.getRequest().getParameter("itemSn");
		//检验阶别
		String testStep = context.getRequest().getParameter("testStep");
		Map<String, Object> reMap = new HashMap<String, Object>(); 
            try {
            	//判断SN 是否在母本中
    			int count = dataBaseUtils.selItemSnByNo(docId, dataAuth, itemSn);
    			if (count<1) {
    				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("物料SN不在母本中"));
    			}
    			
    			//IQC抽样验证
    			if("1".equals(testStep)) {
    				//是否抽样
    				count = InspectionDao.checkSampleFlag(dataAuth);
    				if (count > 0) {
    					count = InspectionDao.checkItemSnSampleFlag(docId, dataAuth, itemSn);
    					if (count == 0) {
    						return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("物料SN未抽样"));
    					}
    				}	
    			}
    			
    			//如果为FQC需要校验该检验单方案配置的回流工序是否在该SN的工艺流程里 。若方案存在关联产品，则只能关联产品进行检验 2022.11.07 yy
    			if(testStep.equals("2")) {
    				//校验检验配置回流工序是否存在于产品工艺流程工序
    				int checkCount = InspectionDao.checkFqcConfigGroup(docNo, dataAuth, itemSn);
    				if (checkCount == 0) {
    						return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("该检验配置回流工序不存在当前产品工艺流程中"));
    				}
    				//是否维护关联产品
    				checkCount = InspectionDao.checkFqcConfigProExist(docNo, dataAuth);
    				//存在关联产品
    				if (checkCount > 0) {
    					//当前检验产品是否属于检验配置的关联产品
    					checkCount = InspectionDao.checkFqcConfigPro(docNo, dataAuth, itemSn);
    					if (checkCount == 0) {
    						return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("输入的SN非当前检验配置关联产品"));
    					}
    				}
    			}
    			
    			//获取检验项目结果表信息
    			List<Map<String, Object>> list = InspectionDao.getInsItemInfo(docId, dataAuth, itemSn,null);	
    			if(list==null||list.isEmpty()) {
    				// 获取检验项目中间表信息
    				list=InspectionDao.getMidItemInfo(docId, dataAuth);
    			}else {
    				for (int i = 0; i < list.size(); i++) {
    					Map<String, Object> insMap = InspectionDao.getErrorInfo(StrKit.toString(list.get(i).get("id")), dataAuth);
    					list.get(i).put("ERROR_CODE", StrKit.toString(insMap.get("ERROR_CODE")));
    					list.get(i).put("ERROR_NAME", StrKit.toString(insMap.get("ERROR_NAME")));
    					list.get(i).put("ERROR_LEVEL", StrKit.toString(insMap.get("ERROR_GRADE")));
    				}
    			}
    			
    			//获取母本信息
    			List<Map<String, Object>> preList = InspectionDao.getParentInfo(docId, dataAuth, itemSn, null);
    			Map<String, Object> map = new HashMap<String, Object>();
    			if (null!=preList && preList.size()>0) {
    				map = preList.get(0);
    			}
    			
    			reMap.put("insItem", list);
    			reMap.put("parentInfo",map);
    			resultMap.put("contents", reMap);
    			CommonMethod.addLogForPost(url, ip, port, requestInfo,
    					new Gson().toJson(Result.success(map)), request);
    			 return Result.success(resultMap);
            }catch(Exception e) {
            	logging.error("===========根据SN查检验项目结果异常开始===========");
    			logging.error("e=" + this.getClass(), e);
    			logging.error("===========根据SN查检验项目结果异常结束===========");
    			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("根据SN查检验项目结果失败"));
            }
//    		return Result.success(map);
		
	}
}
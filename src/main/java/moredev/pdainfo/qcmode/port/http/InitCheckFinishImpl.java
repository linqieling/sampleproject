
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.TableOperateLoger;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 新首检完成
 * @author 李长斌
 * 2024-11-07
 */
public class InitCheckFinishImpl implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(InitCheckFinishImpl.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		logger.error("进来:"+requestInfo);
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 用户名
		String userId = context.getRequest().getParameter("userId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
				
		// 检验单号Id
		String docId = context.getRequest().getParameter("docId");
		
		 MessageSource messageSource = ServiceFacade.getMessageSource();
	        // 检验结果
	        String testResult = "1";
	        // 不存在NG记录
	        int count = BussFAIInspection.checkFAISnNG(docId);
	        if (count > 0) {
	            testResult = "2";
	        }
	        logger.error("count===="+count);
	        Map<String, String> map = new HashMap<String, String>();
	        // 修改首件检验单信息
	        try {
	            editExamineFAIInfo(docId, "3", testResult,userId,name,dataAuth);
//	            CommonMethod.addLogForPost(url, ip, port, requestInfo,
//	    				new Gson().toJson(Result.success(map)), request);
	            map.put("msg",messageSource.getProText("检验成功", "default_module"));
	            return Result.success(map);
	        } catch (Exception e) {
	        	logger.error("检验保存失败："+ this.getClass(),e);
	        	map.put("msg",messageSource.getProText("检验失败", "default_module"));
	            return Result.fail(ResponseCode.BAD_REQUEST,map);
	        }
	}
	
	 /**
     * @Description:修改首件检验单信息
     * @Author: yy
     * @ChangeLog: 2021-7-27 yy 创建方法
     */
    public  void editExamineFAIInfo(String dataId, String status, String testResult, String userId, String name, String dataAuth) throws JsonProcessingException {
        QmFaiDocInfo qmFaiDocInfo = ServiceFacade.getDaoSupport().find(dataId, QmFaiDocInfo.class);
        qmFaiDocInfo.setTestResult(testResult);
        qmFaiDocInfo.setDocStatus(status);
        ServiceFacade.getDaoSupport().update(qmFaiDocInfo);
        TableOperateLoger.SaveTablerOperateLog(qmFaiDocInfo.getClass().getAnnotation(Table.class).value(), dataAuth,
        		userId, name, "1", JsonKit.toJson(qmFaiDocInfo),
                "moredev.pdainfo.qcmode.port.http.InitCheckFinishImpl", qmFaiDocInfo.getId(), "1");
	}
}

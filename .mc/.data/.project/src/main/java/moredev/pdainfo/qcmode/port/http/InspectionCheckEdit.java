
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDoc;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDocItem;
import net.bytebuddy.asm.Advice.This;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
 * IPQC检验编辑界面
 * @author 李长斌
 * 2023-07-28
 */
public class InspectionCheckEdit implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request=context.getRequest();
		String requestInfo = CommonMethod.paramsString(request);
		
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
		// 部门ID
		String deptId = context.getRequest().getParameter("deptId");
		//检验项目字符串
		String itemJsonString=context.getRequest().getParameter("itemJson");
		//检验项目字符串
		String itemJson="";
		//单据号
		String docNo = context.getRequest().getParameter("docNo");
		//单据ID
		String docId = context.getRequest().getParameter("docId");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空"));
		}
		
		if (StrKit.isEmpty(docNo)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据号不能为空"));
		}
		
		if (StrKit.isEmpty(docId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据号ID不能为空"));
		}
		
		try {
			try {
			itemJson = URLDecoder.decode(itemJsonString, "UTF-8");
			} catch (Exception e1) {
				logging.error("检验项目传值异常=" + itemJson + "," + (e1.getMessage() == null ? "" : e1.getMessage()));
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("检验项目传值有问题"));
			}
			
			QmIpqcDoc ipqcDoc = new QmIpqcDoc();
			ipqcDoc.setId(docId);
			ipqcDoc.setDocNo(docNo);
			ipqcDoc.setDeptId(deptId);
			ipqcDoc.setEditUser(userId);
			ipqcDoc.setEditTime(DateKit.currentTime());
			ipqcDoc.setDataAuth(dataAuth);
//			ipqcDoc.setAreaSn(areaSn);
			//后期需要看看是否有改动
			ipqcDoc.setStatus("3");
//			ipqcDoc.setModelCodeId(itemCodeId);
			ipqcDoc.setDataVersion(1L);
			ipqcDoc.setCheckUser(userId);
			ipqcDoc.setCheckTime(DateKit.currentTime());
			
			DataBaseUtils dbUtil = new DataBaseUtils();
			//添加后返回的QmIpqcDoc对象
			dbUtil.editIpqcDoc(ipqcDoc);
			
			JSONArray itemArray = new JSONArray(itemJson);
			//遍历检验项列表
			for (int i = 0; i < itemArray.length(); i++) {
				String jsonString = itemArray.get(i).toString();
				Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
				//添加到巡检单据检验项目
				QmIpqcDocItem docItem = new QmIpqcDocItem();
//				if (null != requestMap.get("ID")) {
//					docItem.setTestItemId(requestMap.get("ID"));
//				}
				
				if (null != requestMap.get("ID")) {
					 docItem.setId(requestMap.get("ID"));
				}
				   
					docItem.setDeptId(deptId);
					docItem.setEditUser(userId);
					docItem.setEditTime(DateKit.currentTime());
					docItem.setDataAuth(dataAuth);
					docItem.setDocNo(docNo);
					if (null != requestMap.get("TEST_RESULT")) {
						docItem.setTestResult(requestMap.get("TEST_RESULT"));
					}
					
					if (null != requestMap.get("REMARK")) {
						docItem.setRemark(requestMap.get("REMARK"));
					}
					
					if (null != requestMap.get("ACTUAL_VALUE") && !StrKit.isAllBlank(requestMap.get("ACTUAL_VALUE"))) {
						docItem.setActualValue(new String(requestMap.get("ACTUAL_VALUE")));
					}
					
					docItem.setIpqcDocId(docId);
					dbUtil.editIpqcDocItem(docItem);
			}
			CommonMethod.addLogForPost(url, ip, port, requestInfo, "编辑检验单成功",request);
			return Result.success("编辑检验单成功");
		} catch (Exception e) {
			logging.error("IPQC编辑检验单json异常="  +itemJson);
			logging.error("IPQC编辑检验单异常="  + (e.getMessage() == null ? "IPQC编辑检验单异常" : e.getMessage()));
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("编辑检验单失败:")+e.getMessage());
		}
	}
}
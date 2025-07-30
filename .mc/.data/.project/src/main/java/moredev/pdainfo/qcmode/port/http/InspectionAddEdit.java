
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.barcode.GetSnService;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDoc;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDocItem;
import net.bytebuddy.asm.Advice.This;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IPQC添加检验单并编辑
 * @author 李长斌
 * 2023-07-26
 */
public class InspectionAddEdit implements IHttpService<Object> {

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
		// 巡检区域
		String areaSn = context.getRequest().getParameter("areaSn");
		// 料号ID
		String itemCodeId = context.getRequest().getParameter("itemCodeId");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
		// 部门ID
		String deptId = context.getRequest().getParameter("deptId");
		//检验项目字符串
		String itemJsonString=context.getRequest().getParameter("itemJson");
		//检验项目字符串
		String itemJson="";
		//单据号
		String docNo = "";	
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空"));
		}
		
		if (StrKit.isEmpty(areaSn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("巡检区域不能为空"));
		}
		
		if (StrKit.isEmpty(itemCodeId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("料号不能为空"));
		}
		
		try {
			try {
			itemJson = URLDecoder.decode(itemJsonString, "UTF-8");
			} catch (Exception e1) {
				logging.error("检验项目传值异常=" + itemJson + "," + (e1.getMessage() == null ? "" : e1.getMessage()));
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("检验项目传值有问题"));
			}
			
			GetSnService getSnService=new GetSnService();
			docNo = getSnService.getIPQCDocNum("DJ22", "", userId, dataAuth);
			if (docNo == null || docNo.equals("")) {
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据号生成有问题"));
			}
			
			QmIpqcDoc ipqcDoc = new QmIpqcDoc();
			ipqcDoc.setId(IdKit.simpleUUID());
			ipqcDoc.setDocNo(docNo);
			ipqcDoc.setDeptId(deptId);
			ipqcDoc.setCreateUser(userId);
			ipqcDoc.setCreateTime(DateKit.currentTime());
			ipqcDoc.setDataAuth(dataAuth);
			ipqcDoc.setAreaSn(areaSn);
			//后期需要看看是否有改动
			ipqcDoc.setStatus("3");
			ipqcDoc.setModelCodeId(itemCodeId);
			ipqcDoc.setDataVersion(1L);
			
			DataBaseUtils dbUtil = new DataBaseUtils();
			//添加后返回的QmIpqcDoc对象
			QmIpqcDoc newIpqcDoc=dbUtil.addIpqcDoc(ipqcDoc);
			
			if (newIpqcDoc ==null) {
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("添加检验单失败"));
			}

			JSONArray itemArray = new JSONArray(itemJson);
			//遍历检验项列表
			for (int i = 0; i < itemArray.length(); i++) {
				String jsonString = itemArray.get(i).toString();
				Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
				//添加到巡检单据检验项目
				QmIpqcDocItem docItem = new QmIpqcDocItem();
				if (null != requestMap.get("ID")) {
					docItem.setTestItemId(requestMap.get("ID"));
				}
				    docItem.setId(IdKit.simpleUUID());
					docItem.setDeptId(deptId);
					docItem.setCreateUser(userId);
					docItem.setCreateTime(DateKit.currentTime());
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
					
					docItem.setIpqcDocId(newIpqcDoc.getId());
					dbUtil.addIpqcDocItem(docItem);
			}
			CommonMethod.addLogForPost(url, ip, port, requestInfo, "添加检验单成功",request);
			return Result.success("添加检验单成功");
		} catch (Exception e) {
			logging.error("IPQC添加检验单json异常="  +itemJson);
			logging.error("IPQC添加检验单并编辑异常="  + (e.getMessage() == null ? "" : e.getMessage()));
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("添加检验单失败:")+e.getMessage());
		}
	}
}
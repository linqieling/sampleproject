
package moredev.pdainfo.invmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
  * 待盘点单的容器物料信息
 * @author lcb
 * @Date 2022年10月14日
 */
public class ContainerInvMatInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 容器SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 盘点单号
		String docNo = context.getRequest().getParameter("docNo");
		// 仓库
		String whCode = context.getRequest().getParameter("whCode");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
				
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空", languageType));
		}
		
		if (StrKit.isEmpty(userId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户ID不能为空", languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空", languageType));
		}
		
		if (StrKit.isEmpty(docNo)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("盘点单号不能为空", languageType));
		}
		
		Map<String,Object> resultMap=new HashMap<String,Object>();
		DataBaseUtils dbUtil = new DataBaseUtils();
		
		//查询是否开启了需要启用库管员盘点管控配置
		List<Map<String,Object>> controlList=dbUtil.checkControlInvtenroty(dataAuth);
		if (controlList!=null && controlList.size()>0) {
			String controlValue=(String) controlList.get(0).get("VR_VALUE");
			//0:不启用|1:启用
			if (controlValue.equals("1")) {
				//查询是否开启了需要启用库管员盘点管控配置
				List<Map<String,Object>> userControlList=dbUtil.checkUserControlInvtenroty(userId,dataAuth);
				if (userControlList==null || userControlList.size()==0) {
					return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("该用户没有库管员盘点管控权限",languageType));
				}
			}
		}
		
		List<Map<String, Object>> list = dbUtil.getContainerInvMatInfoList(itemSn,docNo,dataAuth,whCode);
		
		if (list!=null) {
			for (int i = 0; i < list.size(); i++) { 
				Map<String, Object> itemMap=list.get(i);
				//2:暗盘
				if (itemMap.get("INV_MODE").toString().equals("2")) {
					itemMap.put("STOCK_QTY", "*");
				}
			}
		}
		resultMap.put("contents", list);
		Map<String,Object> countMap=new HashMap<String,Object>();
		if (list!=null && list.size()>0) {
			int count = list.size();
			int doCount = count - (int) list.stream().filter(x -> "1".equals(x.get("INV_STATUS").toString())).count();// 已盘点数量
			countMap.put("count", count);
	        countMap.put("doCount", doCount);
		}else {
			 countMap.put("count", 0);
		     countMap.put("doCount", 0);
		}
//		//获取盘点单的SN数量
//		int count =dbUtil.getContainerInvMatInfoCount(docNo, itemSn, dataAuth);
//		int doCount = count - (int) list.stream().filter(x -> "1".equals(x.get("INV_STATUS").toString())).count();// 已盘点数量
        resultMap.put("contentmap", countMap);
		return Result.success(resultMap);
	}
}

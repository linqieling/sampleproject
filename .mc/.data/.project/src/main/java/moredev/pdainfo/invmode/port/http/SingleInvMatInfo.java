
package moredev.pdainfo.invmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 盘点作业个体盘点物料SN信息
 * @author lcb
 * @Date 2022年10月17日
 */
public class SingleInvMatInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logger = LoggerFactory.getLogger(this.getClass());
		MessageSource source=ServiceFacade.getMessageSource();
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
				// 仓库ID
				String whId = context.getRequest().getParameter("whId");
				// 用户ID
				String userId = context.getRequest().getParameter("userId");
				// 仓库SN
				String whCode = context.getRequest().getParameter("whCode");
						
				if (StrKit.isEmpty(name)) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
				}
				
				if (StrKit.isEmpty(userId)) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户ID不能为空", "pda_info"));
				}

				if (StrKit.isEmpty(languageType)) {
					languageType = "zh_CN";
				}

				if (StrKit.isEmpty(dataAuth)) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
				}
				
				if (StrKit.isEmpty(docNo)) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("盘点单号不能为空", "pda_info"));
				}
				
				Map<String,Object> resultMap=new HashMap<String,Object>();
				DataBaseUtils dbUtil = new DataBaseUtils();
				
				try {
					Object[] list = dbUtil.checkInventorySN(itemSn, docNo, dataAuth, name, whCode, languageType);
					for (int i = 0; i < list.length; i++) {
						logger.error("数据有:"+list.length+",条,当前"+i+"值:"+StrKit.toString(list[i]));
					}
					String msgres = (String)  list[3]; // 结果
					String existsSn = (String) list[0];// 物料SN是否在库存内（1、是 2、否）
					String defaultInput = (String) list[1];// 是否默认输入
					defaultInput = defaultInput == null ? "" : defaultInput;
					
//					//existsSn==1时 需要再次查下sql
//					if (existsSn.equals("1")) {
//						List<Map<String,Object>> detailList=dbUtil.checkDetailInvtenroty(itemSn,docNo,dataAuth, whCode);
//						if (detailList==null || detailList.size()==0) {
//							return Result.fail(ResponseCode.BAD_REQUEST, "库存物料不存在");
//						}
//					}
					String message="";
					if (msgres.startsWith("OK")) {
						message = msgres.replace("OK:", "");
					} else {
						message = msgres.replace("NG:", "");
						logger.error("message值:"+message);
						return Result.fail(ResponseCode.BAD_REQUEST, message);
					}
					
					//查询是否开启了需要启用库管员盘点管控配置
					List<Map<String,Object>> controlList=dbUtil.checkControlInvtenroty(dataAuth);
					if (controlList!=null && controlList.size()>0) {
						String controlValue=(String) controlList.get(0).get("VR_VALUE");
						//0:不启用|1:启用
						if (controlValue.equals("1")) {
							//查询是否开启了需要启用库管员盘点管控配置
							List<Map<String,Object>> userControlList=dbUtil.checkUserControlInvtenroty(userId,dataAuth);
							if (userControlList==null || userControlList.size()==0) {
								return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("NG:非当前物料库管员不能盘点当前物料", "pda_info"));
							}
						}
					}
					
					Map<String,Object> contentMap=new HashMap<String,Object>();
					contentMap.put("res", msgres);
					contentMap.put("existsSn", existsSn);
					contentMap.put("defaultInput", defaultInput);
					resultMap.put("contentmap", contentMap);
				} catch (Exception e) {
					return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
				}
				return Result.success(resultMap);
	}
}
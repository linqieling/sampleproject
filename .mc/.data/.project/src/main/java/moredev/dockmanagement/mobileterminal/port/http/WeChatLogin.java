
package moredev.dockmanagement.mobileterminal.port.http;

import java.io.IOException;

import org.json.JSONObject;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

import moredev.dockmanagement.mobileterminal.utils.AESUtils;
import moredev.dockmanagement.mobileterminal.utils.WeChatRequestUtil;

/**
 * 微信登录接口，根据前端传入的JScode去微信服务端获取
 * 
 * @author 黄琦杰 2023-12-19
 */
public class WeChatLogin implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		try {
			String strJson = context.parseRequestBodyAsJson();
			if (StrKit.isBlank(strJson)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("参数异常", "default_module"));
			}
			JSONObject requestJo = new JSONObject(strJson);
			// 解密
//			Map<String, Object> baseMap = JsonKit.jsonToMap(strJson, String.class, Object.class);
			String contentCrypto = requestJo.optString("code");
			if (StrKit.isBlank(contentCrypto)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("code不能为空", "default_module"));
			}
			String content = "";
			try {
				content = AESUtils.aesDecrypt(contentCrypto, AESUtils.KEY);
			} catch (Exception e) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("解密参数失败", "default_module"));
			}
			if (StrKit.isBlank(content)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("参数解析异常,code解析为空", "default_module"));
			}
			return WeChatRequestUtil.getWXUnionId(content);
		} catch (IOException e) {
			BussLogger.productInfo(this.getClass(), e.toString());
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
	}

}

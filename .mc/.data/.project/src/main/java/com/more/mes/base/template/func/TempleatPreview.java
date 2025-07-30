
package com.more.mes.base.template.func;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;

import java.io.File;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import javax.imageio.stream.FileImageOutputStream;
import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.template.dao.BussCodePrintDao;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.common.utils.tools.DataUtils;

import net.bytebuddy.asm.Advice.This;

/**
 * 条码打印预览
 * 
 * @author 罗青寒
 *
 */
public class TempleatPreview implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	private final Logger log = LoggerFactory.getLogger(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	String jsoStr = context.getRequestPostData(request);
    	JSONObject jsonObject = new JSONObject(jsoStr);
    	//获取配置文件中存储图片的路径
    	PropertiesParamService paramService = context.getPropertiesParamService();
    	String propertyUrl = paramService.getProperty("app.storage.path");
    	try {
    		BussTemplateDao bussTemplateDao = new BussTemplateDao();
    		String labelId = jsonObject.optString("labelId");
    		List<Map<String,Object>> printLable = bussTemplateDao.getPrintLableInfo(labelId, context);
    		Map<String, Object> map = printLable.get(0);
    		String url = map.get("SAMPLE_MAP").toString();
    		String filePath = propertyUrl+"/"+url;
    		InputStream openPublicInputStream = ServiceFacade.getStorageService().openPublicInputStream(url);
    		//log.error("下载地址为1：======================================{}", openPublicInputStream);
    		String readInputStream = FileUtil.readInputStream(openPublicInputStream);
    		//log.error("下载地址为2：======================================{}", readInputStream);
    		System.out.println(filePath);
    		return (T)Result.success(readInputStream);
		} catch (Exception e) {
			// TODO: handle exception
			log.error(e.getMessage());
			return (T) e.getMessage();
		}
	}
}

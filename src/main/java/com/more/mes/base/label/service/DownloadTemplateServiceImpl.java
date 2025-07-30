
package com.more.mes.base.label.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.common.utils.mdfive.MD5Util;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 标签模板管理--下载模板
 * @Description 下载模板
 * @ClassName DownloadTemplateServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class DownloadTemplateServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(DownloadTemplateServiceImpl.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		//HttpServletRequest request = context.getRequest();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		
		Map<String, String> dataMap = DataUtils.getDataByWeb(context);
		String tempId = DataUtils.getString(dataMap, "downloadId");
		if(tempId==null||"".equals(tempId)) {
			tempId = context.getRequest().getParameter("downloadId");
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		BufferedWriter bw = null;// 创建缓冲流
		String zipPath = null;
		PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();
		// 模板名称
		String laberName;
     
		try {
			// 模板数据
			BussTemplateDao bussTemplate = new BussTemplateDao();
			Map<String, Object> tempMap = bussTemplate.getLabelInfobyDown(tempId,context);
			if (null != tempMap && tempMap.size() > 0) {
				List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
				list.add(tempMap);
				resMap.put("temp", list);
			} else {
				return DataUtils.fail("模板不存在");
			}
			laberName = String.valueOf(tempMap.get("labelname"));
			// 预览图数据
			String thumb = "";
			if (StringUtils.isNotBlank(tempMap.get("samplePic") + "")) {
				// 图片地址转换为base64编码字符串
				InputStream inStream = ServiceFacade.getStorageService().openPublicInputStream(tempMap.get("samplePic").toString());
				thumb = FileUtil.readInputStream(inStream);
			}
			resMap.put("thumb", thumb);
			// 获取数据项
			List<Map<String, Object>> dataItemList = bussTemplate.getDataItemsbyDown(tempId, context);
			resMap.put("list", dataItemList);
			// 获取数据项数据源
			List<Map<String, Object>> MoresourceList = bussTemplate.getLabelMoresourcebyDown(tempId, context);
			resMap.put("subSourceList", MoresourceList);
			// 获取模板数据源
			List<Map<String, Object>> dataSourcList = bussTemplate.getDataSourcebyDown(tempId, context);
			resMap.put("dataSourcList", dataSourcList);
			//获取数据项配置
			List<Map<String, Object>> configureList = bussTemplate.getLabelDataconfigureList(tempId, dataAuth, null, "1",context);
			resMap.put("configureList", configureList);
			JSONObject jsonObject = new JSONObject(resMap);
			String json = jsonObject.toString();
			// url
			zipPath = propertiesParamService.getProperty("app.storage.path") + MCConstants.TEMPLATE_ZIP_TEMPORARY_PATH;
			zipPath = zipPath + tempId;
			// 创建指定目录和文件名称的文件对象
			File file = new File(zipPath, "json.json");
			// 校验文件是否存在
			FileUtil.chenkFile(file, zipPath);
			bw = new BufferedWriter(new FileWriter(file));
			// 把内容写入临时文件中
			bw.write(json);
			// 此处不能删除，要关闭一次 不关闭无法写入内容 导致压缩包内文件无内容
			bw.flush();
			bw.close();
			MD5Util.generateMD5File(zipPath + File.separator + "json.json");
			file = new File(zipPath + File.separator + "img");
			// 校验文件是否存在
			FileUtil.chenkFile(file, zipPath + File.separator + "img");
			// 模板labcss的图片路劲
			String realPath = propertiesParamService.getProperty("app.storage.path") + MCConstants.TAGTEMPLATEPTHOTO_PATH + tempId;
			//File src = new File(realPath);
           File src = new File(propertiesParamService.getProperty("app.storage.path") +tempMap.get("samplePic").toString());
       
			// 拷贝文件
			try {
				if (src.exists()) {
					//FileHelper.dirCopy(realPath, zipPath + File.separator + "img");
					//FileUtils.copyDirectory(new File(realPath), new File(zipPath + File.separator + "img"));
				    // FileHelper.dirCopy(Constants.getWEB_ROOT_PATH()+tempMap.get("samplePic").toString(), zipPath + File.separator + "img");
					FileUtils.copyFileToDirectory(src, new File(zipPath + File.separator + "img"));
                
                }
			} catch (IOException e) {
				e.printStackTrace();
				log.error(e);
				return DataUtils.fail("拷贝图片失败" + e.getMessage());
			}
			// 将目标文件压缩为ZIP并下载
			FileUtil.zip(zipPath,context.getResponse(), laberName);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("下载模板失败" + e.getMessage());
		} finally {
			FileUtil.deleteDirectory(propertiesParamService.getProperty("app.storage.path") + MCConstants.TEMPLATE_ZIP_TEMPORARY_PATH);
			// 调用关闭流方法
			FileUtil.ioClose(bw);
		}
		return null;
	}
}

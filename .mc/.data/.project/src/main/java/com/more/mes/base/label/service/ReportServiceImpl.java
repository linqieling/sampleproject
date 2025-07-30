
package com.more.mes.base.label.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.storage.StorageService;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.fw.common.tools.IdKit;

/**
 * @Title 获取预览等按钮的数据
 * @Description 获取预览等按钮的数据
 * @ClassName ReportServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-27 yuqian 创建类
 */
public class ReportServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			Map<String, Object> dataMap = DataUtils.getAddData(context);
			// 用于保存设计模板或打开报表模板
			// 从模板文件读入模板数据,为演示方便，模板数据放在templates目录下
			String settingsID = DataUtils.getMapString(dataMap, "settingsID");
			String json = "";
			Map<String, Object> sessionedid = new HashMap<String, Object>();
			;
			String how = DataUtils.getMapString(dataMap, "how");
			if (how.equals("sessioned")) {
				// 打印获取-labelcss内容
				String type = DataUtils.getMapString(dataMap, "type");
				String templatetext = DataUtils.getMapString(dataMap, "template");
				// 预览内容
				sessionedid = SessionedReportCacheServiceImpl.set(templatetext, type, "1");
				json = new JSONObject(sessionedid).toString();
			} else if (how.equals("upload")) {
				if ("".equals(settingsID)) {
					String userId = context.getUserPrincipal().getUserId();
					String dataAuth = context.getUserPrincipal().getDataAuth();
					settingsID = IdKit.fastSimpleUUID();
					// 模板标签
					String labelName = DataUtils.getMapString(dataMap, "labelName");// 模板名称
					String labelSort = DataUtils.getMapString(dataMap, "labelSort");// 模板分类
					String isDocFlag = DataUtils.getMapString(dataMap, "isDocFlag");// 模板分类
					Date date = new Date();
					// 新建模板
					LabelTemplate labelTemplate = new LabelTemplate();
					labelTemplate.setId(settingsID);
					labelTemplate.setDataAuth(dataAuth);
					labelTemplate.setCreateUser(userId);
					labelTemplate.setCreateTime(date);
					labelTemplate.setLabelType("2");
					labelTemplate.setStatus("1");
					labelTemplate.setLabelName(labelName);
					labelTemplate.setLabelSort(labelSort);
					labelTemplate.setDocFlag(isDocFlag);
					labelTemplate.setSizeUnit("mm");
					DaoSupport daoSupport = context.getDaoSupport();
					daoSupport.insert(labelTemplate);
				}
				Map<String, Object> map = new HashMap<String, Object>();
				map.put("error_code", 0);
				map.put("error_message", "ok");
				map.put("tid", settingsID);
				// 保存模板内容--LABELCSS字段
				String templatetext = DataUtils.getMapString(dataMap, "template");
				// 模板宽
				String labWidth = DataUtils.getMapString(dataMap, "width");
				// 缩略图
				String imgBase64 = DataUtils.getMapString(dataMap, "imgBase64");
				// 模板高
				String labHeight = DataUtils.getMapString(dataMap, "height");

				// 标签宽
				String lWidth = DataUtils.getMapString(dataMap, "lWidth");
				// 标签长
				String lLength = DataUtils.getMapString(dataMap, "lLength");
				// 间距
				String verticalSpacing = DataUtils.getMapString(dataMap, "verticalSpacing");
				// 间距
				String horizontalSpacing = DataUtils.getMapString(dataMap, "horizontalSpacing");
				// 列
				String labelCol = DataUtils.getMapString(dataMap, "labelCol");
				// 行
				String labelRow = DataUtils.getMapString(dataMap, "labelRow");
				// 尺子宽距
				String rulerlWidth = DataUtils.getMapString(dataMap, "rulerlWidth");

				// 是否选装 1为旋转
				String rotateType = DataUtils.getMapString(dataMap, "rotateType");
				if (StringUtils.isBlank(rotateType) || !rotateType.trim().equals("1")) {
					rotateType = "0";
				}

				labHeight = labHeight.replace("mm", "");
				labWidth = labWidth.replace("mm", "");
				templatetext = SimpleEncryptServiceImpl.decryptCodes(templatetext);
				// start---start wly 修改图片上传方式
				String pngPath = MCConstants.TAGTEMPLATEPTHOTO_PATH + IdKit.fastSimpleUUID() + "." + "png";
				// 将字符串转换为byte数组
				byte[] decode = Base64.getDecoder()
						.decode(StringUtils.substring(imgBase64, imgBase64.indexOf(";base64,") + 8));
				InputStream inStream = new ByteArrayInputStream(decode);
				StorageService storageService = ServiceFacade.getStorageService();
				String sampleMap = storageService.uploadPublicFile(pngPath, inStream, true);

				String sql = "update t_co_label_template set edit_user = ?,edit_time = ?,label_length = ?,label_width = ?,l_length = ?,l_width = ?,"
						+ "vertical_spacing = ?,horizontal_spacing = ?,label_col = ?,label_row = ?,rulerl_width = ?,"
						+ "labelcss = ?,sample_map = ?,ROTATE_TYPE = ? where id = ?";
				context.getDaoSupport().executeSQL(sql, new Object[] { context.getUserPrincipal().getUserId(),
						new Date(), StringUtils.isBlank(labHeight) ? new BigDecimal(0) : new BigDecimal(labHeight),
						StringUtils.isBlank(labWidth) ? new BigDecimal(0) : new BigDecimal(labWidth),
						StringUtils.isBlank(lLength) ? new BigDecimal(0) : new BigDecimal(lLength),
						StringUtils.isBlank(lWidth) ? new BigDecimal(0) : new BigDecimal(lWidth),
						StringUtils.isBlank(verticalSpacing) ? new BigDecimal(0) : new BigDecimal(verticalSpacing),
						StringUtils.isBlank(horizontalSpacing) ? new BigDecimal(0) : new BigDecimal(horizontalSpacing),
						StringUtils.isBlank(labelCol) ? new BigDecimal(0) : new BigDecimal(labelCol),
						StringUtils.isBlank(labelRow) ? new BigDecimal(0) : new BigDecimal(labelRow),
						StringUtils.isBlank(rulerlWidth) ? new BigDecimal(0) : new BigDecimal(rulerlWidth),
						templatetext, sampleMap, rotateType, settingsID });
				json = new JSONObject(map).toString();
			}
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("ajaxString", json);
			return (T) Result.success(map);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("新增失败，失败原因为：" + e.getMessage());
		}
	}
}

package com.more.mes.base.label.dao;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.buss.db.templateconfiguration.CoLabelDataconfigure;
import com.more.buss.db.templateconfiguration.CoLabelDatasource;
import com.more.buss.db.templateconfiguration.CoLabelMoresource;
import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.buss.db.templateconfiguration.LabelTemplateKey;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.model.JdbcField;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.label.dto.FileModelDto;
import com.more.mes.base.label.model.entity.ViewLabelDataItems;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.common.utils.file.McFileHelper;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.print.PrintHelper;
import com.more.mes.util.resolve.MapKeyToUpperCase;

/**
 * @Title 标签模板公共类
 * @Description 标签模板数据库操作
 * @ClassName BussTemplate
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-4-1 yuqian 创建类
 */
public class BussTemplateDao {
	private final Log log = LogFactory.getLog(this.getClass());
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * @Description:判断文件名是否存在
	 * @Param: strFileName 文件名称
	 * @Param: labelType 文件类型
	 * @Param: 组织机构 文件类型
	 * @Return: count1 0--不存在，>0存在
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public int getTemplateId(String strFileName, String labelType, String dataAuth, ModelRequestContext context) {

		String sql1 = "select id from T_CO_LABEL_TEMPLATE where LABEL_NAME = ? and LABEL_TYPE = ? and data_auth = ?";
		List<Map<String, Object>> list = context.getDaoSupport().queryForMapList(sql1,
				new Object[] { strFileName, labelType, dataAuth });
		if (list == null) {
			return 0;
		}
		return list.size();
	}

	/**
	 * @Description:判断文件名是否存在
	 * @Param: strFileName 文件名称
	 * @Param: labelType 文件类型
	 * @Param: 组织机构 文件类型
	 * @Return: count1 0--不存在，>0存在
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public int getTemplateId(String strFileName, String labelType, String dataAuth, String id,
			ModelRequestContext context) {

		String sql1 = "select id from T_CO_LABEL_TEMPLATE where LABEL_NAME = ? and LABEL_TYPE = ? and data_auth = ? AND ID<> ? ";
		List<Map<String, Object>> list = context.getDaoSupport().queryForMapList(sql1,
				new Object[] { strFileName, labelType, dataAuth, id });
		if (list == null) {
			return 0;
		}
		return list.size();
	}

	/**
	 * @Description:获取标签模板数据
	 * @Param: delId 模板id
	 * @Return: temMap 标签模板数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public Map<String, Object> getTemplateInfo(String delId, ModelRequestContext context) {

		String templateSql = "SELECT T.ID,T.LABEL_NAME,T.SAMPLE_MAP FROM T_CO_LABEL_TEMPLATE T WHERE T.ID = ? ";
		List<Map<String, Object>> list = context.getDaoSupport().queryForMapList(templateSql, new Object[] { delId });
		if (list != null && list.size() > 0) {
			return list.get(0);
		}
		return null;
	}

	/**
	 * @Description:修改标签模板信息
	 * @Param: MlTemplate 标签模板信息实体类
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public void editMlTemplate(LabelTemplate labelTemplate, ModelRequestContext context) {

		String sql = "update T_CO_LABEL_TEMPLATE set EDIT_TIME = ?,EDIT_USER = ?";
		if (StringUtils.isNotBlank(labelTemplate.getDocFlag())) {
			sql += ",doc_flag = '" + labelTemplate.getDocFlag() + "'";
		}
		if (StringUtils.isNotBlank(labelTemplate.getLabelName())) {
			sql += ",LABEL_NAME = '" + labelTemplate.getLabelName() + "'";
		}
		if (StringUtils.isNotBlank(labelTemplate.getLabelSort())) {
			sql += ",LABEL_SORT = '" + labelTemplate.getLabelSort() + "'";
		}
		if (labelTemplate.getLabelRow() != null) {
			sql += ",LABEL_ROW = '" + labelTemplate.getLabelRow() + "'";
		}
		if (labelTemplate.getLabelCol() != null) {
			sql += ",LABEL_COL = '" + labelTemplate.getLabelCol() + "'";
		}
		if (labelTemplate.getHorizontalSpacing() != null) {
			sql += ",HORIZONTAL_SPACING = '" + labelTemplate.getHorizontalSpacing() + "'";
		}
		if (labelTemplate.getVerticalSpacing() != null) {
			sql += ",VERTICAL_SPACING = '" + labelTemplate.getVerticalSpacing() + "'";
		}
		if (labelTemplate.getLLength() != null) {
			sql += ",L_LENGTH = '" + labelTemplate.getLLength() + "'";
		}
		if (labelTemplate.getLWidth() != null) {
			sql += ",L_WIDTH = '" + labelTemplate.getLWidth() + "'";
		}
		if (StringUtils.isNotBlank(labelTemplate.getSampleMap())) {
			sql += ",SAMPLE_MAP = '" + labelTemplate.getSampleMap() + "'";
		}
		if (labelTemplate.getLabelLength() != null) {
			sql += ",LABEL_LENGTH = '" + labelTemplate.getSampleMap() + "'";
		}
		if (labelTemplate.getLabelWidth() != null) {
			sql += ",LABEL_WIDTH = '" + labelTemplate.getLabelWidth() + "'";
		}
		if (labelTemplate.getRulerlWidth() != null) {
			sql += ",RULERL_WIDTH = '" + labelTemplate.getRulerlWidth() + "'";
		}
		sql += " where id = ? and DATA_AUTH = ?";
		context.getDaoSupport().executeSQL(sql, new Object[] { new Date(), context.getUserPrincipal().getUserId(),
				labelTemplate.getId(), context.getUserPrincipal().getDataAuth() });
	}

	/**
	 * @Description:获取打印数据项
	 * @Param: labelId id
	 * @Param: 组织机构 文件类型
	 * @Return: itemList 打印数据项数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getTemplateList(String labelId, ModelRequestContext context) {

		String sql = "SELECT T.TEMPLATE_ID,T.DATA_ITEMS_NAME,T.DATA_ITEMS_ALIAS,T1.LABEL_TYPE FROM T_CO_LABEL_DATA_ITEMS T "
				+ "LEFT JOIN T_CO_LABEL_TEMPLATE T1 ON T1.ID=T.TEMPLATE_ID "
				+ "WHERE ( T.PICTURE_FLAG!='Y' OR T.PICTURE_FLAG IS NULL) AND T.TEMPLATE_ID = ? and t.data_auth = ?";
		return context.getDaoSupport().queryForMapList(sql,
				new Object[] { labelId, context.getUserPrincipal().getDataAuth() });
	}

	/**
	 * @Description:获取模板数据项配置信息表
	 * @Param: labelId id
	 * @Param: 组织机构 文件类型
	 * @Return: itemList 模板数据项配置信息表数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getLabelDataconfigureList(String labelId, String dataAuth, String itemAlias,
			String type, ModelRequestContext context) {
		String sql;
		List<Map<String, Object>> itemList;
		if ("1".equals(type)) {
			sql = "SELECT T.ID, T.TEMPLATE_ID,T.ITEM_ALIAS,T.COLUMN_NAME,T.list_source_flag,T.SQL_TEXT "
					+ "FROM T_CO_LABEL_DATACONFIGURE T WHERE T.TEMPLATE_ID=? and t.data_auth = ?";
			itemList = context.getDaoSupport().queryForMapList(sql, new Object[] { labelId, dataAuth });

		} else {
			sql = "select * from T_CO_LABEL_ITEM_DATASOURCE t WHERE T.TEMPLATE_ID = ? AND T.ITEM_ALIAS = ? and t.data_auth = ?";
			itemList = context.getDaoSupport().queryForMapList(sql, new Object[] { labelId, itemAlias, dataAuth });
		}

		return itemList;
	}

	/**
	 * @Description:下载模板- 获取标签主数据
	 * @Param:
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public Map<String, Object> getLabelInfobyDown(String labelId, ModelRequestContext context) {
		String sql = "select id,label_name as labelName,sample_map as samplePic,labelcss as template,"
				+ "label_length as labelLength,label_width as labelWidth,size_unit as unit,label_row as labelRow,"
				+ "label_col as labelCol,horizontal_spacing as horizontalSpacing,vertical_spacing as verticalSpacing,"
				+ "l_length as lLength,l_width as lWidth,doc_flag as isDocFlag,label_sort as labelSort,scm_id as scmId,rulerl_width as rulerlWidth  "
				+ "from T_CO_LABEL_TEMPLATE where id = ?";
		List<Map<String, Object>> list = context.getDaoSupport().queryForMapList(sql, new Object[] { labelId });
		if (list != null && list.size() > 0) {
			return list.get(0);
		}
		return null;
	}

	/**
	 * @Description:下载模板- 获取标签数据项
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getDataItemsbyDown(String labelId, ModelRequestContext context) {
		String sql = "select id as dataItemsId,data_items_alias as dataItemsAlias,data_items_name as dataItemsName,"
				+ "barcode_item as snFlag from T_CO_LABEL_DATA_ITEMS where TEMPLATE_ID = ? and data_auth = ?";
		return context.getDaoSupport().queryForMapList(sql,
				new Object[] { labelId, context.getUserPrincipal().getDataAuth() });
	}

	/**
	 * @Description:下载模板- 获取标签子集数据源
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getLabelMoresourcebyDown(String labelId, ModelRequestContext context) {
		String sql = "SELECT ID,ITEM_ALIAS, COLUMN_NAME, COLUMN_ALIAS, SOURCE_NAME, SQL_TEXT "
				+ "FROM T_CO_LABEL_MORESOURCE where TEMPLATE_ID = ? and data_auth = ?";
		return context.getDaoSupport().queryForMapList(sql,
				new Object[] { labelId, context.getUserPrincipal().getDataAuth() });
	}

	/**
	 * @Description:下载模板- 获取模板数据源
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getDataSourcebyDown(String labelId, ModelRequestContext context) {
		String sql = "SELECT ID,TEMPLATE_ID, CODE_ALIAS, NUM_ALIAS, SQL_TEXT FROM T_CO_LABEL_DATASOURCE where TEMPLATE_ID = ? and data_auth = ?";
		return context.getDaoSupport().queryForMapList(sql,
				new Object[] { labelId, context.getUserPrincipal().getDataAuth() });
	}

	/**
	 * @Description:获取模板数据
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getListTemplate(ModelRequestContext context) {
		String sql = "select t.ID,t.LABEL_NAME,t.STATUS,t.SAMPLE_MAP,LABEL_LENGTH,LABEL_WIDTH,SIZE_UNIT,"
				+ "T1.VALUE LABEL_SORT,t.PRINT_NUM,t.LABEL_TYPE,T.SCM_ID from t_co_label_template t "
				+ "LEFT JOIN SY_DICT_VAL T1 ON T1.CODE=T.LABEL_SORT AND T1.DICT_CODE='LABEL_SORT' "
				+ " where t.data_auth = '" + context.getUserPrincipal().getDataAuth() + "'";
		// TODO此处缺查询条件，看业务需要再加
		// TODO此处缺查询条件，看业务需要再加

		// String sqlWhere = " where 1=1 ";
		// List<Object> param = new ArrayList<Object>();
		// boolean queryFlag = true;
		// Map map = new HashMap();
		// for (QueryParamModel queryParamModel : list) {
		// if (StringUtils.isNotBlank(queryParamModel.getValue())) {
		// // 校验标签模板页面是否选择了模板类型做查询条件
		// if (queryParamModel.getQueryName().equals("LABEL_TYPE")) {
		// queryFlag = false;
		// }
		// sqlWhere += " AND T." + queryParamModel.getQueryName() +
		// queryParamModel.getQueryValue();
		//
		// }
		// }
		// // 标签分为两个页面 ，一个标签模板，只查云标签，banter模板 一个只查点点打印模板
		// String pageType = request.getParameter("pageType");
		// if (pageType.equals("moer")) {
		// String dataAuth = request.getParameter("dataAuth");
		// sqlWhere += " AND T.LABEL_TYPE ='2' ";
		// if (StringUtils.isNotBlank(dataAuth)) {
		// sqlWhere += " AND T.DATA_AUTH =:dataAuth ";
		// map.put("dataAuth", dataAuth);
		// }else {
		// sqlWhere += " AND T.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE
		// USER_ID=:userId)";
		// map.put("userId", modelAction.getUser().getId());
		// }
		// } else if (queryFlag) { // 校验标签模板页面是否选择了模板类型做查询条件，没选择 查询 不为点点打印的其余模板
		// sqlWhere += " AND T.LABEL_TYPE <>'2'";
		// }

		sql += " order by coalesce(t.edit_time,to_date('1996-1-1 10:00:00','yyyy-mm-dd hh24:mi:ss')) desc,t.LABEL_NAME ";
		return context.getDaoSupport().queryForMapList(sql);
	}

	/**
	 * @Description:下载模板- 获取模板数据源
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getPrintLable(String id, ModelRequestContext context) {
		String sql = "SELECT  T.LABEL_TYPE,T.MODEL_FILE,T.LABELCSS,T.SAMPLE_MAP FROM t_co_label_template T where t.id = ?";
		return context.getDaoSupport().queryForMapList(sql, new Object[] { id });
	}

	/**
	 * @Description:下载模板- 获取模板数据源
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public List<Map<String, Object>> getPrintLableInfo(String id, ModelRequestContext context) {
		String sql = "SELECT T.SAMPLE_MAP FROM t_co_label_template T where t.id = ?";
		return context.getDaoSupport().queryForMapList(sql, new Object[] { id });
	}

	/**
	 * @Description:校验模板认证是否存在
	 * @Param:
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public Map<String, Object> checkTemplateKey(ModelRequestContext context) {
		String sql = "SELECT ID FROM T_CO_LABEL_TEMPLATE_KEY ";
		return context.getDaoSupport().queryForMap(sql);
	}

	/**
	 * @Description:修改模板数据源信息表实体类
	 * @Param: MlTemplateKey 标签模板认证信息表实体类
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-1 yuqian 创建方法
	 */
	public int editTemplateKey(LabelTemplateKey mlTemplateKey, ModelRequestContext context) {
		try {
			String sql = "update T_CO_LABEL_TEMPLATE_KEY set EDIT_TIME = ?,EDIT_USER = ?,LIC_KEY = ? where id = ?";
			context.getDaoSupport().executeSQL(sql, new Object[] { mlTemplateKey.getEditTime(),
					mlTemplateKey.getEditUser(), mlTemplateKey.getLicKey(), mlTemplateKey.getId() });
			return 1;
		} catch (Exception e) {
			log.error("e");
			return 0;
		}
	}

	/**
	 * @Description:通过id或scmId 获取模板数据
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public Map<String, Object> getLabelInfobyIdOrScmId(String labelId, String scmId, String dataAuth,
			ModelRequestContext context) {
		String sql = "SELECT ID,SCM_ID FROM t_co_label_template WHERE (ID = ? OR SCM_ID=? ) AND DATA_AUTH=? ";
		List<Map<String, Object>> list = context.getDaoSupport().queryForMapList(sql,
				new Object[] { labelId, scmId, dataAuth });
		if (list != null && list.size() > 0) {
			return list.get(0);
		}
		return null;
	}

	/**
	 * @param temId 模板id
	 * @return
	 * @Description: 删除重复数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public void delTempInfo(String scmId, String dataAuth, ModelRequestContext context) {
		String sql = "SELECT SAMPLE_MAP,ID FROM t_co_label_template T WHERE (T.ID=? OR T.SCM_ID=?) ";
		String temId = "";
		List<Map<String, Object>> listTemplate;
		if (StringUtils.isNotBlank(dataAuth)) {
			sql += " AND T.DATA_AUTH=? ";
			listTemplate = context.getDaoSupport().queryForMapList(sql, new Object[] { scmId, scmId, dataAuth });
		} else {
			listTemplate = context.getDaoSupport().queryForMapList(sql, new Object[] { scmId, scmId });
		}
		if (null != listTemplate && listTemplate.size() > 0) {
			PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();
			String parentFile = propertiesParamService.getProperty("WEB_ROOT_PATH");
			// 删除 样例图（路径）
			if (StringUtils.isNotBlank(listTemplate.get(0).get("SAMPLE_MAP") + "")) {
				CommonMethod.deleteFolder(parentFile + listTemplate.get(0).get("SAMPLE_MAP"));
			}
			// 删除 样例图（路径）
			if (StringUtils.isNotBlank(listTemplate.get(0).get("ID") + "")) {
				temId = listTemplate.get(0).get("ID") + "";
			}
		}
		if (StringUtils.isNotBlank(temId)) {
			// 删除文件
			deleteFile(temId, context);
			// CommonMethod.deleteFolder(Constants.getWEB_ROOT_PATH()
			// +Constants.getWEB_ROOT_PATH() + MCConstants.TEMPLATE_IMG_PATH +
			// File.separator + temId);
			// 删除模板信息
			sql = "DELETE FROM t_co_label_template T WHERE ID=? ";
			context.getDaoSupport().executeSQL(sql, new Object[] { temId });

			// 删除标签模板数据项图 如果存在则删除
			// 删除数据项信息 ML_DATA_ITEMS
			sql = "DELETE FROM T_CO_LABEL_DATA_ITEMS T WHERE T.TEMPLATE_ID = ? AND T.DATA_AUTH = ?";
			context.getDaoSupport().executeSQL(sql, new Object[] { temId, dataAuth });
			// 删除包装规则 ML_PACKAGING_RULES
			// sql = "DELETE FROM ML_PACKAGING_RULES WHERE ITEM_LABEL_ID=?";
			// CommMethod.getBaseService().execSql(sql, new Object[] { temId });
			// 删除包装规则 ML_PACKAGING_RULES
			sql = "DELETE FROM T_CO_LABEL_MORESOURCE WHERE TEMPLATE_ID=? AND DATA_AUTH = ?";
			context.getDaoSupport().executeSQL(sql, new Object[] { temId, dataAuth });
		}

	}

	/**
	 * @Description: 删除文件 删除模板文件
	 * @Param: dataId
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public boolean deleteFile(String dataId, ModelRequestContext context) {
		// 新版本文件删除方法
		boolean issuccess = true;
		String filename = "";
		String savePath = "";
		String sql = "select SAMPLE_MAP  from T_CO_LABEL_TEMPLATE where ID = ?";
		List<Map<String, Object>> listMaps = context.getDaoSupport().queryForMapList(sql, new Object[] { dataId });
		if (null != listMaps && listMaps.size() > 0) {
			// 截取路径操作
			if (StrKit.isNotBlank(listMaps.get(0).get("SAMPLE_MAP") + "")) {
				filename = listMaps.get(0).get("SAMPLE_MAP").toString().substring(
						listMaps.get(0).get("SAMPLE_MAP").toString().lastIndexOf("/") + 1,
						listMaps.get(0).get("SAMPLE_MAP").toString().length());
				savePath = listMaps.get(0).get("SAMPLE_MAP").toString().substring(0,
						listMaps.get(0).get("SAMPLE_MAP").toString().lastIndexOf("/") + 1);
			}

			try {
				// 根据filename和savepath来进行删除
				// wx 2023-1-30修改，文件路径同步
				if (StrKit.isNotBlank(savePath) && StrKit.isNotBlank(filename)) {
					filename = FilePathKit.separatorsToSystem(savePath + File.separator + filename);
					McFileHelper.deleteFile(filename, savePath);
				}
			} catch (StorageException e) {
				// 报错既是保存失败
				issuccess = false;
			}
		}

		return issuccess;
	}

	/**
	 * @Description:删除模板数据源信息表
	 * @Param: id 模板id
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public Integer dellabelDatasource(String id, String delAlias, String dataAuth, ModelRequestContext context) {
		try {
			String delSql2 = "delete from T_CO_LABEL_DATASOURCE t where t.TEMPLATE_ID=? AND DATA_AUTH = ?";
			if (StringUtils.isNotBlank(delAlias)) {
				delSql2 += " AND ITEM_ALIAS=? ";
				context.getDaoSupport().executeSQL(delSql2, new Object[] { id, dataAuth, delAlias });
			} else {
				context.getDaoSupport().executeSQL(delSql2, new Object[] { id, dataAuth });
			}
			return 1;
		} catch (Exception e) {
			return 0;
		}

	}

	/**
	 * @Description:获取打印数据项信息表
	 * @Param: delId 模板id
	 * @Return: dataItemLs 获取配置信息数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-7 yuqian 创建方法
	 */
	public List<Map<String, Object>> getdataItemsInfo(String delId, String dataAuth) {

		String dataItemSql = "SELECT T.PICTURE_FLAG,T.PICTURE_PATH,DATA_ITEMS_ALIAS,DATA_ITEMS_NAME"
				+ " FROM T_CO_LABEL_DATA_ITEMS T WHERE T.TEMPLATE_ID = ? AND T.DATA_AUTH = ?";
		List<Map<String, Object>> dataItemLs = daoSupport.queryForMapList(dataItemSql,
				new Object[] { delId, dataAuth });
		return dataItemLs;
	}

	/**
	 * @Description: 删除文件 删除样例图
	 * @Param: dataId
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public boolean deleteFilePhoto(String dataId) {
		// 新版本文件删除方法
		boolean issuccess = true;
		String filename;
		String savePath;
		String sql = "select SAMPLE_MAP from T_CO_LABEL_TEMPLATE where ID = ?";
		List<Map<String, Object>> listMaps = daoSupport.queryForMapList(sql, new Object[] { dataId });
		// 截取路径操作
		filename = listMaps.get(0).get("SAMPLE_MAP").toString().substring(
				listMaps.get(0).get("SAMPLE_MAP").toString().lastIndexOf("/") + 1,
				listMaps.get(0).get("SAMPLE_MAP").toString().length());
		savePath = listMaps.get(0).get("SAMPLE_MAP").toString().substring(0,
				listMaps.get(0).get("SAMPLE_MAP").toString().lastIndexOf("/") + 1);
		try {
			McFileHelper.deleteFile(filename, savePath);
		} catch (StorageException e) {
			// 报错既是保存失败
			issuccess = false;
		}
		return issuccess;
	}

	/**
	 * @Description:删除模板数据项
	 * @Param: delId 模板id
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public Integer delMlDataItems(String delId, String dataAuth) {
		try {
			// 删除模板数据项
			String sql = "DELETE FROM T_CO_LABEL_DATA_ITEMS T WHERE T.TEMPLATE_ID = ? AND T.DATA_AUTH = ? ";
			daoSupport.executeSQL(sql, new Object[] { delId, dataAuth });
			// 删除模板数据项配置信息
			sql = "DELETE FROM T_CO_LABEL_TEMPLATE T WHERE T.ID = ? ";
			daoSupport.executeSQL(sql, new Object[] { delId });
			// 删除模板打印数据源信息
			sql = "DELETE FROM T_CO_LABEL_MORESOURCE T WHERE T.TEMPLATE_ID = ? ";
			daoSupport.executeSQL(sql, new Object[] { delId });
			return 1;
		} catch (Exception e) {
			log.error(e);
			return 0;
		}
	}

	/**
	 * @Description:获取标签模板详细数据
	 * @Param: delId 模板id
	 * @Return: temMap 标签模板数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public List<Map<String, Object>> getTemplateMsg(String id) {

		String templateSql = "SELECT to_char(T.CREATE_TIME,'yyyy-mm-dd hh24:mi:ss') as CREATE_TIMES, "
				+ " to_char(T.EDIT_TIME,'yyyy-mm-dd hh24:mi:ss') as EDIT_TIMES,T1.NAME AS CREATE_USERS,"
				+ " T2.NAME AS EDIT_USERS,T.SAMPLE_MAP_S,T.MODEL_FILE_S FROM T_CO_LABEL_TEMPLATE T "
				+ " LEFT JOIN SY_USER T1 ON T.CREATE_USER = T1.ID and t.data_auth = T1.data_auth LEFT JOIN SY_USER T2 ON T.EDIT_USER = T2.ID "
				+ " WHERE T.ID = ? ";
		List<Map<String, Object>> temMapList = daoSupport.queryForMapList(templateSql, new Object[] { id });
		return temMapList;
	}

	/**
	 * @Description:修改模板信息-名称-分类
	 * @Param: mlTemplate 模板信息实体类
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public void editMlTemplateSort(LabelTemplate labelTemplate) {
		String sql = "update T_CO_LABEL_TEMPLATE set edit_time = ?,edit_user = ?,LABEL_NAME = ?,LABEL_SORT = ? where id = ?";
		daoSupport.executeSQL(sql, new Object[] { labelTemplate.getEditTime(), labelTemplate.getEditUser(),
				labelTemplate.getLabelName(), labelTemplate.getLabelSort(), labelTemplate.getId() });
	}

	/**
	 * @Description:解析sql正确与否
	 * @Param: labelSql 解析sql正确与否，错误就抛异常
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public List<Map<String, Object>> analyseSql(String labelSql) {

		String fromSql = labelSql;
		fromSql = fromSql.toLowerCase();
		labelSql = labelSql.trim();
		labelSql = labelSql.toUpperCase();
		labelSql = labelSql.replaceAll("\\s{1,}", " ");
		labelSql = labelSql.replaceAll(";", "");
		labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
		String tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");
		String dbtype = FileUtil.getDBType();
		if (dbtype.equals("pg")) {
			labelSql = "SELECT * FROM (" + tempSql + ") as t limit 1";
		} else {
			labelSql = "SELECT * FROM (" + tempSql + ") WHERE ROWNUM=1";
		}

		List<Map<String, Object>> mList = daoSupport.queryForMapList(labelSql);
		// 解析查询的sql的字段名，目前没有对应的方法，参考思路，先根据 , 将

		if (mList == null || mList.size() == 0) {
			String fromSqlStr = fromSql.substring(fromSql.indexOf(" "));
			String splitSql = fromSqlStr.substring(0, fromSqlStr.indexOf("from"));
			Map<String, Object> columnMap = null;
			if (splitSql.indexOf(",") == -1) {
				columnMap = new HashMap<String, Object>();
				columnMap.put(splitSql.trim(), "");
				mList.add(columnMap);
			} else {
				String[] labelSqlStr = splitSql.split(",");
				for (String s : labelSqlStr) {
					columnMap = new HashMap<String, Object>();
					columnMap.put(s.trim(), "");
					mList.add(columnMap);
				}
			}
		}
		return mList;
	}

	/**
	 * @Description:解析sql正确与否
	 * @Param: labelSql 解析sql正确与否，错误就抛异常
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public List<JdbcField> checkAnalyseSql(String labelSql) {

		String fromSql = labelSql;
		fromSql = fromSql.toLowerCase();
		labelSql = labelSql.trim();
		labelSql = labelSql.toUpperCase();
		labelSql = labelSql.replaceAll("\\s{1,}", " ");
		labelSql = labelSql.replaceAll(";", "");
		labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
		String tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");
		String dbtype = FileUtil.getDBType();
		if (dbtype.equals("pg")) {
			labelSql = "SELECT * FROM (" + tempSql + ") as t limit 1";
		} else {
			labelSql = "SELECT * FROM (" + tempSql + ") WHERE ROWNUM=1";
		}

		List<JdbcField> mList = ServiceFacade.getDaoSupport().getJdbcFieldsBySql(labelSql, new Object[] {});
		// 解析查询的sql的字段名，目前没有对应的方法，参考思路，先根据 , 将

		return mList;
	}

	/**
	 * @Description:获取模板数据项配置信息表--打印数据项等信息
	 * @Param: labelId id
	 * @Param: 组织机构 文件类型
	 * @Return: map 模板数据项配置信息表数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public Map<String, Object> getLabelDataconfigureMap(String labelId, String dataAuth, String itemAlias,
			String type) {
		String sql2;
		Map<String, Object> map;
		if ("1".equals(type)) {
			sql2 = "SELECT T.SQL_TEXT AS \"SQL_TEXT\",T.CODE_ALIAS AS \"CODE_ALIAS\",T.NUM_ALIAS AS \"NUM_ALIAS\",T.ID AS \"ID\"  FROM T_CO_LABEL_DATASOURCE T WHERE T.TEMPLATE_ID=? AND T.DATA_AUTH = ?";
			map = daoSupport.queryForMap(sql2, new Object[] { labelId, dataAuth });
		} else {
			// 2020- 11-26 zqh
			String dbtype = FileUtil.getDBType();
			if (dbtype.equals("pg")) {
				sql2 = "SELECT T.SQL_TEXT AS \"SQL_TEXT\",t.id AS \"ID\" FROM T_CO_LABEL_DATACONFIGURE T WHERE T.TEMPLATE_ID=?  AND T.ITEM_ALIAS=? AND T.SQL_TEXT IS NOT NULL AND T.DATA_AUTH = ? LIMIT 1 ";

			} else {
				sql2 = "SELECT T.SQL_TEXT AS \"SQL_TEXT\" FROM T_CO_LABEL_DATACONFIGURE T WHERE T.TEMPLATE_ID=?  AND T.ITEM_ALIAS=? AND T.SQL_TEXT IS NOT NULL AND T.DATA_AUTH = ? ROWNUM=1";

			}
			map = daoSupport.queryForMap(sql2, new Object[] { labelId, itemAlias, dataAuth });
		}
		map = daoSupport.convertMapKey(map, MapKeyCaseType.UPPER);
		return map;
	}

	/**
	 * @Description:获取获取配置信息
	 * @Param: labelId id
	 * @Param: dataAuth 组织机构
	 * @Param: itemAlia 数据项名
	 * @Return: map 获取配置信息数据
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-8 yuqian 创建方法
	 */
	public Map<String, Object> getdataItemsMap(String id, String dataAuth, String itemAlia) {
		String sql = " SELECT BARCODE_ITEM , LABEL_COUNT FROM T_CO_LABEL_DATA_ITEMS "
				+ " WHERE  TEMPLATE_ID=? AND DATA_ITEMS_ALIAS=? AND DATA_AUTH = ? ";

		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] { id, itemAlia, dataAuth });
		return map;
	}

	/**
	 * @Description:获取获取配置信息
	 * @Param: labelId id
	 * @Param: dataAuth 组织机构
	 * @Param: itemAlia 数据项名
	 * @Param: barcodeItem 条码数据项标识
	 * @Param: labelCount 标签张数计算项
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-11 yuqian 创建方法
	 */
	public void editDataItem(String barcodeItem, String labelCount, String id, String itemAlia, String dataAuth) {
		String sql = " update T_CO_LABEL_DATA_ITEMS set BARCODE_ITEM=? , LABEL_COUNT=? "
				+ " where TEMPLATE_ID=? and DATA_ITEMS_ALIAS=?  AND DATA_AUTH = ?";
		daoSupport.executeSQL(sql, new Object[] { barcodeItem, labelCount, id, itemAlia, dataAuth });
	}

	/**
	 * @Description:删除模板数据项数据源配置信息表
	 * @Param: id 模板id
	 * @Param: dataAuth 组织机构
	 * @Param: itemAlias 数据项别名
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-11 yuqian 创建方法
	 */
	public void dellabelItemDatasource(String id, String itemAlias, String dataAuth) {
		String delSql = "delete from T_CO_LABEL_ITEM_DATASOURCE t where t.TEMPLATE_ID=? and t.item_alias=? AND t.DATA_AUTH = ?";
		daoSupport.executeSQL(delSql, new Object[] { id, itemAlias, dataAuth });
	}

	/**
	 * @Description:删除模板数据项配置信息
	 * @Param: infoId 模板id
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-11 yuqian 创建方法
	 */
	public String delLabelDataconfigure(String infoId, String dataAuth) {
		try {
			String delSql = "delete from T_CO_LABEL_DATACONFIGURE t where t.TEMPLATE_ID=? AND t.DATA_AUTH = ?";
			daoSupport.executeSQL(delSql, new Object[] { infoId, dataAuth });
			return "1";
		} catch (Exception e) {
			log.error(e);
			return "删除模板数据项配置信息失败，失败原因为：" + e.getMessage();
		}
	}

	/**
	 * @Description: 获取打印数据
	 * @Param:labelId 标签模板ID
	 * @Param:itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Map<String, Object> getLabelDetailInfo(String labelId, String itemSn, String dataAuth, String addType,
			ModelRequestContext context) {
		List<Object> inputStrList = new ArrayList<Object>();
		inputStrList.add(itemSn);
		return getLabelDetailInfo(labelId, inputStrList, dataAuth, addType, context);
	}

	/**
	 * @Description: 获取打印数据
	 * @Param:labelId 标签模板ID
	 * @Param:itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Map<String, Object> getLabelDetailInfo(String labelId, List<Object> inputStrList, String dataAuth,
			String addType, ModelRequestContext context) {
		PrintHelper helper = new PrintHelper();
		Map<String, Object> mMap;
		if (addType.equals("1") || addType.equals("4")) {
			mMap = helper.getLabelDetailInfo(labelId, inputStrList, dataAuth, context);
		} else {
			mMap = helper.getLabelDetailInfo(labelId, context);
		}
		return mMap;
	}

	/**
	 * @Description: 获取打印数据
	 * @Param:labelId 标签模板ID
	 * @Param:itemSn 物料SN
	 * @Param: addType 打印类型
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public Map<String, Object> getLabelType(String labelId) {
		String sql = "SELECT ID,DOC_FLAG, LABEL_NAME, LABELCSS,LABEL_MD5,LABEL_TYPE FROM t_co_label_template "
				+ "WHERE ID = ?";
		return daoSupport.queryForMap(sql, new Object[] { labelId });
	}

	/**
	 * @Description:获取摩尔模板数据源
	 * @Param: templateId 模板id
	 * @Return: itemAlias 数据项列名
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Map<String, Object>> getMoreSourceByScm(String templateId, String dataAuth) {
		String templateSql = "SELECT T.ID, T.COLUMN_NAME,T1.DATA_ITEMS_NAME,T.COLUMN_ALIAS,T.SOURCE_NAME,"
				+ "T.SQL_TEXT,T1.DATA_ITEMS_ALIAS FROM T_CO_LABEL_MORESOURCE T "
				+ "LEFT JOIN t_co_label_data_items T1 ON T.TEMPLATE_ID=T1.TEMPLATE_ID AND T.ITEM_ALIAS=T1.DATA_ITEMS_ALIAS "
				+ " and T.DATA_AUTH = T1.DATA_AUTH WHERE T.TEMPLATE_ID = ? and T.DATA_AUTH = ?";
		return daoSupport.queryForMapList(templateSql, new Object[] { templateId, dataAuth });
	}

	/**
	 * @Description: 获取打印数据-子集数据源信息
	 * @Param:labelId 标签模板ID
	 * @Param:columnAlias 数据项列名
	 * @Param: dataAuth 组织机构
	 * @Return: sqlText sql语句
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Map<String, Object>> getSubLabelInfo(String labelId, String sqlText, String value, String columnAlias,
			String dataAuth) {
		PrintHelper helper = new PrintHelper();

		List<Map<String, Object>> mDataList = new ArrayList<Map<String, Object>>();
		// 子集数据源映射关系
		List<Map<String, Object>> mDataMapList = getLabelDataMap(labelId, columnAlias, dataAuth);
		List<Map<String, Object>> mResultList = helper.getLabelResultData(sqlText, value, dataAuth);
		if (mResultList != null && mResultList.size() > 0) {
			mResultList.forEach(mResult -> {
				Map<String, Object> mMap = new HashMap<String, Object>();
				mDataMapList.forEach(mData -> {
					mMap.put(mData.get("SOURCE_NAME").toString(), mResult.get(mData.get("COLUMN_NAME")));
				});
				mDataList.add(mMap);
			});
		}
		return mDataList;
	}

	/**
	 * @Description: 获取模板字段和数据库字段映射关系
	 * @Param: labelId 模板id
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-4-19 yuqian 创建方法
	 */
	public List<Map<String, Object>> getLabelDataMap(String labelId, String columnAlias, String dataAuth) {
		String sql = "select a.TEMPLATE_ID,SOURCE_NAME,a.column_name,a.item_alias,b.data_items_name from T_CO_LABEL_MORESOURCE a "
				+ "join t_co_label_data_items b ON a.TEMPLATE_ID=b.TEMPLATE_ID AND a.ITEM_ALIAS=b.DATA_ITEMS_ALIAS "
				+ " and a.DATA_AUTH = b.DATA_AUTH where a.TEMPLATE_ID =:labelId and a.DATA_AUTH =:dataAuth";
		Map<String, Object> whereMap = new HashMap<String, Object>();
		whereMap.put("labelId", labelId);
		whereMap.put("dataAuth", dataAuth);
		if (StringUtils.isNotBlank(columnAlias)) {
			sql += " AND A.ITEM_ALIAS=:columnAlias ";
			whereMap.put("columnAlias", columnAlias);
		}
		return daoSupport.queryForMapList(sql, whereMap);
	}

	/**
	 * @Description: 获取标签模板-labelcss
	 * @Param: labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: tempMap 获取打印数据项信息表-数据项名
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
	 */
	public Map<String, Object> getLabelcssInfo(String labelId) {
		String sql = "SELECT T.LABELCSS,DOC_FLAG FROM t_co_label_template T WHERE T.ID=?";
		Map<String, Object> tempMap = daoSupport.queryForMap(sql, new Object[] { labelId });
		return tempMap;
	}

	/**
	 * @Description: 获取标签主数据
	 * @Param:
	 * @return:
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
	 */
	public Map<String, Object> getLabelInfo(String labelId) {
		String sql = "select id,label_name,labelcss,label_row,label_col,horizontal_spacing,label_length,label_width,"
				+ "vertical_spacing,l_length,l_width,rotate_type from t_co_label_template where id = ?";
		return MapKeyToUpperCase.upperCaseMap(daoSupport.queryForMap(sql, new Object[] { labelId }));
	}

	/**
	 * @Description: 获取标签模板数据项
	 * @Param: labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: tempMap 标签模板数据项
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
	 */
	public List<Map<String, Object>> getDataItems(String labelId) {
		String sql = "select DATA_ITEMS_NAME,DATA_ITEMS_ALIAS from t_co_label_data_items where TEMPLATE_ID=?";
		List<Map<String, Object>> tempList = daoSupport.queryForMapList(sql, new Object[] { labelId });
		return tempList;
	}

	/**
	 * @Description: 获取moer标签模板数据项的数据源
	 * @Param: labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: tempMap 标签模板数据项
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-11 yuqian 创建方法
	 */
	public List<Map<String, Object>> getMoresource(String itemAlias, String labelId) {
		String sql = "select COLUMN_ALIAS,COLUMN_NAME,SOURCE_NAME from t_co_label_moresource where ITEM_ALIAS=? AND TEMPLATE_ID=?";
		List<Map<String, Object>> tempList = daoSupport.queryForMapList(sql, new Object[] { itemAlias, labelId });
		return tempList;
	}

	/**
	 * @Description:上传文件
	 * @Param: realName 文件名称
	 * @Return: map
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-12 yuqian 创建方法
	 */
	public Map<String, Object> upFile(String realName, Map<String, List<FileItem>> upfiles, String formId) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			// 将文件上转到指定路径
			String fileName = null;
			// 文件原有名称
			// String fileAddress = null;
			List<FileModelDto> mFileModels = null;
			String[] para = new String[3];
			String fileFileName = null;
			String realPath = null;
			String savePath = "";
			// 文件存放路径
			savePath = MCConstants.TAGTEMPLATE_PATH;
			// 上传文件
			mFileModels = McFileHelper.uploadFiles(savePath, formId, upfiles);
			if (null != mFileModels && mFileModels.size() != 0) {
				// 根据实际配置，公开文件放置于fs\public\buss\comp，非公开文件放置于fs\protect\buss\comp
				// 数据库存放路径
				realPath = String.valueOf(mFileModels.get(0).getSavePath());
				// 文件名称
				fileFileName = mFileModels.get(0).getFileName();
				// 数据库存放的序列化文件名称
				fileName = mFileModels.get(0).getFileSaveName();
			}
			para[0] = realPath;
			para[1] = fileName;
			para[2] = fileFileName;
			map.put("msg", "OK");
			map.put("fileName", fileName);
			map.put("realPath", realPath);
		} catch (Exception e) {
			log.error(e);
			map.put("msg", "NG");
		}
		return map;
	}

	/**
	 * @Description:解析sql语句
	 * @Param: labelSql sql语句
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public List<Object> getItemAlias(String labelSql) {
		List<Object> list = new ArrayList<Object>();
		labelSql = labelSql.trim();
		labelSql = labelSql.toUpperCase();
		labelSql = labelSql.replaceAll("\\s{1,}", " ");
		labelSql = labelSql.replaceAll(";", "");
		labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
		String tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");
		String dbtype = FileUtil.getDBType();
		if (dbtype.equals("pg")) {
			labelSql = "SELECT * FROM (" + tempSql + ")  as t limit 1";
		} else {
			labelSql = "SELECT * FROM (" + tempSql + ") WHERE ROWNUM=1";
		}
		List<JdbcField> mList = ServiceFacade.getDaoSupport().getJdbcFieldsBySql(labelSql, new Object[] {});
		if (null != mList && mList.size() > 0) {
			for (JdbcField field : mList) {
				list.add(CommonMethod.transformLowerCase(field.getName()));

			}
		}
		return list;
	}

	/**
	 * @Description:获取摩尔模板数据源
	 * @Param: templateId 模板id
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public List<Map<String, Object>> getMoreItemData(String templateId) {
		String templateSql = "SELECT T.ID AS \"ID\",T.TEMPLATE_ID AS \"TEMPLATE_ID\",T.DATA_ITEMS_NAME AS \"DATA_ITEMS_NAME\",T.DATA_ITEMS_ALIAS AS \"DATA_ITEMS_ALIAS\",T1.COLUMN_NAME AS \"COLUMN_NAME\","
				+ "T1.list_source_flag AS \"LIST_SOURCE_FLAG\",T1.SQL_TEXT AS \"SQL_TEXT\" FROM t_co_label_data_items T LEFT JOIN T_CO_LABEL_DATACONFIGURE T1 ON "
				+ "T.DATA_ITEMS_ALIAS = T1.ITEM_ALIAS AND T.TEMPLATE_ID=T1.TEMPLATE_ID WHERE T.TEMPLATE_ID=?";
		List<Map<String, Object>> temMapList = daoSupport.queryForMapList(templateSql, new Object[] { templateId });
		temMapList = daoSupport.convertMapKey(temMapList, MapKeyCaseType.UPPER);
		return temMapList;
	}

	/**
	 * @Description:获取摩尔模板数据源
	 * @Param: templateId 模板id
	 * @Return: itemAlias 数据项列名
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public List<Map<String, Object>> getLabelMoreSource(String templateId, String itemAlias) {
		Map<String, Object> map = new HashMap<String, Object>();
		String templateSql = "SELECT ID AS \"ID\", COLUMN_NAME AS \"COLUMN_NAME\",COLUMN_ALIAS AS \"COLUMN_ALIAS\",SOURCE_NAME AS \"SOURCE_NAME\",SQL_TEXT AS \"SQL_TEXT\" FROM T_CO_LABEL_MORESOURCE "
				+ "WHERE TEMPLATE_ID=:templateId ";
		if (StringUtils.isNotBlank(itemAlias)) {
			templateSql += " AND ITEM_ALIAS=:itemAlias ";
			map.put("itemAlias", itemAlias);
		}
		map.put("templateId", templateId);
		List<Map<String, Object>> temMapList = daoSupport.queryForMapList(templateSql, map);
		daoSupport.convertMapKey(temMapList, MapKeyCaseType.UPPER);
		return temMapList;
	}

	/**
	 * @Description:删除MOER模板数据源信息表
	 * @Param: id 模板id
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public String dellabelMoreSource(String tempId, String delAlias) {
		try {
			String delSql2 = "delete from T_CO_LABEL_MORESOURCE t where t.TEMPLATE_ID=? ";
			if (StringUtils.isNotBlank(delAlias)) {
				delSql2 += " AND t.ITEM_ALIAS=? ";
				daoSupport.executeSQL(delSql2, new Object[] { tempId, delAlias });
			} else {
				daoSupport.executeSQL(delSql2, new Object[] { tempId });
			}
			return "1";
		} catch (Exception e) {
			log.error(e);
			return "删除MOER模板数据源信息失败，失败原因为：" + e.getMessage();
		}
	}

	/**
	 * @Description:删除MOER模板数据源信息表
	 * @Param: id 模板id
	 * @Param: dataItemId 数据项Id
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public String delMoreSource(String tempId, String dataItemId) {
		try {
			String delSql2 = "delete from T_CO_LABEL_MORESOURCE t where t.TEMPLATE_ID=? ";
			if (StringUtils.isNotBlank(dataItemId)) {
				delSql2 += " AND ITEM_ALIAS=( SELECT DATA_ITEMS_ALIAS FROM ML_DATA_ITEMS WHERE ID=? ) ";
				daoSupport.executeSQL(delSql2, new Object[] { tempId, dataItemId });
			} else {
				daoSupport.executeSQL(delSql2, new Object[] { tempId });
			}
			return "1";
		} catch (Exception e) {
			log.error(e);
			return "删除MOER模板数据源信息失败，失败原因为：" + e.getMessage();
		}
	}

	/**
	 * @Description:删除模板数据源信息表
	 * @Param: id 模板id
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public String delDataConfigure(String id, String delAlias) {
		try {
			String delSql2 = "delete from T_CO_LABEL_DATACONFIGURE t where t.TEMPLATE_ID=? ";
			if (StringUtils.isNotBlank(delAlias)) {
				delSql2 += " AND t.ITEM_ALIAS=? ";
				daoSupport.executeSQL(delSql2, new Object[] { id, delAlias });
			} else {
				daoSupport.executeSQL(delSql2, new Object[] { id });
			}
			return "1";
		} catch (Exception e) {
			log.error(e);
			return "删除模板数据源信息失败，失败原因为：" + e.getMessage();
		}
	}

	/**
	 * @Description:删除MOER模板打印数据项信息表
	 * @Param: id 模板id
	 * @Param: delAlias 数据项别名
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public String delDataItems(String tempId, String delAlias) {
		try {
			String delSql2 = "delete from t_co_label_data_items t where t.TEMPLATE_ID=? ";
			if (StringUtils.isNotBlank(delAlias)) {
				delSql2 += " AND DATA_ITEMS_ALIAS=? ";
				daoSupport.executeSQL(delSql2, new Object[] { tempId, delAlias });
			} else {
				daoSupport.executeSQL(delSql2, new Object[] { tempId });
			}
			return "1";
		} catch (Exception e) {
			log.error(e);
			return "删除MOER模板打印数据项信息失败，失败原因为：" + e.getMessage();
		}
	}

	/**
	 * @Description:删除MOER模板数据源信息表
	 * @Param: id id
	 * @Param: dataAuth 组织机构
	 * @Author: yuqian
	 * @ChangeLog: 2022-5-13 yuqian 创建方法
	 */
	public String delMoreSourceById(String id) {
		try {
			String delSql2 = "delete from T_CO_LABEL_MORESOURCE t where t.ID=?";
			daoSupport.executeSQL(delSql2, new Object[] { id });
			return "1";
		} catch (Exception e) {
			log.error(e);
			return "删除MOER模板数据源信息失败，失败原因为：" + e.getMessage();
		}
	}

	/**
	 * @param labelId     标签模板id
	 * @param snCheckRule 校验规则ID
	 * @param snGenRule   生成规则ID
	 * @return
	 * @Description 删除模板时校验模板是否已使用
	 */
	public int checkLabelId(String labelId, String snCheckRule, String snGenRule) {
		String sql = "select count(1) from t_pack_tactics_detail where ";
		if (StringUtils.isNotBlank(labelId)) {
			sql += "label_id = '" + labelId + "'";
		}
		if (StringUtils.isNotBlank(snCheckRule)) {
			sql += "sn_check_rule = '" + snCheckRule + "'";
		}
		if (StringUtils.isNotBlank(snGenRule)) {
			sql += "sn_gen_rule = '" + snGenRule + "'";
		}
		return daoSupport.queryForInt(sql);
	}

	public List<Map<String, Object>> getPrinterTemplateInfo(String dataAuth, String type, String isDocFlag,
			String labelType) {
		List<Map<String, Object>> itemList;
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT T.ID LABEL_ID,T.LABEL_NAME LABEL_NAME,T.LABEL_TYPE LABEL_TYPE,T1.VALUE LABEL_TYPE_VALUE "
				+ "FROM T_CO_LABEL_TEMPLATE T "
				+ "LEFT JOIN SY_DICT_VAL T1 ON T1.CODE = T.LABEL_TYPE AND T1.DICT_CODE = 'LABEL_TYPE' " + "WHERE 1=1 ";
		if (StringUtils.isNotBlank(type)) {
			if ("-1".equals(type)) {
				sql += "AND T.LABEL_SORT IS NULL";
			} else {
				sql += "AND T.LABEL_SORT = : type";
				map.put("type", type);
			}
		}
		if (StringUtils.isNotBlank(labelType)) {
			sql += " and T.LABEL_TYPE =:labelType ";
			map.put("labelType", labelType);
		}
		if (StringUtils.isNotBlank(isDocFlag)) {
			sql += " and T.IS_DOC_FLAG =:isDocFlag ";
			map.put("isDocFlag", isDocFlag);
		}
		List<Map<String, Object>> getPrinterTemplateInfoList = daoSupport.queryForMapList(sql, map);
		return getPrinterTemplateInfoList;
	}

	/**
	 * @param labelName
	 * @param dataAuth
	 * @return boolean
	 * @MethodName: checkLabelName
	 * @Description: 模板名称唯一性校验
	 * @author wangxiang
	 * @date 2022-12-22 15:11:16
	 */
	public boolean checkLabelName(String labelName, String dataAuth) {

		String sql = " select count(1) from  T_CO_LABEL_TEMPLATE where label_Name =? and data_auth = ?  ";
		int count = daoSupport.queryForInt(sql, new Object[] { labelName, dataAuth });

		if (count > 0) {
			return false;
		} else {
			return true;
		}
	}

	/**
	 * @param labelName
	 * @param dataAuth
	 * @return boolean
	 * @MethodName: checkLabelName
	 * @Description: 模板名称唯一性校验
	 * @author wangxiang
	 * @date 2022-12-22 15:11:16
	 */
	public boolean checkLabelName(String id, String labelName, String dataAuth) {

		String sql = " select count(1) from  T_CO_LABEL_TEMPLATE where label_Name =? and data_auth = ?  and id != ? ";
		int count = daoSupport.queryForInt(sql, new Object[] { labelName, dataAuth, id });

		if (count > 0) {
			return false;
		} else {
			return true;
		}
	}

	/**
	 * @param id
	 * @return LabelTemplate
	 * @MethodName: getTemplateInfo
	 * @Description: 获取模板对象
	 * @author wangxiang
	 * @date 2023-05-18 17:22:14
	 */
	public LabelTemplate getTemplateInfo(String id) {

		return daoSupport.find(id, LabelTemplate.class);
	}

	public void addLabelTemplate(LabelTemplate label) {
		daoSupport.insert(label);

	}

	public void addLabelTemplate(JSONArray dataItemsJsonArray, LabelTemplate label, CoLabelDatasource dataSource) {
		AppToolService appToolService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<ViewLabelDataItems> dataItemsList = JSONArray.parseArray(dataItemsJsonArray.toJSONString(),
				ViewLabelDataItems.class);
		if (label != null) {
			if (null == label.getId()) {
				label.setLabelType("2");
				daoSupport.insert(label);

			} else {
				daoSupport.update(label);
			}
		}
		if (dataSource != null) {
			dataSource.setTemplateId(label.getId());
			if (null == dataSource.getId()) {
				appToolService.addSysDefCol(dataSource, userPrincipal);
				daoSupport.insert(dataSource);
			} else {
				daoSupport.update(dataSource, true);
			}

		}

		// 在数据库中删除删掉的数据项
		String templateId = label.getId();
		IWrapper<LabelDataItems> queryWrapperLi = WrapperBuilder.create(LabelDataItems.class);
		queryWrapperLi.eq(LabelDataItems::getTemplateId, templateId);
		List<LabelDataItems> labelDataItemList = daoSupport.queryForBeanList(queryWrapperLi);

		IWrapper<CoLabelDataconfigure> queryWrapperL = WrapperBuilder.create(CoLabelDataconfigure.class);
		queryWrapperL.eq(CoLabelDataconfigure::getTemplateId, templateId);
		List<CoLabelDataconfigure> labelDataconfigureList = daoSupport.queryForBeanList(queryWrapperL);

		for (int i = 0; i < labelDataItemList.size(); i++) {
			String id = labelDataItemList.get(i).getId();
			long cnt = dataItemsList.stream().filter(x -> x.getId() != null && x.getId().equals(id)).count();

			if (cnt == 0) {
				daoSupport.delete(labelDataItemList.get(i));
			}
		}
		for (int i = 0; i < labelDataconfigureList.size(); i++) {
			String id = labelDataconfigureList.get(i).getId();
			long cnt = dataItemsList.stream().filter(x -> x.getConfId() != null && x.getConfId().equals(id)).count();

			if (cnt == 0) {
				daoSupport.delete(labelDataconfigureList.get(i));
			}
		}

		// 插入新增数据
		if (dataItemsList != null && dataItemsList.size() > 0) {
			templateId = dataItemsList.get(0).getTemplateId();
			if (templateId == null) {
				templateId = label.getId();
			}
			// 重新按顺序设置数据项别名 F1~FN
			for (int i = 0; i < dataItemsList.size(); i++) {
				ViewLabelDataItems dataItem = dataItemsList.get(i);
				String alias = "F" + (i + 1);
				dataItem.setDataItemsAlias(alias);

				if (dataItem.getId() == null) {
					LabelDataItems labelDataItem = new LabelDataItems();
					appToolService.addSysDefCol(labelDataItem, userPrincipal);
					labelDataItem.setTemplateId(templateId);
					labelDataItem.setDataItemsAlias(alias);
					labelDataItem.setDataItemsName(dataItem.getDataItemsName());
					daoSupport.insert(labelDataItem);
				} else {
					LabelDataItems labelDataItem = daoSupport.find(dataItem.getId(), LabelDataItems.class);
//                    LabelDataItems labelDataItem = labelDataItemList.stream()
//                            .filter(n -> n.getId().equals(dataItem.getId())).findFirst().get();
					labelDataItem.setDataItemsAlias(alias);
					labelDataItem.setDataItemsName(dataItem.getDataItemsName());
					daoSupport.update(labelDataItem);
				}

				if (dataItem.getConfId() == null) {
					CoLabelDataconfigure cDataItem = new CoLabelDataconfigure();
					appToolService.addSysDefCol(cDataItem, userPrincipal);
					cDataItem.setColumnName(dataItem.getColumnName());
					cDataItem.setItemAlias(dataItem.getDataItemsAlias());
					cDataItem.setTemplateId(templateId);
					// zy 20203.08.10 插入子级数据源标识
					cDataItem.setListSourceFlag(dataItem.getListSourceFlag());
					daoSupport.insert(cDataItem);
				} else {
					CoLabelDataconfigure cDataItem = daoSupport.find(dataItem.getConfId(), CoLabelDataconfigure.class);
//                    CoLabelDataconfigure cDataItem = labelDataconfigureList.stream()
//                            .filter(n -> n.getId().equals(dataItem.getConfId())).findFirst().get();
//                    appToolService.addSysDefCol(cDataItem, userPrincipal);
					cDataItem.setColumnName(dataItem.getColumnName());
					cDataItem.setItemAlias(dataItem.getDataItemsAlias());
					cDataItem.setTemplateId(templateId);
					// zy 20203.08.10 插入子级数据源标识
					cDataItem.setListSourceFlag(dataItem.getListSourceFlag());
					daoSupport.update(cDataItem);
				}

				// 获取子数据项
				String childJsonString;
				Object childJsonObject = dataItemsJsonArray.getJSONObject(i).get("childrenDataItems");
				if (childJsonObject != null) {
					childJsonString = childJsonObject.toString();
				} else {
					childJsonString = null;
				}
				if (childJsonString != null && !childJsonString.isEmpty()
						&& !childJsonString.equalsIgnoreCase("null")) {
					//childJsonString = childJsonString.replace("\\", "");
					JSONObject jsonObject = JSONObject.parseObject(childJsonString);
					List<CoLabelMoresource> dataItemsChildList = JSONArray
							.parseArray(jsonObject.getJSONArray("dataItems").toJSONString(), CoLabelMoresource.class);
					String sqlString = jsonObject.getString("sqlText");

					// 在数据库中删除表单中被删掉的项目
					IWrapper<CoLabelMoresource> queryWrapperForLabelMore = WrapperBuilder
							.create(CoLabelMoresource.class);
					queryWrapperForLabelMore.eq(CoLabelMoresource::getTemplateId, templateId);
					queryWrapperForLabelMore.eq(CoLabelMoresource::getItemAlias, alias);
					List<CoLabelMoresource> labelMoresourceList = daoSupport.queryForBeanList(queryWrapperForLabelMore);
					for (int j = 0; j < labelMoresourceList.size(); j++) {
						String id = labelMoresourceList.get(j).getId();
						long cnt = dataItemsChildList.stream().filter(x -> x.getId() != null && x.getId().equals(id))
								.count();
						if (cnt == 0) {
							daoSupport.delete(labelMoresourceList.get(j));
						}
					}

					for (int j = 0; j < dataItemsChildList.size(); j++) {
						CoLabelMoresource labelMoreSource = dataItemsChildList.get(j);
//                        appToolService.addSysDefCol(labelMoreSource, userPrincipal);
						labelMoreSource.setTemplateId(templateId);
						String aliasChild = "F" + (j + 1);

						labelMoreSource.setItemAlias(alias);
						labelMoreSource.setSqlText(sqlString);
						labelMoreSource.setColumnAlias(aliasChild);
						if (null == labelMoreSource.getId()) {
							appToolService.addSysDefCol(labelMoreSource, userPrincipal);
							daoSupport.insert(labelMoreSource);
						} else {
							daoSupport.update(labelMoreSource);
						}
					}
				}
			}
		}

	}

	public List<Map<String, Object>> queryDataItem(String labelId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		// IWrapper<ViewLabelDataItems> qWrapper =
		// WrapperBuilder.create(ViewLabelDataItems.class);
		// qWrapper.eq(ViewLabelDataItems::getTemplateId, id);

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT T1.ID AS id,");
		sql.append("           T1.DEPT_ID as deptId,");
		sql.append("           T2.CREATE_USER,");
		sql.append("           T1.CREATE_TIME,");
		sql.append("           T1.EDIT_USER,");
		sql.append("           T1.EDIT_TIME,");
		sql.append("           T1.DATA_AUTH,");
		sql.append("           T1.TEMPLATE_ID,");
		sql.append("           T1.DATA_ITEMS_NAME,");
		sql.append("           T1.DATA_ITEMS_ALIAS,");
		sql.append("           T2.COLUMN_NAME,");
		sql.append("           T2.LIST_SOURCE_FLAG,");
		sql.append("           T2.ID CONF_ID");
		sql.append("      FROM T_CO_LABEL_DATA_ITEMS T1");
		sql.append("      LEFT JOIN T_CO_LABEL_DATACONFIGURE T2");
		sql.append("        ON T1.TEMPLATE_ID = T2.TEMPLATE_ID");
		sql.append("       AND T1.DATA_ITEMS_ALIAS = T2.ITEM_ALIAS");
		sql.append("     WHERE T1.TEMPLATE_ID = ? ORDER BY T1.DATA_ITEMS_NAME ");

		StringBuilder sqlForCoLabelMoresource = new StringBuilder();
		sqlForCoLabelMoresource.append("SELECT ID ,");
		sqlForCoLabelMoresource.append("           COLUMN_NAME ,");
		sqlForCoLabelMoresource.append("           COLUMN_ALIAS,");
		sqlForCoLabelMoresource.append("           SOURCE_NAME ,");
		sqlForCoLabelMoresource.append("           SQL_TEXT ");
		sqlForCoLabelMoresource.append("      FROM T_CO_LABEL_MORESOURCE");
		sqlForCoLabelMoresource.append("      WHERE TEMPLATE_ID = ? ");
		sqlForCoLabelMoresource.append("           AND ITEM_ALIAS= ?");

		List<Map<String, Object>> dataItemMapList = daoSupport.queryForMapList(sql.toString(),
				new Object[] { labelId });
		// List<ViewLabelDataItems> dataItemList =
		// daoSupport.queryForBeanList(sql.toString(), new Object[] { labelId },
		// ViewLabelDataItems.class);
		Map<String, Object> map;
		daoSupport.convertMapKey(dataItemMapList, MapKeyCaseType.LOWER);
		for (int i = 0; i < dataItemMapList.size(); i++) {
			map = MapKit.toCamelCaseMap(dataItemMapList.get(i));
			dataItemMapList.set(i, map);
			Map<String, Object> dataItem = dataItemMapList.get(i);
			String columnAlias = dataItem.get("data_items_alias").toString();
			List<Map<String, Object>> coLabelMoresourceList = daoSupport
					.queryForMapList(sqlForCoLabelMoresource.toString(), new Object[] { labelId, columnAlias });
			daoSupport.convertMapKey(coLabelMoresourceList, MapKeyCaseType.LOWER);
			for (int j = 0; j < coLabelMoresourceList.size(); j++) {
				map = MapKit.toCamelCaseMap(coLabelMoresourceList.get(j));
				coLabelMoresourceList.set(j, map);
			}
			// for (Map<String, Object> map : coLabelMoresourceList) {
			// map=MapKit.toCamelCaseMap(map);
			// map=map;
			// }
			Map<String, Object> childrenDataItems = new HashMap<String, Object>();
			if (coLabelMoresourceList.size() > 0) {
				childrenDataItems.put("dataItems", coLabelMoresourceList);
				childrenDataItems.put("sqlText", coLabelMoresourceList.get(0).get("sqlText"));
			} else {
				childrenDataItems = null;
			}
			dataItem.put("childrenDataItems", JSONObject.toJSONString(childrenDataItems));
		}
		return dataItemMapList;
	}

	public void updateLabelDataItems(List<ViewLabelDataItems> dataItemsList, LabelTemplate label,
			CoLabelDatasource dataSource) {
		AppToolService appToolService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		if (label != null) {
			daoSupport.update(label, true);
		}
		if (dataSource != null) {
			dataSource.setTemplateId(label.getId());
			if (null == dataSource.getId()) {
				appToolService.addSysDefCol(dataSource, userPrincipal);
				daoSupport.insert(dataSource);
			} else {
				daoSupport.update(dataSource, true);
			}

		}

		// 在数据库中删除删掉的数据项
		String templateId = label.getId();
		IWrapper<LabelDataItems> queryWrapperLi = WrapperBuilder.create(LabelDataItems.class);
		queryWrapperLi.eq(LabelDataItems::getTemplateId, templateId);
		List<LabelDataItems> labelDataItemList = daoSupport.queryForBeanList(queryWrapperLi);

		IWrapper<CoLabelDataconfigure> queryWrapperL = WrapperBuilder.create(CoLabelDataconfigure.class);
		queryWrapperL.eq(CoLabelDataconfigure::getTemplateId, templateId);
		List<CoLabelDataconfigure> labelDataconfigureList = daoSupport.queryForBeanList(queryWrapperL);

		for (int i = 0; i < labelDataItemList.size(); i++) {
			String id = labelDataItemList.get(i).getId();
			long cnt = dataItemsList.stream().filter(x -> x.getId() != null && x.getId().equals(id)).count();

			if (cnt == 0) {
				daoSupport.delete(labelDataItemList.get(i));
			}
		}
		for (int i = 0; i < labelDataconfigureList.size(); i++) {
			String id = labelDataconfigureList.get(i).getId();
			long cnt = dataItemsList.stream().filter(x -> x.getConfId() != null && x.getConfId().equals(id)).count();

			if (cnt == 0) {
				daoSupport.delete(labelDataconfigureList.get(i));
			}
		}

		// 插入数据项
		if (dataItemsList != null && dataItemsList.size() > 0) {
			templateId = dataItemsList.get(0).getTemplateId();
			if (templateId == null) {
				templateId = label.getId();
			}

			for (int i = 0; i < labelDataItemList.size(); i++) {
				String id = labelDataItemList.get(i).getId();
				long cnt = dataItemsList.stream().filter(x -> x.getId() != null && x.getId().equals(id)).count();

				if (cnt == 0) {
					daoSupport.delete(labelDataItemList.get(i));
				}
			}
			// 重新按顺序设置数据项别名 F1~FN
			for (int i = 0; i < dataItemsList.size(); i++) {
				ViewLabelDataItems dataItem = dataItemsList.get(i);
				String alias = "F" + (i + 1);
				dataItem.setDataItemsAlias(alias);
				if (dataItem.getId() == null) {
					LabelDataItems labelDataItem = new LabelDataItems();
					appToolService.addSysDefCol(labelDataItem, userPrincipal);
					labelDataItem.setTemplateId(templateId);
					labelDataItem.setDataItemsAlias(alias);
					labelDataItem.setDataItemsName(dataItem.getDataItemsName());
					daoSupport.insert(labelDataItem);
				} else {
					LabelDataItems labelDataItem = labelDataItemList.stream()
							.filter(n -> n.getId().equals(dataItem.getId())).findFirst().get();
					labelDataItem.setDataItemsAlias(alias);
					labelDataItem.setDataItemsName(dataItem.getDataItemsName());
					daoSupport.update(labelDataItem);
				}

				if (dataItem.getConfId() == null) {
					CoLabelDataconfigure cDataItem = new CoLabelDataconfigure();
					appToolService.addSysDefCol(cDataItem, userPrincipal);
					cDataItem.setColumnName(dataItem.getColumnName());
					cDataItem.setItemAlias(dataItem.getDataItemsAlias());
					cDataItem.setTemplateId(templateId);
					daoSupport.insert(cDataItem);
				} else {
					CoLabelDataconfigure cDataItem = labelDataconfigureList.stream()
							.filter(n -> n.getId().equals(dataItem.getConfId())).findFirst().get();
					appToolService.addSysDefCol(cDataItem, userPrincipal);
					cDataItem.setColumnName(dataItem.getColumnName());
					cDataItem.setItemAlias(dataItem.getDataItemsAlias());
					cDataItem.setTemplateId(templateId);
					daoSupport.update(cDataItem);
				}
			}
		}
	}

	public void copyLabelTemplate(JSONArray dataItemsJsonArray, LabelTemplate label, CoLabelDatasource dataSource) {
		AppToolService appToolService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		List<ViewLabelDataItems> dataItemsList = JSONArray.parseArray(dataItemsJsonArray.toJSONString(),
				ViewLabelDataItems.class);
		if (label != null) {
			label.setLabelType("2");
			daoSupport.insert(label);
		}
		if (dataSource != null) {
			dataSource.setTemplateId(label.getId());
			appToolService.addSysDefCol(dataSource, userPrincipal);
			daoSupport.insert(dataSource);
		}

		String templateId = label.getId();
		// 插入新增数据
		if (dataItemsList != null && dataItemsList.size() > 0) {
			// 重新按顺序设置数据项别名 F1~FN
			for (int i = 0; i < dataItemsList.size(); i++) {
				ViewLabelDataItems dataItem = dataItemsList.get(i);
				String alias = "F" + (i + 1);
				dataItem.setDataItemsAlias(alias);

				dataItem.setId(null);
				LabelDataItems labelDataItem = new LabelDataItems();
				appToolService.addSysDefCol(labelDataItem, userPrincipal);
				labelDataItem.setTemplateId(templateId);
				labelDataItem.setDataItemsAlias(alias);
				labelDataItem.setDataItemsName(dataItem.getDataItemsName());
				daoSupport.insert(labelDataItem);

				dataItem.setConfId(null);
				CoLabelDataconfigure cDataItem = new CoLabelDataconfigure();
				appToolService.addSysDefCol(cDataItem, userPrincipal);
				cDataItem.setColumnName(dataItem.getColumnName());
				cDataItem.setItemAlias(dataItem.getDataItemsAlias());
				cDataItem.setTemplateId(templateId);
				cDataItem.setListSourceFlag(dataItem.getListSourceFlag());
				daoSupport.insert(cDataItem);

				// 获取子数据项
				String childJsonString;
				Object childJsonObject = dataItemsJsonArray.getJSONObject(i).get("childrenDataItems");
				if (childJsonObject != null) {
					childJsonString = childJsonObject.toString();
				} else {
					childJsonString = null;
				}
				if (childJsonString != null && !childJsonString.isEmpty()
						&& !childJsonString.equalsIgnoreCase("null")) {
					// childJsonString = childJsonString.replace("\\", "");
					JSONObject jsonObject = JSONObject.parseObject(childJsonString);
					List<CoLabelMoresource> dataItemsChildList = JSONArray
							.parseArray(jsonObject.getJSONArray("dataItems").toJSONString(), CoLabelMoresource.class);
					String sqlString = jsonObject.getString("sqlText");

					for (int j = 0; j < dataItemsChildList.size(); j++) {
						CoLabelMoresource labelMoreSource = dataItemsChildList.get(j);
						labelMoreSource.setTemplateId(templateId);
						String aliasChild = "F" + (j + 1);

						labelMoreSource.setItemAlias(alias);
						labelMoreSource.setSqlText(sqlString);
						labelMoreSource.setColumnAlias(aliasChild);
						labelMoreSource.setId(null);
						appToolService.addSysDefCol(labelMoreSource, userPrincipal);
						daoSupport.insert(labelMoreSource);
					}
				}
			}
		}
	}

	/**
	 * 获取SCM参数设置
	 * 
	 * @param dataAtuh
	 */
	public Map<String, String> getScmParam(String dataAtuh) {
		IWrapper<SysParameterIni> queryWrapper = WrapperBuilder.create(SysParameterIni.class);
		queryWrapper.eq(SysParameterIni::getDataAuth, dataAtuh);
		queryWrapper.in(SysParameterIni::getVrClass,
				Arrays.asList(new Object[] { "G009", "G010", "G011", "G012", "G013" }));
		List<SysParameterIni> paramList = daoSupport.findAll(queryWrapper);
		Map<String, String> resMap = new HashMap();
		if (paramList != null && paramList.size() > 0) {
			for (SysParameterIni param : paramList) {
				resMap.put(param.getVrClass(), StrKit.toString(param.getVrValue()));
			}
		}
		return resMap;
	}

	/**
	 * 保存参数设置
	 * 
	 * @param dataAtuh
	 * @param paramMap
	 * @return
	 */
	public void saveScmParam(String dataAtuh, String userId, Map<String, String> paramMap) {
		for (String key : paramMap.keySet()) {
			IWrapper<SysParameterIni> updateWrapper = WrapperBuilder.create(SysParameterIni.class);
			updateWrapper.eq(SysParameterIni::getDataAuth, dataAtuh);
			updateWrapper.eq(SysParameterIni::getVrClass, key);
			SysParameterIni mParam = new SysParameterIni();
			mParam.setEditTime(DateKit.currentTime());
			mParam.setEditUser(userId);
			mParam.setVrValue(paramMap.get(key));
			daoSupport.update(mParam, updateWrapper);
		}
	}
}

package com.more.mes.base.label.web.handler;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.digest.DigestUtils;

import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.constants.MCConstants;
/**
*
* @author 王翔
* 2023-05-17
*/
@DynamicInsertHandler(pageCode = "pageTemplateUpload",areaCode = "blockTemplateUpload")
public class TemplateUploadHandler  extends AbstractInsertHandlerAdapter{
	/**
	* 数据接收处理,可以得到浏览器提交的body参数 <br/>
	* 可以做一些Http的头部校验
	*
	* @param context 请求上下文
	* @return requestBody请求体
	* @throws Exception 异常
	*/
	@Override
	public String dataAccept(OpenRequestContext context) throws Exception {
		return super.dataAccept(context);
	}
	/**
	* 数据绑定处理，可以得到由body参数转化的视图对象
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求体
	* @return 视图对象
	* @throws Exception 异常
	*/
	@Override
	public List<InsertForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {

		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	* <br/>可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据有效性校验处理
	* <br/>验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
	* <br/>可以调整需要跳过的验证的字段，不需要xss验证的字段
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataValidate(context, formList, domainList);
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据保存处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回添加对象
	* @throws Exception 异常
	*/
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		BussTemplateDao templateDao = new BussTemplateDao();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String templateId = IdKit.simpleUUID();
		for (InsertFormDomain insertFormDomain : domainList) {
			BaseDomain baseDomain = insertFormDomain.getDomain();
			// 得到持久化的domain对象
			LabelTemplate labelTemplate = (LabelTemplate) baseDomain;
			labelTemplate.setId(templateId);
			//模板名称
			String labelName = labelTemplate.getLabelName();
			if(!templateDao.checkLabelName(labelName, userPrincipal.getDataAuth())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("模板名称已存在", "default_module")); 
			}
			//预览图
			String jpgName = IdKit.fastSimpleUUID() + "." + "png";
			// base64位字符串
			String templateThumb = labelTemplate.getSampleMap();
			byte[] decode = Base64.getDecoder().decode(templateThumb.indexOf(";base64,")!=-1?templateThumb.substring(templateThumb.indexOf(";base64,") + 8):templateThumb);
			String imgePath = MCConstants.TAGTEMPLATEPTHOTO_PATH + jpgName;
			//保存文件到服务器
			InputStream inStream = new ByteArrayInputStream(decode);
			String realPath = ServiceFacade.getStorageService().uploadPublicFile(imgePath, inStream, false);
			labelTemplate.setSampleMap(realPath);
			//文件MD5
			String md5File = DigestUtils.md5Hex(new ByteArrayInputStream(decode));
			labelTemplate.setLabelMd5(md5File);
		}
		// 获取扩展数据，二次开发可以通过扩展数据提交自定义的数据
		Map<String, Object> options = formList.get(0).getOptions();
		// 数据项
		List<Map> templateParams = null;
		if (!CollKit.isEmpty(options) && options.containsKey("templateParams")) {
			templateParams = JsonKit.parseJson(options.get("templateParams").toString(), Map.class);
			List<LabelDataItems> dataItemList = new ArrayList<LabelDataItems>();
			LabelDataItems dataItems = null;
			int count = 0;
			for (Map<String, Object> temLsMap : templateParams) {
				dataItems = new LabelDataItems();
				dataItems.setDataItemsAlias("F" + count);
				dataItems.setDataItemsName(temLsMap.get("name").toString());
				dataItems.setAllowDisplay("Y");
				dataItems.setAllowEdit("Y");
				dataItems.setPictureFlag("N");
				dataItems.setTemplateId(templateId);
				count++;
				dataItemList.add(dataItems);
			}
			ServiceFacade.getDaoSupport().insertBatch(dataItemList);
		}
		return super.save(context, formList, domainList);
	}
	/**
	* 数据保存完成后处理
	* <br/>在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void saveCompleted(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.saveCompleted(context, formList, domainList);
	}
}

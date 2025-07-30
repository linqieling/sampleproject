package moredev.wmsinfo.wmsmanage.allot.web.handler;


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
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;

import moredev.wmsinfo.wmsmanage.allot.dao.AllotDao;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;


import java.util.List;
/**
 * 
 * @ClassName: SaveAllotInfo
 * @Description: 调拨单新增
 * @author wzy
 * @date 2022-10-25
 */
@DynamicInsertHandler(pageCode = "pageAlltoAdd",areaCode = "blockAllotAdd")
public class SaveAllotInfo extends AbstractInsertHandlerAdapter{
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
		// 单表格
		InsertFormDomain domain = domainList.get(0);
		//子表
		List<InsertFormDomain> childrenList  = (List<InsertFormDomain>) domain.getChildren();
		if(CollKit.isEmpty(childrenList)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("调拨明细为空", "default_module")); 
		}
		AllotDao bussAllot = new AllotDao();
		bussAllot.checkDetailDataByInsert(childrenList);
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
		GetSnService gss = new GetSnService();
		//单表单
		InsertFormDomain domain = domainList.get(0);
		BaseDomain  baseDomain  = domain.getDomain();
		//得到持久化的domain对象
		WmsAllotDoc allotDoc = (WmsAllotDoc)baseDomain;
		//用户登录信息
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String docNo = gss.getSnForDocNum("DJ15", allotDoc.getDispatchSn(), userPrincipal.getUserId(), userPrincipal.getDataAuth());
		if (docNo.indexOf("NG") != -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),docNo+ServiceFacade.getMessageSource().getProText("生成编码规则异常", "default_module"));
		}
		//String docNo = "DJ15"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
		allotDoc.setDocNo(docNo);
		allotDoc.setDocStatus("1");
		allotDoc.setIsUploadErp("N");
		allotDoc.setLightFlag("N");
		String authIn = allotDoc.getDataAuthIn();
		if (StrKit.isBlank(authIn) || authIn.equals(userPrincipal.getDataAuth())) {
			allotDoc.setDataAuthIn(userPrincipal.getDataAuth());
		}
		allotDoc.setDataAuthOut(userPrincipal.getDataAuth());
		return super.save(context, formList, domainList);
	}
}

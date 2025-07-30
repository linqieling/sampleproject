package moredev.productionctrl.packmanage.packtacticsset.web.handler;

import java.util.List;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.packmanage.packtacticsset.dao.PackTacticsDao;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsConnectInfo;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsDetail;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsInfo;
import moredev.productionctrl.packmanage.packtacticsset.model.vo.PackTacticsConnectInfoVo;

/**
 * 
 * @ClassName: EditPackTacticsInfoHandeler
 * @Description: 包装策略设置(修改)
 * @author wangxiang
 * @date 2023-02-17 17:38:41
 */
@DynamicUpdateHandler(pageCode = "pageEditPackTacticsInfo",areaCode = "blockEditPackTacticsInfo")
public class EditPackTacticsInfoHandeler extends AbstractUpdateHandlerAdapter {
	/**
	* 数据接收处理,可以得到浏览器提交的body参数
	* <br/>可以做一些Http的头部校验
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
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
	public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList) throws Exception {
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
	public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		

		super.dataValidate(context, formList, domainList);
		//人员权限
		UserPrincipal userPrincipal= context.getUserPrincipal();
		for (UpdateFormDomain updateFormDomain : domainList) {
			if (updateFormDomain.getDomain() instanceof PackTacticsInfo) {
				PackTacticsInfo packTacticsInfo = (PackTacticsInfo) updateFormDomain.getDomain();
				//组织机构
				String dataAuth = userPrincipal.getDataAuth();
				//id
				String id = packTacticsInfo.getId();
				//编码
				String tacticsCode = packTacticsInfo.getTacticsCode();
				//非空判断
				if (StrKit.isBlank(tacticsCode)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("策略编码不能为空", "default_module"));
				}
				//查重校验
				boolean flat = PackTacticsDao.TacticsCodeIsExist(tacticsCode, dataAuth,id);
				if (flat) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("策略编码已存在", "default_module"));
				}
				
				//子表单非空判断
				List<? extends UpdateFormDomain> children = updateFormDomain.getChildren();
			    /*if(CollKit.isEmpty(children)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("包装层级/关联产品不能为空", "default_module"));
			    }*/
				int detailNum = 0;
				int connectInfoNum = 0;
				for (int i = 0; i < children.size(); i++) {
					BaseDomain baseDomain  = children.get(i).getDomain();	
					//包装策略明细
					if(baseDomain .getClass()==PackTacticsDetail.class) {
						detailNum++;
					}
					//关联设置
					if(baseDomain .getClass()==PackTacticsConnectInfo.class) { 
						connectInfoNum++;
					}
				}
				if(connectInfoNum == 0 || detailNum == 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("包装层级/关联产品不能为空", "default_module"));
				}
				//关联产品校验，是否关联了其他策略
				for (int i = 0; i < children.size(); i++) {
					BaseDomain baseDomain  = children.get(i).getDomain();
					//包装策略明细
					if(baseDomain .getClass()==PackTacticsDetail.class) {
					}
					//关联设置
					if(baseDomain .getClass()==PackTacticsConnectInfo.class && !"delete".equals(children.get(i).getSysAction())) {
						PackTacticsConnectInfo connectInfo  = (PackTacticsConnectInfo)baseDomain ;
						//产品ID
						String modelCodeId = connectInfo.getModelCodeId();
						//获取当前产品的关联策略
						PackTacticsConnectInfoVo connectInfoVo =  PackTacticsDao.queryConnectByModelCodeIdOutWithTacticsId(modelCodeId, id,dataAuth);
						if(connectInfoVo !=null) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), connectInfoVo.getItemCode()+ServiceFacade.getMessageSource().getProText("已关联策略", "default_module")+connectInfoVo.getTacticsName());
						}
					}
				}
			}
		}
	
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据修改处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回200，不返回对象
	* @throws Exception 异常
	*/
	@Override
	public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		return super.update(context, formList, domainList);
	}
}

package moredev.configinfo.mobilefactory.web.handler;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.defaultmodule.WmsPickScheme;
import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.log.TableOperateLoger;
import com.more.fw.api.security.UserPrincipal;
import moredev.configinfo.mobilefactory.approle.model.entity.AppRole;
import moredev.configinfo.mobilefactory.appshowmanage.model.entity.AppShowmanage;
import moredev.configinfo.mobilefactory.appuser.model.entity.AppUser;

/**
*
* @author yhp
* 2023-03-29
*/
@DynamicDeleteHandler(pageCode = "pageAppManagerMain",areaCode = "tableMain")
public class DeleteAppShowManagerHandler extends AbstractDeleteHandlerAdapter{
	
	private final Logger log = LoggerFactory.getLogger(this.getClass());
	
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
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
	public List<DeleteForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据删除处理
	* <br/> 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 结果
	* @throws Exception 异常
	*/
	@Override
	public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		for (DeleteFormDomain deleteFormDomain : domainList) {
			BaseDomain domain = deleteFormDomain.getDomain();
			IWrapper<AppShowmanage> wp0 = WrapperBuilder.create(AppShowmanage.class);
			wp0.eq(AppShowmanage::getId, domain.getId());
			AppShowmanage appShowmanage = daoSupport.queryForBean(wp0);
			// 构造条件
			IWrapper<AppRole> wp = WrapperBuilder.create(AppRole.class);
			wp.eq(AppRole::getTarMoudleId, appShowmanage.getTasMoudleId());
			AppRole appRole = daoSupport.queryForBean(wp);
			if (null != appRole ) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("当前功能已关联角色，不可删除", "config_info"));
			}
		}
		 for (DeleteFormDomain deleteFormDomain : domainList) {
			 BaseDomain domain = deleteFormDomain.getDomain();
			IWrapper<AppShowmanage> wp0 = WrapperBuilder.create(AppShowmanage.class);
			wp0.eq(AppShowmanage::getId, domain.getId());
			AppShowmanage appShowmanage = daoSupport.queryForBean(wp0);
				
			IWrapper<AppUser> wp = WrapperBuilder.create(AppUser.class);
			wp.eq(AppUser::getTauMoudleId, appShowmanage.getTasMoudleId());
			daoSupport.delete(wp);
			
			IWrapper<AppRole> wp1 = WrapperBuilder.create(AppRole.class);
			wp1.eq(AppRole::getTarMenuId, appShowmanage.getTasMoudleId());
			daoSupport.delete(wp1);
		} 
		return super.delete(context, formList, domainList);
	}
	/**
	* 数据删除完成后处理
	* <br/>在delete方法完成后执行，该方法不在事务内，运行报错不会回滚已删除的数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void deleteCompleted(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList) throws Exception {
		super.deleteCompleted(context, formList, domainList);
	}
}
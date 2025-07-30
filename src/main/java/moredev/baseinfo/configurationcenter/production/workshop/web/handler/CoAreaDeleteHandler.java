package moredev.baseinfo.configurationcenter.production.workshop.web.handler;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.production.workshop.dao.CoAreaDao;
import moredev.baseinfo.configurationcenter.production.workshop.model.vo.CoAreaVo;
import net.bytebuddy.asm.Advice.This;

@DynamicDeleteHandler(pageCode = "pageWorkShopList",areaCode = "blockWorkShopList")
public class CoAreaDeleteHandler extends AbstractDeleteHandlerAdapter{
	private static Logger logging = LoggerFactory.getLogger(This.class);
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
	public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList)
			throws Exception {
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
	public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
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
	public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
		CoAreaDao coAreaDao = new CoAreaDao();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String existSql = " SELECT COUNT(1) FROM T_CO_AREA WHERE PARENT_ID = ? ";
		//有下级线体和工作中心可直接删除，要求如果有下级不允许删除，工作中心如果有产品生产信息不允许删除
		for (DeleteFormDomain deleteFormDomain : domainList) {
			BaseDomain domain = deleteFormDomain.getDomain();
			CoAreaVo coArea = coAreaDao.get(domain.getId());
			String areaType = coArea.getAreaType();
			String areaId = coArea.getId();
			if("0".equals(areaType)) {//车间
				//判断是否存在线体
				int count = daoSupport.queryForInt(existSql, areaId);
				if(count > 0 ) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("存在下级线体，不可删除", "config_info"));
				}
			}else if("1".equals(areaType)) {//线体
				int count = daoSupport.queryForInt(existSql, areaId);
				if(count > 0 ) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("存在下级工作中心，不可删除", "config_info"));
				}
			}
			
			String selectSql = "SELECT\r\n" + 
					"	count(1) \r\n" + 
					"FROM\r\n" + 
					"	T_WIP_TRACKING T \r\n" + 
					"WHERE\r\n" + 
					"	WORK_STATIONID IN (\r\n" + 
					"	SELECT\r\n" + 
					"		T1.ID \r\n" + 
					"	FROM\r\n" + 
					"		T_CO_AREA T1 \r\n" + 
					"	WHERE\r\n" + 
					"		T1.ID = ? \r\n" + 
					"		OR T1.PARENT_ID = ? \r\n" + 
					"	OR T1.ID = ( SELECT T2.PARENT_ID FROM T_CO_AREA T2 WHERE T2.ID = ? ) \r\n" + 
					"	)";
			int count = daoSupport.queryForInt(selectSql, areaId, areaId, areaId);
			if(count > 0 ) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("在制信息表存在相关数据，不可删除", "config_info"));
			}
		}
		for (DeleteFormDomain deleteFormDomain : domainList) {
			BaseDomain domain = deleteFormDomain.getDomain();
			CoAreaVo coArea = coAreaDao.get(domain.getId());
			String areaType = coArea.getAreaType();
			String areaId = coArea.getId();
			String areaSn = coArea.getAreaSn();
			if (!"0".equals(areaType)) { // 不为车间 时删除其关联的数据内容 车间无关联数据
				coAreaDao.deleteAreaChargeByAreaId(areaId);
				coAreaDao.deleteAreaDeviceByAreaId(areaId);
				coAreaDao.deleteCommandSetByAreaSn(areaSn, dataAuth);
				coAreaDao.deleteCommandUserInfoByAreaSn(areaSn, dataAuth);
				coAreaDao.deleteWorkStationByAreaSn(areaSn, dataAuth);
			}
			// 递归删除该数据以下的所有车间
			coAreaDao.deleteCoAreaByParentSn(areaSn, dataAuth);
		}
		return super.delete(context, formList, domainList);
	}
}
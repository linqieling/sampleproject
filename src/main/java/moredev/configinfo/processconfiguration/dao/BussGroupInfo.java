package moredev.configinfo.processconfiguration.dao;

import java.util.List;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupEmp;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;

/**
 * 
 * @ClassName: BussGroupInfo
 * @Description: 工序信息持久层
 * @author wangxiang
 * @date 2023-01-03 16:50:57
 */
public class BussGroupInfo {
	
	
	/**
	 * 
	 * @MethodName: isExistGroupCode
	 * @Description: 工序代码唯一性判断
	 * @author wangxiang
	 * @param groupCode
	 * @param dataAuth void
	 * @date 2023-01-03 16:53:06
	 */
	public static void isExistGroupCode(String groupCode, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM  T_CO_GROUP WHERE GROUP_CODE=? AND DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql,  new Object[] {groupCode, dataAuth } );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("工序代码已存在", "default_module"));
		}
	}

	/**
	 * 
	 * @MethodName: isExistGroupCode
	 * @Description: 工序代码唯一性判断(去除本身)
	 * @author wangxiang
	 * @param id
	 * @param groupCode
	 * @param dataAuth void
	 * @date 2023-01-03 16:59:09
	 */
	public static void isExistGroupCode(String id, String groupCode, String dataAuth) {
		String sql = "SELECT COUNT(1) FROM  T_CO_GROUP WHERE GROUP_CODE=? AND DATA_AUTH=?  and id != ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, new Object[] {groupCode, dataAuth,id });
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("工序代码已存在", "default_module"));
		}
	}

	/**
	 * @Description: 获取工序信息
	 * @Param: id 工序id
	 * @Author: yyz
	 * @ChangeLog: 2020-8-13 yyz 创建方法
	 */
	public static CoGroup getProcessInfo(String id) {
		
		return	ServiceFacade.getDaoSupport().find(id, CoGroup.class);
	}

	/**
	 * 工序参数编码是否存在
	 * @param paramCode 工序参数编码
	 * @param dataAuth
	 */
	public static void isExistParamCode(String paramCode, String dataAuth) {
		if(StrKit.isBlank(paramCode)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("工序参数编码不能为空", "default_module"));
		}
		String sql = "SELECT COUNT(1) FROM  T_CO_GROUP_PARAM WHERE PARAM_CODE=? AND DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql,  new Object[] {paramCode, dataAuth } );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("工序参数编码已存在", "default_module"));
		}
	}

	/**
	 * 添加工序
	 * @param groupInfo 工序基础信息
	 * @param groupParamList 工序参数列表
	 * @param groupEmpList 工序预警对象列表
	 */
	public static void addGroup(CoGroup groupInfo,List<CoGroupParam> groupParamList,List<CoGroupEmp> groupEmpList) {
		ServiceFacade.getDaoSupport().insert(groupInfo);
		ServiceFacade.getDaoSupport().insert(groupParamList.toArray());
		ServiceFacade.getDaoSupport().insert(groupEmpList.toArray());
	}
	/**
	 * 查询工序列表 
	 */
	public List<CoGroup> getProcessInfoByCondition(String dataAuth, String productStep) {
		IWrapper<CoGroup> qWrapper = WrapperBuilder.create(CoGroup.class);
		qWrapper.eq(CoGroup::getDataAuth, dataAuth).eq(CoGroup::getProductStep, productStep);
		return ServiceFacade.getDaoSupport().queryForBeanList(qWrapper);

	}
}

package moredev.configinfo.qualityconfiguration.fqcscheme.service;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.configinfo.qualityconfiguration.fqcscheme.model.entity.QmFqcScheme;

/**
 * 
 * @ClassName: IFqcSchemeService
 * @Description: FQC检验配置服务接口
 * @author wangxiang
 * @date 2023-03-15 10:15:57
 */
public interface IFqcSchemeService extends BaseService<QmFqcScheme> {
	
	/**
	 * 
	 * @MethodName: schemeNameIsExist
	 * @Description: 判断当前组织机构是否存在方案,存在返回true,反之false
	 * @author wangxiang
	 * @param schemeName
	 * @param dataAuth
	 * @return Boolean
	 * @date 2023-03-15 11:03:52
	 */
	Boolean schemeNameIsExist(String schemeName, String dataAuth);
	
	/**
	 * 
	 * @MethodName: schemeNameIsExist
	 * @Description:判断当前组织机构是否存在方案,排除指定id, 存在返回true,反之false
	 * @author wangxiang
	 * @param schemeName
	 * @param dataAuth
	 * @return Boolean
	 * @date 2023-03-15 11:03:52
	 */
	Boolean schemeNameIsExist(String schemeName, String dataAuth,String id);

	/**
	 * 
	 * @MethodName: modelCodeIdIsExistByfqcGroupAndProductSide
	 * @Description: 查询产品是否存在于指定抽检工序与面别中
	 * @author wangxiang
	 * @param fqcGroup
	 * @param productSide
	 * @param modelCodeId
	 * @param dataAuth
	 * @return boolean
	 * @date 2023-03-15 14:18:42
	 */
	boolean modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId, String dataAuth);

	/**
	 * 
	 * @MethodName: modelCodeIdIsExistByfqcGroupAndProductSide
	 * @Description: 查询产品是否存在于指定抽检工序与面别中（排除指定id方案）
	 * @author wangxiang
	 * @param fqcGroup
	 * @param productSide
	 * @param modelCodeId
	 * @param dataAuth
	 * @return boolean
	 * @date 2023-03-15 14:18:42
	 */
	boolean modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId,String dataAuth, String id);

}

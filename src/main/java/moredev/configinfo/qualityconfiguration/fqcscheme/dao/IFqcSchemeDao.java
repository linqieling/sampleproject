package moredev.configinfo.qualityconfiguration.fqcscheme.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.configinfo.qualityconfiguration.fqcscheme.model.entity.QmFqcScheme;

/**
 * 
 * @ClassName: IFqcSchemeDao
 * @Description: FQC检验配置持久层接口
 * @author wangxiang
 * @date 2023-03-15 10:21:58
 */
public interface IFqcSchemeDao extends BaseDao<QmFqcScheme>{
	/**
	 * 
	 * @MethodName: schemeNameIsExist
	 * @Description: 判断当前组织机构是否存在方案
	 * @author wangxiang
	 * @param schemeName
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-15 10:29:46
	 */
	public int schemeNameIsExist(String schemeName,String dataAuth);
	/**
	 * 
	 * @MethodName: schemeNameIsExist
	 * @Description: 判断当前组织机构是否存在方案(排除指定id外)
	 * @author wangxiang
	 * @param schemeName
	 * @param dataAuth
	 * @param id
	 * @return int
	 * @date 2023-03-15 10:29:50
	 */
	public int schemeNameIsExist(String schemeName,String dataAuth,String id);
	
	/**
	 * 
	 * @MethodName: modelCodeIdIsExistByfqcGroupAndProductSide
	 * @Description: 查询产品是否存在于指定抽检工序与面别中
	 * @author wangxiang
	 * @param fqcGroup
	 * @param productSide
	 * @param modelCodeId
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-15 14:20:29
	 */
	public int modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId, String dataAuth);
	/**
	 * 
	 * @MethodName: modelCodeIdIsExistByfqcGroupAndProductSide
	 * @Description: 查询产品是否存在于指定抽检工序与面别中（排除指定方案）
	 * @author wangxiang
	 * @param fqcGroup
	 * @param productSide
	 * @param modelCodeId
	 * @param dataAuth
	 * @param schemeId
	 * @return int
	 * @date 2023-03-15 14:20:29
	 */
	public int modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId, String dataAuth, String schemeId);

}

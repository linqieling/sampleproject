package moredev.configinfo.qualityconfiguration.fqcscheme.dao.impl;

import org.springframework.stereotype.Repository;

import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;

import moredev.configinfo.qualityconfiguration.fqcscheme.dao.IFqcSchemeDao;
import moredev.configinfo.qualityconfiguration.fqcscheme.model.entity.QmFqcScheme;

/**
 * 
 * @ClassName: FqcSchemeDaoImpl
 * @Description: FQC检验配置持久层接口实现类
 * @author wangxiang
 * @date 2023-03-15 10:22:15
 */
@Repository
public class FqcSchemeDaoImpl extends BaseDaoImpl<QmFqcScheme> implements IFqcSchemeDao{
	
	/**
	 * 
	 * @MethodName: schemeNameIsExist
	 * @Description: 判断当前组织机构是否存在方案
	 * @author wangxiang
	 * @param schemeName
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-15 10:25:49
	 */
	@Override
	public int schemeNameIsExist(String schemeName,String dataAuth) {
		
		int n = this.getJdbcDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_FQC_SCHEME WHERE DATA_AUTH = ? AND SCHEME_NAME =?", dataAuth,schemeName);
		
		return n;
	}

	/**
	 * 
	 * @MethodName: schemeNameIsExist
	 * @Description: 判断当前组织机构是否存在方案(排除指定id外)
	 * @author wangxiang
	 * @param schemeName
	 * @param dataAuth
	 * @param id
	 * @return int
	 * @date 2023-03-15 10:26:37
	 */
	@Override
	public int schemeNameIsExist(String schemeName,String dataAuth,String id) {
		
		int n = this.getJdbcDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_FQC_SCHEME WHERE DATA_AUTH = ? AND SCHEME_NAME =? AND ID <> ?", dataAuth,schemeName,id);
		
		return n;
	}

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
	@Override
	public int modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId, String dataAuth) {
		String sql = " SELECT COUNT(1) FROM T_QM_FQC_SCHEME_ITEM  T  "
				+ " WHERE T.MODEL_CODE_ID = ?"
				+ " AND T.DATA_AUTH = ?  "
				+ " AND EXISTS( SELECT 1 FROM  T_QM_FQC_SCHEME T1 WHERE T1.ID = T.SCHEME_ID AND T1.PRODUCT_SIDE= ? AND T1.FQC_GROUP = ? )";
		int n = this.getJdbcDaoSupport().queryForInt(sql, new Object[] {modelCodeId,dataAuth,productSide,fqcGroup});
		return n;
	}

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
	@Override
	public int modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId, String dataAuth, String schemeId) {
		String sql = " SELECT COUNT(1) FROM T_QM_FQC_SCHEME_ITEM  T  "
				+ " WHERE T.MODEL_CODE_ID = ?"
				+ " AND T.DATA_AUTH = ?  "
				+ " AND T.SCHEME_ID <> ?  "
				+ " AND EXISTS( SELECT 1 FROM  T_QM_FQC_SCHEME T1 WHERE T1.ID = T.SCHEME_ID AND T1.PRODUCT_SIDE= ? AND T1.FQC_GROUP = ? )";
		int n = this.getJdbcDaoSupport().queryForInt(sql, new Object[] {modelCodeId,dataAuth,schemeId,productSide,fqcGroup});
		return n;
	}
}

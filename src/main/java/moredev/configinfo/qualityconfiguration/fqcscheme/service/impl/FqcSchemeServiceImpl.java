package moredev.configinfo.qualityconfiguration.fqcscheme.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.configinfo.qualityconfiguration.fqcscheme.dao.IFqcSchemeDao;
import moredev.configinfo.qualityconfiguration.fqcscheme.model.entity.QmFqcScheme;
import moredev.configinfo.qualityconfiguration.fqcscheme.service.IFqcSchemeService;

/**
 * 
 * @ClassName: FqcSchemeServiceImpl
 * @Description:  FQC检验配置服务接口实现类
 * @author wangxiang
 * @date 2023-03-15 10:16:20
 */
@Service
public class FqcSchemeServiceImpl  extends BaseServiceImpl<QmFqcScheme> implements IFqcSchemeService{

	@Autowired 
	private IFqcSchemeDao fqcSchemeDao;

	@Override
	public Boolean schemeNameIsExist(String schemeName, String dataAuth) {
		int n = this.fqcSchemeDao.schemeNameIsExist(schemeName, dataAuth);
		if( n > 0 ) {
			return true;
		}else {
			return false;
		}
	}

	@Override
	public Boolean schemeNameIsExist(String schemeName, String dataAuth, String id) {
		int n = this.fqcSchemeDao.schemeNameIsExist(schemeName, dataAuth,id);
		if( n > 0 ) {
			return true;
		}else {
			return false;
		}
	}

	@Override
	public boolean modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId,String dataAuth) {
		int n = this.fqcSchemeDao.modelCodeIdIsExistByfqcGroupAndProductSide(fqcGroup, productSide,modelCodeId,dataAuth);
		if( n > 0 ) {
			return true;
		}else {
			return false;
		}
	}

	@Override
	public boolean modelCodeIdIsExistByfqcGroupAndProductSide(String fqcGroup, String productSide, String modelCodeId, String dataAuth, String id) {
		int n = this.fqcSchemeDao.modelCodeIdIsExistByfqcGroupAndProductSide(fqcGroup, productSide,modelCodeId,dataAuth,id);
		if( n > 0 ) {
			return true;
		}else {
			return false;
		}
	}
}

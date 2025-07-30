package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.service.impl;

import org.springframework.stereotype.Service;

import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;

import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.service.WmsMateriaexcessreceivepicService;
@Service
public class WmsMateriaexcessreceivepicServiceImpl implements WmsMateriaexcessreceivepicService {
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public Object isExistSameWmsMateriaexcessreceivepic( String abcType,String dataAuth) {
		IWrapper<WmsMateriaexcessreceivepic> create = WrapperBuilder.create(WmsMateriaexcessreceivepic.class);
		create.
		eq(WmsMateriaexcessreceivepic::getAbcType, abcType).
		eq(WmsMateriaexcessreceivepic::getDataAuth, dataAuth);
		WmsMateriaexcessreceivepic WmsMateriaexcessreceivepic = daoSupport.queryForBean(create);
		if (WmsMateriaexcessreceivepic!=null) {
			return Result.fail(WmsMateriaexcessreceivepic.getId());
		}
		else {
			return Result.success();
		}
	}

}

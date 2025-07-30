package com.more.mes.base.wms.pickscheme.func.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
 
import com.more.buss.db.defaultmodule.WmsPickTactics;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.pickscheme.func.service.WmsPickTacticsService;

import moredev.wmsinfo.retrievalmanagement.model.entity.WmsTactics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

@Service
public class WmsPickTacticsServiceImpl implements WmsPickTacticsService  {
	private static final Logger LOGGER = LoggerFactory.getLogger(WmsPickTacticsServiceImpl.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<WmsPickTactics> queryForPickTactics() {

		IWrapper<WmsPickTactics> create = WrapperBuilder.create(WmsPickTactics.class);
		List<WmsPickTactics> queryForBeanList = daoSupport.queryForBeanList(create);

		return queryForBeanList ;
	}
	@Override
	public void resetWmsPickTactics(List<WmsPickTactics> wmsPickTactics) {
		 // 2024-04-25，林逸轩，#38652，修改默认策略表数据，T_WMS_PICK_TACTICS
		 String sql="SELECT * FROM T_WMS_TACTICS";
		 //搜索所需初始化的数据
		 List<WmsTactics> wmsTacticsList = daoSupport.queryForBeanList(sql, WmsTactics.class);
		 List<WmsPickTactics> wmsPickTacticsList= new ArrayList<WmsPickTactics>();

		  HashMap<String,WmsPickTactics> hashMap = new HashMap<>();
		 HashSet <String> excitSet= new HashSet<>();
		 wmsTacticsList.forEach(wmsTactics->{
			 WmsPickTactics pickTactics = new WmsPickTactics();
			 pickTactics.setTacticsDesc(wmsTactics.getTacticsDesc());
			 pickTactics.setTacticsName(wmsTactics.getTacticsName());
			 pickTactics.setTacticsSn(wmsTactics.getTacticsSn());
			 pickTactics.setTacticsValue(wmsTactics.getTacticsValue());
			 pickTactics.setTacticsUse(wmsTactics.getTacticsUse());

			 hashMap.put(wmsTactics.getTacticsSn(), pickTactics);

			 wmsPickTacticsList.add(pickTactics);
		 });
		// 策略信息为空，初始化直接插入初始化的数据
		if (wmsPickTactics.isEmpty() || wmsPickTactics==null) {
			daoSupport.insert(wmsPickTacticsList.toArray());

		}

		else {
			//判断初始化的数据是否存在于策略信息中，存在则不初始化，不存在则初始化
			wmsPickTactics.forEach(action->{
				 excitSet.add(action.getTacticsSn());
			});
			wmsPickTacticsList.forEach(action->{
				if(excitSet.add(action.getTacticsSn())) {
					daoSupport.insert(hashMap.get(action.getTacticsSn()));
				}
			});

		}

	}


}

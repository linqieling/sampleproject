package com.more.mes.base.wms.pickscheme.func.service;

import java.util.List;

import com.more.buss.db.defaultmodule.WmsPickTactics;

public interface WmsPickTacticsService {
	List<WmsPickTactics> queryForPickTactics();
	void resetWmsPickTactics(List<WmsPickTactics> WmsPickTactics);

}

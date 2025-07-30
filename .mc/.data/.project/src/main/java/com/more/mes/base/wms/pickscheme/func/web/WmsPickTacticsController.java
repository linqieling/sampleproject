package com.more.mes.base.wms.pickscheme.func.web;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.defaultmodule.WmsPickTactics;
import com.more.fw.api.result.Result;
import com.more.mes.base.wms.pickscheme.func.service.WmsPickTacticsService;

import cn.hutool.core.bean.BeanUtil;
@RestController
@RequestMapping("/webmvc/api/wmsPickTactics")
public class WmsPickTacticsController {
	@Autowired
	WmsPickTacticsService  wmsPickTacticsService;
  @PostMapping("/reset")
  @Transactional(rollbackFor = Throwable.class)
  public Object resetWmsPickTactics() {
	  try {
		  //查询原有的策略信息
		  List<WmsPickTactics> queryForPickTactics = wmsPickTacticsService.queryForPickTactics();
		  //重置
		  wmsPickTacticsService.resetWmsPickTactics(queryForPickTactics);
		  
		
		
	} catch (Exception e) {
		
		return  Result.fail("初始化失败");
	}
	  
	  
	  
	return  Result.success("初始化成功");
}
}

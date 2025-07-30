package moredev.common.compage.tech.service;

import java.util.Map;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;

public interface ITechService extends BaseService<CoTechnics> {

	Map<String, Object> getTechPhotoInit(String id);

}

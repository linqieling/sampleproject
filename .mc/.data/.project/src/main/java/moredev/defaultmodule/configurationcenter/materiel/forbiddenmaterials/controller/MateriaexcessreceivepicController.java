package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;

import moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.service.WmsMateriaexcessreceivepicService;

@RestController
@RequestMapping("/webmvc/api/wmsMateriaexcessreceivepic")
public class MateriaexcessreceivepicController {
	@Autowired
	WmsMateriaexcessreceivepicService wmsMateriaexcessreceivepicService;
	
	@PostMapping("/isExit")
	public Object isExit(@RequestBody WmsMateriaexcessreceivepic wmsMateriaexcessreceivepic) {
		return wmsMateriaexcessreceivepicService.isExistSameWmsMateriaexcessreceivepic(wmsMateriaexcessreceivepic.getAbcType(), wmsMateriaexcessreceivepic.getDataAuth());
	}

}

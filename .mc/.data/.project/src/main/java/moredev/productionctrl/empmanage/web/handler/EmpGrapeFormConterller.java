package moredev.productionctrl.empmanage.web.handler;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;
import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeFormService;

/**
 * @ClassName  葡萄图考核控制层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年8月14日
 */

@RestController
@RequestMapping("/webmvc/api/empgrapeform")
public class EmpGrapeFormConterller {
	
	@Autowired
	EmpGrapeFormService empGrapeFormService;
	
	@PostMapping("/getScrapFixturesList")
    public Response getNumRangeColorsList() {	
		return empGrapeFormService.getNumRangeColorsList();
	}
	
	
	@PostMapping("/getEmpGrapeFormListByUerdId")	
    public Response getEmpGrapeFormListByUerdId(@RequestBody Map<String,Object> param) {	
		return empGrapeFormService.getEmpGrapeFormListByUerdId(param);
	}
	
	
	
	

}

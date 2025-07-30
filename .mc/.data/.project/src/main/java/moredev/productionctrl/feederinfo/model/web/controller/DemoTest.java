package moredev.productionctrl.feederinfo.model.web.controller;



import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

/**
 * @author lcz
 *
 */
@RestController
@RequestMapping("/webmvc/demotest")
public class DemoTest {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(DemoTest.class);
	
	@RequestMapping("/list")
	public Response list(){
		
		LOGGER.info("请求成功！！！");
		//获取业务对象
		return  Result.success("请求成功！");
	}

}

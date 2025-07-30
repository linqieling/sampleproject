package com.more.mes.base.common.func;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.common.BussCommon;
import com.more.mes.base.common.vo.SyDeptVo;

@RestController
@RequestMapping("/webmvc/api/common")
public class PublicCommonController {

	/**
	 * 
	 * @MethodName: queryBomListByItem
	 * @Description: 
	 * @author wangxiang
	 * @return List<CoBom>
	 * @date 2022-09-06 09:52:52
	 */
	@GetMapping("/dataAuthList")
	@ResponseBody
    public List<SyDeptVo> queryBomListByItem() {
		
	    UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		  
	    String userId =userPrincipal.getUserId();

		BussCommon buss = new BussCommon();
		
        return buss.queryDataAuthList(userId);
	}

}

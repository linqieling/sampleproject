package com.more.mes.base.wms.recheck.info.func;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import com.more.mes.base.wms.recheck.info.BussRecheckInfo;
import com.more.mes.base.wms.recheck.info.vo.RecheckItemVo;
import com.more.mes.common.utils.foundation.CommonMethod;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

@RestController
@RequestMapping("/webmvc/api/wms/recheckInfo")
public class RecheckInfoCommonCtroller {
	
	private static final Logger logger = LoggerFactory.getLogger(RecheckInfoCommonCtroller.class);

	
	/**  
	* @Description: 获取库存物料   
	* @param @param recheckItemVo    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2022年10月21日 
	*/  
	@PostMapping("/getRecheckItemList")
	@ResponseBody
	public PagingResult<Map<String, Object>> getRecheckItemList(@RequestBody RecheckItemVo recheckItemVo) {
		PagingResult<Map<String, Object>> pagingResult;
		BussRecheckInfo bussRecheckInfo = new BussRecheckInfo();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuthor = userPrincipal.getDataAuth();
		Pager pager = Pager.byPage(recheckItemVo.getOffset(), recheckItemVo.getLimit());
		pagingResult = bussRecheckInfo.getRecheckItemList(recheckItemVo,dataAuthor,pager);
		return pagingResult;
	}
	
	/**
	 * 
	 * @Description: 送检完成
	 * @author chs
	 * @date 2022年9月27日 下午4:21:22
	 * @param 
	 * @return
	 */
	@PostMapping("/SendComp")
	@ResponseBody
	public <T> T SendComp(@RequestBody List<RecheckDoc> recheckDocs) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();

		for(int i = 0; i < recheckDocs.size(); i ++) {
			List<Map<String, Object>> parList = CommonMethod.getParameterInfo("QM008", dataAuth);
			if(parList.size()>0) {
				String lValue = parList.get(0).get("VR_VALUE").toString();
				if(lValue.equals("1")) {
					List<Map<String, Object>> list = InspectionDao.getRecheckDetailByTestNo(recheckDocs.get(i).getId());
					for (Map<String, Object> map : list) {
						String outTimeString = String.valueOf(map.get("OUT_TIME"));
						if(!StrKit.isNotBlank(outTimeString) || outTimeString.equals("null")) {
							return (T) Result.fail(ServiceFacade.getMessageSource().getProText("该单据中有物料未进行复检出库操作","default_module"));
						}
					}
				}
			}
		}
		for(int i = 0; i < recheckDocs.size(); i ++) {
			QmInspectInfo inspectinfo =new QmInspectInfo();
			inspectinfo.setDocNo(recheckDocs.get(i).getTestDoc());
			inspectinfo.setDataAuth(dataAuth);

			inspectinfo.setStatus("2");
			inspectinfo.setCreateTime(DateKit.currentTime());
			inspectinfo.setCreateUser(userPrincipal.getUserId());
			BussRecheckInfo.editInsStatusById(inspectinfo);
			BussRecheckInfo.updateStockForSecond(userPrincipal.getUserId(), "", 
					"N", dataAuth, recheckDocs.get(i).getId());
		}
		return (T) Result.success(ServiceFacade.getMessageSource().getProText("送检完成","default_module"));
	}
}

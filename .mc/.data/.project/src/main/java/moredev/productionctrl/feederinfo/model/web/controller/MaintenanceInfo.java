package moredev.productionctrl.feederinfo.model.web.controller;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import cn.hutool.core.date.DateUtil;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainDetail;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainInfo;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceInfoDTO;

/**
 * 
 * @ClassName: MaintenanceInfo
 * @Author: lcz
 * @Date: 2023年3月13日 上午9:38:49
 * @Version: v1.0.0
 * @Description: 保养信息记录
 * 
 */
@RestController
@RequestMapping("/webmvc/api/MaintenanceInfo")
public class MaintenanceInfo {

	private static final Logger LOGGER = LoggerFactory.getLogger(MaintenanceInfo.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 
	 * @FunctionName: saveMaintenanceInfo
	 * @Author: lcz
	 * @Date: 2023年3月13日 上午9:45:26
	 * @Return：Response
	 * @Param: @Throws：
	 * @Description: 保养信息记录
	 *
	 */
	@PostMapping("/saveMaintenanceInfo")
	@RepeatSubmit
	public Response saveMaintenanceInfo(@RequestBody MaintenanceInfoDTO byxxDTO) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		if (Objects.isNull(byxxDTO)) {
			throw new RuntimeException("非法参数异常！");
		}
		LOGGER.info("参数对象:{}", byxxDTO);
		try {
			String feederSn = byxxDTO.getFeederSn();
			if (Objects.isNull(feederSn)) {
				return Result.fail("Sn不能为空！");
			}

			FeederMaintainInfo feederMaintainInfo = new FeederMaintainInfo();
			FeederMaintainDetail feederMaintainDetail = new FeederMaintainDetail();

			feederMaintainInfo.setFeederSn(feederSn);
			feederMaintainInfo.setMaintainTime(DateUtil.date());
			feederMaintainInfo.setMaintainUser(userPrincipal.getLoginName());

			FeederMaintainInfo insert = daoSupport.insert(feederMaintainInfo);

			LOGGER.info("主表信息：{}", insert);
			feederMaintainDetail.setMaintainId(insert.getId());
			feederMaintainDetail.setMaintainContent(byxxDTO.getMaintainContent());
			feederMaintainDetail.setMaintainItemCode(byxxDTO.getMaintainItemCode());
			feederMaintainDetail.setMaintainItemName(byxxDTO.getMaintainItemName());
			feederMaintainDetail.setMaintainWay(byxxDTO.getMaintainWay());

			daoSupport.insert(feederMaintainDetail);

		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("LCZ异常:{}", e.toString());
		}

		return Result.success("保养成功!");
	}
}

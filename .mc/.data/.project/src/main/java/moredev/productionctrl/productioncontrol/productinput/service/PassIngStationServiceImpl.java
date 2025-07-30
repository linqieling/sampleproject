package moredev.productionctrl.productioncontrol.productinput.service;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItem;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.productioncontrol.model.entity.WipDcItemInfo;
import moredev.productionctrl.productioncontrol.productinput.dao.IPassingStationDao;
import moredev.productionctrl.productioncontrol.productinput.dao.ProductInputBuss;
import moredev.productionctrl.productioncontrol.productinput.model.form.ProductInputForm;
import moredev.productionctrl.productioncontrol.productinput.model.vo.PassStationVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PassIngStationServiceImpl extends BaseServiceImpl<WipTracking> implements IPassIngStationService {
	@Autowired
	private IPassingStationDao stationDao;
	private ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();


	@Override
	public Object checkDcItem(ProductInputForm form) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		List<WipDcItemInfo> dcItemInfos = null;
		List<WipDcItemInfo> itemInfos = stationDao.getWipDcItemInfo(
				StrKit.isNotBlank(form.getProSn()) ? form.getProSn() : form.getScanSn(), dataAuth, form.getGroupId());
		if (CollKit.isEmpty(itemInfos)) {
			// 获取数采项目
			CoTechDcItem dcItem = stationDao.getCoTechDcItem(form.getModelCodeId(), form.getGroupId());
			if (null != dcItem) {
				// 获取数采项目明细信息
				dcItemInfos = stationDao.getDcItemSubInfo(dcItem.getId());

			}
		}
		return Result.success(dcItemInfos);
	}

	@Override
	@Transactional
	public Object saveProDcItem(List<WipDcItemInfo> dcItemInfos) {
		// TODO Auto-generated method stub
		try {
			AppToolService appToolService = HttpRequestContextHolder.getHttpRequestContext().getAppToolService();
			for (WipDcItemInfo wipDcItemInfo : dcItemInfos) {
				appToolService.addSysDefCol(wipDcItemInfo,
						HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal());
			}
			WipDcItemInfo[] itemInfos = dcItemInfos.stream().toArray(WipDcItemInfo[]::new);
			stationDao.insertWipDcItemInfo(itemInfos);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("保存产品数采项目失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("保存产品数采项目成功", "default_module"));
	}

	@Override
	public Object getTrackingInfo(ProductInputForm form) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();

		Object[] res = ProductInputBuss.checkProSn(dataAuth, form.getScanSn(), form.getWorkStationId(),
				form.getWorkStationSn(), locale, loginName, form.getErrorCode());
		PassStationVo tracking = null;
		// if (StrKit.equals("N", isInput)) {
		tracking = stationDao.getTrackIngInfo(form.getScanSn(), dataAuth);


		Logger LOGGER = LoggerFactory.getLogger(this.getClass());
		LOGGER.info("[中末工序111111111111111111111111111111111111111111111111111111111111111111111111111111]");
		LOGGER.info(form.getWorkStationSn());
		LOGGER.info(tracking.getMoNumber());
		LOGGER.info("[中末工序22222222222222222222222222222222222222222222222222222222222222222223332]");

		//过站产品数
		int passpro = 0;
		passpro = stationDao.getPassProductt(tracking.getMoNumber(), form.getWorkStationSn());
		LOGGER.info("[中末工序7777777777777777777777777]", passpro);
		int lastNum = 0;
		lastNum = stationDao.getLastNum(form.getScanSn());
		LOGGER.info("[中末工序6666666666666666666666666]");

		LOGGER.info("获取到的PassProduct数量: {}", passpro);
		LOGGER.info("获取到的LastNum数量: {}", lastNum);

		LOGGER.info("[中末工序33333333333333333333333333333333333333333333333333333333333333333333333344444]");
		tracking.setPassProduct(passpro + lastNum);

		LOGGER.info("[中末工序5555555555555555555555555555555555555555]"+tracking.getPassProduct());
		if (StrKit.toString(res[7]).startsWith("NG")) {
			return Result.fail(StrKit.toString(res[7])+","+tracking.getMoNumber()+","+tracking.getMoNumberId());
		}
		String isInput = StrKit.toString(res[3]);
		// String isInput = "N";

		if (null == tracking) {
			return Result.fail("-1",
					ServiceFacade.getMessageSource().getProText("当前SN信息不存在，若为产品投入，请使用首工序过站", "default_module"));
		}

		// }
		return Result.success(tracking);
	}

	@Override
	@Transactional
	public Object passSaveSnAct(ProductInputForm form) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		String printDeviceVal = StrKit.toString(form.getPrintDeviceVal());// 隐藏打印机下拉框值
		String PrintId = "";
		String res = "";
		try {
			//是否开启模具校验
			CoGroup group = productWorkReportDaoImpl.getIsMold(form.getWorkStationSn(),dataAuth);
			if (null != group) {
				int count = productWorkReportDaoImpl.getMoldOnlineInfo(form.getMoNumberId(),form.getWorkStationId());
				if (count == 0) {
					res = "当前工序未上线模具，无法报工！";
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("当前工序未上线模具，无法报工！", "default_module"));
				}
				WipTracking wipTracking = productWorkReportDaoImpl.getWipTracking(form.getProSn());
				//获取上线模具扣减寿命
				List<Map<String,Object>> moldList = productWorkReportDaoImpl.getOnLineMoldInfo(form.getMoNumberId(),form.getWorkStationId());
				for (Map<String, Object> mold : moldList) {
					String moldNo = mold.get("mold_no").toString();
					int holeNumber = Integer.parseInt(mold.get("holenumber").toString());
					int diecastingNum = Integer.parseInt(mold.get("diecasting_num").toString());
					int num = wipTracking.getProQty().intValue()/holeNumber*diecastingNum;
					productWorkReportDaoImpl.updateMoldLifeNum(moldNo,num);
				}
			}

			res = stationDao.passSaveSnAct(dataAuth, form.getProSn(), form.getWorkStationId(), form.getWorkStationSn(),
					loginName, locale, form.getMoNumber(), form.getIsInput(), form.getNextGroupId(),
					form.getErrorCode());
			if (res.startsWith("NG")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
			}

			// 获取自动打印模板id
			if (res.contains("##PRINT:")) {
				// 界面上是否已经选择了隐藏的打印机
				if (StrKit.isBlank(printDeviceVal)) {
					res = "摩尔云打印客户端未安装, 请先下载安装,无法在线打印";
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("摩尔云打印客户端未安装, 请先下载安装,无法在线打印", "default_module"));
				}
				String resSub = res.substring(res.indexOf("##PRINT:"));
				String[] printRes = resSub.split(",");
				if (printRes.length > 0) {
					String[] printResId = printRes[0].split(":");
					if (printResId.length > 1) {
						PrintId = printResId[1];
					}
				}
			}

			ProductInputBuss.editKeypStatus(form.getProSn(), form.getMoNumberId(), form.getGroupId(), dataAuth, "Y",
					"2");
		} catch (Exception e) {
			// TODO: handle exception

			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					StrKit.isBlank(res) ? ServiceFacade.getMessageSource().getProText("过站失败", "default_module") : res);
		}
		return Result
				.success(res + ServiceFacade.getMessageSource().getProText("过站成功", "default_module") + "," + PrintId);
	}

	@Override
	public Object checkErrorCode(ProductInputForm form) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();

		Map<String, Object> resMap = stationDao.scCheckEcAct(dataAuth, form.getWorkStationId(), form.getWorkStationSn(),
				form.getScanSn(), loginName, form.getErrorCode(), locale);

		if (StrKit.toString(resMap.get("RES")) != null && StrKit.toString(resMap.get("RES")).indexOf("NG") != -1) {
			return Result.fail(StrKit.toString(resMap.get("RES")));
		}
		return Result.success(resMap);
	}

	@Override
	public BigDecimal getPassStationNum(String groupId, String dataAuth) {
		return stationDao.getPassStationNum(groupId, dataAuth);
	}

}

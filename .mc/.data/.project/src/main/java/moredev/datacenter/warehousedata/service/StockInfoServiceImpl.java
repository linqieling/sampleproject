package moredev.datacenter.warehousedata.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.datacenter.warehousedata.dao.IStockInfoDao;
import moredev.datacenter.warehousedata.model.entity.ViewTwsStockDetail;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

@Service
public class StockInfoServiceImpl extends BaseServiceImpl<WmsStockInfo> implements IStockInfoService {

	@Autowired
	private IStockInfoDao infoDao;

	@Override
	@Transactional
	public Object stockLightOn(UserPrincipal userPrincipal, List<ViewTwsStockDetail> stockDetails, String type) {
		// TODO Auto-generated method stub
		if (CollKit.isEmpty(stockDetails)) {
			return Result.fail(ResponseCode.BAD_REQUEST, ServiceFacade.getMessageSource().getProText("请选择明细信息", "default_module"));
		}

		try {
			String res = "";
			for (ViewTwsStockDetail twsStockDetail : stockDetails) {
				res = light(twsStockDetail.getDataAuth(), null, twsStockDetail.getItemSn(),
						twsStockDetail.getItemCode(), twsStockDetail.getItemCodeId(), twsStockDetail.getWhId(), type,
						userPrincipal.getUserId(), userPrincipal.getLocale());
				if (!res.equals("OK")) {
					break;
				}
			}
			if (!res.equals("OK")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
			}

			for (ViewTwsStockDetail stockDetail : stockDetails) {
				List<WmsBackupMatCmd> cmdList = infoDao.getcmdList(stockDetail.getItemSn(), stockDetail.getDataAuth());
				String cmd = null;
				if (cmdList != null && cmdList.size() > 0) {
					String offCmd = "";// 灭灯
					String ligCmd = "";// 亮灯
					String flaCmd = "";// 闪灯
					for (WmsBackupMatCmd matCmd : cmdList) {
						cmd = matCmd.getCmd();
						if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
							String[] cmdStr = cmd.split("@@OFF");
							offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@LIGHT") != -1) { // 有亮灯指令
							String[] cmdStr = cmd.split("@@LIGHT");
							ligCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@FLASH") != -1) { // 有闪灯指令
							String[] cmdStr = cmd.split("@@FLASH");
							flaCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
					}
					String lightCmd = offCmd + ligCmd + flaCmd;
					com.more.led.executor.Shelfexecutor shelf = new com.more.led.executor.Shelfexecutor();
					Boolean isTrue = shelf.Execute(lightCmd);
				}
			}

		} catch (Throwable e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("亮灯失败", "default_module"));
		}

		return Result.success(getLightResMsg(type));
	}

	private String getLightResMsg(String type) {
		String msg = "";
		switch (type) {
		case "28":
			msg = ServiceFacade.getMessageSource().getProText("亮灯成功", "default_module");
			break;
		case "29":
			msg = ServiceFacade.getMessageSource().getProText("灭灯成功", "default_module");
			break;
		default:
			break;
		}
		return msg;
	}
	
	/**
     * 
     *  根据单号  执行亮灯/灭灯的存储过程
     * @param dataAuth 组织机构
     * @param docNo 单据号
     * @param whCode  仓库
     * @param type 操作类型
     * @param modelAction
     * @return
     */
	public String light(String dataAuth, String docNo, String itemSn, String itemCode, String itemCodeId, String whCode,
			String type, String loginName, String mLang) {
		return this.light(dataAuth, null, itemCode, itemCodeId, whCode, null, itemSn, type, loginName, mLang);
    }
    
    /**
     *  执行亮灯/灭灯的存储过程
	 * @param dataAuth 组织机构(M_DATA_AUTH)
	 * @param docNo 单据号(M_DOC_NO)
	 * @param whCode 仓库(M_WH_CODE)
	 * @param storageSn 库位(M_STORAGE_SN)
	 * @param sn 物料条码(M_SN)
	 * @param mark 操作码(M_MARK)
	 * 用户(M_EMP)
	 * @return
	 */
	public String light(String dataAuth, String docNo, String itemCode, String itemCodeId, String whCode,
			String storageSn, String sn, String mark, String loginName, String mLang) {
		return infoDao.light(dataAuth, docNo, whCode, storageSn, sn, mark, itemCode, null, null, itemCodeId, loginName,
				mLang);
	 }
    

}

package moredev.wmsinfo.receivemanagement.other.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.other.dao.OtherReceiveDocDao;
import moredev.wmsinfo.receivemanagement.other.model.vo.ResponseVo;
import moredev.wmsinfo.receivemanagement.service.ReceiveDocService;
import moredev.wmsinfo.wmsmanage.stockmanagement.erp.OutOrderWriteBackBase;
import moredev.wmsinfo.wmsmanage.stockmanagement.erp.OutOrderWriteBackService;

/**
 * @author hqj
 * @version 1.0
 * @Description:其他入库单服务类
 * @date 2022年12月9日 上午11:48:51
 */
public class OtherReceiveDocService extends ReceiveDocService {

    private OtherReceiveDocDao otherReceiveDocDao = new OtherReceiveDocDao();

    public List<SelectorDataSourceVo> getSelectorList() {
        return otherReceiveDocDao.getSelectorList();
    }

    @Override
    public String getItemCodeId(WmsReceiveItem receiveItem) {
        return receiveItem.getItemCodeId();
    }
 
    public ResponseVo getResponse(String docNumber, String message, String dataAuth) {
        //二开请求外部接口获取数据
    	ResponseVo responseVo = new ResponseVo();
        responseVo.setDocNumber(docNumber);
        responseVo.setResult("200");
        responseVo.setMessage("回传成功! 单据号" + docNumber);
        Map<String, String> resMap = new HashMap<String, String>();
        try {
        	OutOrderWriteBackBase backBase = new OutOrderWriteBackService();
			resMap = backBase.sync("",docNumber, dataAuth, "", "");
		} catch (Exception e) {
			responseVo.setResult("201");
	        responseVo.setMessage("回传失败! 单据号" + docNumber);
		}
		if (resMap.get("res").equals("NG")) {
			responseVo.setResult("201");
	        responseVo.setMessage(resMap.get("msg"));
		}
        return responseVo;
    }
}


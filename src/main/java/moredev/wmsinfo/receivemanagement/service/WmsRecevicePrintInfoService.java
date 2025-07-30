package moredev.wmsinfo.receivemanagement.service;

import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;

import com.more.fw.sdk.mvc.service.BaseService;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintInfo;

/**
 * 描述：打印SN信息表接口服务类
 * @author yjh
 * 2023-11-23
 */
public interface WmsRecevicePrintInfoService extends BaseService<WmsReceivePrintInfo> {
	
	/**
	 * 获取物料拓展表的信息以及最小包装数
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public Object getMinPackQty(@RequestBody Map<String, Object> resMap);
	
	/**
	 * 获取超收发信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public Object getExcessInfo(@RequestBody Map<String, Object> resMap);
	
	/**
	 *  添加打印信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public Object addWmsRecevicePrintInfo(@RequestBody Map<String, Object> resMap);

	/**
	 *  根据打印单据的单据类型获取是否超收发信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public Object getExcessInfoByDocType(Map<String, Object> resMap);

	/**
	 *  根据传入的物料SN集合更新打印时间
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public Object updatePrintTimeBySnList(Map<String, Object> resMap);
}

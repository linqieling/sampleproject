
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
/**
 * 
 * @ClassName: CheckContainerSnOrProSnServiceImpl
 * @Description: 包装作业--校验输入的是容器sn还是产品sn
 * @author wangxiang
 * @date 2023-03-01 10:10:21
 * @Description old 52a5c7bac228449daab67763ea877349  new 228a6289a01b4702a6502aa6e6a6a928
 */
public class CheckContainerSnOrProSnServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "proSn"))) {
				return (T)Result.fail("必传参数为空");
			}
			return (T)Result.success(new PackSnInfoDao().checkContainerSnOrProSn(DataUtils.getString(dataMap, "proSn"),
					DataUtils.getString(dataMap, "dataAuth")));
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("校验容器SN失败，失败原因为：" + e.getMessage());
		}
	}
}

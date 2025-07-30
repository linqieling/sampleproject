
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.model.vo.PackContainerInfoTreeVo;

/**
 * 
 * @ClassName: GetMaxPackLevelServiceImpl
 * @Description: 包装作业--获取顶级容器信息
 * @author wangxiang
 * @date 2023-03-01 11:02:37
 * @Description old 1b0c145adcdf4a3483b2c9a5d44067bc  new dfed0d0c9da44908af35b4efbb0c3492
 */
public class GetMaxPackLevelServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "containerSn")) ||
					StringUtils.isBlank(DataUtils.getString(dataMap, "moNumber")) || 
					StringUtils.isBlank(DataUtils.getString(dataMap, "modelCodeId"))) {
				return (T)Result.fail("必传参数为空");
			}
			String containerSn = DataUtils.getString(dataMap, "containerSn");
			String dataAuth = DataUtils.getString(dataMap, "dataAuth");
			PackSnInfoDao packSnInfoDao = new PackSnInfoDao();
			List<PackContainerInfoTreeVo> list = packSnInfoDao.getPackContainerInfoList(containerSn, dataAuth, 
					DataUtils.getString(dataMap, "moNumber"), DataUtils.getString(dataMap, "modelCodeId"));
			if(list == null || list.size() == 0) {
				return (T)Result.fail("根据容器SN、制令单号、产品料号未查询到数据");
			}
			//根据容器sn获取最顶级容器信息
			PackContainerInfoTreeVo packContainerInfoTreeVo = packSnInfoDao.getParentSn(containerSn, dataAuth); 
			if(packContainerInfoTreeVo == null) {
				//根据产品sn获取最顶级容器信息
				packContainerInfoTreeVo = packSnInfoDao.getParentSnByproSN(containerSn, dataAuth);
			}
			if(packContainerInfoTreeVo == null) {
				return (T)Result.fail("容器信息不存在或已发货");
			}
			return (T)Result.success(packContainerInfoTreeVo);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("获取顶级容器信息失败，失败原因为：" + e.getMessage());
		}
	}
}

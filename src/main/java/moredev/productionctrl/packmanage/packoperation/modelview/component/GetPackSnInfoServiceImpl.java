
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packoperation.model.vo.PackSnInfoVo;
/**
 * 
 * @ClassName: GetPackSnInfoServiceImpl
 * @Description: 获取产品集合
 * @author wangxiang
 * @date 2023-03-01 10:45:06
 * @Description old 8a1be3bf3d7447a5aea684e98babf95e  new 8cf027226c014b279b905b8cb12d2b44
 */
public class GetPackSnInfoServiceImpl  implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
        try { 
        	Map<String, Object> resultMap = new HashMap<String, Object>();
            /**
                                   * 接收前台参数
             */
        	Map<String, String> mapData = DataUtils.getDataByWeb(context);
            /**
                                      * 组织机构
             */
            String dataAuth = DataUtils.getString(mapData, "dataAuth");

            /**
                                      * 制令单号
             */
            String moNumber = DataUtils.getString(mapData, "moNumber");

            /**
                                     * 容器SN
             */
            String containerSn = DataUtils.getString(mapData, "containerSn");
            /**
                                    * 产品SN
             */
            String proSn = DataUtils.getString(mapData, "proSn");
            String packType = DataUtils.getString(mapData, "packType");
            String isMixPack = DataUtils.getString(mapData, "isMixPack");
            String workStationSn = DataUtils.getString(mapData, "workStationSn");
        	List<PackSnInfoVo> itemList = new PackSnInfoDao().getPackSnInfo(dataAuth, moNumber, containerSn, proSn, isMixPack, workStationSn, packType);
        	
        	PackContainerInfo packContainerInfo = new PackSnInfoDao().getContainerSnInfo(dataAuth, moNumber, containerSn);
        	/**
            *
                                 * 返回Ajax对象
            */
           resultMap.put("itemList", itemList);
           resultMap.put("map", packContainerInfo);
           return DataUtils.CommonData(resultMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("获取容器产品SN失败" + e.getMessage());
		}
    }
}

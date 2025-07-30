
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
/**
 * 
 * @ClassName: CloseContainerServiceImpl
 * @Description: 手动关结容器
 * @author wangxiang
 * @date 2023-03-01 10:55:08 
 * @Description old 2f4b1c595071441ba975185ae6feca9e new c0b599130ef448b28c6b3e59a59f6de6
 */
public class CloseContainerServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
        String msg = "OK:关结容器成功";
        try {
        	Map<String, String> dataMap = DataUtils.getDataByWeb(context);
            String dataAuth = DataUtils.getString(dataMap, "dataAuth");
        	String type = DataUtils.getString(dataMap, "type");
        	String boxSn = DataUtils.getString(dataMap, "containerSn");
        	if (type.equals("1")) {
        		List<Map<String, Object>> boxList = new PackSnInfoDao().getBoxSnBybox(dataAuth, boxSn);
    			for (int i = 0; i < boxList.size(); i++) {
    				new PackSnInfoDao().closeBoxSn("1",dataAuth, boxList.get(i).get("CONTAINER_SN").toString());
    			}
			}else {
				List<PackContainerInfo> boxList= new PackSnInfoDao().getBoxSnBySub(dataAuth, boxSn);
				boolean isFalg= true;
				for (PackContainerInfo packContainerInfo : boxList) {
   				   if(!packContainerInfo.getContainerSn().equals(boxSn)) {
   					if(packContainerInfo.getContainerFlag().equals("1")) {
   						 isFalg = false;
   						 break;
    				   }
   				   }
				}
				if(!isFalg) {
					msg = "NG:父级容器存在关结状态";
					return DataUtils.fail(msg);
				}else {
					new PackSnInfoDao().closeBoxSn("0",dataAuth, boxSn);
					msg = "OK:取消关结容器成功";
					return DataUtils.success(msg);
				}
				
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("关结容器失败" + e.getMessage());
		}
		return DataUtils.success(msg);
	}
}

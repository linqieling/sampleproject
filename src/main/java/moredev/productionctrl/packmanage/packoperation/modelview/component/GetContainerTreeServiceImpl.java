
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;


/**
 * 
 * @ClassName: GetContainerTreeServiceImpl
 * @Description: 获取容器列表
 * @author wangxiang
 * @date 2023-02-28 17:00:08
 * @Description old 9fc49cbda3a14122ae5f701f95903f10  new 80d2766e24994a3d8a0913452bdb3cb5
 */
public class GetContainerTreeServiceImpl  implements FuncService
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
			 * 工作中心
			 */
			String workSn = DataUtils.getString(mapData, "workStationSn");

			/**
			 * 父级容器ID
			 */
			String parentContainerId = DataUtils.getString(mapData, "id");
			/**
			 * 搜索条件
			 */
			String boxSn = DataUtils.getString(mapData, "boxSn");
			// 是否混单包装
			String isMixPack = DataUtils.getString(mapData, "isMixPack");
			// 产品料号
			String modelCode = DataUtils.getString(mapData, "modelCode");
			// 单号
			String docNo = DataUtils.getString(mapData, "docNo");
			// 包装类型
			String packType = DataUtils.getString(mapData, "packType");
			// 包装等级
			String packLevels = DataUtils.getString(mapData, "packLevel");
			String packLevel = "";
			if (StringUtils.isNotBlank(packLevels)) {
				packLevel = packLevels.split(",")[packLevels.split(",").length - 1];
			}
			PackSnInfoDao packSnInfoDao = new PackSnInfoDao();
			List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
			if (packType.equals("1")) {
				int count = packSnInfoDao.checkMultiProcess(dataAuth, moNumber, "4");
				// >1 代表是多工序包装
				if (count > 1) {
					packType = "2";
				}
			} else if (packType.equals("4")) {
				packLevel = "";
			}
			// 通过这个校验是否混单包装
			List<Map<String, Object>> paraList =packSnInfoDao.getParameterInfo("PACK002", dataAuth);
			String showClose = paraList.get(0).get("VR_VALUE").toString();

			/**
			 * 拼装返回参数 根据parentContainerId判断是否存在上级容器 如存在则获取该parentContainerId的下一级容器树
			 * 如不存在则获取初始化根容器树
			 */
			if (parentContainerId != null) {

				/**
				 * 根据上层容器获取下层容器
				 */
				Map<String, Object> paramMap = new HashMap<>();
				List<Map<String, Object>> getByPidList = new PackSnInfoDao().getSubRootList(dataAuth, moNumber, parentContainerId, showClose,
						isMixPack, docNo);
				for (Map<String, Object> map : getByPidList) {
					if (getByPidList != null && getByPidList.size() > 0) {
						paramMap = new PackSnInfoDao().getContainerTreeParamMap(map, "true", dataAuth);
					} else {
						paramMap = new PackSnInfoDao().getContainerTreeParamMap(map, "false", dataAuth);
					}
					slist.add(paramMap);
				}
			} else {
				/**
				 * 初始化获取容器目录
				 */
				List<Map<String, Object>> rootList = new PackSnInfoDao().getRootList(dataAuth, moNumber, workSn, boxSn, isMixPack, modelCode,
						showClose, docNo, packType, packLevel);

				if (rootList != null) { 
					for (Map<String, Object> map : rootList) {
						Map<String, Object> paramMap = new HashMap<>();
						List<Map<String, Object>> getByPidList = new PackSnInfoDao().getSubRootList(dataAuth, moNumber,
								String.valueOf(map.get("ID")), showClose, isMixPack, docNo);
						if (getByPidList != null && getByPidList.size() > 0) {
							paramMap = new PackSnInfoDao().getContainerTreeParamMap(map, "true", dataAuth);
						} else {
							paramMap = new PackSnInfoDao().getContainerTreeParamMap(map, "false", dataAuth);
						}
						slist.add(paramMap);
					}
				}
			}
			PmMoBase moBase = new PmMoBase();
			if (StringUtils.isNotBlank(moNumber)) {
				List<PmMoBase> moInfoMapList = new PackSnInfoDao().getMoInfoMap(dataAuth, moNumber);
				moBase = moInfoMapList.get(0);
			}
			/**
			 * 返回Ajax对象
			 */
			resultMap.put("slist", slist);
			resultMap.put("moInfoMap", moBase);
			return DataUtils.CommonData(resultMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("查询失败" + e.getMessage());
		}
	}
}

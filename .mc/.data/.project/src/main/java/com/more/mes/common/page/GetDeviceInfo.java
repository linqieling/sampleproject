
package com.more.mes.common.page;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;





/**
 *
 * @ClassName: GetDeviceInfo
 * @Description:设备信息公共页
 * @author wangxiang
 * @date 2022-11-25 14:46:59
 */
public class GetDeviceInfo implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(GetDeviceInfo.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
    	//组织机构
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	CommModelService commModelService = context.getCommModelService();
		//前端的查询条件对象
		CommSearchDto commSearchDto = commModelService.getCommSearch(context.getRequest());
		//查询条件
		List<WhereDto> list = commSearchDto.getSearchParaList();
		// 分页对象
		McPager page = commSearchDto.getMcPager();
        Map<String, Object> paramMap = new HashMap<String, Object>();
        if(StrKit.isBlank(dataAuth)) {
        	dataAuth = context.getUserPrincipal().getDataAuth();
        }
        try {
        	String[] titleHeader = {"组织机构","设备编码","设备类型","设备名称","使用次数","校准有效期"};
    		String[] titleField = {"dataAuth","deviceSn","deviceType","deviceName","usedTimes","expireDate"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}
    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T.ID, T.DEVICE_NAME,");
    		sb.append(" T.DEVICE_SN, T2.NAME  AS DATA_AUTH,T4.VALUE AS DEVICE_TYPE, ");
    		sb.append(" T.USED_TIMES,T.EXPIRE_DATE ");
    		sb.append(" FROM T_CO_DEVICE T    LEFT JOIN SY_DEPT T2   ON T2.ID = T.DATA_AUTH ");
    		sb.append(" LEFT JOIN T_CO_DEVICE_TYPE T3      ON T.DEVICE_TYPE = T3.DEVICE_TYPE ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T4      ON T.DEVICE_TYPE = T4.CODE  AND T4.DICT_CODE = 'DEVICE_TYPE'  ");
    		sb.append(" WHERE T.DATA_AUTH = :dataAuth AND (T.EXPIRE_DATE IS NULL OR CURRENT_DATE < T.EXPIRE_DATE)");
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("deviceSn")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.DEVICE_SN " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("deviceName")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.DEVICE_NAME " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("deviceType") ||whereDto.getPageSearchColNo().trim().equals("testDeviceType")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.DEVICE_TYPE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}

            // 2024/07/24 lj #39573 增加QM004参数开关判断
			IWrapper<SysParameterIni> sysParameterIniIWrapper = WrapperBuilder.create(SysParameterIni.class);
			sysParameterIniIWrapper
					.eq(SysParameterIni::getVrClass, "QM004")
					.eq(SysParameterIni::getDataAuth, dataAuth);
			SysParameterIni sysParameterIni = ServiceFacade.getDaoSupport().queryForBean(sysParameterIniIWrapper);
			if(ObjectKit.isNotNull(sysParameterIni) && "1".equals(sysParameterIni.getVrValue())){
                sb.append(" AND CURRENT_DATE < T.EXPIRE_DATE" );
			}  

			PagingResult<CoDevice> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(), paramMap, page, CoDevice.class);
			return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			//e.printStackTrace();
			return DataUtils.fail("查询设备失败" + e.getMessage());
		}
    }

    /**
     * 公用列表控件，在修改查看页面时，通过数据库保存的值获取页面显示值
     * @param value 数据库保存的值
     * @return  页面显示值
     */
    public <T> String getShowValue(T value) {
        return "";
    }

}

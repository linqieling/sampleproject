package com.more.mes.base.wms.excessreceivepic.func;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.http.protocol.HttpContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserAuthDetail;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

@RestController
@RequestMapping("/webmvc/api/excessreceivepic")
public class ExcessReceiveCommonController {

	@PostMapping("/oninit") 
	public void oninit() { 
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//		List<UserAuthDetail> userAuthDetails = userPrincipal.getUserAuthDetails();
		String deptId = userPrincipal.getDeptId();
		String userId = userPrincipal.getUserId();
		try {
			String dataAuthSql = "select t.id\r\n" + 
					"from sy_dept t\r\n" + 
					"left join sy_user u2 on t.create_user=u2.id\r\n" + 
					"left join sy_user u3 on t.edit_user=u3.id\r\n" + 
					"left join sy_dept d on t.dept_id=d.id\r\n" + 
					"left join sy_dept d2 on t.data_auth=d2.id \r\n" + 
					"left join sy_dept t2 on t.up_id=t2.id \r\n" + 
					"where t.is_auth='1'";
			List<Map<String,Object>> dataAtus = ServiceFacade.getDaoSupport().queryForMapList(dataAuthSql);
			for(int i = 0; i < dataAtus.size(); i ++) {
//				UserAuthDetail userDetail =   userAuthDetails.get(i);
//				String dataAuth =  userDetail.getId();
				Map<String,Object> map = dataAtus.get(i);
				String dataAuth = (String) map.get("id");
				//获得所有组织机构
				String sqlExcessReceivePick = "select count(1) from T_WMS_MATERIAEXCESSRECEIVEPIC where data_Auth = ?";
				int count = ServiceFacade.getDaoSupport().queryForInt(sqlExcessReceivePick,new Object[] {dataAuth});
				//校验改组织是否存在物料超收表，不存在则新增
				List<WmsMateriaexcessreceivepic> insertList = new ArrayList<WmsMateriaexcessreceivepic>();
				if(count == 0) {
					for(int j = 1; j <= 3; j ++) {
						WmsMateriaexcessreceivepic wsmMateriaexcessreceivepic = new WmsMateriaexcessreceivepic();
						wsmMateriaexcessreceivepic.setId(IdKit.fastSimpleUUID());
						wsmMateriaexcessreceivepic.setDataAuth(dataAuth);
						wsmMateriaexcessreceivepic.setDeptId(deptId);
						Date date = new Date();
						//使数据按abc类顺序排列
						date.setTime(date.getTime() - j * 1000 - i * 3000);
						wsmMateriaexcessreceivepic.setCreateTime(date);
						wsmMateriaexcessreceivepic.setCreateUser(userId);
						wsmMateriaexcessreceivepic.setAbcType(String.valueOf(j));
						wsmMateriaexcessreceivepic.setExcessReceivePicType("1");
						insertList.add(wsmMateriaexcessreceivepic);
					}
					ServiceFacade.getDaoSupport().insert(insertList.toArray());
				}
			}
		}catch(Exception e) {
			BussLogger.productError(this.getClass(), BussLogger.getStackMsg(e));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.toString()); 
		}
	}
}

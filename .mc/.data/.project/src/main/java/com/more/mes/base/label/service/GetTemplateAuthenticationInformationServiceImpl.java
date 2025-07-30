
package com.more.mes.base.label.service;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.common.utils.tools.DataUtils;

import net.bytebuddy.asm.Advice.This;

/**
 * @Title 模板管理--获取认证信息
 * @Description 产品发货--发货清单
 * @ClassName GetTemplateAuthenticationInformationServiceImpl
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class GetTemplateAuthenticationInformationServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(This.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		try {
			Map<String,Object> resultMap = new HashMap<String, Object>();
			String digest = "unknown";
			String salt = context.getRequest().getParameter("salt");
			String sql = "SELECT ID,LIC_KEY FROM t_co_label_template_key";
			Map<String, Object> map = context.getDaoSupport().queryForMap(sql);
			String LicKey = "";
			if (map != null && StringUtils.isNotBlank(DataUtils.getMapString(map, "lic_key"))) {
				LicKey = DataUtils.getMapString(map, "lic_key");
			}
			if (salt != null && salt.length() >= 16) {
				String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
				MessageDigest md = MessageDigest.getInstance("MD5");
				md.update(("1c9d57e944a83a5f44303d24f109f294" + salt + today).getBytes());
				StringBuffer hexString = new StringBuffer();
				byte[] hash = md.digest();
				for (int i = 0; i < hash.length; i++) {
					if ((0xff & hash[i]) < 0x10) {
						hexString.append("0" + Integer.toHexString((0xFF & hash[i])));
					} else {
						hexString.append(Integer.toHexString(0xFF & hash[i]));
					}
				}
				digest = hexString.toString();
			}
			resultMap.put("key", LicKey);
			resultMap.put("digest", digest);
			resultMap.put("copyrights", 
					"本软件已依法授权给摩尔元素(厦门)科技有限公司, 其他单位和个人禁止使用, 违者必究.杰创软件拥有版权 www.jatools.com");
			return (T)Result.success(resultMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("认证失败，失败原因为：" + e.getMessage());
		}
	}
}

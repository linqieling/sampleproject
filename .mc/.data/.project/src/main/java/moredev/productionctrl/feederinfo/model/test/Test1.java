package moredev.productionctrl.feederinfo.model.test;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.dict.DictSource;
import com.more.fw.sdk.ServiceFacade;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;

/**
 * @author lcz
 *
 */
public class Test1 {
	public static void main(String[] args) {

		DateTime date = DateUtil.date();
		String sd = String.valueOf(date);
		System.out.println(sd);
		
		DictSource dictSource = ServiceFacade.getDictSource();
		
		
	

	}
}

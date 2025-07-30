package moredev.common.cls.command;

import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName	处理平台多语言
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年2月27日
 */
public class MultilingualUtil {
	
	
	public static String handleLanguage(String text) {
		//return ServiceFacade.getMessageSource().getProText(text,"default_module");
		return ServiceFacade.getMessageSource().getProText(text,"default_module");		
	}
	

}

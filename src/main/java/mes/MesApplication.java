package mes;
import java.lang.reflect.Method;
import com.more.fw.common.tools.ArrayKit;

public class MesApplication {
	public static void main(String args[]) throws Exception {
		String appHomeClassName = MesApplication.class.getName();
		String[] startArgs = new String[] {
				"--run.mode=ide",
				"--app.home.class=" + appHomeClassName
		};

		Class<?> clazz = Class.forName("com.more.fw.engine.McEngineApplication");
		Method method = clazz.getDeclaredMethod("main",  String[].class);
		method.invoke(null, new Object[] {ArrayKit.append(args, startArgs)});
	}
}

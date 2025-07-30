
package moredev.test01.testmpl.port.http;

import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.log.annotation.OperationLog;

import io.swagger.annotations.ApiOperation;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 黄琦杰
 * 2023-09-07
 */
public class PocTest1 implements IHttpService<Object> {

	@ApiOperation(value = "测试操作日志写入", notes = "OA接入模拟接口调用")
	@OperationLog(name = "测试操作日志写入")
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		return "OA接入模拟接口调用成功";
	}

	public static void main(String[] args) {
		// ①OA应用id及秘钥
		String clientId = "d48d4afe22e740dd84cdf742600a4b78";
		String clientSecret = "8BD2FBF63aE8344D5ccEdeaE4E5A21bC";
		String nonce_str = "12345622";
		String timestamp = System.currentTimeMillis() / 1000 + "";

		TreeMap<String, String> map = new TreeMap<>();
		map.put("app_id", clientId);
		map.put("nonce_str", nonce_str);
		map.put("timestamp", timestamp);
		// Http接口地址
		String url = "http://190.160.2.126:40018/n2base-osb/http/interface/poc/test2";
		// websocket接口地址
		// String url = "ws://localhost:7070/mc-buss-osb/wbs/testMq2";

		try {
			String sign = getSignature(clientSecret, map);
			url = url + "?app_id=" + clientId + "&nonce_str=" + nonce_str + "&timestamp=" + timestamp + "&sign=" + sign;
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println(url);
	}

	/**
	 * 1、将<key, value>请求参数对按key进行字典升序排序，得到有序的参数对列表N
	 * 2、将列表N中的参数对按URL键值对的格式拼接成字符串，得到字符串T（如：key1=value1&key2=value2），URL键值拼接过程value部分需要URL编码，URL编码算法用大写字母，例如%E8，而不是小写%e8
	 * 3、将应用密钥以app_key为键名，组成URL键值拼接到字符串T末尾，得到字符串S（如：key1=value1&key2=value2&app_key=密钥)
	 * 4、对字符串S进行MD5运算，将得到的MD5值所有字符转换成大写，得到接口请求签名
	 *
	 * @param appKey   分配的appKey
	 * @param paramMap 参数Map
	 * @return 返回生成的签名字符串
	 * @throws Exception 摘要算法抛出异常
	 */
	public static String getSignature(String appKey, Map<String, String> paramMap) throws Exception {
		if (paramMap == null) {
			return null;
		}
		Map<String, String> sortedParams = new TreeMap<>(paramMap);
		StringBuilder baseString = new StringBuilder();
		String temp = null;
		for (Map.Entry<String, String> param : sortedParams.entrySet()) {
			temp = param.getKey().trim();
			baseString.append(temp).append("=").append(URLEncoder.encode(param.getValue(), "UTF-8")).append("&");
		}
		if (baseString.length() > 0) {
			baseString.append("app_key=").append(appKey);
		}
		try {
			String sign = getMD5(baseString.toString());
			return sign.toUpperCase();
		} catch (Exception ex) {
			throw ex;
		}
	}

	public static String getMD5(String s) throws NoSuchAlgorithmException {
		char[] hexDigits = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
		byte[] btInput = s.getBytes();
		MessageDigest mdInst = MessageDigest.getInstance("MD5");
		mdInst.update(btInput);
		byte[] md = mdInst.digest();
		int j = md.length;
		char[] str = new char[j * 2];
		int k = 0;
		for (int i = 0; i < j; i++) {
			byte byte0 = md[i];
			str[(k++)] = hexDigits[(byte0 >>> 4 & 0xF)];
			str[(k++)] = hexDigits[(byte0 & 0xF)];
		}
		return new String(str);
	}
}

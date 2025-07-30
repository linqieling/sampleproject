package com.more.mes.util.desutils.sign.secure;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.ParseException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import org.springframework.http.HttpMethod;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.google.gson.JsonObject;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;


/**
 * 
 * @Title 发送POST请求
 * @description 发送POST请求
 * @ClassName HttpUtil
 * @author linjinrun
 * @version 2020年9月5日 created
 * @see HttpUtil
 * @since 2020年9月5日
 * @Copyright: Copyright (c) 2019
 * @Company: morelean
 */
public class HttpUtil {

	private static final CloseableHttpClient httpClients = HttpClients.createDefault();
	private final Log log = LogFactory.getLog(this.getClass());

	public static String sendPost(String url, Map<String, String> map) {
		JsonObject jsonObject = new JsonObject();
		for (Map.Entry entry : map.entrySet()) {
			jsonObject.addProperty(entry.getKey().toString(), entry.getValue().toString());
		}
		StringEntity entity = new StringEntity(jsonObject.toString(), ContentType.APPLICATION_JSON);
		HttpPost httpPost = new HttpPost(url);
		httpPost.setEntity(entity);
		CloseableHttpResponse response = null;
		try {
			response = httpClients.execute(httpPost);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HttpEntity entity1 = response.getEntity();
		String result = null;

		try {
			result = EntityUtils.toString(entity1);
		} catch (ParseException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return result;

	}

	/**
	 * 发送不带参数的HttpPost请求
	 * 
	 * @param url
	 * @return
	 */

	public static String sendPost(String url) {
		HttpPost httppost = new HttpPost(url);
		CloseableHttpResponse response = null;

		try {
			response = httpClients.execute(httppost);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HttpEntity entity = response.getEntity();
		String result = null;
		try {
			result = EntityUtils.toString(entity);
		} catch (ParseException | IOException e) {
			e.printStackTrace();

		}
		return result;

	}

	/**
	 * Post请求
	 * 
	 * @param url   请求地址
	 * @param param 请求参数
	 * @param token 认证
	 * @return
	 */
	public static String clientPost(String url, String param, String token) {
		String res = "";
		OutputStreamWriter osw = null;
		BufferedReader br = null;
		try {
			// 设置请求轻质
			URL reqUrl = new URL(url);
			// 打开代理可不要用于抓包
			// Proxy proxy = new Proxy(Type.HTTP,new InetSocketAddress("127.0.0.1",8888));
			HttpURLConnection httpURLConnection = (HttpURLConnection) reqUrl.openConnection();
			httpURLConnection.setRequestMethod("POST");
			httpURLConnection.setRequestProperty("accept", "*/*");
			httpURLConnection.setRequestProperty("connection", "Keep-Alive");
			httpURLConnection.setRequestProperty("user-agent",
					"Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");
			httpURLConnection.setRequestProperty("Content-Type", "application/json");
			httpURLConnection.setRequestProperty("Authorization", "Bearer " + token);
			// post请求设为true 默认为 false
			httpURLConnection.setDoOutput(true);
			httpURLConnection.setDoInput(true);
			osw = new OutputStreamWriter(httpURLConnection.getOutputStream(), "UTF-8");
			InputStream is = null;
			// 写入参数并刷新缓存
			osw.write(param);
			osw.flush();
			// 发送请求
			is = httpURLConnection.getInputStream();
			// 获取返回值
			br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
			res = br.readLine();
			// 断开
			is.close();
			httpURLConnection.disconnect();
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		} finally {
			try {
				if (osw != null) {
					osw.close();
				}
				if (br != null) {
					br.close();
				}
			} catch (Exception e2) {
				// TODO: handle exception
				e2.printStackTrace();
			}
		}
		return res;
	}

	/**
	 * 访问链接
	 * 
	 * @param url       网址
	 * @param paramJson 参数
	 * @param header    header
	 *
	 */
	private JSONObject postForObject(String url, JSONObject paramJson, String header) {
		if (null != paramJson) {
			log.info("-----------访问参数-----:" + paramJson.toString());
		}
		JSONObject jsonObject = null;
		String result = "";
		HttpURLConnection connection = null;
		BufferedReader reader = null;
		String line = null;
		try {
			URL goToUrl = new URL(url);
			connection = (HttpURLConnection) goToUrl.openConnection();// 根据URL生成HttpURLConnection
			connection.setRequestProperty("accept", "*/*");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("connection", "Keep-Alive");
			connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
			connection.setDoOutput(true);
			connection.setDoInput(true);
			if (!StrKit.isEmpty(header)) {
				connection.setRequestProperty("IrootechAuth", header);
			}
			connection.setRequestMethod(HttpMethod.POST.toString());// 设置请求方式
			connection.connect();// 建立TCP连接

			if (null != paramJson) {
				OutputStreamWriter out = new OutputStreamWriter(connection.getOutputStream());
				// 把数据写入请求的Body
				out.write(paramJson.toString());
				out.flush();
				out.close();
			}

			reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));// 发送http请求
			if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
				StringBuilder resultBuilder = new StringBuilder();
				// 循环读取流
				while ((line = reader.readLine()) != null) {
					resultBuilder.append(line).append(System.getProperty("line.separator"));// "\n"
				}
				result = resultBuilder.toString();
				jsonObject = sucRes();
//				jsonObject.put("res", JsonKit.toJson(result));
				jsonObject.put("res", new JSONObject(result));
				System.out.println(JsonKit.toJson(result));
				log.info("-----------  访问结果-----:" + result);
			} else {
				return failRes("请求异常");
			}
		} catch (IOException e) {
			e.printStackTrace();
			log.info("-----------访问--异常---:", e);
		} finally {
			try {
				if (reader != null) {
					reader.close();
				}
			} catch (Exception e2) {
				e2.printStackTrace();

			}
		}
		return jsonObject;
	}

	/**
	 * 访问链接--下载文件
	 * 
	 * @param url       网址
	 * @param paramJson 参数
	 * @param header    header
	 * @param filePath  路劲地址
	 * @param fileName  文件名称
	 * @param suffix    文件后缀
	 * @Author: wzy
	 * @ChangeLog: 2020-1-3 wzy 创建方法
	 */
	public void postForZip(String url, JSONObject paramJson, String header, String filePath, String fileName,
			String suffix) {
		if (null != paramJson) {
			log.info("-----------访问参数-----:" + paramJson.toString());
		}
		JSONObject jsonObject = null;
		String result = "";
		HttpURLConnection connection = null;
		BufferedReader reader = null;
		String line = null;
		InputStream inputStream = null;
		// 修改 BufferedOutputStream 定义
		BufferedOutputStream bos = null;
		BufferedInputStream bis = null;
		try {
			File file = new File(filePath);
			// 判断文件夹是否存在
			if (!file.exists()) {
				// 如果文件夹不存在，则创建新的的文件夹
				file.mkdirs();
			}
			URL goToUrl = new URL(url);
			connection = (HttpURLConnection) goToUrl.openConnection();// 根据URL生成HttpURLConnection
			connection.setRequestProperty("accept", "*/*");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("connection", "Keep-Alive");
			connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
			connection.setDoOutput(true);
			connection.setDoInput(true);
			if (!StrKit.isEmpty(header)) {
				connection.setRequestProperty("IrootechAuth", header);
			}
			connection.setRequestMethod(HttpMethod.POST.toString());// 设置请求方式
			connection.connect();// 建立TCP连接
			if (null != paramJson) {
				OutputStreamWriter out = new OutputStreamWriter(connection.getOutputStream());
				// 把数据写入请求的Body
				out.write(paramJson.toString());
				out.flush();
				out.close();
			}
			inputStream = connection.getInputStream();
			// BufferedInputStream bis = new BufferedInputStream(inputStream);
			bis = new BufferedInputStream(inputStream);
//			// 判断文件的保存路径后面是否以/结尾
//			if (!filePath.endsWith(Constants.SEPARATOR)) {
//				filePath += Constants.SEPARATOR;
//			}
			
			FileOutputStream fileOut = null;
			// 写入到文件（注意文件保存路径的后面一定要加上文件的名称）
			fileOut = new FileOutputStream(FilePathKit.join(filePath,fileName + "." + suffix));
			// BufferedOutputStream bos = new BufferedOutputStream(fileOut);
			// 修改 关闭资源文件
			bos = new BufferedOutputStream(fileOut);
			byte[] buf = new byte[4096];
			int length = bis.read(buf);
			// 保存文件
			while (length != -1) {
				bos.write(buf, 0, length);
				length = bis.read(buf);
			}

		} catch (IOException e) {
			e.printStackTrace();
			log.error("-----------访问--异常---:", e);
		} finally {
			// 关闭资源
			try {
				bos.close();
				bis.close();
				if (reader != null) {
					reader.close();
				}
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	private static JSONObject failRes(String msg) {
		JSONObject result = new JSONObject();
		result.put("success", false);
		result.put("message", msg);
		return result;
	}

	/**
	 * 成功返回
	 */
	private static JSONObject sucRes() {
		JSONObject result = new JSONObject();
		result.put("success", true);
		return result;
	}

	/**
	 * 发送数据
	 * 
	 * @param jsonObject 发送的数据内容
	 */
	public JSONObject sendDataToScm(String url, JSONObject jsonObject) {
		JSONObject response = postForObject(url, jsonObject, null);
		return response;
	}

}

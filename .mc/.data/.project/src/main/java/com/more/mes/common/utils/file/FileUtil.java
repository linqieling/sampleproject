package com.more.mes.common.utils.file;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.http.MultipartFile;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.common.tools.IoKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 文件操作工具类
 * @Description 文件操作工具类
 * @ClassName FileUtil
 * @Author zhoujun
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-3-23 zhoujun 创建类
 */
public class FileUtil{

	private static final Log log = LogFactory.getLog("FileHelper");
	/**
	 * 判断文件是否存在
	 * 
	 * @param filePath 要判断的文件路径
	 * @return
	 */
	public static boolean isExists(String filePath) {
		File file = new File(filePath);
		return file.exists();
	}

	/**
	 * 判断指定目录是否是文件夹
	 * @param path 目录路径
	 * @return
	 */
	public static boolean isDir(String path) {
		File file = new File(path);
		if (file.exists()) {
			return file.isDirectory();
		} else {
			return false;
		}
	}

	/**
	 * 文件或者目录重命名
	 * 
	 * @param oldFilePath 旧文件路径
	 * @param newName     新的文件名,可以是单个文件名和绝对路径
	 * @return
	 */
	public static boolean renameTo(String oldFilePath, String newName) {
		try {
			File oldFile = new File(oldFilePath);
			// 若文件存在
			if (oldFile.exists()) {
				// 判断是全路径还是文件名
				if (newName.indexOf("/") < 0 && newName.indexOf("\\") < 0) {
					// 单文件名，判断是windows还是Linux系统
					String absolutePath = oldFile.getAbsolutePath();
					if (newName.indexOf("/") > 0) {
						// Linux系统
						newName = absolutePath.substring(0, absolutePath.lastIndexOf("/") + 1) + newName;
					} else {
						newName = absolutePath.substring(0, absolutePath.lastIndexOf("\\") + 1) + newName;
					}
				}
				File file = new File(newName);
				// 判断重命名后的文件是否存在
				if (file.exists()) {
					System.out.println("该文件已存在,不能重命名");
				} else {
					// 不存在，重命名
					return oldFile.renameTo(file);
				}
			} else {
				System.out.println("原该文件不存在,不能重命名");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	/**
	 * 文件拷贝操作
	 * 采用nio
	 * @param sourceFile 源文件路径
	 * @param targetFile 复制的目标文件路径
	 */
	public static void copy(String sourceFile, String targetFile) {
		File source = new File(sourceFile);
		File target = new File(targetFile);
		target.getParentFile().mkdirs();
		FileInputStream fis = null;
		FileOutputStream fos = null;
		FileChannel in = null;
		FileChannel out = null;
		try {
			fis = new FileInputStream(source);
			fos = new FileOutputStream(target);
			in = fis.getChannel();// 得到对应的文件通道
			out = fos.getChannel();// 得到对应的文件通道
			in.transferTo(0, in.size(), out);// 连接两个通道，并且从in通道读取，然后写入out通道
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (out != null) {
					out.close();
				}
				if (in != null) {
					in.close();
				}
				if (fos != null) {
					fos.close();
				}
				if (fis != null) {
					fis.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * 读取Text文件操作
	 * @param filePath
	 * @return
	 */
	public static String readText(String filePath) {
		String lines = "";
		try {
			FileReader fileReader = new FileReader(filePath);
			BufferedReader bufferedReader = new BufferedReader(fileReader);
			String line = null;
			while ((line = bufferedReader.readLine()) != null) {
				lines += line + "\n";
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lines;
	}

	/**
	 * 写入Text文件操作
	 * @param filePath 写入文件所在地址
	 * @param content  文档内容
	 * @param isAppend 是否继续原有文档内容写入
	 */
	public static void writeText(String filePath, String content, boolean isAppend) {
		FileOutputStream outputStream = null;
		OutputStreamWriter outputStreamWriter = null;
		BufferedWriter bufferedWriter = null;
		try {
			outputStream = new FileOutputStream(filePath, isAppend);
			outputStreamWriter = new OutputStreamWriter(outputStream);
			bufferedWriter = new BufferedWriter(outputStreamWriter);
			bufferedWriter.write(content);
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (bufferedWriter != null) {
					bufferedWriter.close();
				}
				if (outputStreamWriter != null) {
					outputStreamWriter.close();
				}
				if (outputStream != null) {
					outputStream.close();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}


	/**
	 * 通过上一层目录和目录名得到最后的目录层次
	 * 
	 * @param previousDir 上一层目录
	 * @param dirName     当前目录名
	 * @return
	 */
	public static String getSaveDir(String previousDir, String dirName) {
		if (StringUtils.isNotBlank(previousDir)) {
			dirName = previousDir + "/" + dirName + "/";
		} else {
			dirName = dirName + "/";
		}
		return dirName;
	}

	/**
	 * 如果目录不存在，就创建文件
	 * 
	 * @param dirPath
	 * @return
	 */
	public static String mkdirs(String dirPath) {
		try {
			File file = new File(dirPath);
			if (!file.exists()) {
				file.mkdirs();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dirPath;
	}

	/**
	 * 在Linux系统中读取文件时将文件排序
	 * 
	 * @param filePath
	 * @return
	 */
	public static File[] fileSort(String filePath) {
		File[] files = new File(filePath).listFiles();
		int filesLength = files.length;
		String nextFix = FilenameUtils.getExtension(files[0].getName());
		File[] fileNames = new File[filesLength];
		for (int i = 0; i < filesLength; i++) {
			for (int j = 0; j < filesLength; j++) {
				String absolutePath = files[j].getAbsolutePath();
				if (absolutePath.endsWith("/" + i + "." + nextFix) || absolutePath.endsWith("\\" + i + "." + nextFix)) {
					fileNames[i] = new File(absolutePath);
					break;
				}
			}
		}
		return fileNames;
	}

	/**
	 * 普通文件下载，文件在服务器里面
	 * 
	 * @param request
	 * @param response
	 */
	public static void download(HttpServletRequest request, HttpServletResponse response) {
		try {
			// 设置文件下载时，文件流的格式
			String realPath = request.getServletContext().getRealPath("/");
			realPath = realPath + "index.jsp";
			BufferedInputStream bis = new BufferedInputStream(new FileInputStream(realPath));
			BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());
			// 下面这个变量保存的是要下载的文件拼接之后的完整路径
			String downName = realPath.substring(realPath.lastIndexOf("/") + 1);
			System.out.println("下载文件名=" + downName);
			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(downName, "utf-8"));
			byte[] buff = new byte[2048];
			int bytesRead;
			while (-1 != (bytesRead = bis.read(buff, 0, buff.length))) {
				bos.write(buff, 0, bytesRead);
			}
			try {
				bis.close();
				bos.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 普通文件下载，文件路径固定
	 * 
	 * @param targetFile 下载的文件路径
	 * @param response
	 */
	public static void download(String targetFile, HttpServletResponse response) {
		try {
			System.out.println("下载文件路径=" + targetFile);
			// 设置文件下载时，文件流的格式
			BufferedInputStream bis = new BufferedInputStream(new FileInputStream(targetFile));
			BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());
			// 下面这个变量保存的是要下载的文件拼接之后的完整路径
			String downName = targetFile.substring(targetFile.lastIndexOf("/") + 1);
			System.out.println("下载文件名=" + downName);
			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(downName, "utf-8"));
			byte[] buff = new byte[2048];
			int bytesRead;
			while (-1 != (bytesRead = bis.read(buff, 0, buff.length))) {
				bos.write(buff, 0, bytesRead);
			}
			try {
				bis.close();
				bos.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

//	/**
//	 * 下载网络文件
//	 * 
//	 * @param targetFile
//	 * @param response
//	 */
//	public static void downloadUrl(String targetFile, HttpServletResponse response) {
//		try {
//			URL website = new URL(targetFile);
//			ReadableByteChannel rbc = Channels.newChannel(website.openStream());
//			FileOutputStream fos = new FileOutputStream("D:/img/1.zip");// 例如：test.txt
//			fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
//			fos.close();
//		} catch (Exception e) {
//			e.printStackTrace();
//			System.out.println("下载出错");
//		}
//	}

	/**
	 * 删除文件
	 * 注意：如果fileName指定的是一个目录，会将目录中的所有文件全部删除
	 * 注意：调用时要注意
	 * 
	 * @param fileName
	 * @return
	 */
	public static boolean delete(String fileName) {
		try {
			File sourceFile = new File(fileName);
			if (sourceFile.isDirectory()) {
				for (File listFile : sourceFile.listFiles()) {
					delete(listFile.getAbsolutePath());
				}
			}
			return sourceFile.delete();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	/**
	 * 获取文件扩展名
	 *
	 * @param filename 带扩展名的文件名称
	 * @return 返回文件扩展名称
	 */
	public static String ext(String filename) {
		int index = filename.lastIndexOf(".");

		if (index == -1) {
			return null;
		}
		String result = filename.substring(index + 1);
		return result;
	}

	/**
	 * 复制文件
	 *
	 * @param targetPath     复制目的地的目录
	 * @param targetName     复制目的地的文件名
	 * @param sourceFullName 被复制的文件全路径
	 * @throws IOException
	 * @author caojf
	 */
	public static void copyFile(String targetPath, String targetName, String sourceFullName) throws IOException {

		File file = new File(sourceFullName);
		copyFile(targetPath, targetName, file);
	}

	/**
	 * 复制文件
	 *
	 * @param targetPath 复制目的地的目录
	 * @param targetName 复制目的地的文件名
	 * @param sourceFile 被复制的文件
	 * @throws IOException
	 * @author caojf
	 */
	public static void copyFile(String targetPath, String targetName, File sourceFile) throws IOException {
		File newFile = new File(targetPath);
		if (!newFile.exists()) {
			newFile.mkdirs();
		}
		newFile = new File(targetPath, targetName);
		log.info(newFile.getAbsoluteFile() + "::" + sourceFile.getAbsolutePath());
		// newFile.createNewFile();
		// 修改 创建文件
		boolean isCreate = newFile.createNewFile();
		if (!isCreate) {
			log.error("创建新文件失败：com.more.util.file.FileHelper:copyFile().isCreate:" + isCreate);
		}
		FileUtils.copyFile(sourceFile, newFile);
	}

	/**
	 * 将字节流转换成文件
	 *
	 * @param fullfilepath 保存文件的完整路径
	 * @param data         文件的字节流
	 * @throws Exception
	 */
	public static void saveFile(String fullfilepath, byte[] data) throws Exception {
		if (data != null) {

			File file = new File(fullfilepath);
			if (file.exists()) {
				// file.delete();
				// 修改 判断创建文件成功与否
				boolean isdel = file.delete();
				log.error("文件删除失败，com.more.util.file.FileHelper:saveFile():isCreate：" + isdel);
			}
			if (!file.getParentFile().exists()) {
				file.getParentFile().mkdirs();
			}
			// FileOutputStream fos = new FileOutputStream(file);
			// 修改 需要使用try..catch..finally 正确关闭资源
			FileOutputStream fos = null;
			try {
				fos = new FileOutputStream(file);
				fos.write(data, 0, data.length);
				fos.flush();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} finally {
				// 关闭资源
				fos.close();
			}
		}
	}

	/**
	 * 将base64字符串转换成文件
	 *
	 * @param fullfilepath 保存文件的完整路径
	 * @param base64       文件的base64字符串
	 * @throws Exception
	 */
	public static void saveFile(String fullfilepath, String base64) throws Exception {
		saveFile(fullfilepath, Base64.getDecoder().decode(base64));
	}

	/**
	 * 将文件转换成base64字符串
	 *
	 * @param fullfilepath 文件完整路径
	 * @return 返回文件的base64字符串
	 * @throws Exception
	 */
	public static String readFile(String fullfilepath) throws Exception {
		// FileInputStream inStream = new FileInputStream(fullfilepath);
		// // byte数组用于存放图片字节数据
		// byte[] buff = new byte[inStream.available()];
		// inStream.read(buff);
		// inStream.close();
		// String str = Base64.getEncoder().encodeToString(buff);
		// return str;
		// 修改 需要使用try..catch..finally 正确关闭资源
		FileInputStream inStream = null;
		byte[] buff = null;
		try {
			inStream = new FileInputStream(fullfilepath);
			// byte数组用于存放图片字节数据
			buff = new byte[inStream.available()];
			int count = 0;
			count = inStream.read(buff);
			if (count > 0) {
				log.info("图片字节长度：" + count);
			}
		} catch (IOException e) {
			log.error("文件转换成base64字符串失败：",e);
			inStream.close();
		} finally {
			// 关闭资源
			inStream.close();
		}
		String str = Base64.getEncoder().encodeToString(buff);
		return str;
	}
	/**
	 * 将io流转换成base64字符串
	 *
	 * @param fullfilepath 文件完整路径
	 * @return 返回文件的base64字符串
	 * @throws Exception
	 */
	public static String readInputStream(InputStream inStream) throws Exception {
		byte[] buff = null;
		try {
			// byte数组用于存放图片字节数据
			buff = IoKit.readBytes(inStream,false);
			int count = 0;
			count = inStream.read(buff);
			if (count > 0) {
				log.info("图片字节长度：" + count);
			}
		} catch (IOException e) {
			log.error("文件转换成base64字符串失败：",e);
			inStream.close();
			return DataUtils.fail("文件转换成base64字符串失败：" + e.getMessage());
		} finally {
			// 关闭资源
			inStream.close();
		}
		String str = Base64.getEncoder().encodeToString(buff);
		return str;
	}
	/**
	 * 创建并写入文件
	 *
	 * @param filePath 文件路径
	 * @param fileName 文件名称
	 * @param text     需要写入文件的内容
	 * @throws IOException
	 * @author caojf
	 */
	public static void writeStringToFile(String filePath, String fileName, String text) throws IOException {
		File newFile = new File(filePath);
		if (!newFile.exists()) {
			newFile.mkdirs();
		}
		newFile = new File(filePath, fileName);
		FileUtils.writeStringToFile(newFile, text, "UTF-8");
		// newFile.createNewFile();
		// 修改 判断创建文件成功与否
		boolean isCreate = newFile.createNewFile();
		if (!isCreate) {
			log.error("创建新文件失败：com.more.util.file.FileHelper:writeStringToFile():" + isCreate);
		}
	}

	/**
	 * 创建并写入文件
	 *
	 * @param filePath 写入的文件路径
	 * @param fileName 写入的文件名称
	 * @param file     原始文件对象
	 * @throws IOException
	 * @author caojf
	 */
	public static void writeUpFileToFile(String filePath, String fileName, File file) throws IOException {

		if (file != null) {
			File newFile = new File(filePath);
			if (!newFile.exists()) {
				newFile.mkdirs();
			}
			newFile = new File(filePath, fileName);
			if (newFile.exists()) {
				// newFile.delete();
				// 修改 判断文件删除成功与否
				boolean isdel = newFile.delete();
				log.error("删除文件失败，com.more.util.file.FileHelper:writeUpFileToFile（）：" + isdel);
			}
			// 修改 需要使用try..catch..finally 正确关闭资源
			FileInputStream fin = null;
			FileOutputStream fout = null;
			try {
				// FileInputStream fin = new FileInputStream(file);// 输入流
				fin = new FileInputStream(file);// 输入流
				try {
					// FileOutputStream fout = new FileOutputStream(newFile, true);// 输出流
					fout = new FileOutputStream(newFile, true);// 输出流
					byte[] b = new byte[1024];
					int len = -1;
					try {
						while ((len = fin.read(b)) != -1) {// 读取到末尾 返回-1 否则返回读取的字节个数
							fout.write(b, 0, len);
						}
						// fin.close(); 在finally关闭资源
						// fout.close();
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (FileNotFoundException e) {
					e.printStackTrace();
				}
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} finally {
				// 关闭资源
				fin.close();
				fout.close();
			}
			// newFile.createNewFile();
			// 修改 判断文件 创建成功与否
			boolean isCreate = newFile.createNewFile();
			if (!isCreate) {
				log.error("创建新文件失败：com.more.util.file.FileHelper:writeUpFileToFile():" + isCreate);
			}
		}
	}

	/**
	 * 解压缩文件
	 *
	 * @param inputStream 需要解压的文件流
	 * @return 返回文件名称和文件2进制字节流的Map
	 * @throws IOException
	 * @author caojf
	 */
	public static Map<String, byte[]> uncompress(InputStream inputStream) throws IOException {
		ZipInputStream zis = new ZipInputStream(inputStream);
		Map<String, byte[]> map = new HashMap<String, byte[]>();
		ZipEntry ze = null;
		while (((ze = zis.getNextEntry()) != null) && !ze.isDirectory()) {
			String name = ze.getName();
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			byte[] buffer = new byte[10240];
			int length = -1;
			while ((length = zis.read(buffer, 0, buffer.length)) > -1) {
				byteArrayOutputStream.write(buffer, 0, length);
			}
			map.put(name, byteArrayOutputStream.toByteArray());
			byteArrayOutputStream.close();
		}
		zis.close();
		return map;
	}

	/**
	 * 解压缩文件到指定目录
	 *
	 * @param zipPath 需要解压的文件完整路径
	 * @param descDir 解压到的目录路径
	 * @throws IOException
	 * @author caojf
	 */
	@SuppressWarnings({ "rawtypes", "resource" })
	public static void unZipFiles(String zipPath, String descDir) throws IOException {
		try {
			File zipFile = new File(zipPath);
			if (!zipFile.exists()) {
				return;
			}
			File pathFile = new File(descDir);
			if (!pathFile.exists()) {
				pathFile.mkdirs();
			}
			ZipFile zip = new ZipFile(zipFile, Charset.forName("GBK"));
			for (Enumeration entries = zip.entries(); entries.hasMoreElements();) {
				ZipEntry entry = (ZipEntry) entries.nextElement();
				String zipEntryName = entry.getName();
				InputStream in = zip.getInputStream(entry);
				String outPath = (descDir + File.separator + zipEntryName).replaceAll("\\*", "/");
				// 判断路径是否存在,不存在则创建文件路径
				File file = new File(outPath.substring(0, outPath.lastIndexOf('/')));
				if (!file.exists()) {
					file.mkdirs();
				}
				// 判断文件全路径是否为文件夹,如果是上面已经上传,不需要解压
				if (new File(outPath).isDirectory()) {
					continue;
				}
				// 输出文件路径信息
				OutputStream out = new FileOutputStream(outPath);
				byte[] buf1 = new byte[1024];
				int len;
				while ((len = in.read(buf1)) > 0) {
					out.write(buf1, 0, len);
				}
				zip.close();
				in.close();
				out.close();
			}
		} catch (Exception e) {
			throw new IOException(e);
		}
	}

	/**
	 * 压缩文件并返回文件流
	 *
	 * @param map 文件2进制流Map
	 * @return 返回压缩后的文件流
	 * @throws IOException
	 * @author caojf
	 */
	public static ByteArrayOutputStream compress(Map<String, byte[]> map) throws IOException {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		ZipOutputStream zipOut = new ZipOutputStream(byteArrayOutputStream);
		Set<Map.Entry<String, byte[]>> entries = map.entrySet();
		for (Map.Entry<String, byte[]> entry : entries) {
			zipOut.putNextEntry(new ZipEntry(entry.getKey()));
			zipOut.write(entry.getValue());
		}
		zipOut.close();
		return byteArrayOutputStream;
	}

	/**
	 * 将对象序列化为字符串
	 *
	 * @param obj 需要序列化的对象
	 * @return 返回序列化后的字符串
	 * @throws IOException
	 * @author caojf
	 */
	public static String serialize(Object obj) throws IOException {
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		ObjectOutputStream objectOutputStream;
		objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);
		objectOutputStream.writeObject(obj);
		String string = byteArrayOutputStream.toString("ISO-8859-1");
		objectOutputStream.close();
		return string;
	}

	/**
	 * 将字符串反序列化为对象
	 *
	 * @param str 需要序列化的对象
	 * @return 返回反序列化后的对象
	 * @throws IOException
	 * @throws ClassNotFoundException
	 * @author caojf
	 */
	public static Object serializeToObject(String str) throws IOException, ClassNotFoundException {
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(str.getBytes("ISO-8859-1"));
		ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream);
		Object object = objectInputStream.readObject();
		objectInputStream.close();
		byteArrayInputStream.close();
		return object;
	}

	/**
	 * 删除文件
	 *
	 * @param path 被删除文件绝对路径
	 * @return 删除成功返回true，否则返回false
	 */
	public static boolean deleteFile(String path) {
		boolean flag = false;
		File file = new File(path);
		// 路径为文件且不为空则进行删除
		if (file.isFile() && file.exists()) {
			// file.delete();
			// flag = true;
			// 修改 判断文件删除成功或者失败 后 返回相应的值
			boolean isdel = file.delete();
			if (!isdel) {
				flag = false;
			} else {
				flag = true;
			}
		}
		return flag;
	}

	/**
	 * 删除目录以及目录下的文件
	 *
	 * @param sPath 被删除目录的路径
	 * @return 目录删除成功返回true，否则返回false
	 */
	public static boolean deleteDirectory(String sPath) {
		// 如果sPath不以文件分隔符结尾，自动添加文件分隔符
		if (!sPath.endsWith(File.separator)) {
			sPath = sPath + File.separator;
		}
		File dirFile = new File(sPath);
		// 如果dir对应的文件不存在，或者不是一个目录，则退出
		if (!dirFile.exists() || !dirFile.isDirectory()) {
			return false;
		}
		boolean flag = true;
		// 删除文件夹下的所有文件(包括子目录)
		File[] files = dirFile.listFiles();
		for (int i = 0; i < files.length; i++) {
			// 删除子文件
			if (files[i].isFile()) {
				flag = deleteFile(files[i].getAbsolutePath());
				if (!flag)
					break;
			} // 删除子目录
			else {
				flag = deleteDirectory(files[i].getAbsolutePath());
				if (!flag)
					break;
			}
		}
		if (!flag)
			return false;
		// 删除当前目录
		if (dirFile.delete()) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 复制目录
	 *
	 * @param sourcePath 源目录
	 * @param newPath    新目录
	 * @throws IOException
	 */
	public static void copyDir(String sourcePath, String newPath) throws IOException {
		File start = new File(sourcePath);
		File end = new File(newPath);
		String[] filePath = start.list(); // 获取该文件夹下的所有文件以及目录的名字
		if (!end.exists()) {
			end.mkdir();
		}
		for (String temp : filePath) {
			// 查看其数组中每一个是文件还是文件夹
			if (new File(sourcePath + "/" + temp).isDirectory()) {
				// 为文件夹，进行递归
				copyDir(sourcePath + "/" + temp, newPath);
			} else {
				// 为文件则进行拷贝
				// 复制目的地的目录，复制目的地的文件名,被复制的文件全路径
				copyFile(newPath, temp, sourcePath + "/" + temp);
			}
		}
	}

	/**
	 * 创建目录
	 *
	 * @param path 创建目录的绝对路径
	 * @return 创建成功返回true，否则返回false
	 */
	public static boolean createDir(String path) {
		boolean flag = false;
		File file = new File(path);
		// 路径为文件且不为空则进行删除
		if (!file.exists()) {
			if (file.mkdir()) {
				flag = true;
			}
		} else {
			flag = true;
		}
		return flag;
	}

	/**
	 * 读取文件的内容
	 *
	 * @param fileName 需要读取内容的文件路径
	 * @return 文件内容
	 */
	public static String readFileContent(String fileName) {
		File file = new File(fileName);
		BufferedReader reader = null;
		StringBuffer sbf = new StringBuffer();
		try {
			reader = new BufferedReader(new FileReader(file));
			String tempStr;
			while ((tempStr = reader.readLine()) != null) {
				sbf.append(tempStr);
			}
			reader.close();
			return sbf.toString();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
		}
		return sbf.toString();
	}

	/**
	 * 读取文件的内容
	 *
	 * @param file 传入的已存在的文件对象
	 * @return 文件内容
	 */
	public static String readFileContent(File file) {
		BufferedReader reader = null;
		StringBuffer sbf = new StringBuffer();
		try {
			reader = new BufferedReader(new FileReader(file));
			String tempStr;
			while ((tempStr = reader.readLine()) != null) {
				sbf.append(tempStr);
			}
			reader.close();
			return sbf.toString();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			if (reader != null) {
				try {
					reader.close();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
		}
		return sbf.toString();
	}

	/**
	 * 根据http的文件路径保存文件
	 *
	 * @param urlString http url 地址
	 * @param fileName  文件名
	 * @param savePath  保存路径
	 * @return 返回结果OK或者NG
	 */
	public static String download(String urlString, String fileName, String savePath) {
		String result = "OK";
		OutputStream os = null;
		InputStream is = null;
		try {
			// 构造URL
			URL url = new URL(urlString);
			// 打开连接
			URLConnection con = url.openConnection();
			// 设置请求超时为5s
			con.setConnectTimeout(5 * 1000);
			if (((HttpURLConnection) con).getResponseCode() < 400) {
				// 输入流
				is = con.getInputStream();
				if (null != is) {
					// 1K的数据缓冲
					byte[] bs = new byte[1024];
					// 读取到的数据长度
					int len;
					// 输出的文件流
					File sf = new File(savePath);
					if (!sf.exists()) {
						sf.mkdirs();
					}
					os = new FileOutputStream(sf.getPath() + "/" + fileName);
					// 开始读取
					while ((len = is.read(bs)) != -1) {
						os.write(bs, 0, len);
					}
				}
			}
		} catch (Exception e) {
			result = "NG";
		} finally {
			// 完毕，关闭所有链接
			try {
				if (null != os) {
					os.close();
				}
				if (null != is) {
					is.close();
				}
			} catch (Exception e2) {
				result = "NG";
			}
		}
		return result;
	}

	/**
	 * 获取属性值
	 *
	 * @param file     文件名称
	 * @param property 属性名称
	 * @return 属性值
	 */
	//public static String getProperty(String file, String property) {
		//String result = "";
		//try {
			//result = ResourceBundle.getBundle(file).getString(property);
			//result =ReadProperties.getPorpertie(file, property);
		//} catch (Exception e) {
			//e.printStackTrace();
		//}
		//return result;
	//}

	/**
	 * 获取数据库类型 oracle pg mysql sqlserver 4种
	 *
	 * @return 返回数据库类型 oracle|pg|mysql|sqlserver
	 */
	public static String getDBType() {
		PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();
		return propertiesParamService.getProperty("db.dialect");
		// return getProperty("jdbclogger", "db.dialect");
	}

	/**
	 * 删除多文件控件上传的文件
	 * 
	 * @param jsonArr 多文件固定格式的文件json数组
	 * @param request 请求的request对象
	 * @author caojf
	 */
	public static void deleteMultiFiles(String jsonArr,ModelRequestContext context) {
		if ("".equals(jsonArr))
			jsonArr = "[]";
		HttpServletRequest request = context.getRequest();
		JSONArray array = new JSONArray(jsonArr);
		for (Object obj : array) {
			JSONObject json = new JSONObject(obj);
			String fileName = json.get("name") + "";
			String path = json.get("path") + "";

			String realPath = request.getSession().getServletContext().getRealPath(path);
			File file = new File(realPath + "/" + fileName);
			if (file.exists()) {
				// file.delete();
				// 修改 判断文件删除成功与否
				boolean isdel = file.delete();
				if (!isdel) {
					// 错误日志
					log.error("删除文件失败，com.more.util.file.FileHelper：deleteMultiFiles():" + isdel);
				}
			}
		}
	}

	/**
	 * 拷贝文件
	 * 
	 * @param srcPath  源文件路径
	 * @param destPath 新文件路径
	 * @author wzy
	 */
	public static void dirCopy(String srcPath, String destPath) {

		File src = new File(srcPath);

		if (!new File(destPath).exists()) {

			new File(destPath).mkdirs();

		}
		if (!src.exists()) {
			return;
		}
		for (File s : src.listFiles()) {

			if (s.isFile() && s.exists()) {

				fileCopy(s.getPath(), destPath + File.separator + s.getName());

			} else {
				dirCopy(s.getPath(), destPath + File.separator + s.getName());

			}

		}

	}

	/**
	 * 拷贝文件
	 * 
	 * @param srcPath  源文件路径
	 * @param destPath 新文件路径
	 * @author wzy
	 */
	public static void fileCopy(String srcPath, String destPath) {

		File src = new File(srcPath);

		File dest = new File(destPath);

		// 使用jdk1.7 try-with-resource 释放资源，并添加了缓存流

		try (InputStream is = new BufferedInputStream(new FileInputStream(src));

				OutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {

			byte[] flush = new byte[1024];

			int len = -1;

			while ((len = is.read(flush)) != -1) {

				out.write(flush, 0, len);

			}

			out.flush();

		} catch (FileNotFoundException e) {

			e.printStackTrace();

		} catch (IOException e) {

			e.printStackTrace();

		}

	}

	/**
	 * 校验目录
	 * 
	 * @param file
	 * @param path
	 * @throws IOException
	 */
	public static void chenkFile(File file, String path) throws IOException {
		if (file.exists()) {// 如果目录存在
			if (!file.isDirectory()) {// 如果文件不存在
				// file.createNewFile();// 创建文件
				// 修改 创建文件成功与否的判断
				boolean isCreate = file.createNewFile();// 创建文件
				if (!isCreate) {
					// 错误日志
					log.error("com.more.util.file.FileHelper：目录存在时创建文件失败，chenkFile().isCreate：" + isCreate);
				}
			}
		} else {// 如果目录不存在
			File file1 = new File(path);// 创建指定目录文件对象
			file1.mkdirs();// 创建目录
			// file.createNewFile();// 创建文件
			// 修改 创建文件成功与否的判断
			boolean isCreate = file.createNewFile();// 创建文件
			if (!isCreate) {
				// 错误日志
				log.error("com.more.util.file.FileHelper：目录不存在时创建文件失败，chenkFile().isCreate：" + isCreate);
			}
		}
	}

	/**
	 * 下载文件
	 * 
	 * @param sourceFileName URL
	 * @param response       HttpServletResponse
	 * @throws Exception
	 */
	public static void zip(String sourceFileName, HttpServletResponse response, String laberName) throws Exception {
		ZipOutputStream out = null;
		BufferedOutputStream bos = null;
		try {
			String[] strs = sourceFileName.split("/");
			String name = strs[(strs.length) - 1].toString();

			// 将zip以流的形式输出到前台
			response.setHeader("content-type", "application/octet-stream");
			response.setCharacterEncoding("utf-8");
			// 设置浏览器响应头对应的Content-disposition
			// 参数中 testZip 为压缩包文件名，尾部的.zip 为文件后缀
			response.setHeader("Content-disposition",
					"attachment;filename=" + new String(laberName.getBytes("utf-8"), "ISO8859-1") + ".zip");
			// 创建zip输出流
			out = new ZipOutputStream(response.getOutputStream());
			// 创建缓冲输出流
			bos = new BufferedOutputStream(out);
			File sourceFile = new File(sourceFileName);
			// 调用压缩函数
			compress(out, bos, sourceFile, sourceFile.getName());
			out.flush();

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		} finally {
			ioClose(bos, out);
		}
	}

	/**
	 * 读取文件 并下载
	 * 
	 * @param out
	 * @param bos
	 * @param sourceFile
	 * @param base
	 * @throws Exception
	 */
	private static void compress(ZipOutputStream out, BufferedOutputStream bos, File sourceFile, String base)
			throws Exception {
		FileInputStream fos = null;
		BufferedInputStream bis = null;
		try {
			// 如果路径为目录（文件夹）
			if (sourceFile.isDirectory()) {
				// 取出文件夹中的文件（或子文件夹）
				File[] flist = sourceFile.listFiles();
				if (flist.length == 0) {// 如果文件夹为空，则只需在目的地zip文件中写入一个目录进入点
					out.putNextEntry(new ZipEntry(base + "/"));
				} else {// 如果文件夹不为空，则递归调用compress，文件夹中的每一个文件（或文件夹）进行压缩
					for (int i = 0; i < flist.length; i++) {
						compress(out, bos, flist[i], base + "/" + flist[i].getName());
					}
				}
			} else {// 如果不是目录（文件夹），即为文件，则先写入目录进入点，之后将文件写入zip文件中
				out.putNextEntry(new ZipEntry(base));
				fos = new FileInputStream(sourceFile);
				bis = new BufferedInputStream(fos);

				int tag;
				// 将源文件写入到zip文件中
				while ((tag = bis.read()) != -1) {
					out.write(tag);
				}

				bis.close();
				fos.close();

			}
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		} finally {
			ioClose(bis, fos);
		}
	}

	/**
	 * 关闭流
	 * 
	 * @param closeables
	 */
	public static void ioClose(Closeable... closeables) {
		// 遍历传入需要关闭的流
		for (Closeable closeable : closeables) {
			try {
				// 判断传入的流是否为空
				if (closeable != null) {
					closeable.close();// 不为空则关闭
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public static String trim(String str, String tr) {
		if (str.endsWith(tr)) {
			str = str.substring(0, str.lastIndexOf(tr));
		}
		if (str.startsWith(tr)) {
			str = str.substring(str.indexOf(tr) + 1);
		}
		return str;
	}
	
	/**
	 * 创建并写入文件
	 *
	 * @param filePath 写入的文件路径
	 * @param fileName 写入的文件名称
	 * @param file     原始文件对象
	 * @throws IOException
	 * @author caojf
	 */
	public static void writeUpMultipartFileToFile(String filePath, String fileName, MultipartFile file) throws IOException {

		if (file != null) {
			File newFile = new File(filePath);
			if (!newFile.exists()) {
				newFile.mkdirs();
			}
			newFile = new File(filePath, fileName);
			if (newFile.exists()) {
				// newFile.delete();
				// 修改 判断文件删除成功与否
				boolean isdel = newFile.delete();
				log.error("删除文件失败，com.more.util.file.FileUtil:writeUpMultipartFileToFile（）：" + isdel);
			}
			// 修改 需要使用try..catch..finally 正确关闭资源
			FileInputStream fin = null;
			FileOutputStream fout = null;
			try {
				// FileInputStream fin = new FileInputStream(file);// 输入流
				fin = (FileInputStream) file.getInputStream();// 输入流
				try {
					// FileOutputStream fout = new FileOutputStream(newFile, true);// 输出流
					fout = new FileOutputStream(newFile, true);// 输出流
					byte[] b = new byte[1024];
					int len = -1;
					try {
						while ((len = fin.read(b)) != -1) {// 读取到末尾 返回-1 否则返回读取的字节个数
							fout.write(b, 0, len);
						}
						// fin.close(); 在finally关闭资源
						// fout.close();
					} catch (IOException e) {
						e.printStackTrace();
					}
				} catch (FileNotFoundException e) {
					e.printStackTrace();
				}
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} finally {
				// 关闭资源
				fin.close();
				fout.close();
			}
			// newFile.createNewFile();
			// 修改 判断文件 创建成功与否
			boolean isCreate = newFile.createNewFile();
			if (!isCreate) {
				log.error("创建新文件失败：com.more.util.file.FileUtil:writeUpMultipartFileToFile():" + isCreate);
			}
		}
	}
}

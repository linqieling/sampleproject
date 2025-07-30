package com.more.mes.common;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.Inflater;

import java.util.Base64;

public class Uncompress {

	  /**
		 * Deflater 是同时使用了LZ77算法与哈夫曼编码的一个无损数据压缩算法。
		 * 
		 * 使用 JDK自带的提供的 Deflater 和 Inflater 类对 json 进行压缩和解压缩：压缩方法
		 * 
		 * @param unzip
		 * @return
		 */
		public static String zipString(String unzip) {
			
			Deflater deflater = new Deflater(9); // 0 ~ 9 压缩等级 低到高
			deflater.setInput(unzip.getBytes());
			deflater.finish();

			final byte[] bytes = new byte[256];
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream(256);

			while (!deflater.finished()) {
				int length = deflater.deflate(bytes);
				outputStream.write(bytes, 0, length);
			}

			deflater.end();
			return Base64.getEncoder().encodeToString(outputStream.toByteArray());
		}

		/**
		 * 解压缩
		 * 
		 * @param zip
		 * @return
		 */
		public static String unzipString(String zip) {
			byte[] decode = null; 
		    decode = Base64.getDecoder().decode(zip); 
			Inflater inflater = new Inflater();
			inflater.setInput(decode);

			final byte[] bytes = new byte[256];
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream(256);

			try {
				while (!inflater.finished()) {
					int length = inflater.inflate(bytes);
					outputStream.write(bytes, 0, length);
				}
			} catch (DataFormatException e) {
				e.printStackTrace();
				return null;
			} finally {
				inflater.end();
			}

			return outputStream.toString();
		}

		/**
		 * 使用gzip进行压缩
		 * 
		 * @param primStr
		 * @return
		 */
		public static String compress(String primStr) {
			if (primStr == null || primStr.length() == 0) {
				return primStr;
			}
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			GZIPOutputStream gzip = null;
			try {
				gzip = new GZIPOutputStream(out);
				gzip.write(primStr.getBytes());
			} catch (IOException e) {
				e.printStackTrace();
			} finally {
				if (gzip != null) {
					try {
						gzip.close();
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
			return Base64.getEncoder().encodeToString(out.toByteArray());
		}

		/**
		 * 使用gzip进行解压缩
		 */
		public static String uncompress(String compressedStr) {
			if (compressedStr == null) {
				return null;
			}
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			ByteArrayInputStream in = null;
			GZIPInputStream ginzip = null;
			byte[] compressed = null;
			String decompressed = null;
			try {
				compressed = Base64.getDecoder().decode(compressedStr);
				in = new ByteArrayInputStream(compressed);
				ginzip = new GZIPInputStream(in);

				BufferedReader reader = new BufferedReader(new InputStreamReader(ginzip, "utf-8"));
				StringBuffer read = new StringBuffer();
				String line = "";
				while ((line = reader.readLine()) != null) {
					read.append(line);
				}
				decompressed = read.toString();
			} catch (IOException e) {
				e.printStackTrace();
			} finally {
				if (ginzip != null) {
					try {
						ginzip.close();
					} catch (IOException e) {
					}
				}
				if (in != null) {
					try {
						in.close();
					} catch (IOException e) {
					}
				}
				try {
					out.close();
				} catch (IOException e) {
				}
			}
			return decompressed;
		}
}

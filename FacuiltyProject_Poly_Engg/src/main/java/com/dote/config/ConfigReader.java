package com.dote.config;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

	private static final Properties props = new Properties();

	static {
		try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
			props.load(in);
		} catch (Exception e) {
			throw new RuntimeException("Cannot load config.properties", e);
		}
	}

	public static String get(String key) {
		return props.getProperty(key);
	}

	public static int getInt(String key) {
		return Integer.parseInt(get(key));
	}

	public static String env(String name) {
		String v = System.getenv(name);
		if (v == null)
			throw new IllegalStateException("Set environment variable " + name);
		return v;
	}

}

package com.hoandev.pinedrink;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.web.server.Ssl;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Khởi chạy ứng dụng Spring Boot, bật tác vụ định kỳ và ghi địa chỉ truy cập backend sau khi máy chủ sẵn sàng.
 */
@SpringBootApplication
@EnableScheduling
public class PineDrinkApplication {

	private static final Logger log = LoggerFactory.getLogger(PineDrinkApplication.class);

	/**
	 * Khởi chạy Spring Boot và ghi URL truy cập sau khi máy chủ web đã khởi động.
	 *
	 * @param args đối số dòng lệnh truyền cho Spring Boot
	 */
	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(PineDrinkApplication.class, args);
		if (context instanceof ServletWebServerApplicationContext webContext) {
			logApplicationStartup(webContext);
		}
	}

	/**
	 * Ghi địa chỉ local, địa chỉ theo IP máy và profile cùng cổng máy chủ thực tế.
	 *
	 * @param context ngữ cảnh máy chủ web đang chạy
	 */
	private static void logApplicationStartup(ServletWebServerApplicationContext context) {
		Environment env = context.getEnvironment();
		Ssl ssl = context.getBean(ServerProperties.class).getSsl();
		String protocol = ssl != null && ssl.isEnabled() ? "https" : "http";
		int port = context.getWebServer().getPort();
		String contextPath = context.getServletContext().getContextPath();
		if (contextPath.isEmpty()) {
			contextPath = "/";
		}
		String hostAddress = "localhost";
		try {
			hostAddress = InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			log.warn("The host name could not be determined, using `localhost` as fallback");
		}
		String[] profiles = env.getActiveProfiles();
		log.info("""
				\n----------------------------------------------------------
				\tApplication '{}' is running! Access URLs:
				\tLocal: \t\t{}://localhost:{}{}
				\tExternal: \t{}://{}:{}{}
				\tProfile(s): \t{}
				----------------------------------------------------------""",
				env.getProperty("spring.application.name"),
				protocol, port, contextPath,
				protocol, hostAddress, port, contextPath,
				profiles.length == 0 ? env.getDefaultProfiles() : profiles);
	}

}

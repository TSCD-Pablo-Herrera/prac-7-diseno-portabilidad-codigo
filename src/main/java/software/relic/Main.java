package software.relic;

import software.relic.storage.StorageFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Main {

	public static void main(String[] args) throws IOException {
		Properties config = load(args.length > 0 ? args[0] : "config/datalake.properties");
		Datalake datalake = new Datalake(StorageFactory.create(config));
		int port = Integer.parseInt(config.getProperty("server.port", "7000"));
		WebService webService = new WebService(datalake, port);
		Runtime.getRuntime().addShutdownHook(new Thread(webService::close));
		webService.init();
	}

	private static Properties load(String file) throws IOException {
		Properties properties = new Properties();
		try (InputStream in = Files.newInputStream(Path.of(file))) {
			properties.load(in);
		}
		return properties;
	}
}

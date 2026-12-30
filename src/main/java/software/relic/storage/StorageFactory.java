package software.relic.storage;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

/**
 * Crea el almacenamiento a partir de configuracion externa (fichero .properties o variables de entorno).
 * Anadir un proveedor es registrar una entrada (OCP): ni Datalake ni WebService cambian.
 */
public class StorageFactory {
	private static final Map<String, Function<Properties, ObjectStorage>> PROVIDERS = new HashMap<>();

	static {
		register("s3", p -> new S3ObjectStorage(
				required(p, "storage.s3.bucket"),
				p.getProperty("storage.s3.region", "us-east-1"),
				p.getProperty("storage.s3.endpoint")));
		register("local", p -> new LocalFileObjectStorage(Path.of(required(p, "storage.local.path"))));
		register("memory", p -> new InMemoryObjectStorage());
	}

	public static void register(String name, Function<Properties, ObjectStorage> provider) {
		PROVIDERS.put(name, provider);
	}

	public static ObjectStorage create(Properties config) {
		String name = required(config, "storage.provider");
		var provider = PROVIDERS.get(name);
		if (provider == null) throw new IllegalArgumentException("Unknown storage.provider: " + name);
		return provider.apply(config);
	}

	private static String required(Properties p, String key) {
		String value = System.getenv(key.toUpperCase().replace('.', '_'));
		if (value == null) value = p.getProperty(key);
		if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing config: " + key);
		return value;
	}
}

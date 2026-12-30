package software.relic;

import software.relic.storage.ObjectStorage;

import java.io.*;
import java.util.stream.Stream;

public class Datalake implements Closeable {
	private final ObjectStorage storage;

	public Datalake(ObjectStorage storage) {
		this.storage = storage;
	}

	public String get(String id) throws Exception {
		try (Stream<String> lines = linesFor(id)) {
			return lines
					.filter(line -> line.contains(id))
					.findFirst()
					.orElse(null);
		}
	}

	private Stream<String> linesFor(String id) throws IOException {
		return linesFor(storage.open(keyIn(id)));
	}

	private Stream<String> linesFor(InputStream is) {
		return linesFor(toReader(is)).onClose(() -> close(is));
	}

	private Stream<String> linesFor(BufferedReader reader) {
		return reader.lines();
	}

	private static String keyIn(String id) {
		return id.substring(0, 8) + ".tsv";
	}

	private static BufferedReader toReader(InputStream input) {
		return new BufferedReader(new InputStreamReader(input));
	}

	private static void close(InputStream is) {
		try {
			is.close();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void close() {
		storage.close();
	}
}

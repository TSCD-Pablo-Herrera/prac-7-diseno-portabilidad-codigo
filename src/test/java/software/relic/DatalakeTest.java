package software.relic;

import org.junit.jupiter.api.Test;
import software.relic.storage.InMemoryObjectStorage;
import software.relic.storage.ObjectNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

class DatalakeTest {
	private final InMemoryObjectStorage fake = new InMemoryObjectStorage()
			.put("ABCDEFGH.tsv", "ABCDEFGH-0001\t{\"total\":1}\nABCDEFGH-0002\t{\"total\":2}\n");

	@Test
	void returnsTheLineContainingTheId() throws Exception {
		try (Datalake datalake = new Datalake(fake)) {
			assertEquals("ABCDEFGH-0002\t{\"total\":2}", datalake.get("ABCDEFGH-0002"));
		}
	}

	@Test
	void returnsNullWhenIdIsNotInTheFile() throws Exception {
		try (Datalake datalake = new Datalake(fake)) {
			assertNull(datalake.get("ABCDEFGH-9999"));
		}
	}

	@Test
	void failsWhenTheObjectDoesNotExist() {
		try (Datalake datalake = new Datalake(fake)) {
			assertThrows(ObjectNotFoundException.class, () -> datalake.get("ZZZZZZZZ-0001"));
		}
	}
}

package software.relic.storage;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

/** Unico lugar del proyecto que conoce el SDK de AWS. */
public class S3ObjectStorage implements ObjectStorage {
	private final S3Client client;
	private final String bucket;

	public S3ObjectStorage(String bucket, String region, String endpoint) {
		this.bucket = bucket;
		var builder = S3Client.builder()
				.region(Region.of(region))
				.credentialsProvider(DefaultCredentialsProvider.builder().build());
		if (endpoint != null && !endpoint.isBlank()) {
			builder.endpointOverride(URI.create(endpoint))
					.serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build());
		}
		this.client = builder.build();
	}

	@Override
	public InputStream open(String key) throws IOException {
		try {
			return client.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build());
		} catch (NoSuchKeyException e) {
			throw new ObjectNotFoundException(key);
		} catch (SdkException e) {
			throw new IOException(e.getMessage(), e);
		}
	}

	@Override
	public void close() {
		client.close();
	}
}

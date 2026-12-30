# Dependencias antes y después

Servicio `Datalake` del proyecto [refactor-datalake](https://github.com/code-with-jj/refactor-datalake).

## Antes

```mermaid
flowchart LR
  Main --> WebService
  WebService -- "new Datalake()" --> Datalake
  Datalake --> S3Client
  Datalake --> GetObjectRequest
  Datalake --> Credenciales["DefaultCredentialsProvider"]
  subgraph SDK["AWS SDK for Java v2"]
    S3Client
    GetObjectRequest
    Credenciales
  end
```

| Dependencia | Dónde estaba | Por qué impedía la portabilidad |
|---|---|---|
| `S3Client` | campo de `Datalake`, creado en su constructor | la lógica no compila sin el SDK ni se puede sustituir el cliente |
| `GetObjectRequest` | métodos `linesFor` y `requestIn` de `Datalake` | un tipo del proveedor forma parte de la lógica |
| `AwsCredentialsProvider`, `DefaultCredentialsProvider` | `credentialsProvider()` de `Datalake` | la autenticación de AWS se decide en la lógica de negocio |
| `Region.US_EAST_1` | `s3Client()` de `Datalake` | región fijada en el código |
| `software.amazon.awssdk.annotations.NotNull` | anotación de `credentialsProvider()` | anotación propia del SDK sin necesidad |
| bucket `relic-production-mrw-datalake` | constante de `Datalake` | configuración incrustada en el código |
| `new Datalake()` | constructor de `WebService` | el servicio web no se puede probar con otro almacén |

## Después

```mermaid
flowchart LR
  Main --> StorageFactory
  Main --> WebService
  WebService --> Datalake
  Datalake --> ObjectStorage
  StorageFactory -- "storage.provider=s3" --> S3ObjectStorage
  StorageFactory -- "storage.provider=local" --> LocalFileObjectStorage
  StorageFactory -- "storage.provider=memory" --> InMemoryObjectStorage
  S3ObjectStorage -. implementa .-> ObjectStorage
  LocalFileObjectStorage -. implementa .-> ObjectStorage
  InMemoryObjectStorage -. implementa .-> ObjectStorage
  S3ObjectStorage --> SDK["AWS SDK for Java v2"]
  LocalFileObjectStorage --> NIO["java.nio.file"]
  ObjectStorage["ObjectStorage (interfaz)"]
```

- `Datalake` solo conoce la interfaz `ObjectStorage` (`open(key)` y `close()`), que recibe por constructor.
- `WebService` recibe el `Datalake` y el puerto; ya no crea nada.
- `StorageFactory` elige la implementación según la configuración externa (`config/*.properties`).
- `S3ObjectStorage` es el único fichero de `src/main` que importa el SDK de AWS. Comprobación:

```
$ grep -rln "amazonaws\|software.amazon" src/main
src/main/java/software/relic/storage/S3ObjectStorage.java
$ grep -c "amazon" src/main/java/software/relic/Datalake.java
0
```

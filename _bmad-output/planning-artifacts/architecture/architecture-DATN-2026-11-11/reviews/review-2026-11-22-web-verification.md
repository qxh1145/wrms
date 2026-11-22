# Review: kiểm chứng trên web các khẳng định công nghệ của ARCHITECTURE-SPINE (22/11/2026)

Đối tượng: `ARCHITECTURE-SPINE.md` (mục Stack dòng 446, mục Rủi ro dòng 747, AD-1, AD-5, AD-10, AD-13, AD-14, AD-21, AD-23, AD-27, Consistency Conventions dòng 408).

Lăng kính: mỗi quyết định đã chốt có được kiểm trên web hay chỉ khẳng định theo trí nhớ; phiên bản còn đúng không; công nghệ còn tồn tại và còn hợp không; mặc định hiện tại của khung dựng sẵn.

## Kết luận

Bảng Stack không có số phiên bản nào bịa: mọi số trong ngoặc đều tồn tại trên kho gốc. Nhưng chỉ sau 9 đến 11 ngày, bảy dòng backend đã có bản mới hơn, trong đó ba dòng làm đổi nội dung quyết định chứ không chỉ đổi số: FCM đã đánh dấu token đăng ký là lỗi thời ở cả SDK Java lẫn gói Flutter mà spine đang ghim; springdoc 3.2.1 đã chuyển sang Jackson 3, gỡ điểm chưa xác nhận lớn nhất của R1; Spring Boot 4.2.0 đã phát hành chính thức và là mặc định của Spring Initializr. Các khẳng định hành vi của Spring, Hibernate và PostgreSQL đều đúng khi đối chiếu mã nguồn.

Số đếm trên 45 mục ở bảng chính: 27 xác nhận, 14 có bản mới hơn hoặc đã lỗi thời, 1 sai, 3 không kiểm được.

## Cách kiểm và giới hạn

- Nguồn: metadata và POM trên Maven Central, API của npm, PyPI, pub.dev, Adoptium, GitHub (release và mã nguồn đúng tag), tài liệu chính thức của Spring, springdoc, PostgreSQL, pgjdbc, Firebase, Redgate, OpenAPI Generator. Tất cả lấy trong ngày 22/11/2026.
- Phần lớn số liệu lấy bằng `curl` đọc dữ liệu thô, không qua tóm tắt. Mục nào đọc qua công cụ tóm tắt trang thì các phát hiện chính đã được đối chiếu lại bằng dữ liệu thô.
- Không chạy dòng code nào. Mọi kết luận về "hợp nhau" là suy từ mã nguồn và tài liệu, chưa phải quan sát trên PostgreSQL thật hay JDK 25 thật.
- Bảng hỗ trợ trên spring.io dựng bằng JavaScript nên không đọc được; ngày hết hỗ trợ của Boot lấy từ endoflife.date, là nguồn thứ cấp.
- Không kiểm: Caddy, Docker Compose, Zalo Graph API, Geocoding API, Python 3.14. Các dòng này nằm ngoài danh sách ưu tiên của lượt này.
- So với `review-java-web-verification.md` (11/11/2026): các kết luận về hành vi không đổi; phần thay đổi là các bản phát hành từ 11/11 đến 22/11 và ba phát hiện mới F1, F3, F5.

Chú thích trạng thái: **XN** là xác nhận; **MỚI HƠN** là số trong spine tồn tại nhưng đã có bản mới hơn; **LỖI THỜI** là nội dung từng đúng nay không còn đúng; **SAI** là không khớp nguồn; **KHÔNG KIỂM ĐƯỢC** là nguồn không nói.

## Bảng kiểm

### A. Các dòng backend trong Stack

| # | Mục | Spine ghi | Nguồn cho thấy hôm nay | URL nguồn | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| A1 | Java (dòng 452) | 25 LTS (25.0.5) | Adoptium: `most_recent_lts` là 25; bản GA mới nhất `25.0.5+8-LTS`, có bản dựng lại `25.0.5.1+2-LTS`. Java 26 và 27 đã có nhưng không phải LTS. Boot 4.1.3 hỗ trợ Java 17 đến 27 | https://api.adoptium.net/v3/info/available_releases ; https://docs.spring.io/spring-boot/4.1/system-requirements.html | XN |
| A2 | Spring Boot (dòng 453) | 4.1 (4.1.2) | Maven Central: có 4.1.3 và 4.2.0 GA, metadata cập nhật 19/11/2026. Dòng 4.1 còn hỗ trợ mã nguồn mở tới 31/07/2027 (endoflife.date) | https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/maven-metadata.xml ; https://endoflife.date/api/spring-boot.json | MỚI HƠN; dòng ghim 4.1 vẫn hợp lệ |
| A3 | Boot 4.1 kéo theo (dòng 453) | Spring Framework 7.0, Spring Security 7.1, Jackson 3.1 | BOM 4.1.3: Spring Framework 7.0.11, Spring Security 7.1.3, Jackson 3.1.8 (kèm BOM Jackson 2 bản 2.21.8). BOM 4.1.2: 7.0.10, 7.1.2, 3.1.7 | https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.1.3/spring-boot-dependencies-4.1.3.pom | XN |
| A4 | Hibernate ORM (dòng 454) | Theo Boot 4.1 (Hibernate 7.4) | BOM 4.1.3: 7.4.15.Final (4.1.2: 7.4.13.Final). Trên Central đã có 7.4.17 và 8.0.0.CR1 | cùng POM trên; https://repo1.maven.org/maven2/org/hibernate/orm/hibernate-core/maven-metadata.xml | XN |
| A5 | Flyway (dòng 455) | 12 (12.4.0, Boot 4.1 quản lý); cần `flyway-database-postgresql` | BOM 4.1.2 và 4.1.3 đều quản lý 12.4.0. `spring-boot-starter-flyway` 4.1.3 chỉ kéo `flyway-core`, nên phải tự thêm `flyway-database-postgresql`. Bản mới nhất trên Central là 13.13.0; Boot 4.2.0 quản lý 12.11.0 | https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-flyway/4.1.3/spring-boot-flyway-4.1.3.pom ; https://repo1.maven.org/maven2/org/flywaydb/flyway-core/maven-metadata.xml | XN |
| A6 | Flyway với PostgreSQL 18 (dòng 455) | Bản cộng đồng ghi PostgreSQL 18 là "tương thích, kiểm thử hạn chế" | Ma trận của Redgate (cập nhật 26/10/2026) đặt PostgreSQL 12 đến 18 ở mức ☑ "Supported - Certified". Mức ◩ "Compatible - Limited testing" là mức của một số DB khác (ví dụ Aurora DSQL), không phải của PostgreSQL 18. Trang PostgreSQL ghi "Verified Versions: 9.2, 18" | https://documentation.red-gate.com/flyway/getting-started-with-flyway/system-requirements/supported-databases-and-versions ; https://documentation.red-gate.com/fd/postgresql-database-277579325.html | SAI (đọc nhầm chú giải; thực tế tốt hơn spine ghi) |
| A7 | PostgreSQL (dòng 456) | 18 (18.6) | Bản nhỏ hiện tại là 18.7, phát hành 12/11/2026, vá 53 CVE. PostgreSQL 19.0 phát hành 19/11/2026. Dòng 18 được hỗ trợ tới 14/11/2030 | https://www.postgresql.org/support/versioning/ ; https://www.postgresql.org/docs/release/18.7/ | MỚI HƠN; có vá bảo mật |
| A8 | Trình điều khiển JDBC (dòng 457) | 42.7 (42.7.14) | Bản mới nhất 42.7.14 (07/10/2026); Boot 4.1.3 và 4.2.0 đều quản lý bản này | https://repo1.maven.org/maven2/org/postgresql/postgresql/maven-metadata.xml | XN |
| A9 | Maven (dòng 458) | 3.10 (3.10.0); Maven 4 chưa phát hành chính thức | Có 3.10.1 (11/11/2026) và 3.10.2 (18/11/2026). Maven 4 vẫn là 4.0.0-rc-7. Boot 4.1.3 cần Maven 3.6.3 trở lên | https://repo1.maven.org/maven2/org/apache/maven/apache-maven/ | MỚI HƠN (bản vá); vế Maven 4 XN |
| A10 | springdoc-openapi (dòng 459) | 3.2 (3.2.0); bản 3.2.0 còn đọc DTO bằng Jackson 2 | 3.2.1 phát hành 20/11/2026: chuyển sang swagger-core 3.0.0 và Jackson 3 (`tools.jackson`), dựng trên Boot 4.2.0. Trang chủ ghi: "v3.2.1 is built on Spring Boot 4.2 and runs on Spring Boot 4.1 as well"; bảng tương thích ghi 4.1.x đi với 3.1.x đến 3.2.x | https://repo1.maven.org/maven2/org/springdoc/springdoc-openapi-starter-webmvc-ui/maven-metadata.xml ; https://raw.githubusercontent.com/springdoc/springdoc-openapi/main/CHANGELOG.md ; https://springdoc.org/ (mục 13.81) | MỚI HƠN; đổi nội dung của R1 |
| A11 | BouncyCastle `bcprov-jdk18on` (dòng 460) | 1.86 | 1.87 phát hành 11/11/2026, có vá CVE ở phần CMS, TSP và so tên X.500; không đụng Argon2. Spring Security 7.1.3 được dựng với 1.85 | https://repo1.maven.org/maven2/org/bouncycastle/bcprov-jdk18on/maven-metadata.xml ; https://raw.githubusercontent.com/bcgit/bc-java/r1rv87/docs/releasenotes.md | MỚI HƠN (ảnh hưởng thấp) |
| A12 | Thumbnailator (dòng 461) | 0.4 (0.4.21) | Bản mới nhất 0.4.21; metadata trên Central không đổi từ 02/10/2025 | https://repo1.maven.org/maven2/net/coobird/thumbnailator/maven-metadata.xml | XN |
| A13 | Firebase Admin Java SDK (dòng 462) | 9.11 (9.11.0) | 9.12.0 phát hành 12/11/2026 (thêm App Check, đổi JsonFactory mặc định sang Gson). Từ 9.10.0 (02/07/2026) trường `token` của `Message` đã bị đánh dấu lỗi thời; xem C8 | https://repo1.maven.org/maven2/com/google/firebase/firebase-admin/maven-metadata.xml ; https://api.github.com/repos/firebase/firebase-admin-java/releases | MỚI HƠN |
| A14 | JTS `jts-core` (dòng 463) | 1.20 (1.20.0) | Bản mới nhất 1.20.0 (30/08/2024) | https://repo1.maven.org/maven2/org/locationtech/jts/jts-core/maven-metadata.xml | XN |
| A15 | Bucket4j (dòng 464) | 8.22 (8.22.0), artifact `bucket4j_jdk17-core` | `com.bucket4j:bucket4j_jdk17-core` mới nhất 8.22.0 (03/11/2026). `bucket4j-core` dừng ở 8.10.1 từ 04/2024, nên tên artifact trong spine là đúng | https://repo1.maven.org/maven2/com/bucket4j/bucket4j_jdk17-core/maven-metadata.xml | XN |
| A16 | JUnit (dòng 465) | 6 (6.0.3, theo Boot 4.1) | BOM 4.1.3 quản lý `junit-jupiter` 6.0.3. Trên Central đã có 6.1.3; Boot 4.2.0 quản lý 6.1.3 | POM 4.1.3 ở A3; https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter/maven-metadata.xml | XN |
| A17 | Testcontainers (dòng 466) | 2.0 (2.0.5); gói `testcontainers-postgresql` | `org.testcontainers:testcontainers-postgresql` mới nhất 2.0.5; tọa độ cũ `org.testcontainers:postgresql` dừng ở 1.21.4. BOM 4.1.3 quản lý 2.0.5 | https://repo1.maven.org/maven2/org/testcontainers/testcontainers-postgresql/maven-metadata.xml | XN |
| A18 | ArchUnit (dòng 467) | 1.5 (1.5.1) | Bản mới nhất 1.5.1 (25/09/2026). Hỗ trợ class file của Java 25 có từ 1.3.2 và 1.4.1 | https://repo1.maven.org/maven2/com/tngtech/archunit/archunit/maven-metadata.xml ; https://github.com/TNG/ArchUnit/releases | XN |
| A19 | Mặc định của khung dựng sẵn (dòng 452) | Khung dựng sẵn của Spring mặc định Java 17 | Spring Initializr: Java mặc định 17 (đúng). Nhưng Boot mặc định là 4.2.0 và loại dự án mặc định là Gradle; spine không nhắc hai điều này | https://start.spring.io/metadata/client | XN, thiếu hai mặc định khác (F2) |

### B. Các điểm R1 ghi là chưa xác nhận (dòng 767)

| # | Mục | Spine ghi | Nguồn cho thấy hôm nay | URL nguồn | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| B1 | springdoc 3.2.0 và Jackson | 3.2.0 đọc DTO bằng Jackson 2, Boot ghi JSON bằng Jackson 3 | Đúng với 3.2.0: POM kéo `swagger-core-jakarta` 2.2.55 và `com.fasterxml.jackson`. 3.2.1 kéo `swagger-core` 3.0.0 và `tools.jackson`, nên điểm này gỡ được bằng cách lên 3.2.1 | https://repo1.maven.org/maven2/org/springdoc/springdoc-openapi-starter-common/3.2.0/springdoc-openapi-starter-common-3.2.0.pom ; cùng đường dẫn với 3.2.1 | XN; nay có lối gỡ |
| B2 | Flyway bản cộng đồng với PostgreSQL 18 | Chưa xác nhận | Ma trận Redgate ghi PostgreSQL 18 ở mức ☑; trang PostgreSQL ghi đã kiểm với 18. Ghi chú phát hành không nêu bản Flyway nào bắt đầu hỗ trợ 18, và chưa ai chạy thử 12.4.0 trên 18 | như A6; https://documentation.red-gate.com/fd/release-notes-for-flyway-engine-179732572.html | XN ở mức tài liệu |
| B3 | Firebase Admin SDK trên Java 25 | Chưa xác nhận | README bản 9.12.0: "We currently support Java 8 and higher"; "Java 11 and Java 17 are the best choices for new development". CI chỉ chạy Java 8, 11, 17. Không có câu nào về Java 21 hay 25 | https://raw.githubusercontent.com/firebase/firebase-admin-java/v9.12.0/README.md ; https://raw.githubusercontent.com/firebase/firebase-admin-java/v9.12.0/.github/workflows/ci.yml | KHÔNG KIỂM ĐƯỢC |
| B4 | Thumbnailator có bỏ hết metadata không | Chưa xác nhận | Riêng EXIF: chủ thư viện trả lời ở issue 158 (18/09/2020) rằng chưa có tính năng giữ EXIF trong file đầu ra; issue 52 "Keep EXIF data" vẫn mở. Về ICC, XMP, chú thích JPEG: tài liệu không nói | https://github.com/coobird/thumbnailator/issues/158 ; https://github.com/coobird/thumbnailator/issues/52 | EXIF: XN. "Hết metadata": KHÔNG KIỂM ĐƯỢC |
| B5 | Trạng thái Boot 4.2 | "Boot 4.2 đang ở bản RC" | 4.2.0 đã GA ngày 19/11/2026; kéo theo Spring Framework 7.1.0, Spring Security 7.2.0, Flyway 12.11.0, JUnit 6.1.3 | https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.0/spring-boot-dependencies-4.2.0.pom ; https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes | LỖI THỜI |

### C. Khẳng định hành vi mà các AD dựa vào

| # | Mục | Spine ghi | Nguồn cho thấy hôm nay | URL nguồn | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| C1 | Giao dịch chỉ-đọc ở mức DB (AD-3 dòng 106, AD-27 dòng 387) | Lệnh ghi trong GET bị PostgreSQL từ chối | Spring Framework 7.0.11: `HibernateJpaDialect.beginTransaction` gọi `DataSourceUtils.prepareConnectionForTransaction`, tức `Connection.setReadOnly(true)`, khi `prepareConnection` bật (mặc định) và chế độ nhả kết nối là ON_CLOSE (mặc định của `HibernateJpaVendorAdapter`). pgjdbc: `readOnlyMode` mặc định `transaction`, khi đó trình điều khiển gửi `BEGIN READ ONLY` | https://raw.githubusercontent.com/spring-projects/spring-framework/v7.0.11/spring-orm/src/main/java/org/springframework/orm/jpa/vendor/HibernateJpaDialect.java ; https://jdbc.postgresql.org/documentation/use/ | XN, với điều kiện giữ ba mặc định |
| C2 | Khóa dòng bằng JPA (AD-7, AD-12, AD-13) | Lệnh lifecycle khóa Nhóm | Hibernate 7.4.15 `PostgreSQLDialect.getForUpdateString()` trả `" for no key update"`, và `PESSIMISTIC_WRITE` dùng chuỗi này. Biến thể NOWAIT và SKIP LOCKED lại sinh `for update ...`. Thời hạn chờ dương được áp qua `lock_timeout` của kết nối, không nằm trong câu SQL | https://raw.githubusercontent.com/hibernate/hibernate-orm/7.4.15/hibernate-core/src/main/java/org/hibernate/dialect/PostgreSQLDialect.java ; https://www.postgresql.org/docs/18/explicit-locking.html | XN |
| C3 | `Propagation.MANDATORY` (AD-25 dòng 363, AD-27 dòng 386) | Báo lỗi nếu không có giao dịch | `AbstractPlatformTransactionManager` ném `IllegalTransactionStateException("No existing transaction found for transaction marked with propagation 'mandatory'")` | https://raw.githubusercontent.com/spring-projects/spring-framework/v7.0.11/spring-tx/src/main/java/org/springframework/transaction/support/AbstractPlatformTransactionManager.java | XN |
| C4 | Argon2 cần BouncyCastle (dòng 460) | `Argon2PasswordEncoder` cần `bcprov` | Spring Security 7.1.3: lớp này import `org.bouncycastle.crypto.generators.Argon2BytesGenerator`. POM đã phát hành của `spring-security-crypto` 7.1.3 không khai BouncyCastle, nên dự án phải tự thêm | https://raw.githubusercontent.com/spring-projects/spring-security/7.1.3/crypto/src/main/java/org/springframework/security/crypto/argon2/Argon2PasswordEncoder.java | XN |
| C5 | `pg_try_advisory_xact_lock` (AD-13 dòng 226) | Dùng trong giao dịch ngắn nhận việc | Tài liệu PostgreSQL 18: lấy khóa tư vấn mức giao dịch nếu có, trả `true` hoặc `false` ngay, không chờ | https://www.postgresql.org/docs/18/functions-admin.html | XN |
| C6 | Từ chối trường lạ (AD-27 dòng 390, dòng 419) | `JsonMapper` trong `core` từ chối trường lạ | Jackson 3.1: `FAIL_ON_UNKNOWN_PROPERTIES(false)`, "disabled by default as of Jackson 3.0". Vậy phải bật tường minh, đúng như spine yêu cầu cấu hình | https://raw.githubusercontent.com/FasterXML/jackson-databind/3.1/src/main/java/tools/jackson/databind/DeserializationFeature.java | XN |
| C7 | `out-of-order` của Flyway (dòng 421) | Bật để file cũ hơn vẫn chạy | `FlywayProperties.outOfOrder` có trong Boot 4.1.3 | https://raw.githubusercontent.com/spring-projects/spring-boot/v4.1.3/module/spring-boot-flyway/src/main/java/org/springframework/boot/flyway/autoconfigure/FlywayProperties.java | XN |
| C8 | Đích gửi FCM (AD-10 dòng 188, A3 dòng 402) | `device_token` lưu token FCM gốc, lấy bằng `FirebaseMessaging.instance.getToken()` | REST v1: "`token` (deprecated) ... Use `fid` instead". Tài liệu Admin SDK: trường `token` "is deprecated and will be removed". `Message.Builder.setToken` mang `@Deprecated` từ firebase-admin 9.10.0. Gói `firebase_messaging` từ 17.0.0: `getToken()` mang `@Deprecated('Use register() and onRegistered instead.')`. Chưa có ngày gỡ; hai kiểu đang được hỗ trợ song song | https://firebase.google.com/docs/reference/fcm/rest/v1/projects.messages ; https://firebase.google.com/docs/cloud-messaging/send/admin-sdk ; https://raw.githubusercontent.com/firebase/firebase-admin-java/v9.12.0/src/main/java/com/google/firebase/messaging/Message.java ; https://raw.githubusercontent.com/firebase/flutterfire/firebase_messaging-v17.0.1/packages/firebase_messaging/firebase_messaging/lib/src/messaging.dart | LỖI THỜI (API còn chạy) |

### D. Chuỗi công cụ hợp đồng

| # | Mục | Spine ghi | Nguồn cho thấy hôm nay | URL nguồn | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| D1 | orval (dòng 471) | 8 (8.47.0) | Bản mới nhất 8.48.0 (14/11/2026). orval tự dựng bằng TypeScript 6.0.3, không khai ràng buộc peer với TypeScript, cần Node từ 22.18.0 | https://registry.npmjs.org/orval | MỚI HƠN (bản nhỏ); hợp với TypeScript 6 |
| D2 | TypeScript (dòng 470) | 6.0 (6.0.3) | 6.0.3 là bản 6.x mới nhất (16/04/2026). Nhãn `latest` trên npm là 7.0.2, nên đây là ghim có chủ ý | https://registry.npmjs.org/typescript | XN |
| D3 | Enum sinh thành kiểu hợp chuỗi (AD-1 dòng 81) | Enum được sinh thành kiểu hợp chuỗi | orval: `enumGenerationType` nhận `'const'`, `'enum'`, `'union'`; mặc định là `'const'`. Muốn kiểu hợp chuỗi phải đặt `'union'` | https://raw.githubusercontent.com/orval-labs/orval/master/docs/content/docs/reference/configuration/output.mdx | XN, cần cấu hình mà spine chưa nêu |
| D4 | OpenAPI Generator `dart-dio` (AD-1 dòng 81) | `[ASSUMPTION]` sinh client Dart bằng generator `dart-dio` | Generator tồn tại, độ ổn định STABLE; bản ổn định mới nhất 7.27.0 (02/11/2026). README ghi tương thích OpenAPI "3.0, 3.1 (beta support)". `enumUnknownDefaultCase` mặc định `false`. Thư viện tuần tự hóa mặc định là `built_value`; `json_serializable` còn BETA | https://openapi-generator.tech/docs/generators/dart-dio/ ; https://raw.githubusercontent.com/OpenAPITools/openapi-generator/master/README.md | XN là tồn tại; có rủi ro hợp nhau (F5) |

### E. Nếu còn ngân sách: Mini App, mobile, AI

| # | Mục | Spine ghi | Nguồn cho thấy hôm nay | URL nguồn | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| E1 | zmp-sdk (dòng 480) | 2.53 (2.53.4) | Bản mới nhất 2.54.0 (17/11/2026); dòng nhỏ đã đổi | https://registry.npmjs.org/zmp-sdk | MỚI HƠN |
| E2 | zmp-cli (dòng 479) | 4 (4.0.7) | Bản mới nhất 4.0.7 (09/11/2026) | https://registry.npmjs.org/zmp-cli | XN |
| E3 | zmp-ui (dòng 481) | 1.11 (1.11.15-2) | Bản mới nhất 1.11.15-2; nhãn `next` là 1.12.0-beta.1. zmp-vite-plugin 1.1.6 vẫn chỉ nhận Vite 4 và 5 | https://registry.npmjs.org/zmp-ui ; https://registry.npmjs.org/zmp-vite-plugin | XN |
| E4 | Flutter (dòng 484) | 3.50 (3.50.0; Dart 3.14.0) | Bản stable mới nhất 3.50.1 (20/11/2026), Dart 3.14.0 | https://storage.googleapis.com/flutter_infra_release/releases/releases_linux.json | MỚI HƠN (bản vá) |
| E5 | ultralytics (dòng 494) | 8.4 (8.4.212), AGPL-3.0 | PyPI ghi giấy phép AGPL-3.0; file LICENSE là GNU AGPL v3; README nêu giấy phép Enterprise cho dùng thương mại. Bản mới nhất 8.4.216 | https://pypi.org/pypi/ultralytics/json ; https://raw.githubusercontent.com/ultralytics/ultralytics/main/LICENSE | XN về giấy phép |
| E6 | transformers và CLIP (dòng 493) | 5 (5.23.0), Apache-2.0; `openai/clip-vit-base-patch32` | Bản mới nhất 5.24.0, Apache 2.0. Model còn trên Hugging Face, thư viện `transformers`, không khóa truy cập | https://pypi.org/pypi/transformers/json ; https://huggingface.co/api/models/openai/clip-vit-base-patch32 | MỚI HƠN (bản nhỏ); model XN |
| E7 | Giấy phép trọng số CLIP (AD-23 dòng 343) | Kiểm lại khi ghi `MODELS.md` | API của Hugging Face không trả trường giấy phép nào cho model này | https://huggingface.co/api/models/openai/clip-vit-base-patch32 | KHÔNG KIỂM ĐƯỢC |
| E8 | firebase_messaging (dòng 485) | 17 (17.0.1) | Bản mới nhất 17.1.0 (16/11/2026), cần Flutter từ 3.44 | https://pub.dev/api/packages/firebase_messaging | MỚI HƠN |
| E9 | FastAPI (dòng 489) | 0.162 (0.162.4) | Bản mới nhất 0.165.0; dòng nhỏ đã qua ba bậc | https://pypi.org/pypi/fastapi/json | MỚI HƠN |

Kiểm lướt, không tính vào số đếm. Còn đúng: React 19.3.1, Vite 8.3.8, `@googlemaps/js-api-loader` 2.1.3, exifr 7.1.3 (bản cuối từ 08/2021), Uvicorn 0.54.0, PyTorch 2.15.0, camera 0.12.2, geolocator 14.1.2, flutter_secure_storage 11.2.0, flutter_image_compress 2.5.1, path_provider 2.1.6, google_maps_flutter 2.19.0 (cần Flutter từ 3.47, khớp R2), dio 5.11.1, flutter_riverpod 3.5.0. Đã có bản vá mới hơn: Node.js 26.13.1, pnpm 12.21.0, React Router 8.5.2, TanStack Query 5.108.2, Ant Design 6.7.1, Pydantic 2.14.4, ONNX Runtime 1.32.0 (spine ghi 1.31).

## Phát hiện

### F1. Cao: AD-10 chốt một cơ chế FCM đã bị đánh dấu lỗi thời ở cả hai đầu

- **Dòng:** 188 (AD-10 quy tắc 6), 402 (A3), 462 và 485 (Stack).
- **Vấn đề:** Spine chốt lưu "token FCM gốc" lấy bằng `FirebaseMessaging.instance.getToken()` và gửi tới token đó. FCM đang chuyển sang Firebase Installation ID (FID). Cả hai thư viện spine ghim đều đã đánh dấu đường token là lỗi thời trước ngày spine ghi là đã kiểm: firebase-admin 9.10.0 (02/07/2026) và firebase_messaging 17.0.0. Tài liệu Admin SDK ghi trường `token` sẽ bị gỡ, chưa có ngày. Spine không nhắc điều này, nên đây là quyết định chưa được đối chiếu với tài liệu hiện hành.
- **Mức ảnh hưởng thật:** hôm nay code theo spine vẫn chạy; hai kiểu được hỗ trợ song song. Cái giá là mô hình dữ liệu (`device_token`, quy tắc xóa token), code gửi của `integrations` và phần vỏ mobile đều dựng trên API lỗi thời ngay từ dòng đầu, với cảnh báo biên dịch ở cả Java lẫn Dart.
- **Sửa đề xuất:** chốt một trong hai và ghi vào AD-10. (a) Dùng FID: mobile gọi `register()` và nghe `onRegistered`, gỡ bằng `unregister()` và `onUnregistered`; backend gửi bằng `Message.builder().setFid(...)`; đổi tên bảng và cột cho trung tính. Tài liệu Flutter ghi phải bật FID trong cấu hình app và không dùng lẫn hai bộ API. (b) Giữ token có chủ ý: ghi rõ đây là API lỗi thời, nêu điều kiện chuyển sang FID, và đưa việc này vào Deferred. Dù chọn hướng nào, thêm "gửi theo FID hoặc token" vào phép thử FCM của sprint đầu ở R1.
- **Độ tin cậy:** cao (bốn nguồn gốc, đã đọc mã nguồn đúng tag 17.0.1 và 9.12.0).

### F2. Trung bình: Spring Boot 4.2.0 đã GA và là mặc định của Initializr; R1 còn ghi "đang ở bản RC"

- **Dòng:** 452, 453, 767.
- **Vấn đề:** Boot 4.2.0 phát hành 19/11/2026. Spring Initializr hôm nay mặc định Boot 4.2.0, dự án Gradle, Java 17. Spine chỉ cảnh báo về Java 17. Người dựng khung `apps/api` theo mặc định sẽ nhận Boot 4.2 (Spring Framework 7.1, Spring Security 7.2, Flyway 12.11, JUnit 6.1) và Gradle, lệch ba dòng của Stack.
- **Sửa đề xuất:** sửa dòng 452 và 453 thành lời dặn tường minh: chọn Boot 4.1.3, Maven, Java 25. Sửa câu ở dòng 767 thành "Boot 4.2.0 đã phát hành 19/11/2026". Quyết định "ở lại Boot 4.1 trong suốt v1" vẫn đứng được: 4.1 còn hỗ trợ tới 31/07/2027. Ghi thêm ngày đó để nhóm biết hạn.
- **Độ tin cậy:** cao về phiên bản và mặc định; trung bình về ngày hết hỗ trợ (nguồn thứ cấp).

### F3. Trung bình: springdoc 3.2.1 gỡ điểm Jackson 2 của R1, nhưng spine còn ghim 3.2.0

- **Dòng:** 459, 767; liên quan dòng 80 (AD-1 quy tắc 3).
- **Vấn đề:** 3.2.1 (20/11/2026) chạy trên Jackson 3 và được ghi là chạy được trên Boot 4.1. Điểm chưa xác nhận đầu tiên của R1 nay có lối gỡ từ thượng nguồn, còn dòng Stack vẫn mô tả rủi ro của bản cũ.
- **Điều chưa biết:** 3.2.1 mới ra hai ngày và được dựng trên Boot 4.2.0. swagger-core 3.0.0 cần Jackson 3; Boot 4.1.3 cấp Jackson 3.1.8. Chưa có nguồn nào nói swagger-core 3.0.0 chạy được với Jackson 3.1 hay cần 3.2 trở lên.
- **Sửa đề xuất:** ghim springdoc 3.2.1 trên Boot 4.1.3 và sửa dòng 459, 767. Giữ phép thử "so tên trường của JSON thật với `openapi.json`" trong sprint đầu, vì nó rẻ và bắt được cả trường hợp 3.2.1 không khớp Jackson 3.1. Ghi thêm hai thay đổi chạm AD-1 quy tắc 3: artifact `swagger-core-jakarta` đổi tên thành `swagger-core`, và mapper của swagger-core chỉ tùy biến qua `ObjectMapperFactory.addCustomizer`. Nếu 3.2.1 không chạy trên 4.1.3 thì lùi về 3.2.0 và giữ nguyên R1.
- **Độ tin cậy:** cao về nội dung bản phát hành; trung bình về việc chạy trơn trên Boot 4.1.3.

### F4. Trung bình: PostgreSQL 18.7 là bản vá bảo mật, ra một ngày sau khi spine kiểm

- **Dòng:** 456.
- **Vấn đề:** 18.7 (12/11/2026) vá 53 CVE, trong đó có lỗi về `INSERT ... ON CONFLICT` qua view và về kiểm quyền. Spine ghi 18.6 là mới nhất. PostgreSQL 19.0 cũng đã phát hành 19/11/2026.
- **Sửa đề xuất:** giữ dòng lớn 18, sửa số trong ngoặc thành 18.7 và ghi "từ 18.7 trở lên" cho ảnh Docker của `local`, `demo`, `pilot` và ảnh của Testcontainers. Không lên 19 trong v1: pgjdbc 42.7.14 và Flyway 12.4.0 chưa được kiểm với 19 trong lượt này.
- **Độ tin cậy:** cao.

### F5. Trung bình: phiên bản OpenAPI của hợp đồng chưa được chốt, và hai mặc định của generator Dart trái với AD-1

- **Dòng:** 80, 81, 83; Stack không có dòng cho OpenAPI Generator.
- **Vấn đề:** (1) springdoc 3 mặc định sinh OpenAPI 3.1 (`springdoc.api-docs.version` mặc định `openapi_3_1`), còn OpenAPI Generator tự ghi hỗ trợ 3.1 ở mức beta. Spine không nói `contracts/openapi.json` theo 3.0 hay 3.1. (2) AD-1 quy tắc 6 đòi client coi enum lạ là `UNKNOWN` và không dừng; `enumUnknownDefaultCase` của `dart-dio` mặc định `false`, tức mặc định là lỗi khi gặp giá trị lạ. (3) AD-1 quy tắc 4 đòi enum thành kiểu hợp chuỗi; mặc định của orval là `'const'`. (4) Stack không ghim phiên bản OpenAPI Generator, dù CI phải so mã sinh với file hợp đồng.
- **Sửa đề xuất:** trong cấu hình springdoc một lần ở `core` (AD-1 quy tắc 3) chốt phiên bản OpenAPI. Chọn 3.0 thì cả orval lẫn `dart-dio` đều ở vùng ổn định; chọn 3.1 thì phải có phép thử sinh client Dart trong sprint đầu. Thêm vào Stack một dòng OpenAPI Generator 7.27.0. Ghi ba cấu hình bắt buộc: `enumUnknownDefaultCase=true` cho `dart-dio`, `enumGenerationType: 'union'` cho orval, và thư viện tuần tự hóa của client Dart.
- **Độ tin cậy:** cao về các mặc định; trung bình về mức hỏng thực tế của `dart-dio` với tài liệu 3.1 (chưa chạy).

### F6. Thấp: câu về Flyway và PostgreSQL 18 đọc nhầm chú giải

- **Dòng:** 455.
- **Vấn đề:** ma trận của Redgate đặt PostgreSQL 18 ở mức "Supported - Certified". "Compatible - Limited testing" là một mức khác, dành cho DB khác. Mức hỗ trợ sản phẩm của Redgate chỉ dành cho khách Teams và Enterprise, nhưng đó là chuyện ai trả lời khi hỏng, không phải mức kiểm thử.
- **Sửa đề xuất:** sửa thành "Ma trận của Redgate ghi PostgreSQL 12 đến 18 là được hỗ trợ; bản cộng đồng không có hỗ trợ từ Redgate". Giữ phép thử Flyway trên PostgreSQL 18 trong sprint đầu, vì chưa có nguồn nào nêu riêng bản 12.4.0.
- **Độ tin cậy:** trung bình đến cao (đọc từ văn bản trang, bố cục bảng bị mất khi trích).

### F7. Thấp: các bản vá mới của Maven, BouncyCastle, Firebase Admin, Boot

- **Dòng:** 448, 453, 458, 460, 462.
- **Vấn đề:** Boot 4.1.3, Maven 3.10.2, BouncyCastle 1.87 (có vá CVE), firebase-admin 9.12.0 đều ra sau ngày kiểm. Dòng 448 ghi "số trong ngoặc là bản mới nhất lúc kiểm", nên số nào cũng cũ đi sau vài ngày.
- **Sửa đề xuất:** cập nhật bốn số. Thêm vào dòng 448 một câu: khi dựng khung, lấy bản vá mới nhất của đúng dòng đã ghim; từ đó `pom.xml` và file khóa là nguồn đúng, bảng Stack chỉ giữ dòng lớn.
- **Độ tin cậy:** cao.

### F8. Thấp: Firebase Admin SDK trên Java 25 vẫn không kiểm được bằng tài liệu

- **Dòng:** 462, 767.
- **Vấn đề:** dự án chỉ cam kết "Java 8 trở lên", CI dừng ở Java 17, và khuyên dùng Java 11 hoặc 17 cho dự án mới.
- **Sửa đề xuất:** giữ nguyên phép thử gửi FCM ở sprint đầu, chạy trên đúng JDK 25. Không cần đổi quyết định.
- **Độ tin cậy:** cao rằng nguồn không nói; không có bằng chứng nào cho thấy sẽ hỏng.

### F9. Thấp: Thumbnailator bỏ EXIF là có căn cứ; "bỏ hết metadata" thì chưa

- **Dòng:** 234 (AD-14 quy tắc 1), 461, 767.
- **Vấn đề:** chủ thư viện xác nhận không giữ EXIF, nên tọa độ GPS trong EXIF sẽ mất. ICC, XMP và chú thích JPEG không có nguồn nào nói. Thư viện không có bản mới từ 10/2025.
- **Sửa đề xuất:** viết phép thử của sprint đầu cho cụ thể: ảnh đầu vào có EXIF GPS, XMP và chú thích; ảnh đầu ra không còn cả ba. Sửa câu ở R1 thành "EXIF được chủ thư viện xác nhận là không giữ; các loại metadata khác chờ phép thử".
- **Độ tin cậy:** cao về EXIF; không kiểm được phần còn lại.

### F10. Thấp: ba điều kiện ngầm của các khẳng định hành vi nên được viết ra

- **Dòng:** 106, 387, 420.
- **Vấn đề:** các khẳng định đều đúng, nhưng dựa vào mặc định. Giao dịch chỉ-đọc ở mức DB cần ba mặc định: `prepareConnection` của `HibernateJpaDialect`, chế độ giữ kết nối do `HibernateJpaVendorAdapter` đặt, và `readOnlyMode=transaction` của pgjdbc. Khóa `PESSIMISTIC_WRITE` là `FOR NO KEY UPDATE`; thêm NOWAIT hay SKIP LOCKED thì thành `FOR UPDATE`, mạnh hơn và chặn cả lệnh chèn dòng con có khóa ngoại. Thời hạn chờ khóa phải đặt ở kết nối, đúng như dòng 420 đã ghi.
- **Sửa đề xuất:** thêm vào AD-27 một câu: không đổi ba cấu hình trên; không dùng NOWAIT hay SKIP LOCKED trong lệnh khóa Nhóm. Phép thử "GET cố ghi DB và bị từ chối" ở R1 đã che điều kiện thứ nhất.
- **Độ tin cậy:** cao (đọc mã nguồn đúng phiên bản Boot 4.1.3 quản lý).

### F11. Thấp: các dòng ngoài backend đã trôi, và giấy phép trọng số CLIP chưa kiểm được

- **Dòng:** 480, 484, 485, 489, 492, 493; 343.
- **Vấn đề:** zmp-sdk đã sang 2.54.0 và FastAPI đã sang 0.165.0, tức dòng nhỏ đã đổi so với số ghim. Flutter 3.50.1, firebase_messaging 17.1.0, transformers 5.24.0, ultralytics 8.4.216, ONNX Runtime 1.32.0 là các bản mới hơn. Hugging Face không khai giấy phép cho `openai/clip-vit-base-patch32`.
- **Sửa đề xuất:** cập nhật số khi dựng từng app, theo câu thêm ở F7. Với FastAPI, ghim đúng dòng nhỏ trong file khóa vì dòng 0.x có thể đổi hành vi giữa các bản nhỏ. Việc kiểm giấy phép trọng số CLIP giữ nguyên như AD-23 đã giao cho `MODELS.md`.
- **Độ tin cậy:** cao về phiên bản; giấy phép trọng số là không kiểm được.

## Việc nên làm trước khi dựng khung `apps/api`

1. Quyết định F1 (FID hay token) và sửa AD-10, A3.
2. Sửa dòng 452, 453, 767 theo F2: Boot 4.1.3, Maven, Java 25, và Boot 4.2 đã GA.
3. Ghim springdoc 3.2.1 và chốt phiên bản OpenAPI của hợp đồng (F3, F5).
4. Ghim PostgreSQL từ 18.7 (F4).

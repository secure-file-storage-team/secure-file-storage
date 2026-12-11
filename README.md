# 🔐 Secure File Storage & Sharing System

[![CI](https://github.com/secure-file-storage-team/secure-file-storage/actions/workflows/ci.yml/badge.svg)](https://github.com/secure-file-storage-team/secure-file-storage/actions/workflows/ci.yml)

## 📌 Жоба туралы

**Secure File Storage & Sharing System** — пайдаланушылардың файлдарын қауіпсіз сақтауға, шифрлауға және басқа пайдаланушылармен қауіпсіз бөлісуге арналған жүйе (мини-vault).

Жүйеде файл серверге жіберілмес бұрын Client Application жағында шифрланады. Шифрланған файл серверлік файл қоймасында (File Vault) сақталады, ал метадеректер PostgreSQL-де сақталады. Файлдың құпиялылығы мен тұтастығын қамтамасыз ету үшін заманауи криптографиялық алгоритмдер қолданылады.

## 🎯 Жобаның мақсаты

Пайдаланушылардың жеке файлдарын рұқсатсыз қол жеткізуден қорғау, файлдарды қауіпсіз сақтау және оларды шифрланған түрде басқа пайдаланушыларға жіберу мүмкіндігін жасау.

## ⚙️ Негізгі мүмкіндіктер

| Мүмкіндік         | Сипаттамасы                                                     | Күйі     |
|-------------------|-----------------------------------------------------------------|----------|
| AES-GCM           | Файлдарды қауіпсіз шифрлау және дешифрлау                       | Дайын    |
| PBKDF2            | Пайдаланушы құпиясөзінен криптографиялық кілт жасау             | Дайын    |
| SHA-256           | Файлдың тұтастығын тексеру                                      | Дайын    |
| RSA               | Файл кілтін басқа пайдаланушымен қауіпсіз бөлісу (key wrapping) | Дайын    |
| Expiring Links    | Белгілі бір уақыттан кейін жарамсыз болатын сілтемелер жасау    | Дайын    |
| Digital Signature | Файлдың цифрлық қолтаңбасын жасау және тексеру                  | Дайын    |
| File Versioning   | Файлдардың бірнеше нұсқасын сақтау және басқару                 | Жартылай |
| Audit Logs        | Жүйедегі әрекеттер тарихын тіркеу                               | Жартылай |
| Access Control    | Пайдаланушылардың құқықтарын басқару                            | Жартылай |

**Күйі:** «Дайын» — код жазылған және тестпен тексерілген. «Жартылай» — дерекқор кестесі мен repository бар, бірақ REST арқылы жұмыс істейтін логика әлі жоқ.

## 🛠️ Қолданылатын технологиялар

| Технология                           | Қолданылуы                                  |
|--------------------------------------|---------------------------------------------|
| Java 17+                             | Негізгі бағдарламалау тілі                  |
| Spring Boot                          | REST API Server                             |
| Java Cryptography Architecture (JCA) | Криптографиялық операциялар                 |
| AES-GCM                              | Файлдарды шифрлау                           |
| PBKDF2                               | Кілтті құпиясөзден шығару                   |
| SHA-256                              | Файл тұтастығын тексеру                     |
| RSA                                  | Кілттерді қауіпсіз бөлісу                   |
| PostgreSQL                           | Мәліметтер базасы (келесі кезеңде қосылады) |
| H2                                   | Әзірлеу және тест үшін жадындағы дерекқор   |
| Spring Data JPA                      | Дерекқормен жұмыс (entity және repository)  |
| File Vault                           | Шифрланған файлдарды серверде сақтау        |
| Maven                                | Project Build Management                    |
| JUnit 5                              | Automated Testing                           |
| GitHub Actions                       | CI (автоматты тестілеу)                     |

## 🏗️ Жүйенің архитектурасы

Жүйе бірнеше негізгі бөліктен тұрады:

1. **Client Application** — пайдаланушы интерфейсі (консоль немесе JavaFX) және файлдармен жұмыс істеу.
2. **Cryptography Library** — файлдарды шифрлау, дешифрлау және тексеру.
3. **REST API Server** — клиент пен сервер арасындағы байланысты қамтамасыз ету.
4. **PostgreSQL** — пайдаланушылар мен файлдардың метадеректерін сақтау.
5. **File Vault** — шифрланған файлдарды сақтау қабаты: қазір шифрланған мазмұн дерекқордағы `file_versions` кестесінде сақталады.
6. **Audit Module** — жүйедегі әрекеттерді тіркеу.

### Architecture Diagram

```mermaid
flowchart TD
    A["Пайдаланушы"] --> B["Client Application"]
    B --> C["Cryptography Library"]
    C --> D["AES-GCM"]
    C --> E["PBKDF2"]
    C --> F["SHA-256"]
    C --> G["RSA"]
    B --> H["REST API Server"]
    H --> I["Authentication and Permissions"]
    H --> J[("PostgreSQL")]
    H --> K[("File Vault")]
    H --> L["Audit Logs"]
    M["GitHub Actions"] --> N["Automated Tests"]
```

## 👥 Use Case Diagram

Жүйенің негізгі пайдаланушылары мен олардың мүмкіндіктері:

```mermaid
flowchart LR
    U["Пайдаланушы"]
    A["Әкімші"]

    U --> UC1["Жүйеге кіру"]
    U --> UC2["Файл жүктеу"]
    U --> UC3["Файлды жүктеп алу"]
    U --> UC4["Файлды бөлісу"]
    U --> UC5["Сілтеме жасау"]
    U --> UC6["Тұтастықты тексеру"]
    U --> UC7["Файл нұсқаларын басқару"]
    U --> UC8["Цифрлық қолтаңба"]

    UC2 --> UC9["Файлды шифрлау"]
    UC3 --> UC10["Файлды дешифрлау"]

    A --> UC11["Пайдаланушыларды басқару"]
    A --> UC12["Аудит журналын қарау"]
```

## 🧩 Component Diagram

```mermaid
flowchart TB
    C["Client Application"]
    CR["Cryptography Library"]
    API["Spring Boot REST Server"]
    AUTH["Authentication Module"]
    AUDIT["Audit Module"]
    DB[("PostgreSQL")]
    VAULT[("File Vault")]

    C --> CR
    C --> API
    API --> AUTH
    API --> AUDIT
    API --> DB
    API --> VAULT
```

## 📦 Class Diagram

Диаграмма жобалық дизайнды көрсетеді. Кодта қазір бұл рөлдерді `AesGcmCipher`, `KeyDerivation`, `HashUtil`, `RsaKeyService`, `SignatureService` және `ShareLinkService` кластары атқарады.

```mermaid
classDiagram
    class User {
        UUID id
        String username
        String passwordHash
        login()
        logout()
    }

    class FileMetadata {
        UUID id
        String fileName
        String storageKey
        String sha256Hash
        createFile()
        deleteFile()
    }

    class EncryptionService {
        encryptFile()
        decryptFile()
        deriveKey()
    }

    class SharingService {
        shareFile()
        generateLink()
        revokeLink()
    }

    class SignatureService {
        signFile()
        verifySignature()
    }

    class AuditService {
        recordEvent()
        getAuditLogs()
    }

    class FileVersion {
        UUID versionId
        int versionNumber
        Date createdAt
    }

    User "1" --> "*" FileMetadata
    FileMetadata "1" --> "*" FileVersion
    EncryptionService --> FileMetadata
    SharingService --> FileMetadata
    SignatureService --> FileMetadata
    AuditService --> User
```

## 🔄 Sequence Diagram

Файлды қауіпсіз сақтау процесі:

```mermaid
sequenceDiagram
    actor User
    participant Client
    participant Crypto
    participant API
    participant DB
    participant Vault

    User->>Client: Файлды таңдау
    Client->>Crypto: Кілт алу
    Crypto->>Crypto: PBKDF2
    Crypto-->>Client: Дайын кілт
    Client->>Crypto: Файлды шифрлау
    Crypto->>Crypto: AES-GCM
    Crypto->>Crypto: SHA-256
    Crypto-->>Client: Шифрланған файл
    Client->>API: Файлды жіберу
    API->>Vault: Файлды сақтау
    Vault-->>API: Сақтау нәтижесі
    API->>DB: Метадеректерді сақтау
    DB-->>API: Сақталды
    API-->>Client: Сәтті орындалды
    Client-->>User: Файл қауіпсіз сақталды
```

## 🔒 Қауіпсіздік

Жобада келесі қауіпсіздік механизмдері қарастырылады:

- Файлдарды серверге жібермес бұрын Client-side Encryption арқылы шифрлау.
- AES-GCM алгоритмі арқылы файлдардың құпиялылығы мен тұтастығын қорғау.
- PBKDF2 көмегімен құпиясөзден криптографиялық кілт жасау.
- SHA-256 арқылы файлдың өзгертілгенін анықтау.
- RSA арқылы қауіпсіз кілт алмасуды ұйымдастыру.
- Пайдаланушылардың рұқсаттарын тексеру.
- Құпиясөздер мен кілттерді GitHub Repository ішінде сақтамау.

Қазіргі кезде жүзеге асырылған криптографиялық параметрлер:

| Компонент                   | Параметрлер                                                                              |
|-----------------------------|------------------------------------------------------------------------------------------|
| AES-GCM                     | AES-256, әр шифрлауға кездейсоқ 12 байт IV, 128 бит аутентификация тегі                  |
| Шифрланған деректер форматы | [12 байт IV][шифрланған мәтін + тег]                                                     |
| PBKDF2                      | PBKDF2-HMAC-SHA256, 600 000 итерация, 16 байт salt, 256 бит кілт                         |
| SHA-256                     | Хэш салыстыру тұрақты уақытта (MessageDigest.isEqual) жүргізіледі                        |
| RSA                         | RSA-3072, OAEP (SHA-256, MGF1) арқылы файл кілтін орау                                   |
| Цифрлық қолтаңба            | SHA256withRSA                                                                            |
| Мерзімді сілтеме            | HMAC-SHA256 қолтаңбалы токен, жарамдылық мерзімі тексеріледі, құпия кілт кемінде 32 байт |

AES-GCM шифрланған деректің бір байты өзгертілсе немесе кілт дұрыс болмаса, дешифрлау `CryptoException` қатесімен тоқтайды.

## 📁 Жобаның құрылымы

Қазіргі құрылым:

```text
secure-file-storage/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── src/
│   ├── main/
│   │   ├── java/com/securestorage/
│   │   │   ├── SecureFileStorageApplication.java
│   │   │   ├── crypto/        AesGcmCipher, KeyDerivation, HashUtil, CryptoException
│   │   │   ├── security/      RsaKeyService, SignatureService, ShareLinkService
│   │   │   ├── entity/        User, StoredFile, FileVersion, Share, AuditLog
│   │   │   └── repository/    Spring Data JPA интерфейстері
│   │   └── resources/
│   │       └── application.properties
│   └── test/java/             CryptoTest, SecurityModuleTest, RepositoryTest
│
├── pom.xml
├── README.md
├── LICENSE
└── .gitignore
```

Келесі кезеңдерде қосылатын бөліктер: REST API (`controller`, `service`), PostgreSQL-ге көшу, консольдік клиент, аудит және құқықтарды басқару логикасы.

## 🚀 Іске қосу

Талаптар: JDK 17 және Maven.

```bash
mvn test
```

Қазіргі кезде криптография және security модульдері, JPA entity/repository (H2 жадындағы дерекқор) және олардың тесттері жұмыс істейді. PostgreSQL-ге ауысу үшін `application.properties` ішіндегі үш `datasource` жолын ауыстыру жеткілікті (нұсқау файлда түсініктемеде жазылған). REST API мен клиент келесі кезеңде қосылады.

## 🧪 Testing

Жобада JUnit 5 арқылы автоматтандырылған тестілеу жүргізіледі. Тесттер GitHub Actions арқылы әр Push және Pull Request кезінде автоматты түрде жүреді.

| Бөлім                                      | Тест саны | Күйі     |
|--------------------------------------------|-----------|----------|
| AES-GCM Encryption / Decryption            | 5         | Дайын    |
| PBKDF2 Key Derivation                      | 5         | Дайын    |
| SHA-256 Integrity Verification             | 3         | Дайын    |
| RSA Key Wrapping                           | 4         | Дайын    |
| Digital Signature                          | 3         | Дайын    |
| Expiring Links                             | 4         | Дайын    |
| JPA Repositories (users, versions, shares) | 3         | Дайын    |
| REST API                                   | 0         | Жоспарда |
| Access Control                             | 0         | Жоспарда |

**Қазір: 27 тест (талап: кемінде 20 JUnit Test).**

## 🔀 Git Workflow

Команда GitHub арқылы бірлесіп жұмыс істейді.

Қолданылатын Branch құрылымы:

- `main` — тұрақты нұсқа, тек Pull Request арқылы өзгереді.
- `develop` — негізгі әзірлеу нұсқасы.
- `feature/*` — жеке функцияларды әзірлеу (мысалы, `feature/crypto-module`).
- `docs/*` — құжаттаманы жаңарту.

Жұмыс тәртібі:

1. `develop` тармағынан Feature Branch ашылады.
2. Өзгерістер түсінікті хабарламамен Commit арқылы сақталады.
3. `develop` тармағына Pull Request ашылады, CI тесттері жасыл болуы керек.
4. `develop` тармағынан `main` тармағына Pull Request ашылғанда кемінде бір команда мүшесінің Code Review-і міндетті.
5. Қажет болса Pull Request GitHub Issue-мен байланыстырылады (`Closes #N`).

Құпиясөздер мен кілттер репозиторийге түспейді: `.gitignore` ішінде `.env`, `*.pem`, `*.key`, `*.p12`, `*.jks` және `application-local.properties` ескерілген.

## 📅 Project Development Plan

Жоба үш Sprint бойынша орындалады.

### Sprint 1 — Planning & Architecture

- [x] Жобаның талаптарын талдау.
- [x] GitHub Repository құру, `develop` тармағын ашу.
- [x] GitHub Actions CI дайындау.
- [x] UML диаграммаларын әзірлеу.
- [x] Жүйе архитектурасын анықтау.
- [x] Project Structure дайындау (Maven, Spring Boot).

### Sprint 2 — Core Development

- [x] AES-GCM Encryption / Decryption.
- [x] PBKDF2 Key Derivation.
- [x] SHA-256 Integrity Verification.
- [x] JPA entity және repository (H2).
- [ ] Spring Boot REST API.
- [ ] PostgreSQL-ге көшу.
- [ ] Файлдарды жүктеу және жүктеп алу.
- [ ] Консольдік клиент.

### Sprint 3 — Security & Testing

- [x] RSA File Sharing.
- [x] Expiring Links.
- [x] Digital Signature.
- [x] Кемінде 20 JUnit Test (қазір 27).
- [ ] File Versioning логикасы.
- [ ] Audit Logs және Access Control логикасы.
- [ ] Final Documentation және Project Defense.

## 👨‍💻 Team Members

| Аты-жөні              | Рөлі      |
|-----------------------|-----------|
| Әуелбек Бақытжан      | Team Lead |
| Уразбеков Шахрух      | Developer |
| Сапарбек Жалғас       | Developer |
| Мұхамеджан Мұхамедали | Developer |
| Алдаонгаров Айбатыр   | Developer |

*Команда мүшелерінің аты-жөні мен нақты міндеттері кейін толықтырылады.*

## 📊 Project Status

**Current Stage:** Sprint 2 — Core Development

Криптография (AES-GCM, PBKDF2, SHA-256), RSA арқылы бөлісу, цифрлық қолтаңба, мерзімді сілтемелер және JPA қабаты (H2) дайын, барлығы 27 JUnit тестпен қамтылған, CI жұмыс істейді. Алдағы жұмыс: REST API, PostgreSQL-ге көшу және консольдік клиент.

## 📜 License

Бұл жоба MIT License негізінде таратылады.
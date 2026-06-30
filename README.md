# TakvimApp 📅

İnönü Üniversitesi YZL304 İnternet Programlama Final Projesi.
Outlook Calendar benzeri, Spring Boot + Thymeleaf tabanlı takvim/planlama/hatırlatma uygulaması.
**GlassFish 7 WAR** olarak deploy edilir.

## Özellikler

- Kullanıcı kaydı ve oturum yönetimi (Spring Security)
- Aylık / haftalık / günlük takvim görünümü (FullCalendar.js 6)
- Etkinlik ekleme, düzenleme, silme
- Renk kodlu kategori yönetimi
- Etkinlik başına hatırlatıcı tanımlama
- Açık (light) Bootstrap 5 teması

## Teknolojiler

| Katman     | Teknoloji                               |
|------------|-----------------------------------------|
| Backend    | Java 17, Spring Boot 3, Spring Security |
| View       | Thymeleaf, Bootstrap 5, FullCalendar 6  |
| ORM        | Spring Data JPA, Hibernate              |
| Veritabanı | MySQL 8                                 |
| Build      | Maven (WAR packaging)                   |
| Deploy     | GlassFish 7, Docker, Docker Compose     |

## Çalıştırma — Docker ile GlassFish (Önerilen)

> Gereksinim: Docker ve Docker Compose kurulu olmalı.

```bash
# 1. Repoyu klonla
git clone https://github.com/Mustafayildiiz/calender_planner.git
cd takvimapp

# 2. Build et ve başlat (GlassFish ~60 saniye boot alır)
docker compose up --build

# 3. Uygulama hazır olunca aç
http://localhost:8080

# 4. GlassFish Admin Console (opsiyonel)
http://localhost:4848
# Kullanıcı: admin | Şifre: admin
```

> **Not:** GlassFish'in ilk boot süresi ~45-60 saniyedir.
> `docker compose logs -f app` komutuyla başlatma sürecini izleyebilirsiniz.

## Çalıştırma — Local (Maven + GlassFish)

> Gereksinim: Java 17+, Maven 3.9+, MySQL 8, GlassFish 7 kurulu olmalı.

```bash
# 1. WAR dosyasını derle
mvn clean package -DskipTests
# → target/takvimapp.war oluşur

# 2. WAR'ı GlassFish'e deploy et
cp target/takvimapp.war $GLASSFISH_HOME/glassfish/domains/domain1/autodeploy/ROOT.war
asadmin start-domain domain1

# 3. Tarayıcıda aç
http://localhost:8080
```

## Çalıştırma — Embedded (Geliştirme)

```bash
# MySQL'de DB oluştur
CREATE DATABASE takvimapp;

# Spring Boot embedded Tomcat ile çalıştır
mvn spring-boot:run

# Tarayıcıda aç
http://localhost:8080
```

## Varsayılan Giriş

İlk çalıştırmada otomatik oluşturulan admin hesabı:

| Alan      | Değer    |
|-----------|----------|
| Kullanıcı | admin    |
| Şifre     | admin123 |

## Proje Yapısı

```
src/main/java/com/example/takvimapp/
├── config/       → SecurityConfig, WebMvcConfig
├── controller/   → AuthController, EventController, CategoryController, ...
├── service/      → Interface + impl/ (iş mantığı)
├── repository/   → Spring Data JPA repository'leri
├── entity/       → User, Event, Category, Reminder
├── dto/          → request/ ve response/ DTO sınıfları
├── mapper/       → Entity ↔ DTO dönüşümleri
├── exception/    → GlobalExceptionHandler, özel exception sınıfları
└── security/     → CustomUserDetailsService

src/main/webapp/WEB-INF/
├── glassfish-web.xml   → Context root /
└── web.xml             → Jakarta EE 10 minimal descriptor
```

## Ekran Görüntüleri

> _(Projeyi tamamladıktan sonra buraya screenshot eklenecek)_

## Lisans

Bu proje akademik amaçlıdır.

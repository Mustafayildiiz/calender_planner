# TakvimApp 📅

İnönü Üniversitesi YZL304 İnternet Programlama Final Projesi.
Outlook Calendar benzeri, Spring Boot + Thymeleaf tabanlı takvim/planlama/hatırlatma uygulaması.

## Özellikler

- Kullanıcı kaydı ve oturum yönetimi (Spring Security)
- Aylık / haftalık / günlük takvim görünümü (FullCalendar.js)
- Etkinlik ekleme, düzenleme, silme
- Renk kodlu kategori yönetimi
- Etkinlik başına hatırlatıcı tanımlama

## Teknolojiler

| Katman     | Teknoloji                               |
|------------|-----------------------------------------|
| Backend    | Java 17, Spring Boot 3, Spring Security |
| View       | Thymeleaf, Bootstrap 5, FullCalendar 6  |
| ORM        | Spring Data JPA, Hibernate              |
| Veritabanı | MySQL 8                                 |
| Build      | Maven                                   |
| Deploy     | Docker, Docker Compose                  |

## Çalıştırma — Docker ile (Önerilen)

> Gereksinim: Docker ve Docker Compose kurulu olmalı.

```bash
# 1. Repoyu klonla
git clone https://github.com/<kullanici>/takvimapp.git
cd takvimapp

# 2. Build et ve başlat
docker compose up --build

# 3. Tarayıcıda aç
http://localhost:8080
```

## Çalıştırma — Local (Maven)

> Gereksinim: Java 17+, Maven 3.9+, MySQL 8 çalışıyor olmalı.

```bash
# 1. MySQL'de veritabanı oluştur
CREATE DATABASE takvimapp;

# 2. application.properties içindeki DB bilgilerini düzenle (isteğe bağlı)

# 3. Uygulamayı başlat
mvn spring-boot:run

# 4. Tarayıcıda aç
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
```

## Ekran Görüntüleri

> _(Projeyi tamamladıktan sonra buraya screenshot ekle)_

## Lisans

Bu proje akademik amaçlıdır.

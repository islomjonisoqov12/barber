# Barber App — Claude Code uchun qadamma-qadam reja

**Stack:** Backend — Java 21 + Spring Boot 4 + PostgreSQL. Frontend — React (Vite + TypeScript) Telegram Mini App sifatida.

**Qoida:** minimal dependency. Har bir kutubxona nima uchun kerakligi quyida yozilgan. Ro'yxatda yo'q kutubxona qo'shilmaydi.

**Kod sifati:** kodni odam ko'rib chiqadi. Kod o'qilishi oson, qisqa, optimallashgan bo'lishi kerak.
Paket va fayl tuzilishi, qaysi kod qaysi qatlamda yozilishi — pastdagi "Arxitektura" bo'limida.

**Qanday ishlatish:** Har bir qadamdagi `PROMPT` blokini Claude Code'ga bittadan tashlang. Bir qadam ishlab, sinab ko'rilgandan keyin keyingisiga o'ting. Bu faylni loyiha papkasiga `PLAN.md` nomi bilan qo'yib qo'ying. Shunda Claude Code har doim umumiy rasmni ko'rib turadi.

---

## Arxitektura (har bir qadamda shunga amal qilinadi)

### Backend paket tuzilishi (`backend/src/main/java/uz/barber/`)

```
BarberApplication.java              # @SpringBootApplication, @EnableScheduling
config/                             # faqat @Configuration klasslar
  WebConfig.java                    # CORS (bitta joyda), interceptor ro'yxatga olish, @CurrentUser resolver
  AuditingConfig.java               # @EnableJpaAuditing + AuditorAware (joriy telegram foydalanuvchi id'si)
  AppProperties.java                # @ConfigurationProperties record: bot token, webapp url, groq key, upload dir
  RestClientConfig.java             # Telegram va Groq uchun RestClient bean'lari
security/                           # Telegram autentifikatsiyasi (Spring Security YO'Q)
  TelegramInitDataValidator.java    # initData HMAC tekshiruvi
  TelegramAuthInterceptor.java      # "Authorization: tma ..." → joriy foydalanuvchi
  CurrentUser.java                  # @CurrentUser annotatsiyasi (controller parametri uchun)
  CurrentUserArgumentResolver.java
  RoleGuard.java                    # requireClient(user), requireBarber(user), requireAdmin(user)
domain/                             # JPA entity'lar
  AbstractAuditingEntity.java       # createdDate, updatedDate, createdBy, updatedBy (@CreatedDate, @LastModifiedDate, @CreatedBy, @LastModifiedBy)
  User.java, BarberProfile.java, BarberService.java, WorkingHours.java, Booking.java,
  Payment.java, QueueEntry.java, Follow.java, Announcement.java, Review.java,
  GroupBooking.java, RebookSuggestion.java, Holiday.java, PortfolioPhoto.java
  enumeration/                      # Role, Gender, BarberType, BookingStatus, BookingType,
                                    # PaymentStatus, PaymentProvider, QueueSource, QueueStatus,
                                    # AnnouncementType, SuggestionStatus
repository/                         # har bir aggregate uchun bitta JpaRepository
criteria/
  base/GenericCriteria.java         # page, size, getPageable()
  NearbyBarberCriteria.java         # lat, lng, radiusKm, type, homeService, openNow, minRating
  BookingCriteria.java              # status (upcoming/past), page, size
service/
  <X>Service.java                   # interfeys
  impl/<X>ServiceImpl.java          # @Service @Transactional
  dto/                              # request/response obyektlari
  mapper/                           # MapStruct mapper'lar
    EntityMapper.java               # umumiy EntityMapper<D, E>
  projections/                      # native query uchun interface projection'lar
  payment/                          # PaymentProvider interfeysi + DemoPaymentProvider
  scheduler/                        # @Scheduled ishlar (to'lanmagan bronlar, NO_SHOW, prediction, bayram)
web/                                # @RestController'lar, har resurs uchun bitta
  GlobalExceptionHandler.java       # @RestControllerAdvice — barcha xatolar shu yerda
bot/                                # Telegram bot: webhook controller, update handler,
                                    # TelegramBotClient (sendMessage, getFile), inline tugmalar
voice/                              # GroqClient (transcription + chat), VoiceBookingService
src/main/resources/
  application.yaml
  application-prod.yaml
  functions.sql                     # PostgreSQL funksiyalari (CREATE OR REPLACE)
  demo_seed.sql                     # faqat "demo" profilida
```

### Qatlam qoidalari

- **Oqim:** `web (Controller)` → `service (interfeys)` → `service.impl` → `repository` → `domain`.
  Controller repository'ga tegmaydi. Entity service qatlamidan tashqariga chiqmaydi — controller DTO qaytaradi.
- **Biznes logika faqat `service.impl` da.** Controller faqat: parametrlarni qabul qiladi, `@Valid`,
  service'ni chaqiradi, `ResponseEntity` qaytaradi. Controller ichida `if`/hisob-kitob bo'lmaydi.
- **Xatolar:** service'da `ResponseStatusException` emas, o'zimizning `NotFoundException`,
  `ForbiddenException`, `ConflictException`, `BadRequestException` (`web/error/` ichida) tashlanadi;
  `GlobalExceptionHandler` ularni bir xil JSON'ga aylantiradi: `{ "status", "message", "timestamp" }`.
  try/catch faqat tashqi API (Telegram, Groq) chaqiruvlarida.
- **Joriy foydalanuvchi:** controller parametrida `@CurrentUser User user`. Rol tekshiruvi `RoleGuard` orqali,
  service metodining boshida.
- **Konfiguratsiya:** sirlar faqat env'dan: `${BOT_TOKEN}`, `${GROQ_API_KEY}`, `${DB_PASSWORD:barber}`.

### Entity qoidalari (Lombok)

- Audit ustunlari (created_date, updated_date, created_by, updated_by) avtomatik to'ldiriladi.
  created_by/updated_by = joriy foydalanuvchi id'si (AuditorAware), scheduler ishlarida null.
  * To'liq audit (`extends AbstractAuditingEntity`): User, BarberProfile, BarberService, WorkingHours,
    Booking, Payment, Review, Announcement, GroupBooking, Holiday.
  * Faqat created_date (`@CreationTimestamp`, base klassiz): Follow, PortfolioPhoto, QueueEntry, RebookSuggestion.
- Entity'larda `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @SuperBuilder`
  (base klassi yo'qlarida `@Builder`).
  Qo'lda getter/setter, konstruktor, builder YOZILMAYDI. `@Data` ishlatilmaydi (JPA bilan xavfli).
- `@Table(name = "snake_case_plural")`, har maydonda `@Column(name = "snake_case")`.
- ID: `@GeneratedValue(strategy = SEQUENCE)` + nomlangan `@SequenceGenerator(allocationSize = 1)`.
- Enum: `@Enumerated(EnumType.STRING)` + `length`.
- Bog'lanishlar: `@ManyToOne(fetch = LAZY)`. Kolleksiyalar `= new HashSet<>()` bilan, faqat haqiqatan kerak bo'lsa.
- `equals` faqat id bo'yicha, `hashCode` → `getClass().hashCode()`.

### Soft delete (muhim ma'lumotlar o'chirilmaydi)

Quyidagi entity'larda `deleted boolean` ustuni (`@ColumnDefault("false")`) va:
```java
@SQLDelete(sql = "UPDATE <jadval> SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
```
- **Soft delete:** User, BarberProfile, BarberService, Booking, Payment, Review, Announcement,
  GroupBooking, PortfolioPhoto, Holiday.
- **Oddiy (hard) delete:** Follow (obunani bekor qilish), WorkingHours (qayta yoziladi),
  RebookSuggestion. QueueEntry o'chirilmaydi — status bilan yopiladi (statistika uchun kerak).
- `repository.delete(x)` chaqirilsa avtomatik `deleted = true` bo'ladi — service'da alohida kod yozilmaydi.
- Bron, to'lov, sharh hech qachon jismonan o'chirilmaydi (pul va reyting tarixi).

### DTO qoidalari (ortiqcha DTO yaratilmaydi)

- Har resurs uchun **ko'pi bilan 2 ta DTO**: `XDto` (javob) va `XSaveDto` (yaratish/yangilash so'rovi).
- `XSaveDto` POST va PUT uchun ham, PATCH uchun ham ishlatiladi: PATCH'da null maydonlar e'tiborga
  olinmaydi (mapper'dagi `partialUpdate`). Alohida `XPatchRequest` yaratilmaydi.
- Qayta ishlatiladigan kichik DTO'lar bitta marta yaratiladi va hamma joyda ishlatiladi:
  `BarberShortDto` (id, ism, rasm, reyting) — bron, obuna, sharh, xarita javoblarida;
  `UserShortDto` (id, ism, username) — navbat, sharh, guruh bronlarida.
- Bitta maydonli yoki juda kichik so'rovlar (masalan `{ role }`, `{ code }`) — Java `record`.
- Yangi DTO yaratishdan oldin mavjudini ishlatib bo'lmasligini tekshir.
- DTO klasslarida Lombok: `@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor`.

### Mapper'lar (MapStruct)

- Umumiy `EntityMapper<D, E>`: `toEntity`, `toDto`, `toEntity(List)`, `toDto(List)`,
  `@BeanMapping(nullValuePropertyMappingStrategy = IGNORE) partialUpdate(@MappingTarget E, D)`.
- `@Mapper(componentModel = "spring", uses = {...}) interface XMapper extends EntityMapper<XDto, X>`.
- Bog'lanishlar (masalan `barberId` → `BarberProfile`) mapper'da `ignore = true`, service'da repository orqali o'rnatiladi.
- Service ichida qo'lda `dto.setX(entity.getX())` ko'chirish YOZILMAYDI — faqat mapper.

### Ma'lumotlar bazasi funksiyalari (kerak bo'lganda)

Og'ir o'qish so'rovlari Java'da emas, PostgreSQL'da bajariladi va JSON qaytaradi
(`json_build_object`, `json_agg`). Repository `@Query(nativeQuery = true)` bilan chaqiradi,
service Jackson `ObjectMapper` bilan DTO'ga o'giradi. Funksiyalar `functions.sql` da:
- `get_nearby_barbers(p_lat, p_lng, p_radius_km, p_type, p_home_service, p_open_now, p_min_rating)` —
  masofa (Haversine), reyting, navbat soni, kutish vaqti, keyingi bo'sh vaqt — bitta so'rovda (N+1 yo'q).
- `get_barber_stats(p_barber_id, p_from, p_to)` — bronlar, daromad, NO_SHOW, band soatlar heatmap.
- `get_client_habits(p_client_id)` — median interval, sevimli sartarosh, kun, soat (aqlli eslatma uchun).
Oddiy CRUD — oddiy JPA. Funksiya faqat bir nechta jadvalni birlashtiradigan yoki hisob-kitobli o'qishlar uchun.
Flyway yo'q, shuning uchun funksiyalar Spring SQL init bilan yuklanadi:
`spring.sql.init.mode=always`, `schema-locations=classpath:functions.sql`,
`spring.sql.init.separator=@@` (har funksiya oxirida `@@`), `spring.jpa.defer-datasource-initialization=true`
(avval Hibernate jadvallarni yaratadi, keyin funksiyalar yuklanadi).

### Optimallashtirish

- O'qish metodlari `@Transactional(readOnly = true)`.
- Ro'yxatlar doim sahifalangan (`GenericCriteria`: page, size).
- N+1 bo'lmasin: kerak bo'lsa `@EntityGraph` yoki native JSON funksiya.
- Indekslar: `bookings(barber_id, start_time)`, `queue_entries(barber_id, status)`,
  `barber_profiles(lat, lng)`, `follows(client_id)`, `reviews(barber_id)`.
- Telegram'ga ommaviy xabarlar (e'lon, bayram) — `@Async` bilan, soniyasiga ~25 ta.

### Frontend tuzilishi (`frontend/src/`)

```
main.tsx, App.tsx                # router + rol bo'yicha yo'naltirish
telegram/                        # Telegram WebApp SDK o'ramlari
  webApp.ts                      # ready, expand, initData, theme
  useBackButton.ts               # Telegram BackButton (o'zimiz "Orqaga" chizmaymiz)
  useMainButton.ts               # Telegram MainButton ("Bron qilish", "To'lovga o'tish")
api/
  client.ts                      # fetch + "Authorization: tma <initData>" + xatolarni qayta ishlash
  barbers.ts, bookings.ts, queue.ts, reviews.ts, follows.ts, ...   # har resurs uchun funksiyalar
types/                           # backend DTO'lariga mos TypeScript tiplari (bitta joyda)
pages/
  client/  (MapPage, BarberProfilePage, BookingPage, PaymentPage, MyQueuePage,
            MyBookingsPage, FollowsPage, ReviewPage, GroupBookingPage)
  barber/  (PanelPage, ServicesPage, SettingsPage, StatsPage, CameraPage, RegisterPage)
  onboarding/ (PhonePage, RolePage, GenderPage)
  admin/   (AdminStatsPage)
components/                      # qayta ishlatiladigan UI: BarberCard, MapMarker, BottomSheet,
                                 # TimeSlotGrid, StarRating, QueueBadge, EmptyState
hooks/                           # usePolling, useGeolocation, useCurrentUser
styles/                          # global.css (Telegram theme o'zgaruvchilari), *.module.css
```
- Komponent bitta ishni qiladi, 150 qatordan oshsa bo'linadi.
- API chaqiruvlari faqat `api/` ichida — sahifa ichida `fetch` yozilmaydi.
- Tepadagi sarlavha paneli chizilmaydi — Telegram o'zi chizadi; orqaga — `BackButton`,
  asosiy harakat — `MainButton`.

---

## 0-qadam. Tayyorgarlik (qo'lda qilinadi, Claude Code'siz)

1. O'rnating: **Java 21**, **Node.js 20+**, **Docker Desktop**, **ngrok**.
2. Telegram'da **@BotFather** → `/newbot` → bot nomini bering → **bot token**ni saqlab qo'ying.
3. ngrok'dan bepul hisob oching (Mini App faqat HTTPS bilan ishlaydi, ngrok shuni beradi).
4. Bo'sh papka oching, masalan `barber-app`, va shu yerda Claude Code'ni ishga tushiring. `PLAN.md` ni shu papkaga qo'ying.

---

## 1-qadam. Loyiha skeleti

```
PROMPT:
PLAN.md faylini o'qi. Bu Telegram Mini App bo'ladigan sartarosh/salon bron qilish ilovasi.

Monorepo yarat:
- /backend — Java 21, Spring Boot 4 (Maven, mvnw bilan). FAQAT shu dependency'lar:
    * Spring Web MVC starter — REST API
    * Spring Data JPA starter — ma'lumotlar bazasi
    * Validation starter — request tekshiruvi
    * PostgreSQL driver
    * Lombok — getter/setter/builder kodini yozmaslik uchun
    * MapStruct (+ mapstruct-processor, lombok-mapstruct-binding annotation processor'da) — DTO ↔ entity
  Boshqa hech narsa qo'shma: Flyway, Spring Security, JWT kutubxonasi, Telegram bot kutubxonasi KERAK EMAS.
  Jadvallarni Hibernate yaratadi (ddl-auto=update), SQL funksiyalar functions.sql dan.
  Telegram Bot API va Groq'ga so'rovlar Spring'ning o'zidagi RestClient bilan.
  Paket va fayl tuzilishi — PLAN.md'dagi "Arxitektura" bo'limidagidek, aynan shu nomlar bilan.
  Hozir faqat skelet: BarberApplication, config/, security/ (bo'sh klasslar emas — faqat 3-qadamda),
  domain/AbstractAuditingEntity, criteria/base/GenericCriteria, service/mapper/EntityMapper,
  web/GlobalExceptionHandler va web/error/ istisnolari.
- /frontend — React + Vite + TypeScript. FAQAT shu kutubxonalar:
    * react-router-dom — sahifalar
    * leaflet + react-leaflet — xarita
    * qrcode.react — QR kod
  So'rovlar uchun brauzerning o'zidagi fetch (axios kerak emas). Stil — oddiy CSS
  (CSS modules), Tailwind kerak emas.
  index.html ga Telegram Web App skriptini ulab qo'y:
  <script src="https://telegram.org/js/telegram-web-app.js"></script>
- /docker-compose.yml — PostgreSQL 16 (db: barber, user: barber, parol: barber, port 5432).
- /backend/src/main/resources/application.yml — DB ulanishi, server port 8080,
  ddl-auto=update, telegram.bot-token environment variable'dan o'qilsin (BOT_TOKEN).
- /frontend da .env.example: VITE_API_URL.
- Ildizda CLAUDE.md yarat. Unga PLAN.md'dagi "Arxitektura" bo'limini TO'LIQ ko'chir va qo'shimcha qoidalar:
  * Kodni odam ko'rib chiqadi: aniq nomlar, qisqa metodlar (~30 qatordan oshmasin),
    o'lik/izohga olingan kod va ishlatilmaydigan import yo'q, ortiqcha izoh yozilmaydi
    (faqat "nima uchun" tushunarsiz bo'lgan joyda).
  * Bir xil kodni ikki joyda yozma — umumiy metodga chiqar.
  * UI matnlari o'zbek tilida (lotin).
  * Backend: Controller → Service → Repository qatlamlari, entity'ni
    to'g'ridan-to'g'ri qaytarma.
  * Barcha pul summalari so'mda, Long tipida.
  * Vaqtlar Asia/Tashkent zonasida.
  * To'lov kodi faqat payment paketida bo'lsin (keyin haqiqiy Click/Payme'ga almashtiramiz).
  * Yangi dependency qo'shishdan oldin foydalanuvchidan so'ra. Keraksiz abstraksiya,
    ishlatilmaydigan klass yoki "keyinchalik kerak bo'lar" kod yozma.
  * Har bir foydalanuvchida faqat BITTA rol: CLIENT yoki BARBER (ADMIN faqat seed orqali).
- README.md ga ishga tushirish buyruqlarini yoz.

Oxirida `docker compose up -d`, backend va frontend ishga tushishini tekshir.
```

---

## 2-qadam. Ma'lumotlar bazasi (jadvallar)

```
PROMPT:
domain/ ichida JPA entity'larini, domain/enumeration/ ichida enum'larni va repository/ ichida
repository interfeyslarini yarat. "Arxitektura"dagi entity va soft delete qoidalariga qat'iy amal qil
(Lombok annotatsiyalari, AbstractAuditingEntity, @SQLDelete/@SQLRestriction ro'yxatdagi entity'larda).
Jadvallarni Hibernate o'zi yaratadi (ddl-auto=update), migratsiya fayllari yozilmaydi.
Quyidagi ro'yxatda audit ustunlari (created_date, updated_date, created_by, updated_by) yozilmagan —
ular yuqoridagi qoida bo'yicha qo'shiladi. Aniq sxema: navbat-database.drawio.
Soft delete entity'larida deleted ustuni bor.

users: id, telegram_id (unique), first_name, last_name, username, phone,
  phone_verified (bool), gender (MALE/FEMALE — faqat mijoz uchun, null bo'lishi mumkin),
  role (CLIENT/BARBER/ADMIN — null bo'lishi mumkin, rol hali tanlanmagan bo'lsa)

barber_profiles: id, user_id, type (BARBERSHOP — erkaklar uchun / SALON — ayollar uchun),
  display_name, bio, experience_years, address, lat, lng,
  avg_service_minutes (default 30), home_service_enabled (bool), home_service_extra_price,
  rating_avg, rating_count, is_working_now (bool), photo_url

barber_services: id, barber_id, name, price, duration_minutes.

portfolio_photos: id, barber_id, url.

bookings: id, client_id, barber_id, service_id, type (IN_SHOP/HOME), home_address,
  home_lat, home_lng, start_time, end_time, total_price, deposit_amount (50%),
  status (PENDING_PAYMENT, CONFIRMED, CHECKED_IN, DONE, CANCELLED_BY_CLIENT,
  CANCELLED_BY_BARBER, NO_SHOW), checkin_code (QR uchun random string)

payments: id, booking_id, provider (CLICK/PAYME), amount, status (PENDING/PAID/REFUNDED),
  is_demo (bool, default true), paid_at, refunded_at.

queue_entries: id, barber_id, booking_id (null bo'lishi mumkin), client_id (null bo'lishi
  mumkin — ilovasiz kelgan mijoz), source (APP/WALKIN), status (WAITING/IN_SERVICE/DONE),
  position, started_at, finished_at.

follows: id, client_id, barber_id, notify (bool, default true) (client_id+barber_id unique).

working_hours: id, barber_id, day_of_week (1-7), is_open, open_time, close_time, break_from, break_to.

announcements: id, barber_id, type (DAY_OFF/INFO/DISCOUNT), text, off_from, off_to

reviews: id, reply_id (→ reviews.id, o'ziga bog'langan; null = asosiy sharh),
  booking_id (unique, null javoblarda — bitta bronga bitta asosiy sharh),
  author_id (→ users: yozgan odam — mijoz yoki sartarosh), barber_id,
  rating (1-5, javoblarda null), text, photo_url

barber_services ga qo'shimcha: is_active (bool). barber_profiles ga: deposit_percent (default 50),
  home_service_radius_km. bookings ga: done_at, review_snoozed_until.

Indekslar: barber_profiles(lat, lng), bookings(barber_id, start_time), queue_entries(barber_id, status).
```

---

## 3-qadam. Telegram orqali kirish (login)

```
PROMPT:
Telegram Mini App avtorizatsiyasini qil:

JWT va Spring Security ishlatma. Telegram'ning o'z usuli: har bir so'rovda initData yuboriladi
va backend uni tekshiradi.

Backend:
- security/ paketida (Arxitekturadagi fayllar): TelegramInitDataValidator + TelegramAuthInterceptor
  (config/WebConfig'da /api/** ga ro'yxatdan o'tkaziladi). Interceptor
  "Authorization: tma <initData>" header'ini o'qiydi, validator Telegram qoidasi bo'yicha tekshiradi:
  secret_key = HMAC_SHA256(key="WebAppData", data=BOT_TOKEN);
  data_check_string = hash'dan boshqa barcha maydonlar, alifbo tartibida, "key=value",
  "\n" bilan birlashtirilgan; HMAC_SHA256(secret_key, data_check_string) hex == hash bo'lishi kerak.
  auth_date 24 soatdan eski bo'lsa 401. HMAC uchun Java'ning o'zidagi javax.crypto.Mac.
- user maydonidan telegram_id, ism, username ol; users jadvalida yo'q bo'lsa yarat.
  Controller'larda joriy foydalanuvchi @CurrentUser User user parametri orqali olinadi
  (CurrentUserArgumentResolver).
- Rol tekshiruvi security/RoleGuard orqali, service metodining boshida
  (requireBarber(user) → ForbiddenException). Qo'shimcha kutubxonasiz.
- Xatolar web/GlobalExceptionHandler orqali: 401 (initData noto'g'ri), 403, 404, 409.
- /api/telegram/webhook bu tekshiruvdan ozod (u bot secret token bilan himoyalanadi).
- GET /api/me — joriy foydalanuvchi (phone_verified, role, gender bilan).

Frontend:
- Ilova ochilganda window.Telegram.WebApp.ready() va expand() chaqir.
- api/client.ts: fetch'ga har doim "Authorization: tma " + Telegram.WebApp.initData qo'shadi,
  xato JSON'ini ({status, message}) o'qib, foydalanuvchiga Telegram.WebApp.showAlert bilan ko'rsatadi.
- telegram/webApp.ts, useBackButton.ts, useMainButton.ts — Arxitekturadagidek.
- Ilova Telegram'dan tashqarida ochilsa, "Iltimos, ilovani Telegram orqali oching" ekrani chiqsin.
- Telegram mavzu ranglarini (themeParams) CSS o'zgaruvchilariga ula.
```

---

## 4-qadam. Telefon raqamni Telegram orqali tasdiqlash

```
PROMPT:
Telefon raqamni Telegram orqali tasdiqlashni qil:

Backend:
- Telegram bot webhook endpointi: POST /api/telegram/webhook (secret token header bilan himoyala).
- Bot update ichida message.contact kelsa: contact.user_id == message.from.id ekanini tekshir
  (faqat o'z raqamini ulashgan bo'lsa qabul qil), users.phone ga yoz, phone_verified=true.
  Botdan "✅ Raqamingiz tasdiqlandi, ilovaga qayting" xabarini yubor.
- Bot xabar yuborish uchun TelegramService yarat (sendMessage, Bot API'ga oddiy HTTP so'rov).
- Webhook'ni o'rnatish uchun README'ga setWebhook buyrug'ini yoz.

Frontend:
- Agar /api/me da phone_verified=false bo'lsa, "Telefon raqamni tasdiqlash" ekrani:
  katta tugma "📱 Raqamni ulashish" → window.Telegram.WebApp.requestContact().
- Shundan keyin har 2 soniyada /api/me ni tekshir, phone_verified=true bo'lishi bilan keyingi ekranga o't.
```

---

## 5-qadam. Rol tanlash (mijoz yoki sartarosh) va jins

```
PROMPT:
Onboarding: raqam tasdiqlangandan keyin foydalanuvchi rolini tanlaydi.

Qoida: bitta Telegram akkauntga faqat BITTA rol. Rol bir marta tanlanadi va keyin
o'zgarmaydi. Sartarosh mijoz sifatida bron qila olmaydi, mijoz sartarosh paneliga kira olmaydi.

Backend:
- POST /api/me/role { role: CLIENT | BARBER } — faqat users.role == null bo'lsa ishlaydi,
  aks holda 409 "Rol allaqachon tanlangan".
- Mijoz endpointlari (bron, navbatga yozilish, obuna, sharh) faqat CLIENT uchun,
  sartarosh endpointlari faqat BARBER uchun. Boshqa rol bilan kelsa 403.

Frontend:
1. "Siz kimsiz?" ekrani — ikki katta karta:
   "Mijozman — sartarosh topish va bron qilish" va
   "Sartarosh / salon egasiman — mijoz qabul qilish va navbatni boshqarish".
   Ostida ogohlantirish: "Bitta akkauntga bitta rol. Keyin o'zgartirib bo'lmaydi."
   Tasdiqlash oynasi (Telegram.WebApp.showConfirm) bilan saqlanadi.
2. CLIENT tanlasa → "Kim uchun xizmat qidiryapsiz?" — "Erkak" / "Ayol".
   PATCH /api/me/gender. Erkak → sartaroshxonalar (BARBERSHOP), Ayol → salonlar (SALON).
   Jinsni keyin sozlamalarda o'zgartirsa bo'ladi (rolni emas).
3. BARBER tanlasa → sartarosh ro'yxatdan o'tish formasi (6-qadam).
Ilova ochilganda /api/me ga qarab yo'naltir: rol yo'q → rol ekrani, CLIENT → xarita,
BARBER (profil to'ldirilmagan) → ro'yxatdan o'tish, BARBER → sartarosh paneli.
```

---

## 6-qadam. Sartarosh ro'yxatdan o'tishi va profili

```
PROMPT:
Sartarosh/salon ro'yxatdan o'tishini qil:

Backend:
- POST /api/barbers — profil yaratadi (faqat role == BARBER bo'lsa, bitta foydalanuvchiga bitta profil).
- PUT /api/barbers/me, GET /api/barbers/me.
- CRUD /api/barbers/me/services (xizmat nomi, narx, davomiyligi).
- POST /api/barbers/me/photos (rasm yuklash — hozircha lokal papkaga saqla, /uploads orqali ber).

Frontend — ko'p bosqichli forma:
1. Turi: Sartaroshxona (erkaklar) / Salon (ayollar).
2. Ism, tajriba (yil), qisqacha bio, profil rasmi.
3. Manzil: Leaflet xaritasida pin qo'yish + "Joriy joylashuvim" tugmasi
   (Telegram LocationManager yoki navigator.geolocation).
4. Xizmatlar va narxlar ro'yxati.
5. "Uyga chaqirish xizmati bormi?" — ha bo'lsa qo'shimcha narx.
6. Ish namunalari rasmlari (3–6 ta).
```

---

## 7-qadam. Bosh sahifa: XARITA (joylashuv bo'yicha yaqin sartaroshlar)

```
PROMPT:
Mijoz bosh sahifasini xarita ko'rinishida qil. Asosiy ekran — to'liq ekranli xarita, ro'yxat emas.

1) Joylashuvni olish:
- Birinchi kirishda "Yaqin sartaroshlarni ko'rsatish uchun joylashuvingiz kerak" ekrani
  va "📍 Joylashuvni ulashish" tugmasi.
- Avval Telegram LocationManager (Telegram.WebApp.LocationManager.init → getLocation),
  ishlamasa navigator.geolocation ishlat.
- Rad etilsa: Toshkent markazini ko'rsat va qidiruv maydonida manzil/tuman bo'yicha qidirishga ruxsat ber.
- Oxirgi joylashuvni localStorage'da saqla, keyingi safar darhol ishlat.

2) Backend:
- GET /api/barbers/nearby?lat=&lng=&type=&homeService=&radiusKm=5
  So'rov parametrlari criteria/NearbyBarberCriteria'ga yig'iladi.
  Hisob functions.sql'dagi get_nearby_barbers(...) PostgreSQL funksiyasida (Haversine, navbat soni,
  kutish vaqti, keyingi bo'sh vaqt — bitta so'rovda, JSON qaytaradi). Javob — BarberShortDto'ni
  kengaytiruvchi NearbyBarberDto ro'yxati. Eng yaqindan saralangan.
  Har birida: id, ism, photo_url, lat, lng, masofa (km), rating_avg, rating_count,
  navbatdagi odamlar soni, taxminiy kutish (navbat × avg_service_minutes),
  is_working_now, next_free_slot (bugungi eng yaqin bo'sh vaqt, masalan "15:30").
  type foydalanuvchi jinsidan avtomatik olinsin.
- Xarita surilganda yangi markaz bo'yicha qayta qidir (debounce 500 ms) + "Shu hududda qidirish" tugmasi.

3) Frontend — xarita (react-leaflet + OpenStreetMap):
- Xarita butun ekranni egallaydi. Tepada: qidiruv maydoni, jins chipi, tablar
  "Borib oldirish" | "Uyga chaqirish", filtr chiplari (Hozir ochiq, ⭐ 4.5+, Qisqa navbat).
- Har bir sartarosh xaritada O'Z JOYIDA, ODDIY PIN EMAS, quyidagicha marker bilan chiqadi
  (Leaflet L.divIcon, ichida React komponent HTML'i):
    * dumaloq profil rasmi (44px, oq chegara, soya),
    * rasm yonida kichik "pill": "⭐ 4.9",
    * ochiq bo'lsa yashil nuqta, yopiq bo'lsa marker kulrang/xira.
- Tanlangan marker kattalashadi va qora chegara oladi.
- Mijozning o'z joyi — ko'k nuqta. "Mening joyim" (re-center) tugmasi o'ng pastda.

4) Markerga bosilganda — pastdan chiqadigan qisqa karta (bottom sheet):
- Rasm, ism, ⭐ reyting (sharhlar soni), masofa, "👥 Navbat: 2 kishi · ~25 daq",
  "Bugun bo'sh: 15:30, 16:00, 17:30" (eng yaqin 3 ta bo'sh vaqt chiplari).
- Tugmalar: "📅 Bron qilish" (vaqt tanlash ekraniga, vaqt chipi bosilsa o'sha vaqt oldindan tanlangan holda),
  "Profilni ko'rish", "Yo'nalish" (Google/Yandex Maps havolasi).
- Sheet'ni yuqoriga tortsa to'liq profil ochiladi.

5) Ro'yxat ko'rinishi ixtiyoriy: o'ng yuqorida "Ro'yxat" tugmasi — xuddi shu natijalar kartalar
   ko'rinishida (saralash: eng yaqin / reyting / qisqa navbat). Asosiy ko'rinish — xarita.
```

---

## 8-qadam. Sartarosh profili sahifasi

```
PROMPT:
Sartarosh profili sahifasini qil (GET /api/barbers/{id}):
- Rasm, ism, tajriba, bio, reyting, manzil va "Yo'nalish" tugmasi (Google/Yandex Maps havolasi).
- Jonli navbat bloki: "Hozir navbatda 3 kishi · taxminan 40 daqiqa".
- "Bo'sh vaqtlar" bloki: kunlar qatori (Bugun, Ertaga, Pay, ...) va tanlangan kunning
  bo'sh vaqtlari chiplar ko'rinishida (band vaqtlar kulrang va bosilmaydi, dam olish
  e'lon qilingan oraliq "Dam olish" deb ko'rsatiladi). Chip bosilsa — bron ekraniga o'tadi.
  Ma'lumot: GET /api/barbers/{id}/slots?date= (10-qadam).
- Xizmatlar va narxlar.
- Ish namunalari galereyasi.
- Sharhlar (rasm, yulduzcha, matn), sahifalab yuklash.
- Tugmalar: "➕ Obuna bo'lish" / "Obunani bekor qilish", "📅 Bron qilish",
  "🏃 Navbatga yozilish (hozir)".
- Agar sartarosh dam olish e'lon qilgan bo'lsa, tepada sariq banner: "Bugun 14:00–18:00 ishlamaydi".
```

---

## 9-qadam. Jonli navbat va "Hozir yo'lga chiqing" taymeri

```
PROMPT:
Jonli navbat tizimini qil:

Backend:
- POST /api/queue/{barberId}/join — mijoz navbatga yoziladi (source=APP).
- GET /api/queue/{barberId} — navbat ro'yxati, mening o'rnim, kutish vaqti.
- Sartarosh uchun: POST /api/barbers/me/queue/walkin ("+1 mijoz keldi"),
  POST /api/barbers/me/queue/next ("Keyingisi" — joriyni DONE qiladi, keyingisini IN_SERVICE),
  POST /api/barbers/me/working (ishni boshladim / tugatdim).
- Mijoz navbatiga 2 kishi qolganda Telegram bot orqali xabar yubor:
  "Navbatingizga 2 kishi qoldi, yo'lga chiqing!"
- avg_service_minutes ni oxirgi 20 ta tugagan xizmat bo'yicha avtomatik yangila.

Frontend:
- Mijoz ekrani: katta raqam "Sizdan oldin: 3 kishi", "~40 daqiqa".
- "Hozir yo'lga chiqing" taymeri: mijoz joylashuvidan sartaroshgacha masofani hisobla,
  yo'l vaqti = masofa / 25 km/soat (shahar ichida mashina). Agar kutish vaqti − yo'l vaqti ≤ 0
  bo'lsa: "🚶 Hozir yo'lga chiqing!", aks holda "X daqiqadan keyin chiqing".
- Har 5 soniyada yangilansin (polling). Keyinroq WebSocket'ga o'tkazish mumkin.
- Sartarosh paneli: uchta katta tugma — "➕ Mijoz keldi", "✅ Keyingisi", va navbat ro'yxati.
```

---

## 10-qadam. Bron qilish va DEMO to'lov (Click / Payme)

```
PROMPT:
Bron va demo to'lovni qil. Haqiqiy pul o'tmaydi, lekin oqim haqiqiydek ko'rinsin.

Backend:
- GET /api/barbers/{id}/slots?date= — bo'sh vaqtlar (ish vaqti, mavjud bronlar va
  dam olish e'lonlarini hisobga ol).
- POST /api/bookings — { barberId, serviceId, startTime, type: IN_SHOP|HOME, homeAddress? }.
  deposit_amount = total_price * 50%. HOME bo'lsa home_service_extra_price qo'shilsin.
  Status = PENDING_PAYMENT. Javobda paymentUrl = {FRONT_URL}/pay/{bookingId}.
- service/payment/ ichida PaymentProvider interfeysi: createPayment(), confirmPayment(), refund().
  Hozircha faqat DemoPaymentProvider bo'lsin (keyin ClickPaymentProvider, PaymePaymentProvider
  qo'shamiz — faqat shu klasslar almashadi).
- POST /api/payments/{bookingId}/demo-pay?provider=CLICK|PAYME → payment PAID,
  booking CONFIRMED, sartaroshga Telegram xabar: "Yangi bron: Ali, 15:30, depozit 50 000 so'm ✅".
- 15 daqiqa ichida to'lanmagan bronlar avtomatik bekor bo'lsin (@Scheduled).

Frontend:
- Bron ekrani: xizmat tanlash → sana → bo'sh vaqtlar (chiplar) → uyga chaqirish bo'lsa manzil →
  "To'lov: 50 000 so'm (50%)".
- To'lov sahifasi /pay/{bookingId}: summa, ikkita tugma "Click" va "Payme" (ularning ranglarida),
  pastida paymentUrl'dan QR kod (qrcode.react) — boshqa telefon bilan skanerlab to'lash uchun.
  Kichik yozuv: "Demo rejim — haqiqiy pul yechilmaydi".
- To'lov tugmasi bosilganda 1.5 soniya "To'lov amalga oshirilmoqda..." animatsiyasi,
  keyin "✅ To'lov o'tdi! Broningiz tasdiqlandi".
- Telegram HapticFeedback.notificationOccurred('success') ni chaqir.
```

---

## 11-qadam. Bekor qilish va pulni qaytarish qoidalari

```
PROMPT:
Bekor qilish qoidalarini BookingService ichida qil:
- Mijoz boshlanishdan 3 soatdan ko'proq oldin bekor qilsa → depozit to'liq qaytadi (REFUNDED).
- 3 soatdan kam qolganda bekor qilsa yoki kelmasa (NO_SHOW) → depozit sartaroshga qoladi.
- Sartarosh bekor qilsa yoki o'sha vaqtga dam olish e'lon qilsa → depozit avtomatik to'liq qaytadi.
- Bekor qilishdan oldin frontendda aniq ogohlantirish: "Hozir bekor qilsangiz, 50 000 so'm qaytmaydi"
  yoki "Pul to'liq qaytariladi".
- NO_SHOW: bron vaqtidan 20 daqiqa o'tib check-in bo'lmasa, @Scheduled avtomatik belgilaydi.
Qoidalar uchun unit testlar yoz.
```

---

## 12-qadam. Obuna va e'lonlar (dam olish kuni)

```
PROMPT:
Obuna va e'lonlarni qil:

Backend:
- POST/DELETE /api/barbers/{id}/follow.
- POST /api/barbers/me/announcements — { type: DAY_OFF|INFO|DISCOUNT, text, offFrom, offTo }.
- E'lon yaratilganda barcha obunachilarga Telegram bot orqali xabar yubor
  (masalan "✂️ Akmal: Bugun 14:00–18:00 ishlamayman").
  Telegram limitiga tushmaslik uchun xabarlarni navbat bilan, soniyasiga ~25 tadan yubor.
- DAY_OFF bo'lsa: shu oraliqdagi barcha CONFIRMED bronlar uchun:
  status = CANCELLED_BY_BARBER, depozit qaytariladi, mijozga Telegram xabar inline tugmalar bilan:
  [Pulni qaytarish ✅ (avtomatik)] [Keyingi bo'sh vaqtga o'tkazish] [Yaqin sartaroshni ko'rish].
  Tugmalar Mini App'ning tegishli sahifasini ochsin.

Frontend:
- Sartarosh panelida "📢 E'lon qilish" forma: turi, matn, vaqt oralig'i (sana+vaqt).
- Mijozda "Obunalarim" sahifasi va e'lonlar lentasi.
```

---

## 13-qadam. QR check-in va tasdiqlangan sharhlar

```
PROMPT:
QR check-in va sharhlarni qil:
- Mijozning bron sahifasida QR kod (booking.checkin_code) ko'rsatilsin.
- Sartarosh panelida "📷 Check-in" — Telegram.WebApp.showScanQrPopup() bilan skanerlaydi →
  POST /api/barbers/me/checkin { code } → booking CHECKED_IN, navbatga qo'shiladi.

Sharh faqat xizmat tugagandan keyin:
- Mijoz istalgan payt sharh yoza olmaydi. Sharh faqat sartarosh "Keyingisi" bosib,
  shu mijozning broni DONE bo'lganda ochiladi. Profil sahifasida "Sharh yozish" tugmasi YO'Q.
- POST /api/reviews { bookingId, rating, text?, photo? } — tekshiruvlar:
  bron shu mijozniki, status == DONE, bu bronga hali sharh yo'q, DONE bo'lganiga 7 kundan oshmagan.
  Aks holda 403/409. Matn ixtiyoriy, 500 belgigacha. Sartarosh reytingini qayta hisobla.

Avtomatik so'rov (ikki joyda, mijoz bittasida javob bersa yetadi):
1) Telegram bot: bron DONE bo'lishi bilan mijozga xabar:
   "Akmal Barber bilan seans tugadi ✂️ Baholang:" va inline tugmalar [1⭐][2⭐][3⭐][4⭐][5⭐].
   Tugma bosilganda (callback_query) baho darhol saqlanadi va bot javob beradi:
   "Rahmat! Fikr yoki rasm qo'shasizmi?" + [Izoh yozish] tugmasi — Mini App'dagi
   /review/{bookingId} sahifasini ochadi (baho oldindan tanlangan holda).
2) Ilova ichida: mijoz ilovani ochganda GET /api/reviews/pending — sharhsiz DONE bronlar bo'lsa,
   pastdan "Seans qanday o'tdi?" oynasi avtomatik chiqadi: sartarosh rasmi, 5 yulduz,
   izoh maydoni, "Rasm qo'shish", [Yuborish] va [Keyinroq]. "Keyinroq" bosilsa,
   bu bron uchun 24 soat davomida qayta chiqmaydi (7 kundan keyin umuman chiqmaydi).
- Sartaroshga yangi sharh haqida bot xabari boradi.
- Sharhlarda "✔ Tasdiqlangan mijoz" belgisi (hammasi tasdiqlangan, chunki faqat DONE bronga yoziladi).
- Javoblar (thread): POST /api/reviews/{id}/replies { text } → yangi reviews qatori,
  reply_id = {id}, booking_id = null, rating = null, barber_id = asosiy sharhniki.
  Javob yozishi mumkin: shu sharh sartaroshi va asosiy sharh muallifi (mijoz). Boshqalar — 403.
  Javobga ham javob yozsa bo'ladi (reply_id javobning id'si) — suhbat davom etadi.
- GET /api/barbers/{id}/reviews — asosiy sharhlar (reply_id null), sahifalangan; har birida
  javoblar soni. GET /api/reviews/{id}/replies — shu sharhga javoblar (vaqt bo'yicha).
  Reyting faqat asosiy sharhlardan hisoblanadi.
- Yangi javob haqida qarshi tomonga bot xabari boradi.
```

---

## 14-qadam. Admin va sartarosh statistikasi

```
PROMPT:
Statistika sahifalarini qil:
- Hisob functions.sql'dagi get_barber_stats(...) funksiyasida (JSON qaytaradi), Java'da tsikl bilan hisoblanmaydi.
- Sartarosh uchun GET /api/barbers/me/stats?from=&to= : bronlar soni, daromad, bekor qilinganlar,
  NO_SHOW soni, o'rtacha reyting, eng band soatlar (hafta kuni × soat heatmap), obunachilar o'sishi.
- Admin uchun GET /api/admin/stats (faqat ADMIN roli): jami foydalanuvchilar, sartaroshlar,
  bronlar, kim kimga yozilgani (sahifalangan jadval, filtrlar bilan), kunlik bron grafigi.
- Frontendda oddiy grafiklar — kutubxonasiz, CSS ustunlar (div balandligi = qiymat) va jadval.
- Sartarosh panelida "Bo'sh soatlar" bloki: eng bo'sh soatlarni ko'rsatib, bir tugma bilan
  obunachilarga chegirma e'loni yuborish (DISCOUNT e'loni).
```

---

## 15-qadam. Demo ma'lumotlar

```
PROMPT:
Demo uchun seed ma'lumotlarni resources/demo_seed.sql ga yoz (faqat "demo" Spring profilida,
application-demo.yaml'da spring.sql.init.data-locations orqali yuklanadi; Java'da seed kodi yozilmaydi):
- Toshkentda 8 ta sartaroshxona va 6 ta salon (real ko'chalarga yaqin koordinatalar:
  Chilonzor, Yunusobod, Mirzo Ulug'bek, Sergeli va hk.), har birida 3–5 xizmat va narx,
  4–5 ta uyga chaqirish xizmati bilan.
- Har biriga 5–15 ta sharh, turli reytinglar, navbatda 0–5 kishi.
- 1 ta admin foydalanuvchi (telegram_id ni ADMIN_TELEGRAM_ID env'dan ol).
Rasm o'rniga placeholder ishlat.
```

---

## 16-qadam. Ishga tushirish va Telegram'ga ulash

```
PROMPT:
Ishga tushirishni tayyorla:
- Frontend build'ini backend /static ichidan beradigan qil (bitta port, bitta ngrok tunnel).
- scripts/dev.sh: docker compose up, backend, frontend build va ngrok http 8080.
- README'ga yoz: BotFather'da /setmenubutton orqali Mini App URL'ini o'rnatish
  (yoki /newapp), setWebhook buyrug'i, kerakli environment variable'lar ro'yxati.
- Oxirida to'liq oqimni boshidan oxirigacha tekshirib chiq va topilgan xatolarni tuzat.
```

---

## 17-qadam. Jonli kamera + AI odam sanash

```
PROMPT:
Sartaroshxona ichini jonli ko'rsatish funksiyasini qil. Maqsad: mijoz ichkarida nechta odam
kutayotganini o'zi ko'rsin, sartarosh esa ilovasiz kelgan mijozlarni qo'lda kiritmasin.

Maxfiylik qoidalari (majburiy):
- Kameradan to'liq sifatli video EMAS, har 10 soniyada past sifatli kadr (snapshot) yuboriladi.
- Kadr qurilmaning o'zida 160x90 piksel holatiga tushiriladi (pikselizatsiya) — yuzlar tanilmaydi.
- Ovoz yo'q. Kamera faqat sartarosh "Kamerani yoqish" bosganda ishlaydi, ish tugaganda o'chadi.
- Mijozlarga faqat kutish joyi ko'rsatiladi (sartarosh kamerani shunga qaratadi).
- Sartarosh panelida eslatma: "Sartaroshxonaga 'Video kuzatuv olib boriladi' yozuvini osing".

Sartarosh tomoni — kamera sahifasi /camera:
- Bu sahifani ortiqcha telefon yoki planshetda oddiy brauzerda ochish mumkin bo'lsin
  (sartarosh panelidan bir martalik havola/QR: /camera?token=...).
- navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' }, audio: false }).
- TensorFlow.js + @tensorflow-models/coco-ssd bilan (faqat shu sahifa uchun ruxsat etilgan
  yagona qo'shimcha kutubxona, /camera sahifasida dinamik import qilinsin) har 10 soniyada kadrdagi "person"larni sana
  (score > 0.5). Model qurilmada ishlaydi, server ML kerak emas.
- Kadrni canvas orqali 160x90 ga kichraytirib JPEG qil va POST /api/barbers/me/live
  { imageBase64, peopleCount } yubor.

Backend:
- Oxirgi kadrni xotirada yoki diskda saqla (har sartarosh uchun faqat bittasi, tarix saqlanmaydi).
- GET /api/barbers/{id}/live → { imageUrl, peopleCount, updatedAt, isLive }.
  60 soniyadan ortiq yangilanmasa isLive=false.
- Navbat hisobi: peopleCount − ishlayotgan sartaroshlar soni = kutayotganlar (taxminan).
  Ilovadagi navbat va kamera hisobi farq qilsa, kattasini ko'rsat va
  "AI hisobladi" belgisini qo'y.

Mijoz tomoni:
- Xaritadagi marker va bottom sheet'da kamera yoqilgan bo'lsa qizil "● LIVE" belgisi.
- Profil sahifasida "Jonli ko'rinish" kartasi: pikselli kadr (CSS image-rendering: pixelated,
  kattalashtirilgan), "● JONLI · 8 soniya oldin", "Kamerada 4 kishi kutmoqda (AI)".
- Har 10 soniyada yangilansin.

Keyinroq (ishga tushganda): IP kamera (RTSP) → MediaMTX serveri → WebRTC/HLS,
server tomonida yuzlarni xiralashtirish.
```

---

## 16.4-qadam. Sartarosh: xizmatlar, narxlar va sozlamalar

```
PROMPT:
Sartarosh panelida "Xizmatlarim" va "Sozlamalar" sahifalarini qil (faqat BARBER):

Xizmatlar va narxlar:
- GET/POST /api/barbers/me/services, PUT /api/barbers/me/services/{id},
  PATCH /api/barbers/me/services/{id}/active (yashirish/ko'rsatish).
- Xizmat: nom, narx (so'm), davomiyligi (daqiqa), faol/yashirin.
- is_active = yashirish (mijozlar ko'rmaydi, keyin qayta yoqsa bo'ladi).
  DELETE /api/barbers/me/services/{id} = soft delete (deleted = true) — eski bronlar baribir bog'langan qoladi.
- Narx o'zgarsa: allaqachon qilingan bronlar eski narxda qoladi (bookings.total_price
  bron paytida yoziladi), yangi narx faqat yangi bronlarga.
- Frontend: ro'yxat, har bir qatorda narxni bosib tahrirlash, faol/yashirin tugmasi,
  pastda "+ Yangi xizmat qo'shish".

Ish vaqti va boshqa sozlamalar:
- Haftalik jadval: har kun uchun ochiq/yopiq, boshlanish va tugash vaqti, tushlik tanaffusi
  (jadval: working_hours — barber_id, day_of_week, open_time, close_time, break_from, break_to).
  Bo'sh vaqtlar (slots) shu jadvaldan hisoblanadi.
- Uyga chaqirish: yoqish/o'chirish, qo'shimcha narx, qancha km gacha boradi.
- Depozit foizi: 30% / 50% / 100% (default 50%).
- Profilni tahrirlash: ism, bio, rasm, manzil (xaritada), ish namunalari rasmlari.
- Barcha o'zgarishlar darhol mijozlar ko'radigan profilga ta'sir qiladi.
```

---

## 16.5-qadam. "Bronlarim" va "Obunalarim" sahifalari (mijoz)

```
PROMPT:
Mijoz uchun pastki menyuda ikkita sahifa qil.

A) "Bronlarim":
- GET /api/bookings/my?status=upcoming|past
- Kelgusi bronlar: sartarosh rasmi, ism, xizmat, sana/vaqt, holat (To'lov kutilmoqda /
  Tasdiqlangan / Check-in), depozit summasi. Tugmalar: "QR check-in kodini ko'rsatish",
  "Yo'nalish", "Bekor qilish" (11-qadamdagi qoidalar bo'yicha ogohlantirish bilan),
  "Vaqtni o'zgartirish" (bo'sh vaqtlar ekrani).
- O'tgan bronlar: qo'yilgan baho (yoki sharh muddati tugamagan bo'lsa "Baholash" tugmasi —
  13-qadamdagi qoidalar bo'yicha), "Yana bron qilish".
- Tablar: "Kelgusi" | "O'tgan".
- Bron vaqtidan 1 soat oldin Telegram bot eslatma yuborsin.

B) "Obunalarim":
- GET /api/me/follows — obuna bo'lgan sartaroshlar: rasm, ism, ⭐ reyting, masofa,
  hozirgi holat (Ochiq / Yopiq / Bugun dam olmoqda), navbatdagi odamlar soni,
  oxirgi e'lon matni (bo'lsa).
- Har bir qatorda: "Bron qilish", "Obunani bekor qilish", bildirishnoma qo'ng'irog'i
  (yoqish/o'chirish — follows.notify bool).
- Tepada oxirgi e'lonlar lentasi (dam olish, chegirma), eng yangisi birinchi.
```

---

## 18-qadam. Aqlli eslatma (smart rebooking)

```
PROMPT:
Mijozning odatlariga qarab keyingi soch olish vaqtini oldindan taklif qiladigan funksiya qil.
ML kutubxonasi kerak emas — oddiy statistika.

Backend (PredictionService, @Scheduled har kuni 10:00 da):
- Faqat kamida 3 ta DONE broni bor CLIENT'lar uchun hisobla:
  * odatlar functions.sql'dagi get_client_habits(p_client_id) funksiyasida hisoblanadi
    (percentile_cont(0.5) bilan median):
  * interval = ketma-ket DONE bronlar orasidagi kunlar MEDIANASI (masalan 24 kun);
  * sevimli sartarosh = eng ko'p bron qilgan sartaroshi;
  * sevimli kun = eng ko'p uchragan hafta kuni; sevimli soat = shu bronlar soatlarining medianasi.
- keyingi_sana = oxirgi DONE sanasi + interval. Agar bugun == keyingi_sana − 3 kun bo'lsa:
  sevimli sartaroshning keyingi_sana atrofidagi (±1 kun) sevimli kunidagi, sevimli soatga
  eng yaqin bo'sh vaqtini top (10-qadamdagi slots logikasi).
- Bo'sh vaqt topilsa, bot xabari:
  "Oxirgi soch olganingizga 3 hafta bo'ldi ✂️ Akmal Barber'da shanba 11:00 bo'sh. Bron qilamizmi?"
  inline tugmalar: [✅ Ha, bron qil] [Boshqa vaqt] [Kerak emas].
  * "Ha" → bron PENDING_PAYMENT holatida yaratiladi, bot to'lov sahifasi havolasini yuboradi.
  * "Boshqa vaqt" → Mini App'da shu sartaroshning bo'sh vaqtlar sahifasi ochiladi.
  * "Kerak emas" → shu sikl uchun boshqa yozmaydi.
- Bitta siklda faqat bitta taklif (rebook_suggestions jadvali: client_id, barber_id,
  suggested_time, status SENT/ACCEPTED/DECLINED).
- Mijoz sozlamalarida "Aqlli eslatmalar" yoqish/o'chirish (users.smart_reminders bool, default true).
- Demo uchun: faqat ADMIN ko'radigan POST /api/admin/predictions/run-now?clientId= — hozir hisoblab yuboradi.
- Seed'da bitta mijozga 5 ta DONE bron (har ~21 kunda, shanba 11:00 atrofida) qo'sh.
```

---

## 19-qadam. Ovozli bron (o'zbek tilida)

```
PROMPT:
Telegram botga ovozli xabar orqali bron qilishni qil. Yangi Java kutubxona qo'shma —
hamma so'rovlar Spring RestClient bilan.

Oqim:
1) Bot webhook'iga message.voice keladi → Bot API getFile → faylni yuklab ol (.oga, OGG/Opus).
   60 soniyadan uzun ovozni rad et.
2) Speech-to-text: Groq API (bepul tarif, karta kerak emas), OpenAI'ga mos endpoint:
   POST https://api.groq.com/openai/v1/audio/transcriptions (multipart):
   file (nomini .ogg qilib yubor), model=whisper-large-v3, language=uz,
   prompt = mijozga yaqin sartaroshlar nomlari + "soch olish, soqol, ertaga, indinga, bugun,
   kechki, ertalab, soat" — bu nomlarni to'g'ri tanishga yordam beradi.
   GROQ_API_KEY environment variable'dan.
3) Matndan bron ma'lumotini ajratish: Groq'dagi bepul LLM (masalan llama-3.3-70b-versatile),
   POST https://api.groq.com/openai/v1/chat/completions, response_format = JSON.
   System prompt: bugungi sana (Asia/Tashkent), mijozning obunalari va oxirgi sartaroshlari ro'yxati
   (id + nom), xizmat nomlari. Qaytaradi: { barberId | null, serviceName | null,
   date "YYYY-MM-DD" | null, time "HH:mm" | null, confidence }.
4) Backend LLM javobini O'ZI tekshiradi (LLM'ga ishonma): barberId ro'yxatda bormi, vaqt bo'shmi.
   Band bo'lsa eng yaqin 3 ta bo'sh vaqtni taklif qil.
5) Bot javobi — har doim tasdiqlash bilan, avtomatik bron QILMA:
   "🎙 Eshitdim: «ertaga kechki 5 larda Akmalga yozib qo'y»
    Akmal Barber · Soch olish · Ertaga 17:00 · 50 000 so'm. Tasdiqlaysizmi?"
   [✅ Tasdiqlash] [🕐 Boshqa vaqt] [❌ Bekor]
   Biror narsa tushunilmasa, aniq so'raydi: "Qaysi sartaroshga? [Akmal] [Fade House]".
6) Mini App ichida ham mikrofon tugmasi (MediaRecorder, webm) → POST /api/voice/booking →
   xuddi shu logika.
Maxfiylik: audio faylni transkripsiyadan keyin o'chir, saqlama.
Eslatma: Whisper o'zbek tilida mukammal emas, shuning uchun prompt'dagi nomlar va
tasdiqlash qadami majburiy.
```

---

## 20-qadam. To'y paketi (guruh bron)

```
PROMPT:
"To'y paketi" — kuyov (yoki tashkilotchi) bir nechta odamni bitta sartaroshga ketma-ket bron qiladi.

Backend:
- group_bookings: id, organizer_id, barber_id, title ("Jasurning to'yi"), date, start_time,
  place (IN_SHOP / HOME + manzil), seats_count, invite_code, status
- group_bookings ga bog'langan oddiy bookings (har bir o'rin = bitta booking, ketma-ket vaqtlar).
- POST /api/group-bookings { barberId, date, startTime, seatsCount (2–12), serviceId, place }
  → sartaroshda shuncha ketma-ket bo'sh vaqt bormi tekshiradi, o'rinlarni 30 daqiqaga ushlab turadi.
- Taklif havolasi: https://t.me/<bot>?startapp=group_<invite_code>. Do'st havolani ochadi →
  bo'sh o'rinni tanlaydi → o'z ulushini (depozit) o'zi to'laydi.
- Tashkilotchi xohlasa "Hammasini men to'layman" tugmasi bilan hammasini to'laydi.
- HOME tanlansa: sartarosh to'y kuni ertalab uyga keladi, home_service_extra_price bir marta qo'shiladi.
- Sartaroshga bitta xabar: "To'y paketi: 6 kishi, 4-dekabr 07:00–10:00, uyga".

Frontend:
- Sartarosh profilida "💍 To'y paketi" tugmasi (sartarosh sozlamalarda yoqgan bo'lsa).
- Sahifa: kun, boshlanish vaqti, odamlar soni (−/+), joy, umumiy narx;
  keyin o'rinlar ro'yxati: kim to'ladi ✅ / kutilmoqda ⏳, "Taklif havolasini ulashish"
  (Telegram.WebApp.openTelegramLink orqali share).
```

---

## 21-qadam. Bayram oldidan ogohlantirish

```
PROMPT:
Bayram oldi navbat oshishini oldindan ogohlantir.

Backend:
- holidays jadvali: id, name (Ramazon hayiti, Qurbon hayiti, Navro'z, Yangi yil...), date.
  ADMIN panelidan qo'shiladi (hayit sanalari har yili o'zgaradi).
- @Scheduled har kuni: bayramgacha 7 kun qolganda:
  * har bir mijozga (smart_reminders yoqilgan) sevimli sartaroshi bo'yicha bot xabari:
    "Ramazon hayitiga 7 kun qoldi 🌙 Hayit oldidan navbatlar bir necha barobar ko'payadi.
     Akmal Barber'da hayitgacha 4 ta bo'sh joy qoldi." [Bron qilish]
    Bo'sh joy soni — haqiqiy slots hisobidan.
  * har bir sartaroshga: "Bayram rejimini yoqasizmi?" [Yoqish].
- Bayram rejimi (barber_profiles.holiday_mode_until): ish vaqtini sozlamalarda bayram kunlari uchun
  uzaytirish (masalan 08:00–23:00), shu kunlar uchun qo'shimcha slotlar ochiladi.
- Xaritada bayramdan oldingi 3 kunda tepada banner: "Hayit oldidan navbat ko'p — oldindan bron qiling".
- Statistikada sartaroshga o'tgan yilgi bayram oldi bronlar soni (agar bo'lsa).
```

---

## Hakaton demosi uchun ssenariy (2–3 daqiqa)

1. Telegram'da botni ochish → raqamni ulashish → "Mijozman" → "Erkak".
   (Ikkinchi telefonda boshqa Telegram akkaunt → "Sartaroshman".)
2. Xaritada eng yaqin sartaroshlar, navbat soni ko'rinadi.
3. Profilni ochish → "Bron qilish" → Click demo to'lov → ✅.
4. Ikkinchi telefonda (sartarosh) "Yangi bron" xabari keladi.
5. Sartarosh "✅ Keyingisi" bosadi → mijoz telefonida navbat kamayadi, "Hozir yo'lga chiqing!" chiqadi.
6. Sartarosh "Dam olish" e'lon qiladi → mijozga darhol xabar va pul qaytgani haqida bildirishnoma.
7. QR check-in → seans tugaydi → bot avtomatik "Baholang ⭐" so'raydi.
8. WOW 1 — ovozli bron: botga o'zbekcha ovozli xabar "Ertaga kechki 5 da Akmalga yozib qo'y" →
   bot tushunib, tasdiqlash so'raydi.
9. WOW 2 — aqlli eslatma: admin "run-now" → mijozga "3 hafta bo'ldi, shanba 11:00 bo'sh" → bir bosishda bron.
10. To'y paketi: 5 kishilik guruh, taklif havolasi do'stga, u o'z ulushini to'laydi.

## Keyinroq (hakatondan keyin)
- DemoPaymentProvider o'rniga Click/Payme yoki UzQR (sartarosh "o'zini o'zi band qilgan" sifatida).
- AI: rasm yuklab, shunga o'xshash ish qiladigan sartaroshni topish.
- Navbatni WebSocket'ga o'tkazish.

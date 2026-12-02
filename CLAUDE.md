# CLAUDE.md

Telegram Mini App ko'rinishidagi sartarosh/salon bron qilish ilovasi. Umumiy reja va qadamlar — `PLAN.md`.
Monorepo: `backend/` (Spring Boot), `frontend/` (React + Vite). Ma'lumotlar bazasi — lokal PostgreSQL (Docker ishlatilmaydi).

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
  application.yml
  application-prod.yml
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


## Qo'shimcha qoidalar

- Kodni odam ko'rib chiqadi: aniq nomlar, qisqa metodlar (~30 qatordan oshmasin),
  o'lik/izohga olingan kod va ishlatilmaydigan import yo'q, ortiqcha izoh yozilmaydi
  (faqat "nima uchun" tushunarsiz bo'lgan joyda).
- Bir xil kodni ikki joyda yozma — umumiy metodga chiqar.
- UI matnlari o'zbek tilida (lotin).
- Backend: Controller → Service → Repository qatlamlari, entity'ni to'g'ridan-to'g'ri qaytarma.
- Barcha pul summalari so'mda, `Long` tipida.
- Vaqtlar `Asia/Tashkent` zonasida (JVM default zonasi `BarberApplication.main` da o'rnatilgan).
- To'lov kodi faqat `service/payment` paketida bo'lsin (keyin haqiqiy Click/Payme'ga almashtiramiz).
- Yangi dependency qo'shishdan oldin foydalanuvchidan so'ra. Keraksiz abstraksiya,
  ishlatilmaydigan klass yoki "keyinchalik kerak bo'lar" kod yozma.
- Har bir foydalanuvchida faqat BITTA rol: CLIENT yoki BARBER (ADMIN faqat seed orqali).

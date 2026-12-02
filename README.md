# Barber App

Sartarosh/salon bron qilish uchun Telegram Mini App. Reja — [PLAN.md](PLAN.md).

Backend (Spring Boot) frontend build'ini o'zi beradi: hammasi **bitta port (8080)** va **bitta ngrok tunnel** orqali ishlaydi.

## Talablar

Java 21, Node.js 20+, lokal PostgreSQL 16 (Docker ishlatilmaydi), ngrok.

## Tez ishga tushirish

```bash
# 1. Lokal PostgreSQL'da bo'sh baza (jadvallar va funksiyalarni ilova o'zi yaratadi)
psql -U postgres -c "CREATE DATABASE barber_db"

# 2. Frontend build + backend (demo ma'lumotlar bilan) + ngrok — bitta buyruq (Git Bash)
NGROK_DOMAIN=<sizning-domen>.ngrok-free.dev WEBAPP_URL=https://<sizning-domen>.ngrok-free.dev \
ADMIN_TELEGRAM_ID=<telegram_id> scripts/dev.sh
```

`scripts/dev.sh` nima qiladi: `frontend` ni build qilib `src/main/resources/static` ga qo'yadi,
backend'ni `demo` profili bilan ishga tushiradi, 8080 ochilishini kutadi va `ngrok http 8080` ni ochadi.
Ctrl+C hammasini to'xtatadi (Windows'da java jarayoni qolsa, Task Manager'dan yoping).

Qo'lda:

```bash
cd frontend && npm ci && npm run build && cd ..
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo     # Windows: .\mvnw.cmd ...
ngrok http --url=<sizning-domen>.ngrok-free.dev 8080
```

Frontend'ni tez o'zgartirish uchun `cd frontend && npm run dev` (http://localhost:5173) — `/api` so'rovlari
8080 ga proxy qilinadi. Lekin Telegram ichida ochish uchun build qilingan versiya kerak.

## Demo ma'lumotlar (`demo` profili)

`demo_seed.sql` har ishga tushishda bajariladi va takroran qo'shmaydi:

- Toshkentda 14 ta va Urganchda (Al-Xorazmiy universiteti atrofida) 11 ta sartarosh — xizmatlar,
  ish vaqtlari, sharhlar, navbatlar bilan.
- 16 ta demo mijoz. **Jasur (telegram id 910101)** — "Akmal Barber" da har ~21 kunda shanba 11:00 atrofida
  5 ta bajarilgan bron: aqlli eslatma uchun tayyor.
- `ADMIN_TELEGRAM_ID` berilsa, shu Telegram foydalanuvchisi ADMIN bo'ladi (sartarosh bo'lmasa).

## Telegram'ga ulash

1. **Mini App tugmasi.** BotFather → `/mybots` → bot → *Bot Settings* → *Menu Button* (yoki `/setmenubutton`)
   → URL: `https://<sizning-domen>.ngrok-free.dev`. Alohida Mini App kerak bo'lsa: `/newapp`, xuddi shu URL.
2. **Bot xabarlari.** Ikki usul:
   - **Polling** (lokal uchun, standart: `BOT_POLLING=true`) — backend `getUpdates` bilan o'zi oladi,
     webhook kerak emas. Agar avval webhook o'rnatilgan bo'lsa, o'chiring:
     `curl "https://api.telegram.org/bot<bot_token>/deleteWebhook"`.
   - **Webhook** (server uchun) — `BOT_POLLING=false` va `WEBHOOK_SECRET=<tasodifiy satr>`
     (faqat `A-Z a-z 0-9 _ -`) bilan ishga tushiring, keyin:

     ```bash
     curl "https://api.telegram.org/bot<bot_token>/setWebhook" \
       -d "url=https://<sizning-domen>.ngrok-free.dev/api/telegram/webhook" \
       -d "secret_token=<WEBHOOK_SECRET>"
     curl "https://api.telegram.org/bot<bot_token>/getWebhookInfo"   # tekshirish
     ```

     `WEBHOOK_SECRET` berilmasa webhook yopiq bo'ladi (har qanday so'rovga 401).
3. Bepul ngrok'da doimiy domen bor (dashboard → *Domains*). Domen o'zgarsa, 1-qadamni va `WEBAPP_URL` ni yangilang.

## Environment o'zgaruvchilari

| Nomi | Standart | Izoh |
|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `5432` / `barber_db` | |
| `DB_USER` / `DB_PASSWORD` | `postgres` / `root123` | |
| `WEBAPP_URL` | ngrok domeni | Bot tugmalaridagi Mini App havolalari uchun |
| `BOT_POLLING` | `true` | `false` — webhook rejimi |
| `WEBHOOK_SECRET` | bo'sh | Webhook rejimida majburiy |
| `ADMIN_TELEGRAM_ID` | bo'sh | Faqat `demo` profilida |
| `UPLOAD_DIR` | `uploads` | Rasmlar papkasi |
| `GROQ_API_KEY` | bo'sh | Ovozli bron uchun (console.groq.com, bepul). Bo'sh bo'lsa ovozli bron o'chiq |
| `SPRING_PROFILES_ACTIVE` | `demo` (dev.sh'da) | |
| `NGROK_DOMAIN` | bo'sh | Faqat `dev.sh` uchun |

Bot tokeni hozircha `application.yml` da (`app.telegram.bot-token`).

## Oqimni tekshirish (qisqa)

1. Botda menyu tugmasi → telefon → rol → jins → xarita (yaqin sartaroshlar, LIVE belgisi).
2. Sartarosh → bron → to'lov (demo) → "Bronlarim" da QR, yo'nalish, vaqtni o'zgartirish, bekor qilish.
3. Sartarosh paneli → QR skan (check-in) → "Bajarildi" → mijozga baholash xabari.
4. Admin (`ADMIN_TELEGRAM_ID`) → statistika → "Aqlli eslatma (demo)" → mijoz ID → bot taklif yuboradi
   → "✅ Ha, bron qil" → to'lov havolasi.
5. Sartarosh → "📷 Jonli kamera" → QR'ni zaxira telefonda oching → mijoz profilida jonli kadr.
6. Botga ovozli xabar (yoki xaritadagi 🎙): «Ertaga kechki 5 da Akmalga yozib qo'y» → bot tushunganini ko'rsatadi
   va tasdiqlashni so'raydi (`GROQ_API_KEY` kerak).
7. Sartarosh sozlamalarida «💍 To'y paketi» ni yoqadi → mijoz profilida «To'y paketi» → joylar → taklif havolasi
   do'stga → do'st o'rnini tanlab o'zi to'laydi yoki tashkilotchi «Hammasini men to'layman».
8. Admin → «Bayramlar» → bayram qo'shadi. Bayramdan 7 kun oldin soat 09:00 da mijozlarga ogohlantirish,
   sartaroshlarga «Bayram rejimi» taklifi; 3 kun qolganda xaritada banner. Sartarosh statistikasida o'tgan yilgi
   bayram oldi bronlar soni (demo: Akmal Barber, Yangi yil).

package uz.barber.voice;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.BarberService;

/**
 * Texts sent to Groq. Names in the Whisper prompt help it spell barbers the way they are stored.
 */
final class VoicePrompts {

    private static final String SPEECH_WORDS =
            "soch olish, soqol, ertaga, indinga, bugun, kechki, ertalab, tushdan keyin, soat, yozib qo'y, bron";
    private static final List<String> WEEKDAYS =
            List.of("dushanba", "seshanba", "chorshanba", "payshanba", "juma", "shanba", "yakshanba");

    private VoicePrompts() {
    }

    static String speechHint(Map<BarberProfile, List<BarberService>> candidates) {
        String names = candidates.keySet().stream().map(BarberProfile::getDisplayName).collect(Collectors.joining(", "));
        return names + ". " + SPEECH_WORDS;
    }

    static String system(Map<BarberProfile, List<BarberService>> candidates, LocalDate today) {
        return """
                Sen sartaroshxona bron yordamchisisan. Mijozning o'zbekcha gapidan bron ma'lumotini ajrat.
                Bugun: %s, %s. Vaqt zonasi Asia/Tashkent.
                "ertaga" = bugun + 1 kun, "indinga" = bugun + 2 kun, hafta kuni aytilsa — eng yaqin shu kun.
                "ertalab 9" = 09:00, "tushdan keyin 3" = 15:00, "kechki 5" yoki "kechqurun 5" = 17:00.
                Sartaroshlar (id: nom — xizmatlar):
                %s
                Faqat JSON qaytar:
                {"barberId": number|null, "serviceName": string|null, "date": "YYYY-MM-DD"|null, "time": "HH:mm"|null,
                 "confidence": 0..1}
                Sartarosh ro'yxatda bo'lmasa yoki aniq bo'lmasa barberId = null. Hech narsani o'ylab topma.
                """.formatted(today, WEEKDAYS.get(today.getDayOfWeek().getValue() - 1), barberList(candidates));
    }

    private static String barberList(Map<BarberProfile, List<BarberService>> candidates) {
        return candidates.entrySet().stream()
                .map(entry -> "%d: %s — %s".formatted(entry.getKey().getId(), entry.getKey().getDisplayName(),
                        entry.getValue().stream().map(BarberService::getName).collect(Collectors.joining(", "))))
                .collect(Collectors.joining("\n"));
    }
}

package uz.barber.voice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The LLM's reading of a voice request. Untrusted: every field is checked before use.
 *
 * @param date "YYYY-MM-DD"
 * @param time "HH:mm"
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record VoiceIntent(Long barberId, String serviceName, String date, String time, Double confidence) {
}

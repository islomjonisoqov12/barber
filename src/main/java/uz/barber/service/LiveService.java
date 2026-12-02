package uz.barber.service;

import uz.barber.domain.User;
import uz.barber.service.dto.CameraLinkDto;
import uz.barber.service.dto.LiveDto;
import uz.barber.service.dto.LiveFrameRequest;

/**
 * Live view of the waiting area: the camera page sends a tiny pixelated frame every few seconds,
 * and only the latest frame of each barber is kept, in memory.
 */
public interface LiveService {

    /**
     * Link to the camera page that also works outside Telegram (e.g. on a spare phone).
     */
    CameraLinkDto createCameraLink(User user);

    void saveFrame(LiveFrameRequest request);

    LiveDto get(Long barberId);

    boolean isLive(Long barberId);
}

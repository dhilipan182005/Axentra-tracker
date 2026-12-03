package jjcet.attendance.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jjcet.attendance.entity.Session;
import jjcet.attendance.repository.AttendanceUnlockRepository;
import jjcet.attendance.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;

@Service
public class SessionWindowService {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    // Standard institutional defaults per Section 4.2
    public static final LocalTime DEFAULT_FN_START = LocalTime.of(9, 0);
    public static final LocalTime DEFAULT_FN_END = LocalTime.of(12, 30);
    public static final LocalTime DEFAULT_AN_START = LocalTime.of(13, 30);
    public static final LocalTime DEFAULT_AN_END = LocalTime.of(16, 30);
    public static final LocalTime DEFAULT_EV_START = LocalTime.of(17, 0);
    public static final LocalTime DEFAULT_EV_END = LocalTime.of(19, 0);

    private final SystemSettingRepository systemSettingRepository;
    private final AttendanceUnlockRepository attendanceUnlockRepository;

    public SessionWindowService(SystemSettingRepository systemSettingRepository, AttendanceUnlockRepository attendanceUnlockRepository) {
        this.systemSettingRepository = systemSettingRepository;
        this.attendanceUnlockRepository = attendanceUnlockRepository;
    }

    public LocalTime getSessionStart(Session session) {
        String key = "SESSION_" + session.name() + "_START";
        LocalTime def = switch (session) {
            case FN -> DEFAULT_FN_START;
            case AN -> DEFAULT_AN_START;
            case EV -> DEFAULT_EV_START;
        };
        return this.systemSettingRepository.findBySettingKey(key)
                .map(s -> {
                    try { return LocalTime.parse(s.getSettingValue().trim()); } catch (Exception e) { return def; }
                }).orElse(def);
    }

    public LocalTime getSessionEnd(Session session) {
        String key = "SESSION_" + session.name() + "_END";
        LocalTime def = switch (session) {
            case FN -> DEFAULT_FN_END;
            case AN -> DEFAULT_AN_END;
            case EV -> DEFAULT_EV_END;
        };
        return this.systemSettingRepository.findBySettingKey(key)
                .map(s -> {
                    try { return LocalTime.parse(s.getSettingValue().trim()); } catch (Exception e) { return def; }
                }).orElse(def);
    }

    public String getSessionStatus(Session session, LocalTime time, LocalDate date) {
        if (date != null && isSessionUnlockedByAdmin(date, session)) {
            return "OPEN";
        }
        LocalTime start = getSessionStart(session);
        LocalTime end = getSessionEnd(session);
        if (time.isBefore(start)) {
            return "NOT_STARTED";
        } else if (!time.isAfter(end)) {
            return "OPEN";
        } else {
            return "CLOSED";
        }
    }

    public boolean isSessionActive(Session session, LocalTime time, LocalDate date) {
        return "OPEN".equals(getSessionStatus(session, time, date));
    }

    public boolean isSessionUnlockedByAdmin(LocalDate date, Session session) {
        return this.attendanceUnlockRepository.findByDateAndSession(date, session).map(unlock -> {
            if (!unlock.isUnlocked()) return false;
            if (unlock.getExpiryTime() != null && LocalDateTime.now().isAfter(unlock.getExpiryTime())) return false;
            return true;
        }).orElse(false);
    }

    public Session detectActiveSession(LocalTime time, LocalDate date) {
        for (Session s : Session.values()) {
            if (isSessionActive(s, time, date)) {
                return s;
            }
        }
        return null;
    }

    public Map<String, Object> getSessionWindowDetails(Session session, LocalTime time, LocalDate date) {
        LocalTime start = getSessionStart(session);
        LocalTime end = getSessionEnd(session);
        String status = getSessionStatus(session, time, date);
        String sessionName = switch (session) {
            case FN -> "Morning Session";
            case AN -> "Afternoon Session";
            case EV -> "Evening Session";
        };
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("code", session.name());
        map.put("name", sessionName);
        map.put("startTime", start.format(TIME_FORMATTER));
        map.put("endTime", end.format(TIME_FORMATTER));
        map.put("status", status);
        map.put("open", "OPEN".equals(status));
        return map;
    }

    public Map<String, Object> getAllSessionStatus(LocalTime time, LocalDate date) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("currentTime", time.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        Session active = detectActiveSession(time, date);
        result.put("activeSession", active != null ? active.name() : null);
        result.put("session", active != null ? active.name() : "CLOSED");
        result.put("status", active != null ? "ACTIVE" : "CLOSED");

        List<Map<String, Object>> sessionCards = new ArrayList<>();
        Map<String, String> statusMap = new LinkedHashMap<>();
        for (Session s : Session.values()) {
            Map<String, Object> details = getSessionWindowDetails(s, time, date);
            sessionCards.add(details);
            statusMap.put(s.name(), (String) details.get("status"));
        }
        result.put("sessionCards", sessionCards);
        result.put("sessions", statusMap);
        return result;
    }
}

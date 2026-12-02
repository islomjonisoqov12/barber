package uz.barber.security;

import uz.barber.domain.User;
import uz.barber.domain.enumeration.Role;
import uz.barber.web.error.ForbiddenException;

public final class RoleGuard {

    private RoleGuard() {
    }

    public static void requireClient(User user) {
        require(user, Role.CLIENT, "Bu amal faqat mijozlar uchun");
    }

    public static void requireBarber(User user) {
        require(user, Role.BARBER, "Bu amal faqat sartaroshlar uchun");
    }

    public static void requireAdmin(User user) {
        require(user, Role.ADMIN, "Bu amal faqat admin uchun");
    }

    private static void require(User user, Role role, String message) {
        if (user.getRole() != role) {
            throw new ForbiddenException(message);
        }
    }
}

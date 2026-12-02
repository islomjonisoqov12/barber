package uz.barber.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.Gender;
import uz.barber.domain.enumeration.Role;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    private String phone;
    private Boolean phoneVerified;
    private Role role;
    private Gender gender;
    private Boolean smartReminders;
    private Boolean hasBarberProfile;
}

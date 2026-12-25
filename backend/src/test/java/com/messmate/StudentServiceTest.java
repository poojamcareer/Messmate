package com.messmate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoomRepository roomRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService(userRepository, roomRepository, encoder,
                new ActivationService(userRepository, encoder));
    }

    private Room room101() {
        Room room = new Room();
        room.setId(1L);
        room.setRoomNo("101");
        room.setFloor(1);
        room.setCapacity(5);
        return room;
    }

    private StudentDtos.CreateStudentRequest request(String email) {
        return new StudentDtos.CreateStudentRequest("Anitha", email, "", "101");
    }

    @Test
    void anEmailThatIsAlreadyRegisteredIsRefused() {
        when(userRepository.findByEmail("anitha@college.edu")).thenReturn(Optional.of(new User()));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(request("Anitha@College.edu")));

        assertEquals(409, error.getStatusCode().value());
    }

    @Test
    void aBadEmailIsRefused() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(request("not-an-email")));

        assertEquals(400, error.getStatusCode().value());
    }

    @Test
    void aFullRoomIsRefused() {
        when(userRepository.findByEmail("anitha@college.edu")).thenReturn(Optional.empty());
        when(roomRepository.findByRoomNo("101")).thenReturn(Optional.of(room101()));
        when(userRepository.countByRoom_IdAndActiveTrue(1L)).thenReturn(5L);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(request("anitha@college.edu")));

        assertEquals(409, error.getStatusCode().value());
    }

    @Test
    void aRoomWithAFreeBedAcceptsTheStudentAsInvited() {
        when(userRepository.findByEmail("anitha@college.edu")).thenReturn(Optional.empty());
        when(roomRepository.findByRoomNo("101")).thenReturn(Optional.of(room101()));
        when(userRepository.countByRoom_IdAndActiveTrue(1L)).thenReturn(4L);
        when(userRepository.save(any(User.class))).thenAnswer(call -> {
            User saved = call.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        StudentDtos.CreateStudentResponse result = service.create(request("Anitha@College.edu"));

        assertEquals("anitha@college.edu", result.student().email());
        assertEquals("INVITED", result.student().status());
        assertNotNull(result.activationCode());
        assertEquals(8, result.activationCode().length());
    }
}

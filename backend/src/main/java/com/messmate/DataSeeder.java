package com.messmate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// Runs every time the app starts. Each part only adds data when its table is empty,
// so restarting the app never creates duplicates.
// DEMO DATA ONLY: remove the demo users before you deploy the app.
@Component
public class DataSeeder implements CommandLineRunner {

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final MealRepository mealRepository;

    public DataSeeder(RoomRepository roomRepository,
                      UserRepository userRepository,
                      MealRepository mealRepository) {
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.mealRepository = mealRepository;
    }

    @Override
    public void run(String... args) {
        seedRooms();
        seedUsers();
        seedMeals();
    }

    /* ---------- Rooms: 101-105, 201-205, 301-305 ---------- */
    private void seedRooms() {
        if (roomRepository.count() > 0) {
            return;
        }
        for (int floor = 1; floor <= 3; floor++) {
            for (int n = 1; n <= 5; n++) {
                Room room = new Room();
                room.setRoomNo(String.valueOf(floor * 100 + n));
                room.setFloor(floor);
                room.setCapacity(5);
                roomRepository.save(room);
            }
        }
    }

    /* ---------- Users: 1 admin and 68 students spread over the rooms ---------- */
    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }

        // Passwords are stored as BCrypt hashes, never as plain text
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String studentHash = encoder.encode("student123");

        User admin = new User();
        admin.setName("Mess Admin");
        admin.setEmail("admin@messmate.com");
        admin.setPassword(encoder.encode("admin123"));
        admin.setPhone("+91 90000 00000");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        String[] names = {
            "Anitha", "Karthik", "Divya", "Ravi", "Meena", "Arun", "Priya", "Vignesh",
            "Kavya", "Suresh", "Nandhini", "Dinesh", "Harini", "Bala", "Swetha", "Mani",
            "Janani", "Gopi", "Lakshmi", "Naveen", "Sneha", "Prakash", "Deepa", "Vijay",
            "Pavithra"
        };

        // Students living in each room, in room order (101..105, 201..205, 301..305)
        int[] counts = {5, 5, 4, 5, 3, 5, 5, 5, 4, 5, 5, 3, 5, 5, 4};

        List<Room> rooms = roomRepository.findAll().stream()
                .sorted(Comparator.comparing(Room::getRoomNo))
                .toList();

        int index = 0;
        for (int r = 0; r < rooms.size() && r < counts.length; r++) {
            for (int i = 0; i < counts[r]; i++) {
                String name = names[index % names.length];

                User student = new User();
                student.setName(name);
                // The very first student is the demo account used on the login page
                student.setEmail(index == 0
                        ? "student@college.edu"
                        : name.toLowerCase() + (index + 1) + "@college.edu");
                student.setPassword(studentHash);
                student.setPhone("+91 98765 " + String.format("%05d", index + 1));
                student.setRole(Role.STUDENT);
                student.setRoom(rooms.get(r));
                userRepository.save(student);

                index++;
            }
        }
    }

    /* ---------- Meals: the next 7 days, using the weekly menu ---------- */
    private static final Map<DayOfWeek, String[]> WEEK = Map.of(
        DayOfWeek.MONDAY, new String[]{"Pongal, Vada, Chutney", "Rice, Sambar, Beans poriyal, Curd", "Chapati, Veg kurma"},
        DayOfWeek.TUESDAY, new String[]{"Idli, Sambar, Chutney", "Lemon rice, Potato fry, Curd", "Dosa, Tomato chutney"},
        DayOfWeek.WEDNESDAY, new String[]{"Poori, Aloo masala", "Rice, Dal, Cabbage poriyal, Rasam", "Chapati, Paneer curry"},
        DayOfWeek.THURSDAY, new String[]{"Upma, Coconut chutney", "Veg biryani, Raita", "Parotta, Salna"},
        DayOfWeek.FRIDAY, new String[]{"Idli, Vada, Sambar", "Rice, Mixed veg curry, Rasam, Papad", "Fried rice, Gobi manchurian"},
        DayOfWeek.SATURDAY, new String[]{"Dosa, Chutney, Podi", "Tomato rice, Boiled egg, Curd", "Chapati, Dal tadka"},
        DayOfWeek.SUNDAY, new String[]{"Pongal, Vada", "Rice, Sambar, Poriyal, Payasam", "Chapati, Chana masala"}
    );

    private void seedMeals() {
        if (mealRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();

        for (int d = 0; d < 7; d++) {
            LocalDate date = today.plusDays(d);
            String[] items = WEEK.get(date.getDayOfWeek());

            for (MealType type : MealType.values()) {
                Meal meal = new Meal();
                meal.setMealDate(date);
                meal.setMealType(type);
                meal.setItems(items[type.ordinal()]);
                // Sunday lunch is the special meal
                meal.setSpecial(date.getDayOfWeek() == DayOfWeek.SUNDAY && type == MealType.LUNCH);
                mealRepository.save(meal);
            }
        }
    }
}
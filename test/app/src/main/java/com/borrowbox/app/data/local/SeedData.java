package com.borrowbox.app.data.local;

import com.borrowbox.app.model.ChatMessage;
import com.borrowbox.app.model.Dispute;
import com.borrowbox.app.model.PriceUnit;
import com.borrowbox.app.model.Product;
import com.borrowbox.app.model.Rental;
import com.borrowbox.app.model.RentalStatus;
import com.borrowbox.app.model.Student;
import com.borrowbox.app.model.User;
import com.borrowbox.app.util.SecurityUtils;
import java.util.ArrayList;
import java.util.List;

public final class SeedData {

    private SeedData() {
    }

    public static List<Student> getInitialStudents() {
        List<Student> list = new ArrayList<>();
        String salt = SecurityUtils.generateSalt();
        String studentPassHash = SecurityUtils.hashPassword("123456", salt);
        String adminPassHash = SecurityUtils.hashPassword("admin123", salt);
        long now = System.currentTimeMillis();

        // 1. Tanjeem (Default active borrower persona - Module 1 lead)
        list.add(new Student(1, "Muhammad Tanjeem", "tanjeem@diu.edu.bd",
                studentPassHash, salt, now - 30L * 86400000L,
                "Daffodil International University", "CSE",
                "252-15-817", 92, 4.9, 18, 14, true,
                false, "Active", 0, 0,
                User.ROLE_STUDENT, "01711-817001", true));

        // 2. Sabbir (Owner persona - Module 2 lead)
        list.add(new Student(2, "Md. Sabbir Hossain Shamim", "sabbir@diu.edu.bd",
                studentPassHash, salt, now - 28L * 86400000L,
                "Daffodil International University", "CSE",
                "252-15-825", 85, 4.7, 12, 10, true,
                false, "Active", 0, 0,
                User.ROLE_STUDENT, "01711-825002", true));

        // 3. Himel (Module 3 lead)
        list.add(new Student(3, "Chandan Acharjee Himel", "himel@diu.edu.bd",
                studentPassHash, salt, now - 25L * 86400000L,
                "Daffodil International University", "CSE",
                "252-15-891", 96, 5.0, 24, 20, true,
                false, "Active", 0, 0,
                User.ROLE_STUDENT, "01711-891003", true));

        // 4. Tasnim (Module 4 lead)
        list.add(new Student(4, "Mst Tasnim Binty Ekram", "tasnim@diu.edu.bd",
                studentPassHash, salt, now - 20L * 86400000L,
                "Daffodil International University", "CSE",
                "252-15-074", 88, 4.8, 15, 12, true,
                false, "Active", 0, 0,
                User.ROLE_STUDENT, "01711-074004", true));

        // 5. Rafi (Module 5 lead)
        list.add(new Student(5, "Md. Rafiul Islam Rafi", "rafi@diu.edu.bd",
                studentPassHash, salt, now - 15L * 86400000L,
                "Daffodil International University", "CSE",
                "252-15-105", 78, 4.4, 9, 7, true,
                false, "Active", 1, 0,
                User.ROLE_STUDENT, "01711-105005", true));

        // 6. Admin Account (DIU CSE Proctorial / Lab Admin)
        list.add(new Student(99, "DIU Campus Administrator", "admin@diu.edu.bd",
                adminPassHash, salt, now - 60L * 86400000L,
                "Daffodil International University", "CSE Administration",
                "ADMIN-01", 100, 5.0, 0, 0, true,
                false, "Active", 0, 0,
                User.ROLE_ADMIN, "01711-999999", true));

        return list;
    }

    public static List<Product> getInitialProducts() {
        List<Product> list = new ArrayList<>();
        // Near Daffodil Smart City (DSC), Birulia, Savar (approx 23.8759, 90.3198)
        list.add(new Product(1, 2, "Laptop Charger (Type-C 65W Fast Charger)", "Electronics",
                "Original 65W GaN fast charger suitable for HP, Dell, and MacBook Air. High quality, tested and ready for lab sessions.",
                20, PriceUnit.HOUR, "Excellent", true, 23.8768, 90.3204,
                "Engineering Building AB-4, Lab 402", ""));

        list.add(new Product(2, 2, "Casio fx-991EX ClassWiz Scientific Calculator", "Study",
                "Permitted in all engineering and lab midterm/final exams. High-resolution LCD, dual powered solar and battery.",
                15, PriceUnit.HOUR, "Excellent", true, 23.8759, 90.3198,
                "DIU Central Library, 2nd Floor Study Zone", ""));

        list.add(new Product(3, 3, "Baseus 20,000mAh 65W PD Fast Power Bank", "Electronics",
                "Dual USB-A and Type-C PD 65W laptop fast charging. Fully charged, charges laptops and phones multiple times.",
                25, PriceUnit.HOUR, "Good", true, 23.8753, 90.3210,
                "Roaders Cafe & Food Court Area", ""));

        list.add(new Product(4, 4, "Canon EOS 200D II DSLR + 50mm f/1.8 Lens", "Camera",
                "Crystal clear portrait lens, 4K video, dual batteries and 64GB high speed SD card. Perfect for club events and convocation.",
                120, PriceUnit.DAY, "Excellent", true, 23.8770, 90.3195,
                "Knowledge Tower, Media & Journalism Lab", ""));

        list.add(new Product(5, 5, "4K Braided HDMI Cable + Type-C Display Adapter", "Accessories",
                "2-meter gold-plated nylon braided cable with Type-C to HDMI converter. Essential for presentation slides in lab smartboards.",
                10, PriceUnit.HOUR, "Good", true, 23.8762, 90.3189,
                "Faculty of Science & IT (FSIT), Room 603", ""));

        list.add(new Product(6, 2, "Logitech M331 Silent Ergonomic Wireless Mouse", "Accessories",
                "90% noise reduction silent click, precision optical tracking with fresh AA battery and 2.4GHz USB nano receiver.",
                10, PriceUnit.HOUR, "Good", true, 23.8767, 90.3202,
                "Engineering Building AB-4, 3rd Floor", ""));

        list.add(new Product(7, 3, "Wacom One Digital Graphics Drawing Tablet", "Study",
                "Pressure-sensitive stylus pen, replacement nibs and USB cord included. Ideal for UI/UX wireframing, digital art, and mathematics.",
                35, PriceUnit.HOUR, "Excellent", true, 23.8769, 90.3205,
                "Software Engineering Innovation Lab, AB-4", ""));

        list.add(new Product(8, 4, "White CSE / EEE Lab Apron & Safety Coat (Size L)", "Study",
                "Neatly washed, ironed cotton laboratory coat with university student ID pocket. Ready for physics/chemistry/hardware lab tests.",
                15, PriceUnit.DAY, "Fair", true, 23.8785, 90.3175,
                "Younus Khan Scholars' Garden (YKSG-1)", ""));

        list.add(new Product(9, 5, "Windproof Dual-Layer Large University Umbrella", "Accessories",
                "Fiberglass rib reinforced wind-resistant umbrella. Essential for traversing the open campus walkway during sudden rain.",
                10, PriceUnit.DAY, "Good", true, 23.8756, 90.3193,
                "Kathal Tola Open Student Lounge", ""));

        list.add(new Product(10, 2, "UGREEN 7-in-1 USB-C Multiport Hub & Card Reader", "Electronics",
                "Aluminum body hub with 4K HDMI, 3x USB 3.0 (5Gbps), SD/TF card slots and 100W Power Delivery pass-through.",
                20, PriceUnit.HOUR, "Excellent", true, 23.8760, 90.3197,
                "DIU Central Library, Discussion Room 3", ""));

        list.add(new Product(11, 3, "Logitech R400 Wireless Presentation Clicker & Laser", "Accessories",
                "Bright red laser pointer with intuitive slideshow controls up to 15m range. Batteries included for project defense.",
                15, PriceUnit.HOUR, "Excellent", true, 23.8772, 90.3194,
                "Central Auditorium / Knowledge Tower", ""));

        list.add(new Product(12, 4, "Sony WH-1000XM4 Noise-Cancelling Headphones", "Electronics",
                "Industry-leading active noise cancellation with 30-hour battery life. Perfect for deep concentration in noisy study areas.",
                30, PriceUnit.HOUR, "Good", true, 23.8758, 90.3199,
                "Central Library Silent Reading Zone", ""));

        return list;
    }

    public static List<Rental> getInitialRentals() {
        List<Rental> list = new ArrayList<>();
        long now = System.currentTimeMillis();

        // 1. Active Rental: Laptop Charger borrowed by Tanjeem (id 1) from Sabbir (id 2)
        Rental r1 = new Rental(
                1, 1, 1, 2, 2, PriceUnit.HOUR, 40, 200,
                RentalStatus.ACTIVE, "BB-892F", now - 30 * 60 * 1000L);
        r1.setStartAt(now - 30 * 60 * 1000L);
        r1.setEndAt(now + 90 * 60 * 1000L); // 1.5h remaining
        list.add(r1);

        // 2. Incoming Request: Scientific Calculator requested by Rafi (id 5) from Tanjeem (id 1)
        Rental r2 = new Rental(
                2, 2, 5, 1, 3, PriceUnit.HOUR, 45, 150,
                RentalStatus.REQUESTED, "BB-103A", now - 10 * 60 * 1000L);
        list.add(r2);

        // 3. Completed Rental in History
        Rental r3 = new Rental(
                3, 4, 3, 1, 1, PriceUnit.DAY, 100, 500,
                RentalStatus.RETURNED, "BB-442C", now - 86400000L);
        r3.setStartAt(now - 86400000L);
        r3.setEndAt(now - 86400000L + 3600000L * 4);
        list.add(r3);

        return list;
    }

    public static List<ChatMessage> getInitialChatMessages() {
        List<ChatMessage> list = new ArrayList<>();
        long now = System.currentTimeMillis();

        // 1. Thread: Tanjeem (id 1) & Sabbir (id 2) on Product 1 (Laptop Charger)
        list.add(new ChatMessage(
                1, 1, 2, 1,
                "আসসালামু আলাইকুম তানজীম ভাই! ল্যাপটপ চার্জারটি প্রয়োজন হলে জানাতে পারেন।",
                now - (35 * 60 * 1000L), false, "SEEN", false));

        list.add(new ChatMessage(
                2, 1, 1, 2,
                "ভাইয়া, চার্জারটি কি টাইপ-সি ম্যাকবুক এয়ার সাপোর্ট করে?",
                now - (20 * 60 * 1000L), true, "SEEN", false));

        list.add(new ChatMessage(
                3, 1, 2, 1,
                "হ্যাঁ সম্পূর্ণ সাপোর্ট করে, ৬৫ ওয়াট ফাস্ট চার্জিং টেস্ট করা। সেন্ট্রাল লাইব্রেরির সামনে এসে নিতে পারবেন।",
                now - (12 * 60 * 1000L), false, "SEEN", false));

        // 2. Thread: Tanjeem (id 1) & Tasnim (id 4) on Product 4 (DSLR Camera)
        list.add(new ChatMessage(
                4, 4, 4, 1,
                "আসসালামু আলাইকুম! Canon DSLR ক্যামেরাটি আজ ক্লাব ইভেন্টের জন্য রেডি আছে।",
                now - (60 * 60 * 1000L), false, "SEEN", false));

        list.add(new ChatMessage(
                5, 4, 1, 4,
                "আপু, সাথে কি মেমরি কার্ড ও চার্জার দেওয়া হবে?",
                now - (40 * 60 * 1000L), true, "SEEN", false));

        list.add(new ChatMessage(
                6, 4, 4, 1,
                "হ্যাঁ, ৬৪ জিবি হাই-স্পিড মেমরি কার্ড, চার্জার এবং ব্যাগ একসাথে পেয়ে যাবেন।",
                now - (25 * 60 * 1000L), false, "SEEN", false));

        return list;
    }

    public static List<Dispute> getInitialDisputes() {
        List<Dispute> list = new ArrayList<>();
        long now = System.currentTimeMillis();

        // 1. Open Dispute (Under Review)
        list.add(new Dispute(
                1, 3, 1, "Muhammad Tanjeem",
                3, "Chandan Acharjee Himel",
                4, "Canon EOS DSLR Camera + 50mm Lens",
                Dispute.TYPE_DAMAGED,
                "Minor scratch on lens front element cap discovered during equipment return. Requesting 100 BDT repair deposit deduction.",
                "evidence_lens_scratch.jpg",
                500.0,
                Dispute.STATUS_UNDER_REVIEW,
                "",
                100,
                now - (24 * 60 * 60 * 1000L),
                0L));

        // 2. Resolved Dispute
        list.add(new Dispute(
                2, 1, 2, "Md. Sabbir Hossain Shamim",
                1, "Muhammad Tanjeem",
                1, "Laptop Charger (Type-C 65W)",
                Dispute.TYPE_LATE_RETURN,
                "Returned 25 minutes past scheduled slot due to DIU CSE lab exam extension. Late fee dispute submitted for review.",
                "",
                200.0,
                Dispute.STATUS_RESOLVED,
                "Late fee waived under valid academic emergency clause. Full deposit of 200 BDT released to borrower.",
                100,
                now - (48 * 60 * 60 * 1000L),
                now - (12 * 60 * 60 * 1000L)));

        return list;
    }
}

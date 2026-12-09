package com.bookworm.config;

import com.bookworm.entity.*;
import com.bookworm.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            BookRepository bookRepository,
            UserRepository userRepository,
            AddressRepository addressRepository,
            CouponRepository couponRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.couponRepository = couponRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        // Seed Categories
        Category fiction = categoryRepository.save(new Category("Fiction", "Novels, stories, and literary masterpieces"));
        Category nonFiction = categoryRepository.save(new Category("Non-Fiction", "Biographies, history, philosophy, and real-world insights"));
        Category tech = categoryRepository.save(new Category("Science & Tech", "Programming, AI, Physics, and modern engineering"));
        Category selfHelp = categoryRepository.save(new Category("Self-Help & Business", "Productivity, finance, leadership, and personal growth"));

        // Seed Brands / Publishers
        Brand penguin = brandRepository.save(new Brand("Penguin Random House", "Leading international trade book publisher"));
        Brand harper = brandRepository.save(new Brand("HarperCollins", "Global broad-based publisher across genres"));
        Brand oreilly = brandRepository.save(new Brand("O'Reilly Media", "Premier publisher for technology and software engineering"));
        Brand simon = brandRepository.save(new Brand("Simon & Schuster", "Renowned publisher of fiction and non-fiction bestsellers"));

        // Seed Books
        createBook("The Great Gatsby", "F. Scott Fitzgerald", "American novelist and short story writer.",
                "A portrait of the Jazz Age following Jay Gatsby's quixotic passion for Daisy Buchanan.",
                399.0, BookFormat.PAPERBACK, "English", 50, "2-3 Days",
                "https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&q=80&w=400",
                4.6, 28, 120, LocalDate.of(1925, 4, 10), fiction, penguin);

        createBook("Clean Code: A Handbook of Agile Software Craftsmanship", "Robert C. Martin", "Software engineer and agile manifesto co-author.",
                "Even bad code can function. But if code isn't clean, it can bring a development organization to its knees.",
                899.0, BookFormat.HARDCOVER, "English", 35, "1-2 Days",
                "https://images.unsplash.com/photo-1532012197267-da84d127e765?auto=format&fit=crop&q=80&w=400",
                4.8, 45, 230, LocalDate.of(2008, 8, 1), tech, oreilly);

        createBook("Atomic Habits", "James Clear", "Specialist on habits and continuous improvement.",
                "An easy and proven way to build good habits and break bad ones with tiny changes that deliver remarkable results.",
                499.0, BookFormat.PAPERBACK, "English", 100, "2-4 Days",
                "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&q=80&w=400",
                4.9, 92, 540, LocalDate.of(2018, 10, 16), selfHelp, penguin);

        createBook("Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "Historian, philosopher, and bestselling author.",
                "Explores how biology and history have defined us and enhanced our understanding of what it means to be human.",
                599.0, BookFormat.EBOOK, "English", 80, "Instant Delivery",
                "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?auto=format&fit=crop&q=80&w=400",
                4.7, 64, 310, LocalDate.of(2014, 9, 4), nonFiction, harper);

        createBook("Designing Data-Intensive Applications", "Martin Kleppmann", "Researcher in distributed systems and security.",
                "The definitive guide to the architecture of data-intensive, highly scalable, and reliable distributed systems.",
                1299.0, BookFormat.HARDCOVER, "English", 25, "1-2 Days",
                "https://images.unsplash.com/photo-1516979187457-637abb4f9353?auto=format&fit=crop&q=80&w=400",
                4.9, 38, 180, LocalDate.of(2017, 3, 16), tech, oreilly);

        createBook("To Kill a Mockingbird", "Harper Lee", "American author widely celebrated for her Pulitzer Prize-winning novel.",
                "A gripping, heart-wrenching, and wholly remarkable tale of coming-of-age in a South poisoned by virulent prejudice.",
                349.0, BookFormat.PAPERBACK, "English", 60, "2-3 Days",
                "https://images.unsplash.com/photo-1497633762265-9d179a990aa6?auto=format&fit=crop&q=80&w=400",
                4.8, 51, 210, LocalDate.of(1960, 7, 11), fiction, harper);

        // Seed Demo User
        User demoUser = new User("Demo User", "demo@bookworm.com", passwordEncoder.encode("Demo@1234"), Role.REGISTERED);
        demoUser.setGiftPoints(250);
        demoUser = userRepository.save(demoUser);

        // Seed Demo Address
        Address demoAddress = new Address(demoUser, "Demo User", "+91 9876543210", "42 MG Road, Indiranagar", "Bengaluru", "Karnataka", "560038", "India", true);
        addressRepository.save(demoAddress);

        // Seed Coupons
        couponRepository.save(new Coupon("WELCOME10", 10.0, LocalDateTime.now().plusMonths(6)));
        couponRepository.save(new Coupon("FESTIVE20", 20.0, LocalDateTime.now().plusMonths(3)));
        couponRepository.save(new Coupon("BOOKWORM50", 50.0, LocalDateTime.now().plusMonths(1)));
    }

    private void createBook(
            String title, String author, String authorBio, String description,
            Double price, BookFormat format, String language, Integer stock, String deliveryEstimate,
            String coverImageUrl, Double avgRating, Integer reviewsCount, Integer sellsCount,
            LocalDate pubDate, Category category, Brand brand
    ) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setAuthorBio(authorBio);
        book.setDescription(description);
        book.setPrice(price);
        book.setFormat(format);
        book.setLanguage(language);
        book.setStock(stock);
        book.setDeliveryEstimate(deliveryEstimate);
        book.setCoverImageUrl(coverImageUrl);
        book.setAvgRating(avgRating);
        book.setReviewsCount(reviewsCount);
        book.setSellsCount(sellsCount);
        book.setPublicationDate(pubDate);
        book.setCategory(category);
        book.setBrand(brand);
        bookRepository.save(book);
    }
}

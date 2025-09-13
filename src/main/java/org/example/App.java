package org.example;

import org.example.dao.*;
import org.example.entity.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;

public class App {
    private final SessionFactory sessionFactory;

    private final ActorDAO actorDAO;
    private final AddressDAO addressDAO;
    private final CategoryDAO categoryDAO;
    private final CityDAO cityDAO;
    private final CountryDAO countryDAO;
    private final CustomerDAO customerDAO;
    private final FilmDAO filmDAO;
    private final FilmTextDAO filmTextDAO;
    private final InventoryDAO inventoryDAO;
    private final LanguageDAO languageDAO;
    private final PaymentDAO paymentDAO;
    private final RentalDAO rentalDAO;
    private final StaffDAO staffDAO;
    private final StoreDAO storeDAO;

    public App() {
        Properties properties = new Properties();
        properties.put(Environment.DIALECT, "org.hibernate.dialect.MySQL8Dialect");
        properties.put(Environment.DRIVER, "com.p6spy.engine.spy.P6SpyDriver");
        properties.put(Environment.URL, "jdbc:p6spy:mysql://localhost:3306/movie");
        properties.put(Environment.USER, "root");
        properties.put(Environment.PASS, "root");
        properties.put(Environment.CURRENT_SESSION_CONTEXT_CLASS, "thread");
        properties.put(Environment.HBM2DDL_AUTO, "validate");

        sessionFactory = new Configuration()
                .addAnnotatedClass(Actor.class)
                .addAnnotatedClass(Address.class)
                .addAnnotatedClass(Category.class)
                .addAnnotatedClass(City.class)
                .addAnnotatedClass(Country.class)
                .addAnnotatedClass(Customer.class)
                .addAnnotatedClass(Film.class)
                .addAnnotatedClass(FilmText.class)
                .addAnnotatedClass(Inventory.class)
                .addAnnotatedClass(Language.class)
                .addAnnotatedClass(Payment.class)
                .addAnnotatedClass(Rental.class)
                .addAnnotatedClass(Staff.class)
                .addAnnotatedClass(Store.class)
                .addProperties(properties)
                .buildSessionFactory();

        actorDAO = new ActorDAO(sessionFactory);
        addressDAO = new AddressDAO(sessionFactory);
        categoryDAO = new CategoryDAO(sessionFactory);
        cityDAO = new CityDAO(sessionFactory);
        countryDAO = new CountryDAO(sessionFactory);
        customerDAO = new CustomerDAO(sessionFactory);
        filmDAO = new FilmDAO(sessionFactory);
        filmTextDAO = new FilmTextDAO(sessionFactory);
        inventoryDAO = new InventoryDAO(sessionFactory);
        languageDAO = new LanguageDAO(sessionFactory);
        paymentDAO = new PaymentDAO(sessionFactory);
        rentalDAO = new RentalDAO(sessionFactory);
        staffDAO = new StaffDAO(sessionFactory);
        storeDAO = new StoreDAO(sessionFactory);
    }

    public static void main(String[] args ) {
        App app = new App();
        Customer customer = app.createCustomer();
        app.returnRental();
        app.rentAvailableInventory(customer);
        app.shootNewMovieAndMakeAvailable();
    }

    public Customer createCustomer() {
        try (Session session = sessionFactory.getCurrentSession()) {
            session.beginTransaction();

            Store store = storeDAO.getAll(0, 1).get(0);
            City city = cityDAO.getByName("Abha");

            Address address = new  Address();
            address.setAddress("Sovetskaya str, 55");
            address.setPhone("1234567890");
            address.setCityId(city);
            address.setDistrict("vfvf");
            addressDAO.save(address);

            Customer customer = new Customer();
            customer.setAddress(address);
            customer.setFirstName("Petya");
            customer.setLastName("Petrov");
            customer.setActive(true);
            customer.setEmail("petrov@mail.ru");
            customer.setStore(store);
            customerDAO.save(customer);

            session.getTransaction().commit();
            return customer;
        }
    }

    public void returnRental() {
        try (Session session = sessionFactory.getCurrentSession()) {
            session.beginTransaction();

            List<Rental> activeRentals = rentalDAO.getActiveRentalsByCustomer();
            if (activeRentals.isEmpty()) {
                session.getTransaction().rollback();
                return;
            }

            Rental rental = activeRentals.get(0);
            rental.setReturnDate(LocalDateTime.now());
            rentalDAO.update(rental);

            session.getTransaction().commit();
        }
    }

    public void rentAvailableInventory(Customer customerId) {
        try (Session session = sessionFactory.getCurrentSession()){
            session.beginTransaction();

            Film film = filmDAO.getFirstAvailableFilmForRent();
            Store store = storeDAO.getAll(0, 1).get(0);

            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setStore(store);
            inventoryDAO.save(inventory);

            Staff staff = store.getManager();

            Rental rental = new Rental();
            rental.setCustomer(customerId);
            rental.setStaff(staff);
            rental.setDate(LocalDateTime.now());
            rental.setInventoryId(inventory);
            rentalDAO.save(rental);

            Payment payment = new Payment();
            payment.setCustomer(customerId);
            payment.setRental(rental);
            payment.setDate(LocalDateTime.now());
            payment.setAmount(BigDecimal.valueOf(22.44));
            payment.setStaff(staff);
            paymentDAO.save(payment);

            session.getTransaction().commit();
        }
    }

    public void shootNewMovieAndMakeAvailable(){
        try (Session session = sessionFactory.getCurrentSession()){
            session.beginTransaction();

            Language language = languageDAO.getAll(0, 10).stream().unordered().findAny().get();
            List<Category> categories = categoryDAO.getAll(0, 5);
            List<Actor> actors = actorDAO.getAll(0, 30);

            Film film = new Film();
            film.setLanguage(language);
            film.setActors(new HashSet<>(actors));
            film.setRating(Rating.R);
            film.setCategories(new HashSet<>(categories));
            film.setSpecialFeatures(Set.of(Feature.TRAILERS, Feature.COMMENTARIES));
            film.setLength((short)30);
            film.setReplacementCost(BigDecimal.TEN);
            film.setRentalRate(BigDecimal.ZERO);
            film.setDescription("new comedy");
            film.setTitle("my new comedy");
            film.setRentalDuration((byte)57);
            film.setOriginalLanguageId(language);
            film.setYear(Year.now());
            filmDAO.save(film);

            FilmText filmText = new FilmText();
            filmText.setFilm(film);
            filmText.setId(film.getId());
            filmText.setDescription("new comedy");
            filmText.setTitle("my new comedy");
            filmTextDAO.save(filmText);

            session.getTransaction().commit();
        }

    }
}

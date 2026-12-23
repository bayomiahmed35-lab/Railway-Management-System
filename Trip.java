package railway;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

// CK_TRIPS_LOCATIONS from the Phase 1 DDL
@Entity
@Table(name = "trips", indexes = {
    @Index(name = "idx_trips_train", columnList = "train_id"),
    @Index(name = "idx_trips_employee", columnList = "employee_id")
})
@Check(constraints = "start_location <> end_location")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trip_id")
    private Long tripId;

    @Column(name = "start_location", nullable = false, length = 100)
    private String startLocation;

    @Column(name = "end_location", nullable = false, length = 100)
    private String endLocation;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    // OPERATES: TRAINS (1) -> TRIPS (N) | NOT NULL | ON DELETE CASCADE
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "train_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Train train;

    // ASSIGNED_TO: EMPLOYEES (1) -> TRIPS (N) | nullable | ON DELETE SET NULL
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Employee employee;

    // HAS: TRIPS (1) -> TICKETS (N)
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ticket> tickets = new ArrayList<>();

    public Trip() {
    }

    public Trip(String startLocation, String endLocation, LocalDate startDate,
                Train train, Employee employee) {
        if (startLocation == null || endLocation == null
                || startLocation.trim().isEmpty() || endLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Start and end locations must not be blank");
        }
        if (startLocation.trim().equalsIgnoreCase(endLocation.trim())) {
            throw new IllegalArgumentException("Start and end location must be different");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("Start date must not be null");
        }
        if (train == null) {
            throw new IllegalArgumentException("Train must not be null");
        }

        this.startLocation = startLocation.trim();
        this.endLocation = endLocation.trim();
        this.startDate = startDate;
        this.train = train;
        this.employee = employee;
    }

    // ---------- Insert method (Data Seeding) ----------
    // employeeId can be null: a trip may stay unassigned (FR4)
    public static Trip insertTrip(EntityManagerFactory emf, String startLocation,
                                  String endLocation, LocalDate startDate,
                                  Long trainId, Long employeeId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Train train = em.find(Train.class, trainId);
            if (train == null) {
                throw new IllegalArgumentException("No train found with id: " + trainId);
            }

            Employee employee = null;
            if (employeeId != null) {
                employee = em.find(Employee.class, employeeId);
                if (employee == null) {
                    throw new IllegalArgumentException("No employee found with id: " + employeeId);
                }
            }

            Trip trip = new Trip(startLocation, endLocation, startDate, train, employee);
            em.persist(trip);
            em.getTransaction().commit();

            System.out.println("Trip inserted successfully: " + trip);
            return trip;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // ---------- Query Helpers (FR6) ----------
    public static List<Trip> findByTrainId(EntityManagerFactory emf, Long trainId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT t FROM Trip t WHERE t.train.id = :trainId ORDER BY t.startDate",
                    Trip.class)
                    .setParameter("trainId", trainId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Trip> findByEmployeeId(EntityManagerFactory emf, Long employeeId) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT t FROM Trip t WHERE t.employee.id = :employeeId ORDER BY t.startDate",
                    Trip.class)
                    .setParameter("employeeId", employeeId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ---------- Getters & Setters ----------
    public Long getTripId() { return tripId; }

    public String getStartLocation() { return startLocation; }
    public void setStartLocation(String startLocation) { this.startLocation = startLocation; }

    public String getEndLocation() { return endLocation; }
    public void setEndLocation(String endLocation) { this.endLocation = endLocation; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public List<Ticket> getTickets() { return tickets; }
    public void setTickets(List<Ticket> tickets) { this.tickets = tickets; }

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
        ticket.setTrip(this);
    }

    public void removeTicket(Ticket ticket) {
        tickets.remove(ticket);
        ticket.setTrip(null);
    }

    @Override
    public String toString() {
        return "Trip #" + tripId + ": " + startLocation + " -> " + endLocation
                + " on " + startDate;
    }
}


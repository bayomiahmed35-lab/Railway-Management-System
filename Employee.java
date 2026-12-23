package railway;

import jakarta.persistence.*; 
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

@Entity
@Table(name = "employees")
public class Employee {

    // ---------- Primary key ----------
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long id;

    // ---------- Composite attribute EMPLOYEE_NAME (stored as two columns) ----------
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    // ---------- Simple attribute ----------
    @Column(name = "employee_department", length = 100)
    private String department;

    // ---------- Multivalued attribute PHONE -> table employee_phones(employee_id, phone) ----------
    // A Set makes (employee_id, phone) the primary key of the phones table.
    @ElementCollection
    @CollectionTable(
            name = "employee_phones",
            joinColumns = @JoinColumn(name = "employee_id")
    )
    @Column(name = "phone", nullable = false, length = 20)
    private Set<String> phones = new HashSet<>();

    // ---------- 1 : N  Employee -> Trips (ASSIGNED_TO) ----------
    // Inverse side: the FK (employee_id) lives in the TRIPS table, owned by Trip.employee.
    // No cascade REMOVE: deleting an employee must NOT delete trips (schema says SET NULL).
    @OneToMany(mappedBy = "employee")
    private List<Trip> trips = new ArrayList<>();

    // ---------- Constructors ----------
    public Employee() { }

    public Employee(String firstName, String lastName, String department) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
    }

    // ---------- Helper methods ----------
    public void addPhone(String phone) { phones.add(phone); }

    public void addTrip(Trip trip) {
        trips.add(trip);
        trip.setEmployee(this);   // keep both sides in sync
    }

    // ---------- Getters & Setters ----------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Set<String> getPhones() { return phones; }
    public void setPhones(Set<String> phones) { this.phones = phones; }

    public List<Trip> getTrips() { return trips; }
    public void setTrips(List<Trip> trips) { this.trips = trips; }
}

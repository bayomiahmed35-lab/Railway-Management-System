package railway;

import jakarta.persistence.*;
import main.railway.Trip;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trains")
public class Train {

    // ---------- Primary key (TRAIN_ID) ----------
    // NOTE: the field must be named "id" because Trip's queries use t.train.id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "train_id")
    private Long id;

    // ---------- Simple attribute (TRAIN_LINE) ----------
    @Column(name = "train_line", nullable = false, length = 50)
    private String trainLine;

    // ---------- 1 : N  Train -> Trips (OPERATES) ----------
    // Inverse side: the FK (train_id) lives in the TRIPS table, owned by Trip.train.
    // cascade ALL + orphanRemoval: deleting a train deletes its trips (schema says CASCADE).
    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Trip> trips = new ArrayList<>();

    // ---------- Constructors ----------
    public Train() { }

    public Train(String trainLine) {
        this.trainLine = trainLine;
    }

    // ---------- Helper methods ----------
    public void addTrip(Trip trip) {
        trips.add(trip);
        trip.setTrain(this);   // keep both sides in sync
    }

    // ---------- Derived attribute (TRIPS_COUNT) ----------
    // Derived = NOT stored as a column. It is calculated from the trips list.
    // There is no field for it, so Hibernate does not create a column.
    public int getTripsCount() {
        return trips.size();
    }

    // ---------- Insert method (Data Seeding) ----------
    // Returns the saved Train so its generated id can be used in Trip.insertTrip(...)
    public static Train insertTrain(EntityManagerFactory emf, String trainLine) {
        EntityManager em = emf.createEntityManager();
        try {
            // start the transaction
            em.getTransaction().begin();

            // create an object from train class
            Train train = new Train(trainLine);

            // save changes
            em.persist(train);

            // committing changes
            em.getTransaction().commit();

            System.out.println("Train inserted successfully: " + trainLine);
            return train;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            // close the connection
            em.close();
        }
    }

    // ---------- Getters & Setters ----------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTrainLine() { return trainLine; }
    public void setTrainLine(String trainLine) { this.trainLine = trainLine; }

    public List<Trip> getTrips() { return trips; }
    public void setTrips(List<Trip> trips) { this.trips = trips; }
}

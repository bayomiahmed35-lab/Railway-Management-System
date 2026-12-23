package main.railway;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trains")
public class Train {

    // ---------- Primary key ----------
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "train_id")
    private Long id;

    // ---------- Simple attribute ----------
    @Column(name = "train_line", nullable = false, length = 50)
    private String trainLine;

    // ---------- One-to-Many Relationship with Trip (OPERATES) ----------
    // Parent / inverse side: the FK (train_id) is in the trips table,
    // and it is managed by the "train" field in Trip.
    // cascade ALL + orphanRemoval: deleting a train deletes its trips.
    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Trip> trips = new ArrayList<>();

    // ---------- Constructors ----------
    public Train() { }

    public Train(String trainLine) {
        this.trainLine = trainLine;
    }

    // ---------- Relationship helper methods (keep both sides in sync) ----------
    public void addTrip(Trip trip) {
        trips.add(trip);
        trip.setTrain(this);
    }

    // orphanRemoval: a trip removed from the list is deleted from the database
    public void removeTrip(Trip trip) {
        trips.remove(trip);
        trip.setTrain(null);
    }

    // ---------- Insert method (Data Seeding) ----------
    public static void insertTrain(EntityManagerFactory emf, String trainLine) {
        EntityManager em = emf.createEntityManager();
        try {
            // start the transaction
            em.getTransaction().begin();

            // create an object from train class
            Train train = new Train();
            train.setTrainLine(trainLine);

            // save changes
            em.persist(train);

            // committing changes
            em.getTransaction().commit();

            System.out.println("Train inserted successfully: " + trainLine);

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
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

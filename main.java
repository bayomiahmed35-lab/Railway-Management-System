package railway;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Main {

    public static void main(String[] args) {
        // Must match <persistence-unit name="..."> in persistence.xml
        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("YOUR_UNIT_NAME");

        try {
            // Data seeding
            Train train1 = Train.insertTrain(emf, "Cairo - Alexandria");
            Train train2 = Train.insertTrain(emf, "Cairo - Aswan");

            // Read back from the database
            EntityManager em = emf.createEntityManager();
            try {
                for (Long id : new Long[]{train1.getId(), train2.getId()}) {
                    Train t = em.find(Train.class, id);
                    System.out.println("ID: " + t.getId()
                            + " | Line: " + t.getTrainLine()
                            + " | Trips: " + t.getTripsCount());
                }
            } finally {
                em.close();
            }
        } finally {
            emf.close();
        }
    }
}

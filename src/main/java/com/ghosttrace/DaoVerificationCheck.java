package com.ghosttrace;

import java.sql.SQLException;
import java.util.List;

public class DaoVerificationCheck {
    public static void main(String[] args) {
        TraceMetricDAO dao = new TraceMetricDAO(
                "jdbc:postgresql://127.0.0.1:5433/ghosttrace",
                "ghost_admin",
                "secret"
        );

        try {
            TraceMetric inFlight = new TraceMetric("tr-909", "checkout-service", 0, 210.0);
            inFlight.setStatus("IN_PROGRESS");
            dao.save(inFlight);
            System.out.println("Started trace ID " + inFlight.getId() + " [" + inFlight.getStatus() + "]");

            boolean completed = dao.completeTrace(inFlight.getId(), 850, 640.5);
            System.out.println("Completed trace: " + completed);

            List<TraceMetric> slow = dao.findSlowTraces(500, 5);
            System.out.println("Slow traces found (>500ms): " + slow.size());

            dao.deleteById(inFlight.getId());
            System.out.println("Cleaned up test trace.");
        } catch (SQLException e) {
            System.err.println("DAO verification failed: " + e.getMessage());
        }
    }
}

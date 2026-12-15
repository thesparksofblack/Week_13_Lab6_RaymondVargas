package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LottoResultRepository {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/lotto_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "class123";

    private static final String INSERT_SQL =
            "INSERT INTO lotto_results (run_number, min_number, max_number, ball_count, generated_numbers) "
            + "VALUES (?, ?, ?, ?, ?)";

    public void saveRun(int runNumber, int min, int max, int ballCount, String generatedNumbers) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL)) {

            pstmt.setInt(1, runNumber);
            pstmt.setInt(2, min);
            pstmt.setInt(3, max);
            pstmt.setInt(4, ballCount);
            pstmt.setString(5, generatedNumbers);
            pstmt.executeUpdate();

        } catch (SQLException ex) {
            System.err.println("Database insert failed on run " + runNumber + ": " + ex.getMessage());
        }
    }
}
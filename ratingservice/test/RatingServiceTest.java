import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RatingServiceTest {
    private final Question q1 = new Question("Q1", "First?", List.of(new Answer("a", 10), new Answer("b", 2)));
    private final Question q2 = new Question("Q2", "Second?", List.of(new Answer("a", 0), new Answer("b", 5)));
    private final User alice = new User("alice", "alice@example.com", UserRole.USER);
    private final User bob = new User("bob", "bob@example.com", UserRole.USER);
    private RatingService service;

    @BeforeEach
    void setUp() {
        service = new RatingService();
    }

    private void take(User user, Question... questions) {
        service.assignSurvey(user, new Survey("S", List.of(questions)));
        service.takeSurvey(user);
    }

    private String questionReport(String questionId) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            service.generateAverageQuestionRating(questionId);
        } finally {
            System.setOut(original);
        }
        return captured.toString();
    }

    @Test
    void ratingIsTheMeanOfTheAnswerWeights() {
        SurveyResponse response = new SurveyResponse("S", Map.of("Q1", 10, "Q2", 5), alice);
        response.generateRating();
        assertEquals(7.5, response.getRating());
    }

    @Test
    void averageCoversEveryResponse() {
        take(alice, q1, q2); // 10 and 5
        take(bob, q1);       // 10
        assertEquals(8.75, service.generateAverageRating());
        assertEquals(8.75, service.getAverageSurveyRating());
    }

    @Test
    void emptyResponseRatesZero() {
        SurveyResponse response = new SurveyResponse("S", Map.of(), alice);
        response.generateRating();
        assertEquals(0.0, response.getRating());
    }

    @Test
    void averageWithoutResponsesIsZero() {
        assertEquals(0.0, service.generateAverageRating());
    }

    @Test
    void userWithoutASurveyIsSkipped() {
        service.takeSurvey(alice);
        assertEquals(0.0, service.generateAverageRating());
    }

    @Test
    void questionsWithOneOrNoOptionsDoNotBreakASurvey() {
        take(alice, q1, new Question("Q3", "Only one?", List.of(new Answer("a", 4))),
                new Question("Q4", "None?", List.of()));
        assertEquals(7.0, service.generateAverageRating());
    }

    @Test
    void questionAverageIgnoresResponsesWithoutThatQuestion() {
        take(alice, q1, q2);
        take(bob, q1);
        assertTrue(questionReport("Q2").contains("is : 5.0"));
    }

    @Test
    void unknownQuestionIsReported() {
        assertTrue(questionReport("Q1").contains("No answers recorded for question Q1"));
        take(alice, q1);
        String report = questionReport("nope");
        assertTrue(report.contains("No answers recorded for question nope"), report);
        assertFalse(report.contains("NaN"), report);
    }
}

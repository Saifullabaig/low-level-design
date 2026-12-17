import java.io.BufferedReader;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates the rating workflow: registers users and surveys, assigns one survey per user,
 * records each user's {@link SurveyResponse}, and computes overall and per-question average
 * ratings.
 *
 * <p>Plain domain model: no design pattern beyond composition. A rating is the mean of the
 * weights of the {@link Answer}s a user chose.
 *
 * <p>Thread-safety: assignments and responses are kept in {@link ConcurrentHashMap}s; the
 * user and survey lists are plain {@link ArrayList}s and are not safe for concurrent writes.
 */
public class RatingService {
    private List<User> users;
    private List<Survey> surveys;
    private Map<User, Survey> assignedSurveys;
    private Map<User, SurveyResponse> surveyResponses;
    private double averageSurveyRating;

    public RatingService(){
        this.users = new ArrayList<>();
        this.surveys = new ArrayList<>();
        this.assignedSurveys = new ConcurrentHashMap<>();
        this.surveyResponses = new ConcurrentHashMap<>();
        this.averageSurveyRating = 0.0;
    }

    public void addUser(User user){
        users.add(user);
    }
    public void addSurvey(Survey survey){
        surveys.add(survey);
    }
    /**
     * Assigns {@code survey} to {@code user}, replacing any previous assignment.
     *
     * @param user the participant
     * @param survey the survey they should take
     */
    public void assignSurvey(User user, Survey survey){
        assignedSurveys.put(user, survey);
    }
    public List<Survey> getSurveys(){
        return surveys;
    }
    public List<User> getUsers(){
        return users;
    }
    public Map<User, Survey> getAssignedSurveys(){
        return assignedSurveys;
    }
    /**
     * Runs the user through their assigned survey, records the response and computes its
     * rating. Prints a message and returns if no survey is assigned.
     *
     * <p>NOTE: answers are simulated, not read from input: the first question always gets
     * its first option and every later question gets its second option. Questions with fewer
     * than two options throw {@link IndexOutOfBoundsException}.
     *
     * @param user the participant taking the survey
     */
    public void takeSurvey(User user){
        if(!assignedSurveys.containsKey(user)){
            System.out.println("No survey assigned to this user");
            return;
        }
        Survey survey = assignedSurveys.get(user);
        Map<String, Integer> answersMap = new HashMap<>();
        List<Question> questions = survey.getQuestions();
        int cnt = 0;
        for(Question q: questions){
            System.out.println("Question: "+q.getDescription());
            List<Answer> answers = q.getAnswers();
            for(Answer a: answers){
                System.out.println(a.getOption());
            }
            System.out.println("Please enter a option from above:");
//            Scanner sc = new Scanner(BufferedReader(new ));
            // Simulated choice (see method Javadoc): option 0 for the first question, option 1 after.
            int ans = 0;
            if(cnt == 0) {
                ans = answers.get(0).getWeight();
                cnt++;
            }else{
                ans = answers.get(1).getWeight();
            }
            answersMap.put(q.getQuestionId(), ans);
        }
        SurveyResponse sr = new SurveyResponse(survey.getSurveyId(), answersMap, user);
        sr.generateRating();
        surveyResponses.put(user, sr);
    }
    /**
     * Computes and caches the mean rating across all recorded responses.
     *
     * <p>NOTE: returns {@code NaN} if no responses have been recorded.
     *
     * @return the average rating
     */
    public double generateAverageRating(){
        double sum = 0.0;
        for(Map.Entry<User, SurveyResponse> entry: surveyResponses.entrySet()){
            SurveyResponse sr = entry.getValue();
            sum += sr.getRating();
        }
        return this.averageSurveyRating = (double) sum / surveyResponses.size();
    }
    public double getAverageSurveyRating(){
        return averageSurveyRating;
    }

    /**
     * Prints each response's answer weight for one question and the average across responses.
     *
     * <p>NOTE: throws {@link NullPointerException} if any response lacks that question (for
     * example an unknown ID), and prints {@code NaN} if there are no responses.
     *
     * @param question_id the question to average
     */
    public void generateAverageQuestionRating(String question_id){
        int answerSum = 0;
        for(Map.Entry<User, SurveyResponse> entry: surveyResponses.entrySet()){
            SurveyResponse sr = entry.getValue();
            Map<String, Integer> answersMap = sr.getAnswersMap();
            int rate = answersMap.get(question_id);
            System.out.println("Rating: "+rate);
            answerSum+=rate;
        }
        double rating = (double) answerSum/surveyResponses.size();
        System.out.println("Average rating for question "+question_id + " is : "+rating);
    }
}

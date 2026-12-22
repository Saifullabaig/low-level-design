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
     * its first option and every later question gets its second option, or its only option
     * if there is just one. Questions without options are skipped.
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
            if(answers.isEmpty()){
                System.out.println("Skipped: this question has no options");
                continue;
            }
            for(Answer a: answers){
                System.out.println(a.getOption());
            }
            System.out.println("Please enter a option from above:");
            // Simulated choice (see method Javadoc): option 0 for the first question, option 1 after.
            int ans = 0;
            if(cnt == 0) {
                ans = answers.get(0).getWeight();
                cnt++;
            }else{
                ans = answers.get(Math.min(1, answers.size() - 1)).getWeight();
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
     * @return the average rating, or 0 if no responses have been recorded
     */
    public double generateAverageRating(){
        if(surveyResponses.isEmpty()){
            return this.averageSurveyRating = 0.0;
        }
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
     * Prints each response's answer weight for one question and the average across the
     * responses that answered it. Prints a message if none did.
     *
     * @param question_id the question to average
     */
    public void generateAverageQuestionRating(String question_id){
        int answerSum = 0;
        int answerCount = 0;
        for(Map.Entry<User, SurveyResponse> entry: surveyResponses.entrySet()){
            SurveyResponse sr = entry.getValue();
            Map<String, Integer> answersMap = sr.getAnswersMap();
            Integer rate = answersMap.get(question_id);
            if(rate == null){
                continue;
            }
            System.out.println("Rating: "+rate);
            answerSum+=rate;
            answerCount++;
        }
        if(answerCount == 0){
            System.out.println("No answers recorded for question "+question_id);
            return;
        }
        double rating = (double) answerSum/answerCount;
        System.out.println("Average rating for question "+question_id + " is : "+rating);
    }
}

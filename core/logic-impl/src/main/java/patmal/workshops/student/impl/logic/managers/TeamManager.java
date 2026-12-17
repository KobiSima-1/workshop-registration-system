package patmal.workshops.student.impl.logic.managers;

import patmal.workshops.student.impl.logic.repository.RepositoryManager;

import java.util.List;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import patmal.workshops.api.model.Workshop;
import patmal.workshops.api.model.Team;
import patmal.workshops.api.model.Instructor;
import patmal.workshops.api.model.Student;
import patmal.workshops.student.impl.logic.validation.ValidationUtils;
import patmal.workshops.student.impl.model.StudentImpl;
import patmal.workshops.student.impl.model.TeamImpl;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@Component 
public class TeamManager {
    private final RepositoryManager repositoryManager;

    private static final Logger LOG = LogManager.getLogger(TeamManager.class);

    private final InstructorManager instructorManager;


    private final int maxTeamSize;
    private final int minTeamSize;
    private final int maxStudentsPerInstructor;

    @Autowired 
    public TeamManager(RepositoryManager repositoryManager, 
                       @Value("${team.max-students}") int maxTeamSize,
                       @Value("${team.min-students}") int minTeamSize,
                       @Value("${instructor.max-students}") int maxStudentsPerInstructor,
                       InstructorManager instructorManager) {
        this.repositoryManager = repositoryManager;
        this.maxTeamSize = maxTeamSize;
        this.minTeamSize = minTeamSize;
        this.maxStudentsPerInstructor = maxStudentsPerInstructor;
        this.instructorManager = instructorManager;

        if (minTeamSize <= 0) {
            throw new IllegalArgumentException("Minimum team size must be at least 1");
        }
        if (maxTeamSize < minTeamSize) {
            throw new IllegalArgumentException("Maximum team size cannot be less than minimum team size");
        }
        if (maxStudentsPerInstructor <= 0) {
            throw new IllegalArgumentException("Maximum students per instructor must be at least 1");
        }
    }

    // Team repository methods
    public Team getTeam(Integer id) {
        return repositoryManager.getTeam(id);
    }

    public List<Team> getTeams() {
        return repositoryManager.getTeams();
    }

   public Team createTeam(String name, Workshop workshop, List<String> members) {

    // Validate workshop
    if (workshop == null) {
        throw ValidationUtils.reject("Workshop cannot be null");
    }

    if (repositoryManager.getWorkshop(workshop.getId()) != workshop) {
        throw ValidationUtils.reject(
                "Workshop does not exist in the system: " + workshop.getId());
    }

    // A workshop must have an instructor
    Instructor instructor = workshop.getInstructor();

    if (instructor == null) {
        throw ValidationUtils.reject("Workshop must have an instructor");
    }

    // Validate team size
    if (members == null) {
        throw ValidationUtils.reject("Members list cannot be null");
    }

    if (members.size() < minTeamSize) {
        throw ValidationUtils.reject(
                "Minimum team size is " + minTeamSize);
    }

    if (members.size() > maxTeamSize) {
        throw ValidationUtils.reject(
                "Maximum team size is " + maxTeamSize);
    }

    // Validate students
    List<Student> teamMembers = new ArrayList<>();

    for (String memberId : members) {
        Student student = repositoryManager.getStudent(memberId);

        if (student == null) {
            throw ValidationUtils.reject(
                    "Student with id " + memberId + " does not exist");
        }

        if (teamMembers.contains(student)) {
            throw ValidationUtils.reject(
                    "Duplicate student id " + memberId + " in members list");
        }

        if (((StudentImpl) student).getTeam() != null) {
            throw ValidationUtils.reject(
                    "Student with id " + memberId + " is already in a team");
        }

        teamMembers.add(student);
    }

    // Validate instructor's total number of students
    int currentStudents = instructorManager
            .getStudentsOfInstructor(instructor.getId()).size();

    if (currentStudents + teamMembers.size() > maxStudentsPerInstructor) {
        throw ValidationUtils.reject(
                "Instructor cannot have more than "
                        + maxStudentsPerInstructor + " students");
    }

    // Create and save the team
    int teamId = repositoryManager.nextTeamId();
    TeamImpl team = new TeamImpl(teamId, name, teamMembers, workshop);

    repositoryManager.saveTeam(team);

    // Update students' team association
    for (Student student : teamMembers) {
        ((StudentImpl) student).setTeam(team);
    }

    LOG.info("Team created: id={}, name={}, workshop={}, members={}",
            team.getId(), name, workshop.getId(), members);

    return team;
}

}
